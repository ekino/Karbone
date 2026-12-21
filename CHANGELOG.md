# Changelog

All notable changes to Karbone are documented here. Detailed notes for each release live in `release-notes/`.

## 0.3.1 — 2026-12-21

- arrow-core 2.4.0 (from 2.3.0.1), inherited transitively by consumers. No API change.
- README Kotlin 2.5.0 badge and toolchain versions.

## 0.3.0 — 2026-12-17

- HTTP calls no longer depend on `ForkJoinPool.commonPool`: the transport uses the blocking `HttpClient.send` on `Dispatchers.IO` instead of
  `sendAsync(...).await()`. Calling the blocking facade from common pool workers could otherwise deadlock once every worker waited, and
  stall every other JDK HTTP client of the JVM with it. No API change.
- Kotlin 2.5.0 (published POM references kotlin-stdlib 2.5.0), kotlin-logging 8.0.7; build tooling updates (Gradle 9.9.4, Dokka, Spotless,
  detekt, MockK).

## 0.2.1 — 2026-12-01

- arrow-core 2.3.0.1, Kotlin 2.4.21; build tooling updates (Gradle 9.8.2, Spotless, Kotest, MockK). No API change.
- API reference header shows the release version; README badges and documentation links.

## 0.2.0 — 2026-09-17

First public release on GitHub and Maven Central. Versions 0.1.x were internal review builds published to ekino's GitLab registry only.

- Snapshots are named from `localVersion` on CI as well (no more `<sha>-SNAPSHOT`).
- Dependabot leaves kotlinx-coroutines and kotlinx-serialization alone (Spring Boot BOM alignment).

- Wire layer decodes Carbone responses through typed internal DTOs (`kotlinx.serialization`) instead of reading JSON fields one by one; an
  unparsable 2xx body now yields `KarboneError.Serialization` instead of an exception. No public API change.

## 0.1.4 — 2026-09-16

- Generated API reference (Dokka) published under `/api/` of the documentation site; KDoc on every public declaration.
- `User-Agent` reports the real SDK version, read from the jar manifest (`dev` outside a jar).
- Documentation readability pass: option tables in the rendering guide, links to the API reference instead of inline enumerations.
- Docs header shows the project name and the latest release version next to the brand mark.

## 0.1.3 — 2026-09-16

- `Karbone.baseUrl` and `Karbone.apiVersion` read-only accessors (log-safe), replacing the removed `config` property.
- Compiled against kotlinx-coroutines 1.10.2 (Spring Boot 4.x managed version) to avoid `NoSuchMethodError` on `runBlocking` when the BOM downgrades the runtime.
- Kotlin 2.4.20, Gradle 9.7.1.

## 0.1.2 — 2026-09-15

- Blocking facade over `KarboneClient`: `KarboneClient.blocking()` and `KarboneBlocking.of(client)`, so `FakeKarbone` fits behind it.
- `Karbone.config` removed from the public API.

## 0.1.1 — 2026-09-15

- Retried transport failures are logged at `WARN`.
- Logging guide, isolated and anonymized development notes, "Trying a build" page.
- GitLab CI publishing to the Package Registry (tags and manual snapshots); optional signing; public-release guards.

## 0.1.0 — 2026-09-15

First internal review build: Carbone templates (upload, download, update, delete, list), rendering (sync, two-step, async webhook,
convert, hash-first from bytes), typed options and errors with Arrow `Raise`, blocking facade for Java, `FakeKarbone` test double,
Quarkdown documentation.
