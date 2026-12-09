# VCL Config for JetBrains

Varnish Configuration Language support for IntelliJ IDEA, PyCharm, WebStorm, and other JetBrains IDEs. The plugin uses the same language server as [VCL Config for VS Code](https://github.com/JuanTorchia/gmm-varnish-vscode).

![VCL diagnostics](screenshots/diagnostics.png)

## Features

- VCL 4.0/4.1 and Vinyl Cache 9.0 syntax highlighting.
- Live parse diagnostics and built-in subroutine return-action validation.
- Context-aware completion and hover documentation for VCL variables, return actions, and `std`/`directors` VMOD functions.
- Variable availability and read/write validation per subroutine.
- Go to Definition for backends, ACLs, subroutines, and includes.
- Lint for deprecated syntax, missing imports, unknown VMOD functions, unused backends, and read-only variables.
- Varnish to Vinyl Cache 9.0 migration checks.
- Reformat Code support.

## Requirements

Node.js 22 or newer must be available on PATH, or configured under **Settings › Languages & Frameworks › VCL Config**. The plugin bundles the language server and grammar; it never downloads executable code at runtime.

## Development

```sh
./gradlew test buildPlugin verifyPlugin
```

The released VSIX version, source commit and SHA-256 in `gradle.properties` pin the language server used by the build.

## License

MIT © Juan Torchia / GMM Software Solutions.
