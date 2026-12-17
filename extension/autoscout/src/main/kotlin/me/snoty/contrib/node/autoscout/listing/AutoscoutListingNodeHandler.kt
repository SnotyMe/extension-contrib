package me.snoty.contrib.node.autoscout.listing

import kotlinx.serialization.Serializable
import me.snoty.contrib.node.autoscout.api.AutoscoutAPI
import me.snoty.contrib.node.autoscout.model.AutoscoutListing
import me.snoty.extension.data.NodeInput
import me.snoty.extension.data.NodeOutput
import me.snoty.extension.data.get
import me.snoty.extension.data.iterableStructOutput
import me.snoty.node.NodeHandleContext
import me.snoty.node.NodeHandler
import me.snoty.node.NodeSettings
import me.snoty.node.NodeWithSettings
import me.snoty.node.RegisterNode
import me.snoty.node.metadata.NodeStereotype
import org.koin.core.annotation.Single

data class ListingInput(
	val url: String
)

@Serializable
data class AutoscoutListingInput(
	val listings: List<String>
) : NodeSettings

@RegisterNode(
	name = "autoscout_listing",
	displayName = "Autoscout Listing",
	stereotype = NodeStereotype.START,
	settingsType = AutoscoutListingInput::class,
	inputType = ListingInput::class,
	outputType = AutoscoutListing::class,
)
@Single
class AutoscoutListingNodeHandler(private val autoscoutAPI: AutoscoutAPI) : NodeHandler {
	context(ctx: NodeHandleContext)
	override suspend fun process(node: NodeWithSettings, input: NodeInput): NodeOutput {
		val settings = node.settings as AutoscoutListingInput

		val mappedFromInput = input.mapNotNull {
			val data: ListingInput = it.get()
			autoscoutAPI.fetchListing(data.url)
		}

		val mappedFromSettings = settings.listings.mapNotNull {
			autoscoutAPI.fetchListing(it)
		}

		return iterableStructOutput(mappedFromInput + mappedFromSettings)
	}
}
