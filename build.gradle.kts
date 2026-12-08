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

fun registerSequentialMetaminerTask(name: String, description: String, taskSuffix: String) {
	@Suppress("UNCHECKED_CAST")
	val included = gradle.extra["includedVersions"] as? Set<String> ?: emptySet()
	val targetNames = file("versions")
		.listFiles { f ->
			f.isDirectory &&
				(included.isEmpty() || f.name in included) &&
				File(f, "metaminer/build.gradle.kts").exists()
		}
		?.map { it.name }
		?.sorted()
		?: emptyList()
	val rootDir = rootProject.projectDir

	tasks.register(name) {
		group = "mockbukkit"
		this.description = description
		doLast {
			val gradlew = if (System.getProperty("os.name").lowercase().contains("win")) "gradlew.bat" else "./gradlew"
			targetNames.forEach { modName ->
				val targetTask = ":$modName:$taskSuffix"
				logger.lifecycle("=== Running $targetTask ($modName) ===")
				val proc = ProcessBuilder(
					gradlew,
					"-Pmockbukkit.versions=$modName",
					"-Pmockbukkit.includeMetaminer=true",
					targetTask
				)
					.directory(rootDir)
					.inheritIO()
					.start()
				val exit = proc.waitFor()
				if (exit != 0) {
					error("$targetTask failed for $modName (exit code $exit)")
				}
			}
		}
	}
}

registerSequentialMetaminerTask(
	name = "setupAllPaperweight",
	description = "Set up and cache paperweight.userdev dev bundles sequentially for all applicable versions.",
	taskSuffix = "metaminer:compileJava"
)

registerSequentialMetaminerTask(
	name = "testAllMetaminer",
	description = "Run MetaMiner tests sequentially for all applicable versions.",
	taskSuffix = "metaminer:test"
)

registerSequentialMetaminerTask(
	name = "updateAllResources",
	description = "Run MetaMiner (runServer) and regenerate resources sequentially for all applicable versions.",
	taskSuffix = "updateResources"
)
