pluginManagement {
	includeBuild("build-logic")
}

plugins {
	/*
	  Lets Gradle download the JDK pinned by each version module's `java.version`
	  when a contributor doesn't have that exact version installed.
	*/
	id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "MockBukkit"

// Load optional gitignored local.properties for per-developer overrides
val localProps = java.util.Properties().apply {
	val f = file("local.properties")
	if (f.exists()) f.inputStream().use { load(it) }
}

fun setting(key: String, default: String? = null): String? {
	return providers.gradleProperty(key).orNull
		?: localProps.getProperty(key)
		?: default
}

val defaultVersion = setting("mockbukkit.defaultVersion", "v26.3")!!
val requested = setting("mockbukkit.versions", defaultVersion)!!
val includeAll = requested.equals("all", ignoreCase = true)
val selectedVersions = if (includeAll) {
	null
} else {
	requested.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
}

// Paperweight userdev decompiles the full Minecraft server during Gradle sync;
// keep metaminer opt-in so IDE import stays fast unless explicitly needed.
val includeMetaminer = setting("mockbukkit.includeMetaminer", "false").toBoolean()

val allVersionDirs = file("versions")
	.listFiles { f -> f.isDirectory }
	?.sortedBy { it.name }
	?: emptyList()

val includedVersionNames = mutableSetOf<String>()

allVersionDirs
	.filter { File(it, "build.gradle.kts").exists() }
	.filter { selectedVersions == null || it.name in selectedVersions }
	.forEach { versionDir ->
		val name = versionDir.name
		includedVersionNames += name
		include(":$name")
		project(":$name").projectDir = versionDir

		if (includeMetaminer) {
			val metaminerDir = File(versionDir, "metaminer")
			if (File(metaminerDir, "build.gradle.kts").exists()) {
				include(":$name:metaminer")
				project(":$name:metaminer").projectDir = metaminerDir
			}
		}
	}

gradle.extra["includedVersions"] = includedVersionNames
