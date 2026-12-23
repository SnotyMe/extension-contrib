dependencyResolutionManagement {
	repositories {
		mavenCentral()
		mavenLocal()
		gradlePluginPortal()
	}
	versionCatalogs {
		create("snotyLibs") {
			from("me.snoty:versions:0.12.0-SNAPSHOT")
		}
	}
}
