# Technical Stack

## Core Technologies

- **application_framework**: Kotlin Multiplatform 2.2.20
- **functional_framework**: Arrow-kt 2.2.0-beta.3 with context parameters
- **parsing_framework**: KotlinX Serialization 1.9.0 + KAML 0.96.0
- **code_generation**: KotlinPoet 2.2.0 with Arrow-kt context integration
- **http_client**: Ktor Client 3.3.0
- **error_handling**: Arrow-kt Raise with contextual error accumulation
- **build_system**: Gradle with version catalogs and typesafe project accessors
- **testing_framework**: Kotlin Test + dev.zacsweers.kctfork 0.9.0

## Architecture

### Module Structure
- **parser**: OpenAPI specification parsing with Arrow-kt context parameters and typed ADTs
- **typed**: Convenient structured data access with contextual Raise error handling
- **generation**: Kotlin code generation using Arrow-kt context parameters for dependency injection
- **codegen**: General-purpose code emission with Arrow-kt functional patterns
- **plugin**: Gradle plugin with Arrow-kt dependency integration

### Platform Targets
- **JVM**: Primary target for server-side and desktop applications
- **JavaScript**: Browser and Node.js support for web applications
- **macOS ARM64**: Native compilation for Apple Silicon
- **Linux x64**: Native compilation for Linux servers and containers

## Development Standards

### Arrow-kt Functional Programming Principles
- **Context Parameters**: All dependencies injected via `context(_: Raise<Error>)` syntax
- **Contextual Raise**: Typed error handling with `raise`, `ensure`, `ensureNotNull`
- **No Mutable Variables**: All data structures are immutable
- **No Loops**: Use functional combinators (map, filter, fold) with Arrow-kt operators
- **Function Size**: Maximum 10 lines per function with context parameter signatures
- **File Size**: Maximum 800 lines per file
- **Pure Functions**: No side effects in core logic, dependencies via context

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

## Arrow-kt Dependencies

- **arrow-core**: Core functional data types and context parameters (2.2.0-beta.3)
- **arrow-fx**: Functional effects and concurrent programming

## Development Tools

- **dependency_management**: Gradle version catalogs with Arrow-kt BOM
- **static_analysis**: Kotlin compiler warnings as errors + Arrow-kt context validation
- **test_execution**: JUnit Platform with parallel execution and Arrow-kt property testing
- **ci_cd**: GitHub Actions with matrix builds across platforms and Arrow-kt integration tests