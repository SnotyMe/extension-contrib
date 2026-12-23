plugins {
	`kotlin-dsl`
}

dependencies {
	implementation(files(libs.javaClass.superclass.protectionDomain.codeSource.location))

	implementation(snotyLibs.plugin.get())
	implementation(libs.junit.jupiter)
}
