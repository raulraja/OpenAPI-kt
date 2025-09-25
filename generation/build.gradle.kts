import org.jetbrains.dokka.gradle.DokkaTaskPartial

plugins {
  id(libs.plugins.jvm.get().pluginId)
  alias(libs.plugins.serialization)
  id(libs.plugins.publish.get().pluginId)
  alias(libs.plugins.dokka)
  id(libs.plugins.kover.get().pluginId)
}

kotlin { compilerOptions.freeCompilerArgs.add("-Xcontext-receivers") }

dependencies {
  api(libs.okio)
  api(libs.ktor.client)
  api(projects.typed)
  api(libs.kotlinpoet)
  api(libs.arrow.core)
  api(libs.json)
  testImplementation(libs.test)
  testImplementation(libs.test.compile)
  testImplementation(libs.coroutines.test)
  testImplementation(libs.ktor.client.cio)
  testImplementation(libs.ktor.client.content.negotiation)
  testImplementation(libs.ktor.serialization.json)
}

tasks.withType<DokkaTaskPartial>().configureEach {
  moduleName.set("OpenAPI Kotlin Generator")
  dokkaSourceSets {
    named("main") {
      includes.from("README.md")
      sourceLink {
        localDirectory.set(file("src/main/kotlin"))
        remoteUrl.set(
          uri("https://github.com/nomisRev/OpenAPI-kt/tree/main/generation/src/main").toURL()
        )
        remoteLineSuffix.set("#L")
      }
    }
  }
}

tasks.withType<Test> {
  systemProperty("openapi.test.skip.specs", project.findProperty("openapi.test.skip.specs") ?: "")
  systemProperty("openapi.test.max.specs", project.findProperty("openapi.test.max.specs") ?: "50")
  systemProperty("openapi.test.target.failures", project.findProperty("openapi.test.target.failures") ?: "10")
}
