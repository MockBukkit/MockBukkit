import java.util.Properties

plugins {
	id("java-library")
	id("jacoco")
	id("com.vanniktech.maven.publish")
}

val moduleProps = Properties().apply {
	val propFile = project.file("gradle.properties")
	if (propFile.exists()) {
		propFile.inputStream().use { load(it) }
	}
}

fun moduleProp(key: String, default: String? = null): String {
	return moduleProps.getProperty(key)
		?: project.findProperty(key)?.toString()
		?: default
		?: error("Missing required property '$key' in ${project.file("gradle.properties")}")
}

val paperApiVersion = moduleProp("paper.api.version")
val paperApiFullVersion = moduleProp("paper.api.full-version")
val apiDependency = moduleProp("api.dependency")
val javaVersionInt = moduleProp("java.version").toInt()
val junitMode = moduleProp("junit.mode", "junit5")
val includeMavenResolver = moduleProp("mockbukkit.maven-resolver", "false").toBoolean()
val generateBuildProperties = moduleProp("mockbukkit.build-properties", "false").toBoolean()
val artifactId = moduleProp("mockbukkit.artifact-id", "mockbukkit-v$paperApiVersion")
val automaticModuleName = moduleProp("mockbukkit.module-name", "be.seeseemelk.mockbukkit")
val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
val gitShortSha = gradle.extra["gitShortSha"] as? String ?: "unknown"

group = "org.mockbukkit.mockbukkit"
version = getFullVersion()

repositories {
	mavenCentral()
	maven("https://hub.spigotmc.org/nexus/content/repositories/public/")
	maven("https://repo.md-5.net/content/groups/public/")
	maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
	compileOnly(apiDependency)
	testImplementation(apiDependency)

	api("org.jetbrains:annotations:23.0.0")
	api("org.hamcrest:hamcrest-library:2.2")
	implementation("commons-io:commons-io:2.11.0")

	if (junitMode == "junit4") {
		implementation("junit:junit:4.13.2")
		testImplementation("junit:junit:4.13.2")
	} else {
		implementation("org.junit.jupiter:junit-jupiter:5.10.5")
		testImplementation("org.junit.jupiter:junit-jupiter:5.10.5")
		testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.10.5")
	}

	if (includeMavenResolver) {
		implementation(libs.findLibrary("maven-resolver-provider").get())
		implementation(libs.findLibrary("maven-resolver-connector").get())
		implementation(libs.findLibrary("maven-resolver-transport").get())
	}
}

// Compile shared extra/TestPlugin against this version's API for loadJar tests
val testPluginSourceSet = sourceSets.create("testPlugin") {
	java.srcDir(rootProject.file("extra/TestPlugin/src/main/java"))
	resources.srcDir(rootProject.file("extra/TestPlugin/src/main/resources"))
}

configurations.named(testPluginSourceSet.compileOnlyConfigurationName) {
	dependencies.add(project.dependencies.create(apiDependency))
}

val testPluginJar = tasks.register<Jar>("testPluginJar") {
	val srcPluginYml = rootProject.file("extra/TestPlugin/src/main/resources/plugin.yml")
	val outPluginYml = project.file("extra/TestPlugin/src/main/resources/plugin.yml")
	val outLegacyJar = project.file("extra/TestPlugin/TestPlugin.jar")
	val builtJar = archiveFile
	from(testPluginSourceSet.output)
	archiveFileName.set("TestPlugin.jar")
	destinationDirectory.set(project.file("extra/TestPlugin/build/libs"))
	inputs.file(srcPluginYml)
	outputs.files(outPluginYml, outLegacyJar)
	doLast {
		builtJar.get().asFile.copyTo(outLegacyJar, overwrite = true)
		outPluginYml.parentFile.mkdirs()
		srcPluginYml.copyTo(outPluginYml, overwrite = true)
	}
}

java {
	toolchain {
		languageVersion.set(JavaLanguageVersion.of(javaVersionInt))
	}
	withSourcesJar()
}

