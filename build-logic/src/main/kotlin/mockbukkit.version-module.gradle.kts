import java.security.MessageDigest
import java.util.Properties

plugins {
	id("checkstyle")
	id("java-library")
	id("jacoco")
	id("com.vanniktech.maven.publish")
	id("net.kyori.blossom")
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
val javaVersionInt = moduleProp("java.version").toInt()
val artifactId = moduleProp("mockbukkit.artifact-id", "mockbukkit-v$paperApiVersion")
val automaticModuleName = moduleProp("mockbukkit.module-name", "org.mockbukkit.mockbukkit")
val includeBungeeSerializer = moduleProp("mockbukkit.bungeecord-serializer", "false").toBoolean()
val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
val gitShortSha = gradle.extra["gitShortSha"] as? String ?: "unknown"
val gitSha = gradle.extra["gitSha"] as? String ?: "unknown"
val gitBranch = gradle.extra["gitBranch"] as? String ?: "unknown"
val gitCommitTimeMs = gradle.extra["gitCommitTimeMs"] as? String ?: "0"

group = "org.mockbukkit.mockbukkit"
version = getFullVersion()

if (paperApiFullVersion.endsWith("-SNAPSHOT") && isAction()) {
	configurations.configureEach {
		resolutionStrategy.cacheChangingModulesFor(0, "seconds")
	}
}

repositories {
	mavenCentral()
	maven("https://hub.spigotmc.org/nexus/content/repositories/public/")
	maven("https://repo.md-5.net/content/groups/public/")
	maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
	// Paper API - compileOnly + testImplementation to avoid snapshot issues in Maven Central
	compileOnly("io.papermc.paper:paper-api:$paperApiFullVersion")
	testImplementation("io.papermc.paper:paper-api:$paperApiFullVersion")

	api(libs.findLibrary("jetbrains-annotations").get())
	api(libs.findLibrary("hamcrest").get())

	// Dependencies for Unit Tests
	implementation(libs.findLibrary("junit-jupiter-api").get())
	testImplementation(platform(libs.findLibrary("junit-bom").get()))
	testImplementation(libs.findLibrary("junit-jupiter").get())
	testRuntimeOnly(libs.findLibrary("junit-launcher").get())
	testImplementation(libs.findLibrary("jsonassert").get())

	// General utilities for the project
	implementation(libs.findLibrary("bytebuddy").get())
	if (includeBungeeSerializer) {
		val bungeeVer = moduleProp(
			"adventure.bungeecord.version",
			libs.findVersion("adventure-platform-bungeecord").get().requiredVersion
		)
		implementation("net.kyori:adventure-platform-bungeecord:$bungeeVer") {
			exclude("net.kyori", "adventure-platform-api")
			exclude("net.kyori", "adventure-api")
			exclude("net.kyori", "adventure-text-serializer-legacy")
			exclude("net.kyori", "adventure-text-serializer-gson")
		}
	}

	compileOnly(libs.findLibrary("lombok").get())
	annotationProcessor(libs.findLibrary("lombok").get())
	testCompileOnly(libs.findLibrary("lombok").get())
	testAnnotationProcessor(libs.findLibrary("lombok").get())

	// LibraryLoader dependencies
	implementation(libs.findLibrary("maven-resolver-provider").get())
	implementation(libs.findLibrary("maven-resolver-connector").get())
	implementation(libs.findLibrary("maven-resolver-transport").get())
}

// Compile shared extra/TestPlugin against this version's Paper API
val testPluginSourceSet = sourceSets.create("testPlugin") {
	java.srcDir(rootProject.file("extra/TestPlugin/src/main/java"))
	resources.srcDir(rootProject.file("extra/TestPlugin/src/main/resources"))
}

configurations.named(testPluginSourceSet.compileOnlyConfigurationName) {
	dependencies.add(project.dependencies.create("io.papermc.paper:paper-api:$paperApiFullVersion"))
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

checkstyle {
	configDirectory.set(rootProject.file("config/checkstyle"))
}

sourceSets {
	main {
		if (project.file("src/main/java-templates").exists()) {
			val explicitRelease = project.findProperty("mockbukkit.version")?.toString()?.isNotBlank() == true
			blossom {
				javaSources {
					property("mockBukkitVersion", getFullVersion())
					property("paperApiFullVersion", paperApiFullVersion)
					property("paperApiVersion", paperApiVersion)
					// Use commit timestamp for deterministic caching; use wall clock only on explicit release builds
					property("buildTime", if (explicitRelease) System.currentTimeMillis().toString() else gitCommitTimeMs)
					property("branch", gitBranch)
					property("commit", gitSha)
					property("buildNumber", System.getenv("GITHUB_RUN_NUMBER") ?: "")
				}
			}
		}
		resources {
			if (project.file("src/main/resources-autogenerated").exists()) {
				srcDir("src/main/resources-autogenerated")
			}
		}
	}
	test {
		resources {
			if (project.file("src/test/resources-autogenerated").exists()) {
				srcDir("src/test/resources-autogenerated")
			}
		}
	}
}

java {
	toolchain {
		languageVersion.set(JavaLanguageVersion.of(javaVersionInt))
	}
	withSourcesJar()
}

jacoco {
	toolVersion = libs.findVersion("jacoco").get().requiredVersion
}

tasks {
	if (!project.file("src/main/java-templates").exists()) {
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
		options.compilerArgs.addAll(listOf("-Xlint:-deprecation", "-Xlint:-removal"))
	}

	compileTestJava {
		options.compilerArgs.addAll(listOf("-Xlint:-deprecation", "-Xlint:-removal"))
	}

	javadoc {
		options {
			(options as? StandardJavadocDocletOptions)?.apply {
				encoding = "UTF-8"
				tags(
					"apiNote:a:API Note:",
					"implSpec:a:Implementation Requirements:",
					"implNote:a:Implementation Note:"
				)
				addBooleanOption("Xdoclint:all,-missing", true)
				val jdVersion = paperApiVersion.split(".").take(2).joinToString(".")
				links("https://jd.papermc.io/paper/$jdVersion")
			}
		}
	}

	publishToMavenLocal {
		val modName = project.name
		val modVersion = project.version.toString()
		doLast {
			println("Published $modName to Maven local with version $modVersion")
		}
	}

	test {
		dependsOn(testPluginJar)
		useJUnitPlatform()
	}

	check {
		dependsOn(jacocoTestReport)
	}

	jacocoTestReport {
		dependsOn(test)
		reports {
			xml.required.set(true)
			html.required.set(true)
			html.outputLocation.set(layout.buildDirectory.dir("jacocoHtml"))
		}
	}

	if (project.file("metaminer/build.gradle.kts").exists()) {
		val metaminerProject = findProject(":${project.name}:metaminer")
		if (metaminerProject != null) {
			register<Copy>("updateResources") {
				group = "mockbukkit"
				description = "Run MetaMiner for ${project.name} and update autogenerated resources."
				dependsOn(":${project.name}:metaminer:runServer")
				from(project.file("metaminer/run/plugins/MetaMiner"))
				into(project.projectDir)
			}
		} else {
			register<Exec>("updateResources") {
				group = "mockbukkit"
				description = "Run MetaMiner on demand for ${project.name} (without loading paperweight during IDE sync)."
				workingDir = rootProject.projectDir
				val gradlew = if (System.getProperty("os.name").lowercase().contains("win")) "gradlew.bat" else "./gradlew"
				commandLine(
					gradlew,
					"-Pmockbukkit.versions=${project.name}",
					"-Pmockbukkit.includeMetaminer=true",
					":${project.name}:updateResources"
				)
			}
		}
	}

	register("printPaperDetails") {
		notCompatibleWithConfigurationCache("Resolves dependency hash on demand")
		doLast {
			val dependency = getDependencyInformation(
				dependencyGroup = "io.papermc.paper",
				artifactName = "paper-api",
				artifactVersion = paperApiFullVersion
			)
			println("Paper version: $paperApiVersion")
			println("Paper full version: $paperApiFullVersion")
			println("Paper resolved version: ${dependency?.resolvedVersion}")
			println("Paper SHA-512: ${dependency?.hash}")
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

fun Project.getDependencyInformation(
	dependencyGroup: String,
	artifactName: String,
	artifactVersion: String,
	hashAlgorithm: String = "SHA-512",
	targetConfiguration: String = "compileClasspath"
): DependencyHashResult? {
	val artifact = try {
		configurations.getByName(targetConfiguration)
			.resolvedConfiguration
			.resolvedArtifacts
			.firstOrNull {
				val id = it.moduleVersion.id
				id.group == dependencyGroup &&
					id.name == artifactName &&
					id.version == artifactVersion
			} ?: run {
			logger.warn("Artifact not found: $dependencyGroup:$artifactName:$artifactVersion in configuration '$targetConfiguration'")
			return null
		}
	} catch (e: Exception) {
		logger.warn("Failed to resolve configuration '$targetConfiguration': ${e.message}")
		return null
	}

	val resolvedVersion = artifact.id.componentIdentifier.displayName
	val hash = try {
		val digest = MessageDigest.getInstance(hashAlgorithm)
		artifact.file.inputStream().buffered(DEFAULT_BUFFER_SIZE).use { input ->
			val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
			while (true) {
				val bytesRead = input.read(buffer)
				if (bytesRead == -1) break
				digest.update(buffer, 0, bytesRead)
			}
		}
		digest.digest().joinToString("") { "%02x".format(it) }
	} catch (e: Exception) {
		logger.error("Failed to compute digest for ${artifact.file.name}: ${e.message}")
		return null
	}

	return DependencyHashResult(hash = hash, resolvedVersion = resolvedVersion)
}

data class DependencyHashResult(
	val hash: String,
	val resolvedVersion: String
)
