package me.snoty.contrib.node.willhaben.listing

import kotlinx.serialization.Serializable
import me.snoty.contrib.node.willhaben.api.WillhabenAPI
import me.snoty.contrib.node.willhaben.api.dto.WillhabenListing
import me.snoty.extension.credential.CredentialRef
import me.snoty.extension.credential.impl.ProxyCredential
import me.snoty.extension.credential.resolveOrNull
import me.snoty.extension.data.NodeInput
import me.snoty.extension.data.NodeOutput
import me.snoty.extension.data.get
import me.snoty.extension.data.iterableStructOutput
import me.snoty.node.*
import me.snoty.node.metadata.NodeStereotype
import org.koin.core.annotation.Single

data class ListingInput(
	val url: String
)

@Serializable
data class WillhabenListingSettings(
	val listings: List<String>,

	val proxy: CredentialRef<ProxyCredential>? = null,
) : NodeSettings

@RegisterNode(
	name = "willhaben_listing",
	displayName = "Willhaben Anzeige",
	icon = Icon(name = "arcticons-willhaben", color = "#00A4E8"),
	stereotype = NodeStereotype.START,
	settingsType = WillhabenListingSettings::class,
	inputType = ListingInput::class,
	outputType = WillhabenListing::class,
)
@Single
class WillhabenListingNodeHandler(private val willhabenAPI: WillhabenAPI) : NodeHandler {
	context(ctx: NodeHandleContext)
	override suspend fun process(node: NodeWithSettings, input: NodeInput): NodeOutput {
		val settings = node.settings as WillhabenListingSettings
		val proxy = settings.proxy.resolveOrNull(node.userId)

		val mappedFromInput = input.mapNotNull {
			val data: ListingInput = it.get()
			willhabenAPI.fetchListing(proxy, data.url)
		}

		val mappedFromSettings = settings.listings.mapNotNull {
			willhabenAPI.fetchListing(proxy, it)
		}

		return iterableStructOutput(mappedFromInput + mappedFromSettings)
	}
}
