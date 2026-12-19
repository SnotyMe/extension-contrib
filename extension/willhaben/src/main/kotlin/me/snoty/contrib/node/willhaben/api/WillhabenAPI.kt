package me.snoty.contrib.node.willhaben.api

import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import me.snoty.contrib.node.willhaben.api.dto.*
import me.snoty.contrib.node.willhaben.utils.mapIf
import me.snoty.contrib.utils.getOrThrow
import me.snoty.contrib.utils.parseNextPageProps
import me.snoty.extension.credential.impl.ProxyCredential
import me.snoty.extension.credential.impl.withOptionalProxy
import me.snoty.extension.error.fail
import me.snoty.node.NodeHandleContext
import me.snoty.node.logger
import me.snoty.utils.http.isRedirect
import org.koin.core.annotation.Single
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

interface WillhabenAPI {
	context(ctx: NodeHandleContext)
	suspend fun fetchListing(proxy: ProxyCredential?, url: String): WillhabenListing?

	/**
	 * @param cleanTitle whether to attempt to strip listing titles down to the actual names (without additional metadata)
	 */
	context(ctx: NodeHandleContext)
	suspend fun fetchWishlist(proxy: ProxyCredential?, creds: WillhabenCredentials, cleanTitle: Boolean): List<WillhabenListing>

	/**
	 * @param query the search query (stuff after `/iad/`)
	 */
	context(ctx: NodeHandleContext)
	suspend fun search(proxy: ProxyCredential?, query: String): List<WillhabenSearchResult>
}

@Single
class WillhabenAPIImpl(private val httpClient: HttpClient) : WillhabenAPI, KoinComponent {
	private val json by inject<Json>()
	private val noRedirectClient = httpClient.config {
		followRedirects = false
	}

	context(ctx: NodeHandleContext)
	override suspend fun fetchListing(proxy: ProxyCredential?, url: String): WillhabenListing? {
		var mappedUrl = parseWillhabenUrl(url)
		if (
			mappedUrl.segments.firstOrNull() != "iad"
			|| (
				!mappedUrl.segments.contains("d")
				&& mappedUrl.segments.last() != "object"
			)
		) fail("Not a Willhaben Listing URL: $url")

		lateinit var response: HttpResponse

		for (attempt in 0..3) {
			logger.trace("Attempting to fetch {} - attempt {}", mappedUrl, attempt)
			response = noRedirectClient
				.withOptionalProxy(proxy)
				.get(mappedUrl)

			when {
				response.status.isSuccess() -> break
				response.status.isBlocked() -> throw WillhabenBlockedException()
				response.status.isExpired() -> {
					logger.warn("Listing $url has expired")
					return null
				}
				response.status.isRedirect() -> {
					val location = response.headers[HttpHeaders.Location]
						?: fail("Missing Willhaben Listing redirect location")

					if (location.contains("?fromExpiredAdId=")) {
						logger.warn("Listing $url is expired")
						return null
					}
					if (!location.contains("/d/")) fail("Invalid Willhaben Listing redirect location: $location")

					// redirect may be valid (/iad/object?adId=... -> /iad/.../d/...) - try the new URL
					val newUrlBuilder = URLBuilder()
					newUrlBuilder.protocol = URLProtocol.HTTPS
					// since we manually follow the redirect, use WILLHABEN_HOST as the default
					newUrlBuilder.host = WILLHABEN_HOST
					// and override the path with the relative path gotten from the original request
					newUrlBuilder.path(location)
					val newUrl = newUrlBuilder.build()

					logger.trace("Redirected to {}", newUrl)
					mappedUrl = newUrl
				}
			}
		}

		val props = response.parseNextPageProps(json)
		val advertDetails = props.getOrThrow("advertDetails").jsonObject

		return advertDetails.parseListing(json)
	}

	context(ctx: NodeHandleContext)
	override suspend fun fetchWishlist(proxy: ProxyCredential?, creds: WillhabenCredentials, cleanTitle: Boolean): WillhabenWishlist {
		val response = httpClient
			.withOptionalProxy(proxy)
			.getAuthenticated(WISHLIST_PATH, creds)

		if (response.status.isBlocked()) throw WillhabenBlockedException()

		val props = response.parseNextPageProps(json)
		val listings = props
			.getOrThrow("pageProps").jsonObject
			.getOrThrow("pageProps").jsonObject
			.getOrThrow("currentSavedAds").jsonObject
			.getOrThrow("advertFolderItemList").jsonObject
			.getOrThrow("advertFolderItems").jsonArray
			.map { it.jsonObject.parseListing(json) }
			.mapIf(cleanTitle, WillhabenListing::cleanTitleFromWishlist)

		return listings
	}

	context(ctx: NodeHandleContext)
	override suspend fun search(proxy: ProxyCredential?, query: String): List<WillhabenSearchResult> {
		val url = URLBuilder().apply {
			protocol = URLProtocol.HTTPS
			host = WILLHABEN_HOST
			appendEncodedPathSegments("iad", query)
		}.build()

		val response = httpClient
			.withOptionalProxy(proxy)
			.get(url)

		if (response.status.isBlocked()) throw WillhabenBlockedException()

		val props = response.parseNextPageProps(json)
		val searchResults = props
			.getOrThrow("searchResult").jsonObject
			.getOrThrow("advertSummaryList").jsonObject
			.getOrThrow("advertSummary").jsonArray
			.map { it.jsonObject.parseSearchResult(json) }

		return searchResults
	}
}
