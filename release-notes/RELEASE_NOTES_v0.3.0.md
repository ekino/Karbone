# Karbone 0.3.0

HTTP calls no longer go through `ForkJoinPool.commonPool`; compiled with Kotlin 2.5.0. No API change.

## Fixed

- The JDK transport uses the blocking `HttpClient.send` on `Dispatchers.IO` instead of `sendAsync(...).await()`. The JDK completes every
  `sendAsync` future on `ForkJoinPool.commonPool`, so calling the blocking facade from common pool workers could deadlock once every worker
  waited, and stall every other JDK HTTP client of the JVM with it. Cancellation still interrupts the request.

## Dependencies

- Compiled with Kotlin 2.5.0 (from 2.4.21); the published POM now references kotlin-stdlib 2.5.0.
- kotlin-logging 8.0.7 (from 8.0.4), inherited transitively by consumers.
- Build and test tooling: Gradle 9.9.4, Dokka 2.3.1, Spotless 8.12.0, detekt 2.0.0-alpha.8, MockK 1.14.13.

## Documentation

- https://ekino.github.io/Karbone/
