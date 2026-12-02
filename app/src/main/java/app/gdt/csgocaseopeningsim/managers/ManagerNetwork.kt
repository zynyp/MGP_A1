package app.gdt.csgocaseopeningsim.managers

import java.net.HttpURLConnection
import java.net.URI

import java.io.OutputStreamWriter

import java.net.MalformedURLException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

import java.net.ConnectException

import java.io.IOException

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream

import kotlinx.serialization.SerializationException

import kotlinx.serialization.ExperimentalSerializationApi

object ManagerNetwork {
    val JSON = Json {
        ignoreUnknownKeys = true
        useAlternativeNames = false

        explicitNulls = true
        allowSpecialFloatingPointValues = true
        decodeEnumsCaseInsensitive = false
    }

    private const val MS_TIMEOUT: Int = 6_000

    sealed interface Result<out T> {
        data class Success<T>(val data: T): Result<T>

        open class Error(open val err: String) : Result<Nothing> {
            sealed class HTTP {
                data class Generic(override val err: String): Error(err)

                data class  NotFound(override val err: String): Error(err)
                data class Forbidden(override val err: String): Error(err)
            }

            data class InvalidURL(override val err: String): Error(err)

            data class    Timeout(override val err: String): Error(err)
            data class NoInternet(override val err: String): Error(err)

            data class ConnectionFailed(override val err: String): Error(err)

            data class JSONGeneric(override val err: String): Error(err)

            data class Unknown(override val err: String) : Error(err)
        }
    }

    suspend fun fetchNoOutput(url: URI, method: String = "GET", body: String? = null, headers: List<Pair<String, String>> = emptyList()): Result<Unit> = withContext(Dispatchers.IO) {
        val res = createConnection(url, method, body, headers)
        if (res !is Result.Success<HttpURLConnection>) return@withContext res as Result.Error

        val connection = res.data

        connection.disconnect()
        return@withContext Result.Success(Unit)
    }

    suspend fun fetchHeaders(url: URI, method: String = "GET", body: String? = null, headers: List<Pair<String, String>> = emptyList()): Result<Map<String, List<String>>> = withContext(Dispatchers.IO) {
        val res = createConnection(url, method, body, headers)
        if (res !is Result.Success<HttpURLConnection>) return@withContext res as Result.Error

        val connection = res.data

        connection.disconnect()
        return@withContext Result.Success(connection.headerFields)
    }

    suspend fun fetchText(url: URI, method: String = "GET", body: String? = null, headers: List<Pair<String, String>> = emptyList()): Result<String> = withContext(Dispatchers.IO) {
        val res = createConnection(url, method, body, headers)
        if (res !is Result.Success<HttpURLConnection>) return@withContext res as Result.Error

        val connection = res.data

        val text = connection.getInputStream().bufferedReader().use { it.readText() }

        connection.disconnect()
        return@withContext Result.Success(text)
    }

    @OptIn(ExperimentalSerializationApi::class)
    suspend inline fun<reified T> fetchJSON(url: URI, method: String = "GET", body: String? = null, headers: List<Pair<String, String>> = emptyList()): Result<T> = withContext(Dispatchers.IO) {
        val res = createConnection(url, method, body, headers)
        if (res !is Result.Success<HttpURLConnection>) return@withContext res as Result.Error

        val connection = res.data

        return@withContext (
            when (val res = fetchText(url, method, body, headers)) {
                is Result.Success ->
                    try { Result.Success(JSON.decodeFromStream(connection.getInputStream())) }
                    catch (e: SerializationException) { Result.Error.JSONGeneric(e.message ?: "JSON deserialization failed") }

                is Result.Error -> res
            }
        )
    }

    @Suppress("HighComplexityLevel")
    suspend fun createConnection(url: URI, method: String = "GET", body: String? = null, headers: List<Pair<String, String>> = emptyList()): Result<HttpURLConnection> = withContext(Dispatchers.IO) {
        val isPATCH = method == "PATCH"

        var connection: HttpURLConnection?

        try {
            connection = url.toURL().openConnection() as HttpURLConnection
            connection.apply {
                requestMethod = method

                connectTimeout = MS_TIMEOUT
                readTimeout = MS_TIMEOUT

                for ((k, v) in headers) setRequestProperty(k, v)
            }

            if (body != null) {
                OutputStreamWriter(connection.getOutputStream(), Charsets.UTF_8).use { writer ->
                    writer.write(body)
                    writer.flush()
                }
            }

            val code = connection.responseCode
            if (code in 200..299) return@withContext Result.Success(connection)

            val contents = connection.errorStream.bufferedReader().use { it.readText() }
            val resErr = when (code) {
                401, 403 -> Result.Error.HTTP.Forbidden("HTTP Code $code: ${connection.responseMessage} - $contents")
                404, 410 -> Result.Error.HTTP. NotFound("HTTP Code $code: ${connection.responseMessage} - $contents")

                else -> Result.Error.HTTP.Generic("HTTP Code $code: ${connection.responseMessage} - $contents")
            }

            connection.disconnect()

            return@withContext resErr
        }
        catch (e: IOException) { exception2Result(e) }
    }

    private fun exception2Result(e: IOException): Result.Error {
        return when (e) {
            is  MalformedURLException -> Result.Error.      InvalidURL(e.message ?: "URL is invalid and malformed"        )
            is SocketTimeoutException -> Result.Error.         Timeout(e.message ?: "The request took too long to resolve")
            is   UnknownHostException -> Result.Error.      NoInternet(e.message ?: "No internet connection is available" )
            is       ConnectException -> Result.Error.ConnectionFailed(e.message ?: "Unable to connect to the server"     )

            else -> Result.Error.Unknown(e.message ?: "Unknown error has occurred")
        }
    }
}

typealias MN = ManagerNetwork

typealias MNResult<T> = ManagerNetwork.Result<T>

typealias MNSuccess<T> = ManagerNetwork.Result.Success<T>
typealias MNError = ManagerNetwork.Result.Error
