package me.snoty.contrib.node.willhaben.api

import io.ktor.client.*
import io.ktor.client.plugins.cookies.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.coroutines.runBlocking
import me.snoty.utils.http.permittedStatusCodes

const val WILLHABEN_HOST = "www.willhaben.at"
const val WILLHABEN_SSO_HOST = "sso.willhaben.at"
const val LOGIN_URL = "https://$WILLHABEN_HOST/iad/myprofile/login"
const val WISHLIST_PATH = "/iad/myprofile/myfindings"

fun parseWillhabenUrl(url: String): Url {
	val mappedUrl = parseUrl(url) ?: throw IllegalArgumentException("Invalid URL: $url")
	if (mappedUrl.host != WILLHABEN_HOST) throw IllegalArgumentException("Not a willhaben URL: $url (are you missing the www?)")
	return mappedUrl
}

suspend fun HttpClient.getAuthenticated(url: String, credentials: WillhabenCredentials): HttpResponse = config {
	install(HttpCookies) {
		storage = AcceptAllCookiesStorage()

		runBlocking {
			mapOf(
				"KEYCLOAK_IDENTITY" to credentials.kcIdentity,
				"KEYCLOAK_SESSION" to credentials.kcSession,
			).map { (name, value) ->
				Cookie(
					name = name,
					value = value,
					domain = "sso.willhaben.at",
					path = "/auth/realms/willhaben/",
				)
			}.forEach { cookie -> storage.addCookie(cookie.domain!!, cookie) }
		}
	}

}.run {
	val url = URLBuilder(LOGIN_URL).apply {
		parameters["r"] = url
	}.build()

	val response = get(url) {
		// explicitly handled by the caller
		permittedStatusCodes = expiredStatusCodes + blockedStatusCodes
	}

	if (response.request.url.host == WILLHABEN_SSO_HOST) throw WillhabenLoginException()

	response
}
