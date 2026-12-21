# Contributing

Use JDK 21 and Node.js 22 or newer.

```sh
./gradlew test buildPlugin verifyPlugin --no-daemon
node scripts/check-examples.mjs
```

Documentation examples belong in `examples/` and must remain covered by the real language-server checker. Open a pull request with tests for behavior changes and use imperative commit messages.

Stable releases follow the evidence, observation window, and cadence requirements in [docs/RELEASE_POLICY.md](docs/RELEASE_POLICY.md). A merged contribution remains on `main` and under `Unreleased` until a scheduled stable release.
