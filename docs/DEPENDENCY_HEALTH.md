# Dependency health

Dependency checks are release evidence with explicit coverage limits. They do not establish that the plugin or its toolchain is free of vulnerabilities.

## Current checks

- Dependabot checks Gradle and GitHub Actions dependencies weekly. Gradle updates are grouped.
- The [Build workflow](../.github/workflows/build.yml) resolves exact Maven coordinates across runtime candidates, IDE and compile classpaths, tests, and build plugins. It queries OSV and fails on incomplete results, an invalid inventory, or an unclassified advisory.
- Reviewed advisory classifications are narrow, versioned, scoped, evidence-linked, and expiring. New, changed, stale, or expired findings fail the scan. The current records live in [`scripts/security/classifications.json`](../scripts/security/classifications.json).
- Build artifacts, the resolved inventory, and raw and classified OSV results are retained by CI for 30 days. The detailed format and known limits are documented in [Resolved dependency advisory coverage](security/resolved-dependencies.md).
- [CodeQL](../.github/workflows/codeql.yml) analyzes Java and Kotlin on pull requests, pushes to `main`, and a weekly schedule.
- The JavaScript language server and grammar are supplied by a version and SHA-256 pinned in `gradle.properties`. The Maven OSV scan does not inspect the bundled npm dependency graph. The [bundled-server drift workflow](../.github/workflows/server-pin-check.yml) detects a newer Open VSX release, but it is not a vulnerability scan.

## Reproduce the dependency gate

Run the same inventory, contract tests, and OSV query used by CI with JDK 21 and network access:

```sh
./gradlew --init-script scripts/security/inventory.init.gradle securityInventory --no-daemon
python3 scripts/security/inventory_package.py
python3 -m unittest discover -s scripts/security -p 'test_*.py'
python3 scripts/security/scan_osv.py
```

Use [GitHub Security Advisories](https://github.com/JuanTorchia/gmm-varnish-jetbrains/security/advisories/new) to report a dependency or supply-chain vulnerability privately. Stable candidates follow the [release policy](RELEASE_POLICY.md).
