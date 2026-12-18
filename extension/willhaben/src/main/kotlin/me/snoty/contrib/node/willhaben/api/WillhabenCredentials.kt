package me.snoty.contrib.node.willhaben.api

import kotlinx.serialization.Serializable
import me.snoty.extension.credential.Credential
import me.snoty.extension.credential.RegisterCredential
import me.snoty.extension.schema.FieldCensored

@Serializable
@RegisterCredential("Willhaben")
data class WillhabenCredentials(
	@FieldCensored
	val kcIdentity: String,
	@FieldCensored
	val kcSession: String,
) : Credential()
