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
- [ ] **Arrow-kt Context Parameters Integration** - Migrate to Arrow-kt 2.2.0-beta.3 context parameters `L`
- [x] **Comprehensive Test Suite** - Real OpenAPI spec testing and validation
- [x] **Module Architecture** - Clean separation across parser, typed, generation, codegen, and plugin modules

## Phase 1: Arrow-kt Context Parameters Migration (Q1 2024)

**Goal:** Complete migration to Arrow-kt 2.2.0-beta.3 context parameters architecture
**Success Criteria:** All modules use context parameters for dependency injection and contextual Raise for error handling

### Features

- [ ] **Parser Context Parameters** - Migrate OpenAPI parser to use context(Raise<ParseError>) syntax `M`
- [ ] **Typed Module Migration** - Convert structured data access to contextual Raise patterns `M`
- [ ] **Generation Context Integration** - Implement code generation with contextual dependencies `L`
- [ ] **Codegen Context Parameters** - Refactor general code emission with Arrow-kt patterns `M`
- [ ] **Plugin Context Integration** - Update Gradle plugin to support Arrow-kt dependency injection `S`
- [ ] **Error Accumulation** - Implement contextual error accumulation across all modules `M`
- [ ] **Context Parameter Testing** - Comprehensive testing of new context parameter architecture `L`

### Dependencies

- Arrow-kt 2.2.0-beta.3 dependency integration
- Context parameter compiler plugin configuration
- Arrow-kt contextual Raise patterns documentation
- Migration guide from existing functional patterns

## Phase 2: Enhanced Validation & Testing with Context Parameters (Q2 2024)

**Goal:** Validate Arrow-kt context parameter implementation against all real-world OpenAPI specifications
**Success Criteria:** Successfully generate context parameter-based Kotlin clients for 95% of APIs-guru directory specifications

### Features

- [x] **APIs-guru Integration** - Automated testing against entire APIs-guru specification directory with context parameters `L`
- [ ] **Context Parameter Edge Cases** - Robust parsing and generation with contextual error handling for specification variants `M`
- [ ] **Contextual Validation Reporting** - Detailed reports using Arrow-kt Raise patterns for specification compliance `S`
- [ ] **Context Parameter Performance** - Establish baseline performance metrics for context parameter architecture `S`
- [ ] **Contextual Error Recovery** - Graceful error accumulation and handling with Arrow-kt patterns `M`

### Dependencies

- APIs-guru repository access and mirroring with context parameter validation
- We are going to test our @generation/ module works with all APIs contained in
- IMPORTANT: https://github.com/APIs-guru/openapi-directory
- Automated testing infrastructure with Arrow-kt integration
- Performance measurement tooling for context parameters

## Phase 3: Multi-Language Generation with Context Parameters (Q3-Q4 2024)

**Goal:** Extend context parameter architecture to multi-language code generation
**Success Criteria:** Generate functional clients with Arrow-kt patterns in TypeScript, Swift, Java, and Python

### Features

- [ ] **TypeScript Context Generation** - Generate TypeScript clients with Arrow-kt-inspired functional patterns `XL`
- [ ] **Swift Context Generation** - Native Swift client generation with functional error handling `XL`
- [ ] **Java Context Generation** - Generate Java clients with Optional and functional patterns `L`
- [ ] **Python Context Generation** - Generate Python clients with monadic error handling `L`
- [ ] **Language Plugin Architecture** - Extensible framework with Arrow-kt pattern abstractions `L`
- [ ] **Cross-Language Context Testing** - Validate functional patterns across all supported languages `M`

### Dependencies

- Language-specific functional programming libraries
- Target language runtime libraries with monadic support
- Cross-language functional pattern documentation
- Multi-language integration testing infrastructure