package me.snoty.contrib.node.willhaben.wishlist

import kotlinx.serialization.Serializable
import me.snoty.contrib.node.willhaben.api.WillhabenAPI
import me.snoty.contrib.node.willhaben.api.WillhabenCredentials
import me.snoty.contrib.node.willhaben.api.dto.WillhabenListing
import me.snoty.extension.credential.CredentialRef
import me.snoty.extension.credential.impl.ProxyCredential
import me.snoty.extension.credential.resolve
import me.snoty.extension.credential.resolveOrNull
import me.snoty.extension.data.NodeInput
import me.snoty.extension.data.NodeOutput
import me.snoty.extension.data.iterableStructOutput
import me.snoty.extension.schema.FieldDefaultValue
import me.snoty.extension.schema.FieldDescription
import me.snoty.node.Icon
import me.snoty.node.NodeHandleContext
import me.snoty.node.NodeHandler
import me.snoty.node.NodeSettings
import me.snoty.node.NodeWithSettings
import me.snoty.node.RegisterNode
import me.snoty.node.metadata.NodeStereotype
import org.koin.core.annotation.Single

@Serializable
data class WillhabenWishlistSettings(
	val credentials: CredentialRef<WillhabenCredentials>? = null,
	@FieldDescription("Vehicle listings contain the year, odometer, price and an optional status in the title. This setting will attempt to strip it to just the vehicle name, removing all additional metadata. May resolve side-effects when computing differences.")
	@FieldDefaultValue("true")
	val cleanTitle: Boolean = false, // set to false for backwards compatibility
	val proxy: CredentialRef<ProxyCredential>? = null,
) : NodeSettings

@RegisterNode(
	name = "willhaben_wishlist",
	displayName = "Willhaben Merkliste",
	icon = Icon(name = "arcticons-willhaben", color = "#00A4E8"),
	stereotype = NodeStereotype.START,
	settingsType = WillhabenWishlistSettings::class,
	outputType = WillhabenListing::class,
)
@Single
class WillhabenWishlistNodeHandler(private val willhabenAPI: WillhabenAPI) : NodeHandler {
	context(_: NodeHandleContext)
	override suspend fun process(node: NodeWithSettings, input: NodeInput): NodeOutput {
		val settings = node.settings as WillhabenWishlistSettings
		val proxy = settings.proxy.resolveOrNull(node.userId)
		val credentials = settings.credentials.resolve(node.userId)

		val mapped = willhabenAPI.fetchWishlist(proxy, credentials, settings.cleanTitle)

		return iterableStructOutput(mapped)
	}
}
