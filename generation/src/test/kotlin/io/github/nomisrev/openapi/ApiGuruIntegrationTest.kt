package io.github.nomisrev.openapi

import arrow.core.raise.Raise
import arrow.core.raise.either
import arrow.core.raise.fold
import kotlinx.coroutines.test.runTest
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.test.assertEquals

sealed interface ApiGuruError {
  data object NetworkError : ApiGuruError
  data object ParseError : ApiGuruError
  data class ValidationError(val message: String) : ApiGuruError
  data object CacheError : ApiGuruError
}

data class SpecificationMetadata(
  val fileName: String,
  val path: String,
  val size: Long,
  val complexity: Int,
  val endpoints: Int
)

data class RepositorySpec(
  val url: String,
  val content: String,
  val metadata: SpecificationMetadata
)

interface ApiGuruRepository {
  context(Raise<ApiGuruError>)
  suspend fun fetchRepositoryTree(): List<String>

  context(Raise<ApiGuruError>)
  suspend fun discoverSpecifications(): List<SpecificationMetadata>

  context(Raise<ApiGuruError>)
  suspend fun fetchSpecification(path: String): RepositorySpec

  context(Raise<ApiGuruError>)
  suspend fun extractMetadata(content: String, path: String): SpecificationMetadata

  suspend fun cacheGet(key: String): String?
  suspend fun cachePut(key: String, value: String)
}

class ApiGuruIntegrationTest {

  @Test
  fun repository_discovery_finds_yaml_and_json_specifications() = runTest {
    val repository = createMockRepository()

    val result = either { repository.discoverSpecifications() }
    result.fold(
      { error -> kotlin.test.fail("Discovery failed: $error") },
      { specs ->
        assertTrue(specs.isNotEmpty(), "Should discover specifications")
        assertTrue(
          specs.any { it.fileName.endsWith(".yaml") || it.fileName.endsWith(".yml") },
          "Should find YAML specifications"
        )
        assertTrue(
          specs.any { it.fileName.endsWith(".json") },
          "Should find JSON specifications"
        )
      }
    )
  }

  @Test
  fun repository_fetching_handles_network_errors() = runTest {
    val repository = createFailingRepository()

    val result = either { repository.fetchRepositoryTree() }
    result.fold(
      { error ->
        assertTrue(error is ApiGuruError.NetworkError, "Should handle network errors")
      },
      { _ ->
        kotlin.test.fail("Should have failed with network error")
      }
    )
  }

  @Test
  fun specification_metadata_extraction_calculates_complexity() = runTest {
    val repository = createMockRepository()
    val sampleOpenAPI = """
      openapi: 3.0.0
      info:
        title: Test API
        version: 1.0.0
      paths:
        /users:
          get:
            responses:
              '200':
                description: OK
        /users/{id}:
          get:
            responses:
              '200':
                description: OK
    """.trimIndent()

    val result = either { repository.extractMetadata(sampleOpenAPI, "/test/api.yaml") }
    result.fold(
      { error -> kotlin.test.fail("Metadata extraction failed: $error") },
      { metadata ->
        assertEquals("api.yaml", metadata.fileName)
        assertEquals("/test/api.yaml", metadata.path)
        assertTrue(metadata.size > 0, "Should calculate file size")
        assertTrue(metadata.endpoints >= 2, "Should count endpoints")
        assertTrue(metadata.complexity > 0, "Should calculate complexity")
      }
    )
  }

  @Test
  fun caching_mechanism_stores_and_retrieves_data() = runTest {
    val repository = createMockRepository()
    val testKey = "test-spec-key"
    val testValue = "cached-specification-content"

    repository.cachePut(testKey, testValue)
    val retrieved = repository.cacheGet(testKey)

    assertEquals(testValue, retrieved, "Should retrieve cached data")
  }

  @Test
  fun caching_mechanism_handles_cache_misses() = runTest {
    val repository = createMockRepository()
    val nonExistentKey = "non-existent-key"

    val result = repository.cacheGet(nonExistentKey)

    assertEquals(null, result, "Should return null for cache misses")
  }

  @Test
  fun specification_fetching_with_valid_path_returns_content() = runTest {
    val repository = createMockRepository()
    val validPath = "/apis/example.com/1.0/openapi.yaml"

    val result = either { repository.fetchSpecification(validPath) }
    result.fold(
      { error -> kotlin.test.fail("Specification fetching failed: $error") },
      { spec ->
        assertNotNull(spec.content, "Should return specification content")
        assertEquals(validPath, spec.metadata.path, "Should match requested path")
        assertTrue(spec.content.contains("openapi"), "Should contain OpenAPI content")
      }
    )
  }

