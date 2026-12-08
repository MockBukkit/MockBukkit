import java.util.Properties

plugins {
	id("java")
	id("io.papermc.paperweight.userdev")
	id("xyz.jpenilla.run-paper")
}

val parentProps = Properties().apply {
	val propFile = project.parent?.file("gradle.properties")
	if (propFile != null && propFile.exists()) {
		propFile.inputStream().use { load(it) }
	}
}

val paperApiFullVersion = parentProps.getProperty("paper.api.full-version")
	?: error("Missing paper.api.full-version in ${project.parent?.file("gradle.properties")}")
val javaVersionInt = parentProps.getProperty("java.version")?.toInt()
	?: error("Missing java.version in ${project.parent?.file("gradle.properties")}")
val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

group = "org.mockbukkit"
version = "1.2-SNAPSHOT"

repositories {
	mavenCentral()
	maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
	paperweight.paperDevBundle(paperApiFullVersion)
	implementation("io.papermc.paper:paper-api:$paperApiFullVersion")

	testImplementation(platform(libs.findLibrary("junit-bom").get()))
	testImplementation(libs.findLibrary("junit-jupiter").get())
	testRuntimeOnly(libs.findLibrary("junit-launcher").get())
}

java {
	toolchain {
		languageVersion.set(JavaLanguageVersion.of(javaVersionInt))
	}
}

tasks {
	compileJava {
		options.encoding = Charsets.UTF_8.name()
		options.release.set(javaVersionInt)
	}

	processResources {
		val ver = project.version.toString()
		inputs.property("version", ver)
		filesMatching("**/plugin.yml") { expand("version" to ver) }
	}

	test {
		useJUnitPlatform()
		maxParallelForks = (Runtime.getRuntime().availableProcessors() / 2).coerceAtLeast(1)
		systemProperty("junit.jupiter.execution.parallel.enabled", "true")
		systemProperty("junit.jupiter.execution.parallel.mode.default", "concurrent")
		systemProperty("junit.jupiter.execution.parallel.mode.classes.default", "concurrent")
	}
}
