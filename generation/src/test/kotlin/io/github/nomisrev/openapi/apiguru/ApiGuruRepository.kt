package io.github.nomisrev.openapi.apiguru

import arrow.core.raise.Raise
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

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

@Serializable
data class ApiGuruVersionInfo(
  val added: String,
  val updated: String? = null,
  val swaggerUrl: String? = null,
  val swaggerYamlUrl: String? = null,
  val openapiVer: String? = null,
  val link: String? = null,
  val info: ApiGuruApiInfo? = null
)

@Serializable
data class ApiGuruApiInfo(
  val version: String,
  val title: String? = null,
  val description: String? = null
)

@Serializable
data class ApiGuruEntry(
  val added: String,
  val preferred: String,
  val versions: Map<String, ApiGuruVersionInfo>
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

class ApiGuruRepositoryImpl(
  private val httpClient: HttpClient,
  private val baseUrl: String = "https://api.apis.guru/v2",
  private val json: Json = Json { ignoreUnknownKeys = true }
) : ApiGuruRepository {

  private val cache = mutableMapOf<String, String>()
  private val specCache = mutableMapOf<String, RepositorySpec>()

  context(Raise<ApiGuruError>)
  override suspend fun fetchRepositoryTree(): List<String> {
    return try {
      val response: HttpResponse = httpClient.get("$baseUrl/list.json") {
        headers {
          append("Accept", "application/json")
          append("User-Agent", "OpenAPI-kt/1.0")
        }
      }

      if (response.status != HttpStatusCode.OK) {
        println("HTTP Error: ${response.status} - ${response.bodyAsText()}")
        raise(ApiGuruError.NetworkError)
      }

      val jsonText = response.bodyAsText()
      val apiList = json.decodeFromString<Map<String, ApiGuruEntry>>(jsonText)

      val paths = apiList.flatMap { (apiName, entry) ->
        entry.versions.mapNotNull { (version, versionInfo) ->
          // Prefer YAML over JSON, fallback to JSON if YAML not available
          when {
            versionInfo.swaggerYamlUrl != null -> versionInfo.swaggerYamlUrl
            versionInfo.swaggerUrl != null -> versionInfo.swaggerUrl
            versionInfo.link != null -> versionInfo.link
            else -> null
          }
        }
      }

      if (paths.isEmpty()) {
        println("No specifications found in API list")
        raise(ApiGuruError.ParseError)
      }

      paths
    } catch (e: Exception) {
      println("Error fetching repository tree: ${e.message}")
      e.printStackTrace()
      raise(ApiGuruError.NetworkError)
    }
  }

  context(Raise<ApiGuruError>)
  override suspend fun discoverSpecifications(): List<SpecificationMetadata> {
    val paths = fetchRepositoryTree()

    return paths.map { path ->
      try {
        val fileName = path.substringAfterLast('/')

        SpecificationMetadata(
          fileName = fileName,
          path = path,
          size = 0L, // Will be populated when fetched
          complexity = 1, // Default, calculated during metadata extraction
          endpoints = 0 // Will be calculated from content
        )
      } catch (e: Exception) {
        raise(ApiGuruError.ParseError)
      }
    }
  }

  context(Raise<ApiGuruError>)
  override suspend fun fetchSpecification(path: String): RepositorySpec {
    // Check cache first
    specCache[path]?.let { return it }

    return try {
      // Path is now a full URL from the APIs-guru response
      val url = if (path.startsWith("http")) path else "$baseUrl$path"
      val response: HttpResponse = httpClient.get(url)

      if (response.status != HttpStatusCode.OK) {
        raise(ApiGuruError.NetworkError)
      }

      val content = response.bodyAsText()
      val metadata = extractMetadata(content, path)

      val spec = RepositorySpec(
        url = url,
        content = content,
        metadata = metadata
      )

      // Cache the result
      specCache[path] = spec

      spec
    } catch (e: Exception) {
      when {
        e.message?.contains("timeout", ignoreCase = true) == true -> raise(ApiGuruError.NetworkError)
        e.message?.contains("connection", ignoreCase = true) == true -> raise(ApiGuruError.NetworkError)
        else -> raise(ApiGuruError.NetworkError)
      }
    }
  }

  context(Raise<ApiGuruError>)
  override suspend fun extractMetadata(content: String, path: String): SpecificationMetadata {
    return try {
      val fileName = path.substringAfterLast('/')
      val size = content.length.toLong()

      // Count endpoints by looking for path definitions
      val endpoints = countEndpoints(content)

      // Calculate complexity based on content analysis
      val complexity = calculateComplexity(content, endpoints)

      SpecificationMetadata(
        fileName = fileName,
        path = path,
        size = size,
        complexity = complexity,
        endpoints = endpoints
      )
    } catch (e: Exception) {
      raise(ApiGuruError.ParseError)
    }
  }

  override suspend fun cacheGet(key: String): String? = cache[key]

  override suspend fun cachePut(key: String, value: String) {
    cache[key] = value
  }

  private fun countEndpoints(content: String): Int {
    return try {
      // For YAML content, count path entries
      if (content.trimStart().startsWith("openapi:") || content.trimStart().startsWith("swagger:")) {
        val pathsSection = content.split("paths:").getOrNull(1) ?: return 0

        // Count HTTP method definitions (get, post, put, delete, etc.)
        val httpMethods = listOf("get:", "post:", "put:", "delete:", "patch:", "head:", "options:")
        httpMethods.sumOf { method ->
          pathsSection.split(method).size - 1
        }
      } else {
        // For JSON content
        val methodMatches = "\"(get|post|put|delete|patch|head|options)\":".toRegex().findAll(content)
        methodMatches.count()
      }
    } catch (e: Exception) {
      0
    }
  }

  private fun calculateComplexity(content: String, endpoints: Int): Int {
    return try {
      val contentLength = content.length
      val schemaCount = content.split("schema").size - 1
      val refCount = content.split("\$ref").size - 1

      // Base complexity on endpoints, schemas, and references
      val baseComplexity = endpoints * 2
      val schemaComplexity = schemaCount / 5
      val refComplexity = refCount / 10

      val totalComplexity = baseComplexity + schemaComplexity + refComplexity

      // Cap complexity at 10
      minOf(maxOf(totalComplexity, 1), 10)
    } catch (e: Exception) {
      1
    }
  }
}