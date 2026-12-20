package com.gios.walltakerchanger

import android.content.SharedPreferences
import androidx.core.net.toUri
import okhttp3.Request

const val DEFAULT_WALLTAKER_SERVER = "https://www.walltaker.com"

internal fun walltakerSocketRequest(cableUrl: String, clientVersion: String, apiKey: String?): Request {
    return Request.Builder()
        .url(cableUrl)
        .header("User-Agent", "Walltaker-Changer/$clientVersion")
        .apply {
            val key = apiKey?.trim().orEmpty()
            if (key.isNotEmpty()) {
                header("Authorization", "Bearer $key")
            }
        }
        .build()
}

fun walltakerServer(sharedPreferences: SharedPreferences): String {
    val savedServer = sharedPreferences.getString("serverUrl", DEFAULT_WALLTAKER_SERVER)
    val rawServer = savedServer?.trim().orEmpty()
    val serverWithScheme = when {
        rawServer.isEmpty() -> DEFAULT_WALLTAKER_SERVER
        rawServer.startsWith("http://") || rawServer.startsWith("https://") -> rawServer
        else -> "https://$rawServer"
    }
    return serverWithScheme.trimEnd('/')
}

fun walltakerCableUrl(sharedPreferences: SharedPreferences): String {
    val server = walltakerServer(sharedPreferences).toUri()
    val scheme = if (server.scheme == "http") "ws" else "wss"
    return server.buildUpon()
        .scheme(scheme)
        .encodedPath("cable")
        .clearQuery()
        .fragment(null)
        .build()
        .toString()
}
