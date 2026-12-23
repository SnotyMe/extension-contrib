package me.snoty.contrib.node.studyly

import me.snoty.extension.data.NodeInput
import me.snoty.extension.data.NodeOutput
import me.snoty.extension.data.iterableStructOutput
import me.snoty.node.NodeHandleContext
import me.snoty.node.NodeHandler
import me.snoty.node.NodeWithSettings
import me.snoty.node.RegisterNode
import me.snoty.node.getSettings
import me.snoty.node.metadata.NodeStereotype
import org.koin.core.annotation.Single

@RegisterNode(
	name = "studyly",
	displayName = "Studyly",
	stereotype = NodeStereotype.START,
	settingsType = StudylySettings::class,
	outputType = StudylyHomework::class,
)
@Single
class StudylyNodeHandler(private val api: StudylyAPI) : NodeHandler {
	context(ctx: NodeHandleContext)
	override suspend fun process(node: NodeWithSettings, input: NodeInput): NodeOutput {
		val settings = node.getSettings<StudylySettings>()
		val items = api.getHomework(settings)

		return iterableStructOutput(items)
	}
}
