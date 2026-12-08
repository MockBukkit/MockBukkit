plugins {
	`kotlin-dsl`
}

dependencies {
	implementation(libs.plugin.maven.publish)
	implementation(libs.plugin.blossom)
	implementation(libs.plugin.paperweight)
	implementation(libs.plugin.run.paper)
}
