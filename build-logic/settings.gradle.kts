dependencyResolutionManagement {
	repositories {
		gradlePluginPortal()
		mavenCentral()
		maven("https://repo.papermc.io/repository/maven-public/")
	}
	versionCatalogs {
		create("libs") {
			from(files("../gradle/libs.versions.toml"))
		}
	}
}

rootProject.name = "build-logic"
