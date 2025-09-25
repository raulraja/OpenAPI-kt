# Product Roadmap

## Phase 0: Already Completed

The following features have been implemented and are production-ready:

- [x] **Core OpenAPI Parser** - Complete JSON/YAML parsing with typed ADT using KotlinX Serialization
- [x] **Typed Data Access Layer** - Convenient structured data access for OpenAPI specifications
- [x] **Kotlin Code Generation** - Full code generation framework using KotlinPoet
- [x] **Gradle Plugin Integration** - Seamless build system integration with openApiConfig DSL
- [x] **Multiplatform Support** - JVM, macOS, Linux, and JavaScript target support
- [x] **Maven Central Publishing** - Complete CI/CD and publishing infrastructure
- [x] **Functional Programming Foundation** - Pure functional approach with immutable data structures
- [x] **Comprehensive Test Suite** - Real OpenAPI spec testing and validation
- [x] **Module Architecture** - Clean separation across parser, typed, generation, codegen, and plugin modules

## Phase 1: Enhanced Validation & Testing (Q1 2024)

**Goal:** Validate generation module against all real-world OpenAPI specifications
**Success Criteria:** Successfully generate Kotlin clients for 95% of APIs-guru directory specifications

### Features

- [ ] **APIs-guru Integration** - Automated testing against entire APIs-guru specification directory `L`
- [ ] **Edge Case Handling** - Robust parsing and generation for specification variants `M`
- [ ] **Validation Reporting** - Detailed reports on specification compliance and generation success rates `S`
- [ ] **Performance Benchmarks** - Establish baseline performance metrics for parsing and generation `S`
- [ ] **Error Recovery** - Graceful handling of malformed or incomplete specifications `M`

### Dependencies

- APIs-guru repository access and mirroring 
- We are going to test our @generation/ module works with all apis contained in
- IMPORTANT: https://github.com/APIs-guru/openapi-directory

- Automated testing infrastructure
- Performance measurement tooling

## Phase 2: Multi-Language Code Generation (Q2-Q3 2024)

**Goal:** Extend code generation beyond Kotlin to support multiple target languages
**Success Criteria:** Generate functional clients in TypeScript, Swift, Java, and Python

### Features

- [ ] **TypeScript Generation** - Generate TypeScript clients with proper typing and async support `XL`
- [ ] **Swift Generation** - Native Swift client generation for iOS/macOS development `XL`
- [ ] **Java Generation** - Generate Java clients with modern language features `L`
- [ ] **Python Generation** - Generate Python clients with type hints and async support `L`
- [ ] **Language Plugin Architecture** - Extensible framework for adding new target languages `L`
- [ ] **Cross-Language Testing** - Validate generated clients across all supported languages `M`

### Dependencies

- Language-specific code generation templates
- Target language runtime libraries
- Cross-language integration testing

## Phase 3: Enterprise Features & Tooling (Q4 2024)

**Goal:** Provide enterprise-grade tooling and developer experience enhancements
**Success Criteria:** CLI tool adoption and IDE plugin installation metrics

### Features

- [ ] **Standalone CLI Tool** - Command-line interface for code generation without Gradle `M`
- [ ] **IntelliJ IDEA Plugin** - IDE integration for spec validation and code generation `L`
- [ ] **VS Code Extension** - Language server and tooling for OpenAPI development `L`
- [ ] **Configuration Templates** - Pre-built configurations for common API patterns `S`
- [ ] **Migration Tooling** - Automated migration from other OpenAPI tools `M`
- [ ] **Custom Authentication** - Advanced auth patterns and interceptor templates `M`

### Dependencies

- IntelliJ Platform SDK
- VS Code Extension API
- Distribution infrastructure for CLI and plugins