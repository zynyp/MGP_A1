package app.gdt.csgocaseopeningsim.apis

import java.net.URL
import java.net.HttpURLConnection

import java.io.IOException

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

object APISupabase {
    private const val ENDPOINT_ROOT: String = "https://cotulsixkekbaibpsjgb.supabase.co/rest/v1"

    private const val PATH_ACCOUNTS: String = "accounts"

    private const val API_KEY: String = "sb_publishable__HHjJJG8gzoTPbrUk6r2Qw_l1qgUJIt"
    private const val PROP_API_KEY: String = "apikey"

    private const val MS_TIMEOUT: Int = 10_000

    suspend fun getAccounts(): List<Account> = withContext(Dispatchers.IO) {
        val connection =
            (URL("$ENDPOINT_ROOT/$PATH_ACCOUNTS?select=id,username").openConnection() as HttpURLConnection)
                .apply {
                    requestMethod = "GET"

                    connectTimeout = MS_TIMEOUT
                       readTimeout = MS_TIMEOUT

                    setRequestProperty(PROP_API_KEY, API_KEY)
                }

        try {
            if (connection.responseCode == HttpURLConnection.HTTP_OK) connection.getInputStream().bufferedReader().use { Json.decodeFromString<List<Account>>(it.readText()) }
            else throw IOException("error code ${connection.responseCode}")
        } finally { connection.disconnect() }
    }

    @Serializable
    data class Account(
        val id: Int,
        val username: String
    )
}
