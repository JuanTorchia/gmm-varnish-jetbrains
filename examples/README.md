# VCL Config examples

These examples match the sibling VS Code extension and are intentionally small enough to study. Open the folder as a JetBrains project, install VCL Config, and choose the target described in each file.

- `reverse-proxy/default.vcl`: cache bypasses, origin selection and response TTLs.
- `directors/default.vcl`: a fallback director with `std` request-body caching, `getenv`, `syslog` and `bytes`.
- `includes/default.vcl`: navigation through an `include` into `backends.vcl`.
- `diagnostics/broken.vcl`: deliberately invalid VCL with expected diagnostic codes.
- `varnish-9/default.vcl`: the `tls` VMOD, `vcl_req_range` and the removed `synthetic()` on Varnish Cache 9.1.
- `migration/vinyl-9.vcl`: patterns that need attention before Vinyl Cache 9.0, including removed `std` functions.
- `labels/default.vcl`: multi-tenant routing with `return (vcl(label))`, `return (fail(...))` in `vcl_hash` and `vcl_purge`, a `//` comment and a long string.
- `completion/starter.vcl`: safe scratch file for completion and hover.

Lines beginning with `# EXPECT:` are read by `scripts/check-examples.mjs` against the same bundled server shipped by the plugin.
