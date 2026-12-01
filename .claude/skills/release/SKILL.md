---
name: release
description: Prepare a Karbone release — analyze commits, write release notes, bump version references, build, and open the release PR
disable-model-invocation: true
argument-hint: "[version]"
---

# Release Karbone

Prepare release `v{NEW_VERSION}` as a pull request on GitHub (`origin`, `ekino/Karbone`). Publishing happens later, when the user pushes the
`v*` tag after the merge (`publish.yml`: Maven Central + GitHub Release from `release-notes/RELEASE_NOTES_v{NEW_VERSION}.md`). Branch,
commit, push and PR creation are outward-facing: they wait for the user's go in Step 6.

## Step 1 — Version and prerequisites

1. **Version.** Take it from `$ARGUMENTS`, stripping any leading `v`. Without one, read the last tag
   (`git tag --sort=-v:refname | grep '^v' | head -1`), show the commit count since it, and ask with `AskUserQuestion` (header "Version"):
   patch `X.Y.Z+1` (fixes, dependency updates), minor `X.Y+1.0` (features, backward-compatible), major `X+1.0.0` (breaking). "Other"
   covers pre-releases such as `1.0.0-rc.1`. The version must be semver.
2. **Derived values.** `OLD_VERSION` = last tag without `v`. `NEXT_SNAPSHOT` = `NEW_VERSION` with patch + 1 and `-SNAPSHOT`
   (`0.3.0` → `0.3.1-SNAPSHOT`); for a pre-release, the base version (`1.0.0-rc.1` → `1.0.0-SNAPSHOT`).
3. **Checks** — stop and explain on any failure:
   - on `main`, working tree clean (`git status --porcelain`, untracked files aside);
   - `git fetch origin main --tags`, then local `main` equals `origin/main`;
   - tag `v{NEW_VERSION}` and branch `release/v{NEW_VERSION}` exist nowhere (local or remote);
   - `docs/dev/` absent and `_dev-nav` absent from `docs/_nav.qd` (`publish.yml` refuses the tag otherwise).

Step done when the three values are confirmed by the user and every check passed.

## Step 2 — Analyze commits

List `git log v{OLD_VERSION}..HEAD --oneline --no-merges` and the merges (PR titles). Categorize: Features, Fixes, Dependencies,
Build & CI, Documentation, Refactoring, Other. For Dependencies, separate what consumers inherit (runtime deps in
`gradle/libs.versions.toml`: arrow, kotlinx-serialization, kotlinx-coroutines, kotlin-logging, Kotlin itself) from build-only bumps
(Gradle wrapper, plugins, test libraries, GitHub Actions). Read the diff of any `feat`/`fix`/`refactor` commit whose subject does not say
what changed for a consumer; flag any public API change (`src/main/kotlin/com/ekino/oss/karbone`, excluding `internal/`) as potentially
breaking. Show the categorized summary.

## Step 3 — Release notes and CHANGELOG

Read `release-notes/RELEASE_NOTES_v{OLD_VERSION}.md` and the top of `CHANGELOG.md` first and match their voice: short, factual,
consumer-facing, no emoji, lines wrapped near 140 characters.

- **`release-notes/RELEASE_NOTES_v{NEW_VERSION}.md`** (new; it becomes the GitHub Release body): `# Karbone {NEW_VERSION}`, a one-line
  summary, then only the sections that have content among `## Added`, `## Changed`, `## Fixed`, `## Dependencies`, `## Documentation`.
  A breaking change gets `## Breaking changes` first, with the migration. Consumer-visible runtime dependency bumps are listed with their
  versions; build-only bumps collapse into one line. End with `## Documentation` linking https://ekino.github.io/Karbone/ when no
  documentation section exists yet.
- **`CHANGELOG.md`**: insert `## {NEW_VERSION} — {today, YYYY-MM-DD}` above the previous entry, with the same changes as bullets.

Show both to the user and apply their edits. Step done when the user approves the wording.

## Step 4 — Version references

Read each file and replace the version actually present (it may lag behind `OLD_VERSION`):

| File                 | Change                                                     |
| -------------------- | ---------------------------------------------------------- |
| `README.md`          | `com.ekino.oss:karbone:{OLD}` → `{NEW_VERSION}`            |
| `docs/quickstart.qd` | `com.ekino.oss:karbone:{OLD}` → `{NEW_VERSION}`            |
| `docs/_version.qd`   | `.var {karboneversion} {NEW_VERSION}`                      |
| `gradle.properties`  | `localVersion={NEXT_SNAPSHOT}`                             |

Then `grep -rnF "{OLD_VERSION}"` over the repo (excluding `build/`, `.gradle/`, `.git/`, `ClaudeContexts/`, `quarkdown-output/`,
`release-notes/`, `CHANGELOG.md`, `gradle/libs.versions.toml`) and report any remaining hit to the user rather than editing it blindly.
The `"0.1.0-SNAPSHOT"` fallback in `build.gradle.kts` is unreachable while `gradle.properties` sets `localVersion`; leave it.

## Step 5 — Build

Run `./gradlew spotlessApply`, then `./gradlew clean build`. Formatting changes from `spotlessApply` join the release commit. A red build
stops the release: show the failure and tell the user to fix it on `main` and rerun `/release {NEW_VERSION}`. If `quarkdown` is
installed, also run `quarkdown c docs/main.qd -o build/docs --clean` and confirm the header shows `{NEW_VERSION}`.

## Step 6 — Review

Show: `v{OLD_VERSION}` → `v{NEW_VERSION}`, snapshot `{NEXT_SNAPSHOT}`, `git diff --stat` (six files: release notes, CHANGELOG, README,
quickstart, `_version.qd`, `gradle.properties`, plus any `spotlessApply` reformat), build result. Offer the full diff. Wait for an
explicit go before Step 7.

## Step 7 — Pull request

```bash
git checkout -b release/v{NEW_VERSION}
git add release-notes/RELEASE_NOTES_v{NEW_VERSION}.md CHANGELOG.md README.md docs/quickstart.qd docs/_version.qd gradle.properties
git commit -m "chore(release): prepare v{NEW_VERSION}"
git push -u origin release/v{NEW_VERSION}
gh pr create --base main --title "chore(release): prepare v{NEW_VERSION}" --body "<summary + post-merge steps below>"
```

Stage files by name (add any file `spotlessApply` touched). On a push failure, say the commit is local only.

Print the PR URL and the post-merge steps (also in the PR body). The tag is annotated with the release notes, as for `v0.2.0`:

```bash
git checkout main && git pull
git tag -a v{NEW_VERSION} -F release-notes/RELEASE_NOTES_v{NEW_VERSION}.md
git push origin v{NEW_VERSION}
gh workflow run deploy-docs.yml --ref main
```

The last line is required: merging the PR already ran `deploy-docs.yml`, but before the tag existed, so the site and Dokka header still
read `{OLD_VERSION}` (the workflow stamps the version from `git describe --tags`).

Then monitor: https://github.com/ekino/Karbone/actions (`publish.yml` and `deploy-docs.yml`),
https://central.sonatype.com/artifact/com.ekino.oss/karbone (15–30 min), https://github.com/ekino/Karbone/releases/tag/v{NEW_VERSION}.
