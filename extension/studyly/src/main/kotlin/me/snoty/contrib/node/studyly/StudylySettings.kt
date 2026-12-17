package me.snoty.contrib.node.studyly

import kotlinx.serialization.Serializable
import me.snoty.extension.schema.FieldCensored
import me.snoty.node.NodeSettings

@Serializable
data class StudylySettings(
	@FieldCensored
	val sessionId: String,
) : NodeSettings
