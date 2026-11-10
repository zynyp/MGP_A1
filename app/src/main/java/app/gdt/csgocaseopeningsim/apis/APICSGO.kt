package app.gdt.csgocaseopeningsim.apis

import java.net.URL
import java.net.HttpURLConnection

import java.io.IOException

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

object APICSGO {
    private const val ENDPOINT_ROOT: String = "https://raw.githubusercontent.com/ByMykel/CSGO-API/main/public/api/en"

    private const val MS_TIMEOUT: Int = 10_000

    suspend fun getSkins(): List<JsonElement> = withContext(Dispatchers.IO) {
        val connection =
            (URL("$ENDPOINT_ROOT/skins.json").openConnection() as HttpURLConnection)
                .apply {
                    requestMethod = "GET"

                    connectTimeout = MS_TIMEOUT
                    readTimeout = MS_TIMEOUT
                }

        try {
            if (connection.responseCode == HttpURLConnection.HTTP_OK) connection.getInputStream().bufferedReader().use { Json.decodeFromString<List<JsonElement>>(it.readText()) }
            else throw IOException("error code ${connection.responseCode}")
        } finally { connection.disconnect() }
    }
}