tasks {
	if (generateBuildProperties) {
		processResources {
			val buildPropsFile = layout.buildDirectory.file("resources/main/build.properties")
			val apiFull = paperApiFullVersion
			inputs.property("paperApiFullVersion", apiFull)
			outputs.file(buildPropsFile)
			doLast {
				val out = buildPropsFile.get().asFile
				out.parentFile.mkdirs()
				Properties().apply {
					setProperty("full-api-version", apiFull)
				}.let { props ->
					out.writer().use { props.store(it, null) }
				}
			}
		}
	}

	jar {
		manifest {
			attributes(
				"Automatic-Module-Name" to automaticModuleName,
				"Paper-Version" to paperApiFullVersion,
				"Paper-API-Version" to paperApiVersion,
				"MockBukkit-Version" to getFullVersion()
			)
		}
	}

	compileJava {
		options.encoding = "UTF-8"
		options.compilerArgs.add("-Xlint:-deprecation")
		if (javaVersionInt >= 9) {
			options.compilerArgs.add("-Xlint:-removal")
		}
	}

	compileTestJava {
		options.encoding = "UTF-8"
		options.compilerArgs.add("-Xlint:-deprecation")
		if (javaVersionInt >= 9) {
			options.compilerArgs.add("-Xlint:-removal")
		}
	}

	javadoc {
		options {
			(options as? StandardJavadocDocletOptions)?.apply {
				encoding = "UTF-8"
				addStringOption("Xdoclint:none", "-quiet")
			}
		}
	}

	test {
		dependsOn(testPluginJar)
		if (junitMode == "junit5") {
			useJUnitPlatform()
		} else {
			useJUnit()
		}
	}

	jacocoTestReport {
		dependsOn(test)
		reports {
			xml.required.set(true)
			html.required.set(true)
		}
	}
}

mavenPublishing {
	coordinates(project.group.toString(), artifactId, project.version.toString())

	pom {
		description.set("MockBukkit is a mocking framework for bukkit to allow the easy unit testing of Bukkit plugins.")
		name.set("MockBukkit-v$paperApiVersion")
		url.set("https://github.com/MockBukkit/MockBukkit")
		licenses {
			license {
				name.set("MIT License")
				url.set("https://github.com/MockBukkit/MockBukkit/blob/main/LICENSE")
			}
		}
		developers {
			developer {
				id.set("seeseemelk")
				name.set("Sebastiaan de Schaetzen")
				email.set("sebastiaan.de.schaetzen@gmail.com")
			}
			developer {
				id.set("thebusybiscuit")
				name.set("TheBusyBiscuit")
			}
			developer {
				id.set("insprill")
				name.set("Pierce Thompson")
				email.set("pierce@insprill.net")
			}
			developer {
				id.set("thelooter")
				name.set("Eve Kolb")
				email.set("me@thelooter.de")
			}
			developer {
				id.set("thorinwasher")
				name.set("Hjalmar Gunnarsson")
				email.set("officialhjalmar.gunnarsson@outlook.com")
			}
			developer {
				id.set("4everTheOne")
				name.set("Afonso Oliveira")
			}
		}
		scm {
			connection.set("scm:git:git://github.com/MockBukkit/MockBukkit.git")
			developerConnection.set("scm:git:ssh://github.com:MockBukkit/MockBukkit.git")
			url.set("https://github.com/MockBukkit/MockBukkit/tree/main/versions/${project.name}")
		}
	}
	publishToMavenCentral(true)
	if (!project.gradle.startParameter.taskNames.any { it.contains("publishToMavenLocal") }) {
		signAllPublications()
	}
}

fun isAction(): Boolean {
	return System.getenv("GITHUB_ACTIONS") == "true" && System.getenv("GITHUB_REPOSITORY") == "MockBukkit/MockBukkit"
}

fun getFullVersion(): String {
	val explicit = project.findProperty("mockbukkit.version")?.toString()?.takeIf { it.isNotBlank() }
	if (explicit != null) {
		return explicit
	}
	return if (isAction()) {
		moduleProp("mockbukkit.version", "")
	} else {
		"dev-$gitShortSha"
	}
}