  @Test
  fun specification_fetching_with_invalid_path_raises_error() = runTest {
    val repository = createMockRepository()
    val invalidPath = "/nonexistent/path.yaml"

    val result = either { repository.fetchSpecification(invalidPath) }
    result.fold(
      { error ->
        assertTrue(error is ApiGuruError.NetworkError, "Should raise network error for invalid path")
      },
      { _ ->
        kotlin.test.fail("Should have failed with network error")
      }
    )
  }

  @Test
  fun error_categorization_distinguishes_error_types() = runTest {
    val parseError = ApiGuruError.ParseError
    val networkError = ApiGuruError.NetworkError
    val validationError = ApiGuruError.ValidationError("Invalid OpenAPI format")
    val cacheError = ApiGuruError.CacheError

    assertTrue(parseError is ApiGuruError.ParseError)
    assertTrue(networkError is ApiGuruError.NetworkError)
    assertTrue(validationError is ApiGuruError.ValidationError)
    assertTrue(cacheError is ApiGuruError.CacheError)

    assertEquals("Invalid OpenAPI format", validationError.message)
  }

  private fun createMockRepository(): ApiGuruRepository = object : ApiGuruRepository {
    private val cache = mutableMapOf<String, String>()

    context(Raise<ApiGuruError>)
    override suspend fun fetchRepositoryTree(): List<String> = listOf(
      "/apis/example.com/1.0/openapi.yaml",
      "/apis/test.org/2.0/spec.json",
      "/apis/sample.net/1.5/api.yml"
    )

    context(Raise<ApiGuruError>)
    override suspend fun discoverSpecifications(): List<SpecificationMetadata> = listOf(
      SpecificationMetadata("openapi.yaml", "/apis/example.com/1.0/openapi.yaml", 1024, 5, 3),
      SpecificationMetadata("spec.json", "/apis/test.org/2.0/spec.json", 2048, 8, 7),
      SpecificationMetadata("api.yml", "/apis/sample.net/1.5/api.yml", 512, 2, 1)
    )

    context(Raise<ApiGuruError>)
    override suspend fun fetchSpecification(path: String): RepositorySpec {
      if (path.contains("nonexistent")) {
        raise(ApiGuruError.NetworkError)
      }

      val content = """
        openapi: 3.0.0
        info:
          title: Mock API
          version: 1.0.0
        paths:
          /test:
            get:
              responses:
                '200':
                  description: OK
      """.trimIndent()

      return RepositorySpec(
        url = "https://api.apis.guru/v2/specs${path}",
        content = content,
        metadata = SpecificationMetadata(
          fileName = path.substringAfterLast('/'),
          path = path,
          size = content.length.toLong(),
          complexity = 3,
          endpoints = 1
        )
      )
    }

    context(Raise<ApiGuruError>)
    override suspend fun extractMetadata(content: String, path: String): SpecificationMetadata {
      val endpoints = content.split("paths:").getOrNull(1)
        ?.split(":")?.size?.minus(1) ?: 0

      return SpecificationMetadata(
        fileName = path.substringAfterLast('/'),
        path = path,
        size = content.length.toLong(),
        complexity = minOf(endpoints * 2, 10),
        endpoints = maxOf(endpoints, 0)
      )
    }

    override suspend fun cacheGet(key: String): String? = cache[key]

    override suspend fun cachePut(key: String, value: String) {
      cache[key] = value
    }
  }

  private fun createFailingRepository(): ApiGuruRepository = object : ApiGuruRepository {
    context(Raise<ApiGuruError>)
    override suspend fun fetchRepositoryTree(): List<String> {
      raise(ApiGuruError.NetworkError)
    }

    context(Raise<ApiGuruError>)
    override suspend fun discoverSpecifications(): List<SpecificationMetadata> {
      raise(ApiGuruError.NetworkError)
    }

    context(Raise<ApiGuruError>)
    override suspend fun fetchSpecification(path: String): RepositorySpec {
      raise(ApiGuruError.NetworkError)
    }

    context(Raise<ApiGuruError>)
    override suspend fun extractMetadata(content: String, path: String): SpecificationMetadata {
      raise(ApiGuruError.ParseError)
    }

    override suspend fun cacheGet(key: String): String? = null

    override suspend fun cachePut(key: String, value: String) {}
  }
}