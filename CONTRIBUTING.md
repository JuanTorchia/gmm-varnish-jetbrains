# Contributing

Use JDK 21 and Node.js 22 or newer.

```sh
./gradlew test buildPlugin verifyPlugin --no-daemon
node scripts/check-examples.mjs
```

Documentation examples belong in `examples/` and must remain covered by the real language-server checker. Open a pull request with tests for behavior changes and use imperative commit messages.
