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

val versionFilter = providers.gradleProperty("mockbukkit.versions")
	.orNull
	?.split(",")
	?.map { it.trim() }
	?.filter { it.isNotEmpty() }
	?.toSet()

file("versions")
	.listFiles { f -> f.isDirectory && File(f, "build.gradle.kts").exists() }
	?.sortedBy { it.name }
	?.filter { versionFilter == null || it.name in versionFilter }
	?.forEach { versionDir ->
		val name = versionDir.name
		include(":$name")
		project(":$name").projectDir = versionDir

		val metaminerDir = File(versionDir, "metaminer")
		if (File(metaminerDir, "build.gradle.kts").exists()) {
			include(":$name:metaminer")
			project(":$name:metaminer").projectDir = metaminerDir
		}
	}
