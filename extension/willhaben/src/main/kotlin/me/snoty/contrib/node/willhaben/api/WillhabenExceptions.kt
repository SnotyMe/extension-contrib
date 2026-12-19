package me.snoty.contrib.node.willhaben.api

import io.ktor.http.HttpStatusCode
import me.snoty.extension.error.NodeFailureException

class WillhabenBlockedException : NodeFailureException(
    type = "willhaben.blocked",
    title = "Willhaben Access blocked",
    description = "Please try again later or use authentication. Make sure to NOT spam or send excessive requests!"
)

class WillhabenLoginException : NodeFailureException(
    type = "willhaben.login",
    title = "Willhaben Login failed",
    description = "Please check your credentials and try again."
)

val expiredStatusCodes = listOf(HttpStatusCode.NotFound, HttpStatusCode.Gone)
fun HttpStatusCode.isExpired() = this in expiredStatusCodes

val blockedStatusCodes = listOf(HttpStatusCode.Unauthorized, HttpStatusCode.Forbidden)
fun HttpStatusCode.isBlocked() = this in blockedStatusCodes
