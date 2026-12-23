group = "me.snoty.contrib.extension"
version = "UNSET"

subprojects {
	group = "${rootProject.group}.${name}"
	apply(plugin = "snoty.kotlin-conventions")
	if (name != "utils") apply(plugin = "snoty.extension-conventions")
}
