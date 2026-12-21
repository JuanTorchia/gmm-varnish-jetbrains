# Release policy

Normal development is separate from JetBrains Marketplace publishing. Improvements accumulate on [`main`](https://github.com/JuanTorchia/gmm-varnish-jetbrains/commits/main) and remain under [`Unreleased`](../CHANGELOG.md#unreleased) until a stable candidate is ready. Merging a pull request does not publish a plugin update.

## Stable cadence and observation window

- Publish at most one stable version in an ISO calendar week, on Monday.
- Select one exact commit already merged to `main`. Its required checks must stay green and no regression may be known for at least 72 continuous hours. Selecting any later commit restarts the window.
- A skipped Monday does not create another stable release slot later in the week. Changes that miss the selected candidate remain on `main` for a later release.
- Only a CVE remediation or a fix for a critical crash that prevents normal use may bypass the Monday cadence or shorten the observation window. Record the reason, affected versions, checks reviewed, and any omitted check in `CHANGELOG.md` and the GitHub Release notes.

The stable tag and GitHub Release must point to the exact commit that completed the window. The public history is available in the [changelog](../CHANGELOG.md) and [GitHub Releases](https://github.com/JuanTorchia/gmm-varnish-jetbrains/releases).

## Required candidate evidence

All of the following evidence must refer to the selected commit:

1. [Build](../.github/workflows/build.yml) succeeds. It runs the Gradle build and tests, assembles the plugin, runs Plugin Verifier against the IDE matrix configured in `build.gradle.kts`, checks the documented examples with the bundled language server, and performs the resolved Maven dependency inventory and OSV scan described in [Dependency health](DEPENDENCY_HEALTH.md).
2. [CodeQL](../.github/workflows/codeql.yml) succeeds for its Java and Kotlin analysis.
3. A manually triggered [bundled-server drift](../.github/workflows/server-pin-check.yml) run succeeds on the candidate. It compares the pinned VS Code extension version with the latest Open VSX release. This is an update check, not a vulnerability scan.
4. `CHANGELOG.md` identifies the user-visible changes selected for the release. Open security findings follow the [private reporting policy](../SECURITY.md), not a public issue.

Workflow results are evidence for the commit they ran against. A green result for an earlier commit does not qualify a later candidate. These checks reduce release risk but do not establish complete vulnerability coverage or compatibility beyond the Plugin Verifier matrix.

## Reproduce the checks

Use JDK 21 and Node.js 22 or newer from the repository root. These commands are also used by the Build workflow:

```sh
./gradlew build buildPlugin verifyPlugin --no-daemon
node scripts/check-examples.mjs
./gradlew --init-script scripts/security/inventory.init.gradle securityInventory --no-daemon
python3 scripts/security/inventory_package.py
python3 -m unittest discover -s scripts/security -p 'test_*.py'
python3 scripts/security/scan_osv.py
```

After the release-preparation commit is on `main`, trigger the drift check and retain its run URL. Do not select a later commit without restarting the observation window and running the candidate gates again.

```sh
gh workflow run server-pin-check.yml --ref main
gh run list --workflow server-pin-check.yml --branch main --limit 1
gh run view <run-id> --json headSha,status,conclusion,url
```

Review the Build and CodeQL runs for the candidate SHA with:

```sh
gh run list --commit <candidate-sha> --workflow build.yml
gh run list --commit <candidate-sha> --workflow codeql.yml
```

## Stable release procedure

1. Confirm it is Monday and no stable version has been published during the current ISO week. For an emergency exception, prepare the required public record before continuing.
2. Prepare the release changelog in a pull request. Do not include changes that are not intended for this candidate.
3. After that pull request merges, record the exact `main` commit and wait until its required checks have remained green for 72 hours. Any later commit selected for release restarts the window.
4. Run bundled-server drift for the candidate and record the Build, CodeQL, and drift run URLs.
5. Publish a GitHub Release with a stable `vX.Y.Z` tag pointing to that commit. Do not publish from a local machine.

[`jetbrains-marketplace-release.yml`](../.github/workflows/jetbrains-marketplace-release.yml) is the repository publishing path. It validates the release tag and rebuilds and verifies the tagged source before its Marketplace publishing step.

## EAP status

No JetBrains Marketplace EAP channel is configured for this repository. There is no EAP workflow or documented opt-in repository, and the stable workflow does not pass an EAP channel to the Marketplace publishing task. A version suffix accepted by the workflow's tag parser does not create an EAP channel and must not be used as one.

If an EAP channel is added, document its Marketplace channel, opt-in URL, version rules, validation gates, and promotion criteria here and in the README before publishing to it.
