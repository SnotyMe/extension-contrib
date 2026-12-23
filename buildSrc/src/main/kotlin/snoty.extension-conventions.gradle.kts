plugins {
	id("me.snoty.plugin")
}

dependencies {
	implementation(project(":utils"))
}

tasks.test {
	useJUnitPlatform()
}

tasks.register("version") {
	val v = project.version
	doLast {
		println(v)
	}
}
