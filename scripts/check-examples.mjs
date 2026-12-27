import { spawn } from 'node:child_process';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const examples = path.join(root, 'examples');
const serverFile = path.join(root, 'build/vcl-server/extension/server/out/server.js');
const files = ['reverse-proxy/default.vcl', 'directors/default.vcl', 'includes/default.vcl', 'includes/backends.vcl', 'diagnostics/broken.vcl', 'migration/vinyl-9.vcl', 'completion/starter.vcl', 'labels/default.vcl', 'varnish-9/default.vcl'];
if (!fs.existsSync(serverFile)) throw new Error('Bundled language server is missing; run ./gradlew extractLanguageServer first');

const child = spawn(process.execPath, [serverFile, '--stdio'], { stdio: ['pipe', 'pipe', 'pipe'] });
let stdout = Buffer.alloc(0);
let stderr = '';
let nextId = 1;
let target = 'vinyl-9.0';
let configured = () => {};
const pending = new Map();
const diagnostics = new Map();
const diagnosticWaiters = new Map();

child.stderr.setEncoding('utf8');
child.stderr.on('data', (chunk) => { stderr += chunk; });
child.on('exit', (code, signal) => {
  if (code !== 0 && code !== null) fail(`Language server exited with ${code}${signal ? ` (${signal})` : ''}.\n${stderr}`);
});

function fail(message) {
  console.error(message);
  child.kill();
  process.exitCode = 1;
}

function send(message) {
  const json = JSON.stringify(message);
  child.stdin.write(`Content-Length: ${Buffer.byteLength(json)}\r\n\r\n${json}`);
}
function request(method, params) {
  const id = nextId++;
  send({ jsonrpc: '2.0', id, method, params });
  return new Promise((resolve, reject) => pending.set(id, { resolve, reject }));
}
function notify(method, params) { send({ jsonrpc: '2.0', method, params }); }
function respond(id, result) { send({ jsonrpc: '2.0', id, result }); }

function handle(message) {
  if (message.method === 'workspace/configuration' && message.id !== undefined) {
    const config = { target, validate: { enable: true }, completion: { enable: true }, upgradeChecks: true };
    respond(message.id, (message.params?.items ?? []).map(() => config));
    configured();
    return;
  }
  if (message.method === 'textDocument/publishDiagnostics') {
    diagnostics.set(message.params.uri, message.params.diagnostics);
    diagnosticWaiters.get(message.params.uri)?.(message.params.diagnostics);
    diagnosticWaiters.delete(message.params.uri);
    return;
  }
  if (message.id !== undefined && !message.method) {
    const waiter = pending.get(message.id);
    if (!waiter) return;
    pending.delete(message.id);
    if (message.error) waiter.reject(new Error(message.error.message)); else waiter.resolve(message.result);
  }
}

child.stdout.on('data', (chunk) => {
  stdout = Buffer.concat([stdout, chunk]);
  while (true) {
    const headerEnd = stdout.indexOf('\r\n\r\n');
    if (headerEnd < 0) return;
    const header = stdout.subarray(0, headerEnd).toString('ascii');
    const length = Number(/Content-Length:\s*(\d+)/i.exec(header)?.[1]);
    if (!Number.isFinite(length)) return fail(`Invalid LSP header: ${header}`);
    const messageEnd = headerEnd + 4 + length;
    if (stdout.length < messageEnd) return;
    const body = stdout.subarray(headerEnd + 4, messageEnd).toString('utf8');
    stdout = stdout.subarray(messageEnd);
    handle(JSON.parse(body));
  }
});

function waitForDiagnostics(uri) {
  if (diagnostics.has(uri)) return Promise.resolve(diagnostics.get(uri));
  return new Promise((resolve, reject) => {
    diagnosticWaiters.set(uri, resolve);
    setTimeout(() => {
      diagnosticWaiters.delete(uri);
      reject(new Error(`Timed out waiting for diagnostics for ${uri}\n${stderr}`));
    }, 10_000).unref();
  });
}
/** Resolves once the server has read the new target. */
async function selectTarget(wanted) {
  if (wanted === target) return;
  target = wanted;
  const read = new Promise((resolve) => { configured = resolve; });
  notify('workspace/didChangeConfiguration', { settings: {} });
  await read;
}
function expected(text) {
  return [...text.matchAll(/# EXPECT:\s*([^\n]+)/g)].flatMap((match) => match[1].trim().split(/\s+/)).sort();
}

try {
  const rootUri = pathToFileURL(`${examples}${path.sep}`).href;
  await request('initialize', { processId: process.pid, rootUri, capabilities: { workspace: { configuration: true, workspaceFolders: true } }, workspaceFolders: [{ uri: rootUri, name: 'examples' }] });
  notify('initialized', {});
  for (const relative of files) {
    const file = path.join(examples, relative);
    const uri = pathToFileURL(file).href;
    const text = fs.readFileSync(file, 'utf8');
    await selectTarget(/^# TARGET:\s*(\S+)/m.exec(text)?.[1] ?? 'vinyl-9.0');
    notify('textDocument/didOpen', { textDocument: { uri, languageId: 'vcl', version: 1, text } });
    const actual = (await waitForDiagnostics(uri)).filter((item) => item.severity <= 2).map((item) => String(item.code)).sort();
    const wanted = expected(text);
    if (JSON.stringify(actual) !== JSON.stringify(wanted)) throw new Error(`${relative}: expected ${JSON.stringify(wanted)}, got ${JSON.stringify(actual)}`);
    notify('textDocument/didClose', { textDocument: { uri } });
    diagnostics.delete(uri);
    console.log(`Checked ${relative}: ${actual.length ? actual.join(', ') : 'no diagnostics'}`);
  }
  await request('shutdown', null);
  notify('exit');
  child.stdin.end();
} catch (error) {
  fail(error.stack ?? String(error));
}
