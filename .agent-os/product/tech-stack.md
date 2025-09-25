# Technical Stack

## Core Technologies

- **application_framework**: Kotlin Multiplatform 2.2.20
- **parsing_framework**: KotlinX Serialization 1.9.0 + KAML 0.96.0
- **code_generation**: KotlinPoet 2.2.0
- **http_client**: Ktor Client 3.3.0
- **build_system**: Gradle with version catalogs and typesafe project accessors
- **testing_framework**: Kotlin Test + dev.zacsweers.kctfork 0.9.0

## Architecture

### Module Structure
- **parser**: OpenAPI specification parsing with typed ADTs
- **typed**: Convenient structured data access layer
- **generation**: Kotlin code generation from OpenAPI specs
- **codegen**: General-purpose code emission framework
- **plugin**: Gradle plugin for build integration

### Platform Targets
- **JVM**: Primary target for server-side and desktop applications
- **JavaScript**: Browser and Node.js support for web applications
- **macOS ARM64**: Native compilation for Apple Silicon
- **Linux x64**: Native compilation for Linux servers and containers

## Development Standards

### Functional Programming Principles
- **No Mutable Variables**: All data structures are immutable
- **No Loops**: Use functional combinators (map, filter, fold) instead
- **Function Size**: Maximum 10 lines per function
- **File Size**: Maximum 800 lines per file
- **Pure Functions**: No side effects in core logic

### Code Quality
- **Explicit APIs**: All public APIs must be explicitly declared
- **Power Assert**: Enhanced assertions for better test diagnostics
- **Documentation**: Dokka documentation generation
- **Code Coverage**: Kover coverage reporting across all modules

## Publishing & Distribution

- **repository_hosting**: Maven Central via Sonatype S01
- **versioning_strategy**: Semantic versioning with automated publishing
- **documentation_hosting**: GitHub Pages with Dokka HTML generation
- **code_repository_url**: https://github.com/nomisRev/OpenAPI-kt/

## Development Tools

- **dependency_management**: Gradle version catalogs
- **static_analysis**: Kotlin compiler warnings as errors
- **test_execution**: JUnit Platform with parallel execution
- **ci_cd**: GitHub Actions with matrix builds across platforms