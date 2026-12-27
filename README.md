# VCL Config for JetBrains

Varnish and Vinyl Cache language intelligence inside IntelliJ IDEA, PyCharm, WebStorm and other JetBrains IDEs: validate, navigate and migrate VCL without leaving the editor.

[![JetBrains Plugin](https://img.shields.io/jetbrains/plugin/v/37188-vcl-config?logo=jetbrains)](https://plugins.jetbrains.com/plugin/37188-vcl-config)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/37188-vcl-config)](https://plugins.jetbrains.com/plugin/37188-vcl-config)
[![Build](https://github.com/JuanTorchia/gmm-varnish-jetbrains/actions/workflows/build.yml/badge.svg)](https://github.com/JuanTorchia/gmm-varnish-jetbrains/actions/workflows/build.yml)
[![CodeQL](https://github.com/JuanTorchia/gmm-varnish-jetbrains/actions/workflows/codeql.yml/badge.svg)](https://github.com/JuanTorchia/gmm-varnish-jetbrains/actions/workflows/codeql.yml)
[![Bundled server drift](https://github.com/JuanTorchia/gmm-varnish-jetbrains/actions/workflows/server-pin-check.yml/badge.svg)](https://github.com/JuanTorchia/gmm-varnish-jetbrains/actions/workflows/server-pin-check.yml)
[![GitHub stars](https://img.shields.io/github/stars/JuanTorchia/gmm-varnish-jetbrains?style=social)](https://github.com/JuanTorchia/gmm-varnish-jetbrains)
[![License](https://img.shields.io/github/license/JuanTorchia/gmm-varnish-jetbrains)](LICENSE)

![VCL diagnostics in a JetBrains IDE](screenshots/diagnostics.png)

## Install

- [JetBrains Marketplace](https://plugins.jetbrains.com/plugin/37188-vcl-config) — select **Install**, or open **Settings › Plugins › Marketplace** and search for **Varnish VCL Config**.
- Open source: if it helps you, [star it on GitHub](https://github.com/JuanTorchia/gmm-varnish-jetbrains) so others can find it.
- [GMM Hub product page](https://gmmhub.net/products/vcl-config-jetbrains?utm_source=github&utm_medium=readme&utm_campaign=varnish-jetbrains).
- Prefer VS Code, VSCodium or a compatible editor? Install from [VS Code Marketplace](https://marketplace.visualstudio.com/items?itemName=gmm.gmm-varnish-vscode) or [Open VSX](https://open-vsx.org/extension/gmm/gmm-varnish-vscode).

Requires a JetBrains IDE based on build **261.26222 or newer** and **Node.js 22+** to run the bundled language server. Syntax highlighting remains available without Node.js.

## Quality evidence and release cadence

Changes accumulate on [`main`](https://github.com/JuanTorchia/gmm-varnish-jetbrains/commits/main) and under [Unreleased](CHANGELOG.md#unreleased) without publishing a version for every merge. Stable releases are limited to Mondays and at most one per week. A candidate must keep the same commit and required checks green for 72 hours; only a CVE remediation or a critical crash fix may bypass that schedule or observation window.

The public evidence comes from [Build](https://github.com/JuanTorchia/gmm-varnish-jetbrains/actions/workflows/build.yml), [CodeQL](https://github.com/JuanTorchia/gmm-varnish-jetbrains/actions/workflows/codeql.yml), and a candidate-specific [bundled-server drift](https://github.com/JuanTorchia/gmm-varnish-jetbrains/actions/workflows/server-pin-check.yml) run. No EAP channel is configured. See the [release policy](docs/RELEASE_POLICY.md), [changelog](CHANGELOG.md), [releases](https://github.com/JuanTorchia/gmm-varnish-jetbrains/releases), [contribution guide](CONTRIBUTING.md), [security policy](SECURITY.md), and [dependency health](docs/DEPENDENCY_HEALTH.md).

## Features and examples

| Workflow | Try it | What it demonstrates |
| --- | --- | --- |
| Validation, completion, hover and Reformat Code | [`examples/reverse-proxy/default.vcl`](examples/reverse-proxy/default.vcl) | Origin selection, cache bypasses and response TTL policy. |
| Bundled VMOD catalog | [`examples/directors/default.vcl`](examples/directors/default.vcl) | A fallback director with `std.cache_req_body()`, `std.getenv()`, `std.syslog()` and `std.bytes()`, and no false positives. |
| Go to Declaration for backends, ACLs, subroutines and includes | [`examples/includes/default.vcl`](examples/includes/default.vcl) | Split VCL with an included backend definition. |
| Common-mistake lint | [`examples/diagnostics/broken.vcl`](examples/diagnostics/broken.vcl) | Invalid returns, missing VMOD imports and variable-context errors. |
| Varnish → Vinyl Cache 9.x checks | [`examples/migration/vinyl-9.vcl`](examples/migration/vinyl-9.vcl) | Removed and deprecated variables and removed `std` functions with actionable diagnostics. |
| Varnish Cache 9.1 target | [`examples/varnish-9/default.vcl`](examples/varnish-9/default.vcl) | The `tls` VMOD, `vcl_req_range` and the removed `synthetic()`. |
| Context-aware completion | [`examples/completion/starter.vcl`](examples/completion/starter.vcl) | Built-in subroutines, variables, actions and VMOD functions. |

Every example is commented for people and opened by the real bundled language server in CI. Expected diagnostics are asserted from `# EXPECT:` annotations; see the [examples guide](examples/README.md).

## Features

- VCL 4.0/4.1, Varnish Cache 7.7, 8.0, 9.0 and 9.1, and Vinyl Cache 9.0 and 9.1 targets. The official `varnish` Docker image runs Varnish Cache 9.1.
- Live parse diagnostics, return-action validation and variable availability/read-write checks.
- Context-aware completion and hover documentation for variables, actions and the VMODs bundled with Varnish Cache and Vinyl Cache (`std`, `directors`, `blob`, `cookie`, `h2`, `math`, `proxy`, `purge`, `unix` and, on Varnish Cache 9, `tls`), with signatures generated from the official `.vcc` interface files.
- Go to Declaration for backends, ACLs, subroutines and includes.
- Lint for deprecated syntax, missing imports, unknown VMOD functions, functions newer than the selected target, and unused backends (`.add_backend()` counts as use).
- Varnish Cache 9 and Vinyl Cache 9 upgrade checks, including the `std` functions removed in Varnish Cache 8.0, and Reformat Code support.

## Settings

Open **Settings › Languages & Frameworks › VCL Config**.

| Setting | Default | Purpose |
| --- | --- | --- |
| Project target runtime | Same as all projects | Override the target only for the current project. |
| All-project target runtime | Vinyl Cache 9.0 | Choose Varnish 4.0/4.1, Varnish 7.7, Varnish 8.0, Varnish 9.0/9.1, Vinyl 9.0 or Vinyl 9.1 semantics. |
| Node.js executable | From `PATH` | Select a Node.js 22+ executable when automatic detection is unsuitable. |
| Validate VCL files | On | Enable live diagnostics. |
| Check Varnish Cache 9.x and Vinyl Cache 9.x upgrades | On | Enable removed/deprecated migration findings. |
| Complete variables, VMOD functions, and return actions | On | Enable context-aware completion. |

This table is mapped directly to `VclSettings` and `VclConfigurable`; tests protect defaults and persistence.

## FAQ and troubleshooting

### Why do I only get syntax highlighting?

The IDE could not start Node.js. Install Node.js 22+ or select its executable under **Settings › Languages & Frameworks › VCL Config**, then choose **Tools › VCL Config › Restart VCL Language Server**.

### Why is a diagnostic different from `varnishd -C`?

Select the runtime that matches deployment. The plugin performs fast static analysis and does not replace compilation against the exact VMODs installed on your server.

### How is the language server supplied?

The build downloads the released VSIX version pinned in `gradle.properties`, checks its SHA-256, and bundles only the server and grammar. It never downloads executable code at runtime.

### Does the plugin upload my configuration?

No. It collects no telemetry, contacts no backend, and analyzes files locally.

## Community and security

- Ask usage questions in [Discussions](https://github.com/JuanTorchia/gmm-varnish-jetbrains/discussions).
- Report reproducible bugs with the [bug form](https://github.com/JuanTorchia/gmm-varnish-jetbrains/issues/new?template=bug.yml).
- Read [CONTRIBUTING](CONTRIBUTING.md), [SUPPORT](SUPPORT.md), [SECURITY](SECURITY.md), [CODE_OF_CONDUCT](CODE_OF_CONDUCT.md) and the [changelog](CHANGELOG.md).

MIT © Juan Torchia / GMM Software Solutions.
