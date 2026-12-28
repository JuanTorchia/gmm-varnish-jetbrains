# Changelog

## Unreleased

- Add the Varnish Cache 9.0 and 9.1 targets, the releases of the official `varnish` Docker image: `synthetic()` is reported as removed on 9.1 with its quick fix, `sub vcl_req_range` is accepted, and the `tls` VMOD has completion, hover and validation.
- Document public quality evidence and the stable release policy: changes accumulate on `main`, stable releases are limited to Mondays and at most one per week, the same green candidate commit is observed for 72 hours, and only a CVE remediation or critical crash fix may bypass the cadence. No EAP channel is configured.
- Bundle VCL Config language server 0.5.7. Its only change is VS Code Workspace Trust support; the bundled server and grammar behave the same in JetBrains IDEs.
- New plugin icon, part of the shared GMM icon set.

## 0.4.6 — 2026-12-21

- Bundle VCL Config language server 0.5.6.
- Resolve `include +glob "./conf.d/*.vcl";` (Varnish 7.0 and later) relative to the including file and its parent folders. Files it matches no longer ask for a `vcl 4.1;` declaration and see the imports and backends of the rest of the program.

## 0.4.5 — 2026-12-19

- Bundle VCL Config language server 0.5.4.
- Stop reporting false brace errors when a `{` or `}` sits in a string, a long string `{"..."}`, inline C or a `//` or `/* */` comment, or after a `#` inside a string such as `"\#"`.
- Add the Varnish Cache 8.0 target, with `vcl_backend_refresh`, `return (merge)`, `obj_stale.*` and `beresp.was_304` (also accepted on Vinyl Cache 9.0/9.1).
- Warn about `sub vcl_*` names the selected target does not define, such as a misspelled `vcl_recive`.
- Check return actions against the selected target: `return (miss)` in `vcl_hit` is valid on VCL 4.1, `return (fetch)` on VCL 4.0 and 4.1.

## 0.4.4 — 2026-12-17

- Rename the Marketplace listing to Varnish VCL Config so it is easier to find. Plugin ID, settings and features are unchanged.

## 0.4.3 — 2026-12-17

- Bundle VCL Config language server 0.5.2.
- With target Vinyl Cache 9.1, report `synthetic()` as removed, with a quick fix to `set resp.body += ...` (`beresp.body` in `vcl_backend_error`).
- With target Vinyl Cache 9.1, warn about ACL entries written as IPv4-mapped IPv6 addresses (`"::ffff:10.0.0.1"`), which no longer match IPv4 clients.

## 0.4.2 — 2026-12-13

- Bundle VCL Config language server 0.5.1.
- Accept `return (vcl(label))` in `vcl_recv` and `return (fail)` in `vcl_hash` and `vcl_purge`, as the Vinyl Cache 9.1 `vcl-step` reference lists, instead of warning about them.
- Highlight `//` comments: a quote inside one no longer turns the rest of the file into a string.
- Highlight long strings `{"..."}` and `"""..."""` across lines, inline C `C{ ... }C` blocks, and durations in weeks and years and sizes in terabytes; end plain strings at the end of their line and stop treating backslashes as escapes.
- Add a multi-tenant `labels/default.vcl` example.
## 0.4.1 — 2026-12-13

- Add **Help › VCL Config: Star on GitHub / Report Issue**, which opens the repository, the issue tracker or GitHub Discussions.
- Occasionally ask for a Marketplace rating or a GitHub star: only after five days of use over two weeks, never in the first session, at most twice, with **Later** and **Don't ask again**. No telemetry or network calls.
- Point the Marketplace plugin and vendor links to the GitHub repository.

## 0.4.0 — 2026-12-13

- Bundle VCL Config language server 0.4.0.
- Validate programs split with `include` as a whole: included files no longer ask for a `vcl 4.1;` declaration, accept VMODs imported by the main file, and count backends selected in other files of the program.
- Do not report missing imports or unused backends in a fragment whose main file is not in the project.
- Run the Plugin Verifier against the stable IntelliJ IDEA and PyCharm 2026.3.1.

## 0.3.0 — 2026-12-11

- Bundle VCL Config language server 0.3.0.
- Fix the formatter adding a line break at the end of the file on every run, re-indenting the contents of long strings such as a `probe` `.request`, and counting braces inside strings and comments.
- Add the Vinyl Cache 9.1 variables `req0.*`, `beresp.esi_*`, `resp.esi_include_onerror` and `resp.storage` (in `vcl_synth`), the `obj.hfm`, `obj.hfp` and `obj.uncacheable` ban variables, the built-in `vcl_beresp_http10` subroutine and the `QUERY` method to completion, hover and validation.
- Remove false positives for `return (error)` in `vcl_backend_fetch`, `return (pass)` and `return (error)` in `vcl_backend_response`, and client or backend variables such as `req.backend_hint` and `bereq.method` used outside `vcl_recv` or `vcl_backend_fetch`.

## 0.2.0 — 2026-12-10

- Add the Vinyl Cache 9.1 target.
- Bundle VCL Config language server 0.2.0, whose VMOD catalog is generated from the official `.vcc` files of Varnish Cache 7.7.3 and Vinyl Cache 9.0.2/9.1.0.
- Recognize every `std` function and `directors.fallback()`, and add `blob`, `cookie`, `h2`, `math`, `proxy`, `purge` and `unix` with signatures; stop accepting the non-existent `std.itoa()`, `std.set_ip()`, `std.strlen()` and `std.suffix()`.
- Count backends added to a director with `.add_backend()` as used.
- Report `std.real2integer()`, `std.real2time()`, `std.time2integer()` and `std.time2real()` on Vinyl Cache targets.
- Add a fallback-director example verified against the bundled server in CI.

## 0.1.2 — 2026-12-09

- Bundle VCL Config language server 0.1.4.
- Connect each documented feature to a realistic, commented VCL example.
- Verify every example and its expected diagnostics against the bundled language server in CI.
- Add complete installation, compatibility, settings, troubleshooting and community guidance.

## 0.1.1 — 2026-12-09

- Bundle VCL Config language server 0.1.3, validated against 100 upstream Varnish programs.
- Remove false positives for pipe mode, custom subroutines, `directors.lookup()` and `std.time()`.
- Verify compatibility with the minimum supported IDEs and the latest IntelliJ IDEA and PyCharm builds.

## 0.1.0 — 2026-12-09

- Initial VCL Config release for JetBrains IDEs.
- Add syntax highlighting, diagnostics, completion, hover, navigation, formatting, and Vinyl Cache 9.0 migration checks.
