plugins {
	id("idea")
}

// Exclude non-active version folders from IntelliJ indexing/file watching so opening
// the monorepo only indexes the currently selected version(s).
idea {
	module {
		@Suppress("UNCHECKED_CAST")
		val included = gradle.extra["includedVersions"] as? Set<String> ?: emptySet()
		val inactiveDirs = file("versions")
			.listFiles { f -> f.isDirectory && f.name !in included }
			?.toSet()
			?: emptySet()
		excludeDirs.addAll(inactiveDirs)
	}
}

tasks.register("updateAllResources") {
	group = "mockbukkit"
	description = "Run MetaMiner (paperweight.userdev) sequentially for every version module that has one."
	doLast {
		val gradlew = if (System.getProperty("os.name").lowercase().contains("win")) "gradlew.bat" else "./gradlew"
		val targets = file("versions")
			.listFiles { f -> f.isDirectory && File(f, "metaminer/build.gradle.kts").exists() }
			?.sortedBy { it.name }
			?: emptyList()

		targets.forEach { dir ->
			logger.lifecycle("=== Updating resources for ${dir.name} ===")
			val proc = ProcessBuilder(
				gradlew,
				"-Pmockbukkit.versions=${dir.name}",
				"-Pmockbukkit.includeMetaminer=true",
				":${dir.name}:updateResources"
			)
				.directory(rootProject.projectDir)
				.inheritIO()
				.start()
			val exit = proc.waitFor()
			if (exit != 0) {
				error("updateResources failed for ${dir.name} (exit code $exit)")
			}
		}
	}
}
