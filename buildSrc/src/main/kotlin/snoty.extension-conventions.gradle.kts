plugins {
	kotlin("jvm")
	id("com.google.devtools.ksp")
	id("com.gradleup.shadow")
}

apply(plugin = "org.jetbrains.kotlin.plugin.serialization")
apply(plugin = "snoty.koin-conventions")
apply(plugin = "com.gradleup.shadow")

dependencies {
	val libs = project.rootProject.extensions
		.getByType<VersionCatalogsExtension>()
		.named("snoty")

	val snotyVersion = libs.findVersion("snoty").get().displayName

	// compileOnly("me.snoty:api:$snotyVersion")
	compileOnly("me.snoty.extension:node-api:$snotyVersion")
	if (project.name != "utils") {
		implementation(project(":utils"))
	}

	ksp("me.snoty:plugin:$snotyVersion")

	// compileOnly dependencies aren't part of the test classpath
	testImplementation("me.snoty.extension:node-api:${snotyVersion}")
}

tasks.jar {
	archiveClassifier = "nodeps"
	finalizedBy(tasks.shadowJar)
}

tasks.shadowJar {
	archiveClassifier = ""

	dependencies {
		fun Set<ResolvedDependency>.anyRecursive(block: (ResolvedDependency) -> Boolean): Boolean {
			return this.any(block) || this.any { dep ->
				dep.parents.anyRecursive(block)
			}
		}

		exclude {
			// all transitive dependencies of the `utils` module are removed, as if it was part of this module
			it.parents.anyRecursive { parent ->
				parent.moduleGroup == rootProject.name && parent.moduleName == "utils"
			}
		}
	}

	mergeServiceFiles()
}

tasks.register("version") {
	val v = project.version
	doLast {
		println(v)
	}
}
