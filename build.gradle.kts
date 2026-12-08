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
