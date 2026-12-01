package app.gdt.csgocaseopeningsim.apis

import java.net.URI

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

import app.gdt.csgocaseopeningsim.managers.MN
import app.gdt.csgocaseopeningsim.managers.MNError
import app.gdt.csgocaseopeningsim.managers.MNResult
import app.gdt.csgocaseopeningsim.managers.MNSuccess

import app.gdt.csgocaseopeningsim.utils.addQueryParameters

object APISupabase {
    private val ENDPOINT_ROOT = URI("https://cotulsixkekbaibpsjgb.supabase.co/rest/v1/")
    private val URL_ACCOUNTS = ENDPOINT_ROOT.resolve("accounts")

    private val HEADERS = listOf("apikey" to "sb_publishable__HHjJJG8gzoTPbrUk6r2Qw_l1qgUJIt") // i love leaking API keys :D

    suspend fun getAccountInfo(idAccount: Int): MNResult<Account> {
        if (idAccount == 0) return MNError("You are not logged in!")

        val resAccountExists = doesAccountExists(idAccount)

        if (resAccountExists !is MNSuccess) return resAccountExists as MNError
        if (!resAccountExists.data) return MNError("Your account does not exist!")

        val res = MN.fetchJSON<List<Account>>(
            URL_ACCOUNTS.addQueryParameters(
                "select" to "id,username,tokens_spent,inventory",
                "id" to "eq.$idAccount",
            ),

            headers = HEADERS
        )

        if (res !is MNSuccess) return res as MNError

        return (
            if (res.data.isEmpty()) MNError  ("Unable to retrieve account information")
            else                    MNSuccess(res.data[0])
        )
    }

    suspend fun getAllTokensSpent(): MNResult<Map<Int, Pair<String, Int>>> {
        @Serializable
        data class UsernameAndTokensSpent(
            val id: Int,

            val username: String,

            @Suppress("PropertyName")
            val tokens_spent: Int
        )

        val res = MN.fetchJSON<List<UsernameAndTokensSpent>>(
            URL_ACCOUNTS.addQueryParameters("select" to "id,username,tokens_spent"),
            headers = HEADERS
        )

        if (res !is MNSuccess) return res as MNError

        return MNSuccess(res.data.associate { it.id to Pair(it.username, it.tokens_spent) })
    }

    suspend fun updateInventory(idAccount: Int, inventory: Map<String, Int>): MNResult<Unit> {
        val resAccountInfo = getAccountInfo(idAccount)
        if (resAccountInfo !is MNSuccess) return resAccountInfo as MNError

        val res = MN.fetchText(
            URL_ACCOUNTS.addQueryParameters(
                "id" to "eq.$idAccount",

            ),

            method = "PATCH",

            body = Json.encodeToString(mapOf("inventory" to inventory)),
            headers = HEADERS
        )

        if (res !is MNSuccess) return res as MNError

        return MNSuccess(Unit)
    }

    suspend fun tryLogin(username: String, passwordHash: String): MNResult<Account> {
        val res = MN.fetchJSON<List<Account>>(
            URL_ACCOUNTS.addQueryParameters(
                "select" to "id,username,tokens_spent,inventory",

                     "username" to "eq.$username",
                "password_hash" to "eq.$passwordHash"
            ),

            headers = HEADERS
        )

        if (res !is MNSuccess) return res as MNError

        return (
            if (res.data.isEmpty()) MNError  ("Unable to log into your account")
            else                    MNSuccess(res.data[0])
        )
    }

    suspend fun doesAccountExists(id: Int): MNResult<Boolean> {
        val res = MN.fetchHeaders(
            URL_ACCOUNTS.addQueryParameters("id" to "eq.$id"),
            headers =
                HEADERS + listOf(
                    "Prefer" to "count=exact"
                )
        )

        if (res !is MNSuccess) return res as MNError

        return MNSuccess(
            res.data.containsKey("Content-Range") &&
            res.data["Content-Range"]!!.isNotEmpty() &&
            !res.data["Content-Range"]!![0].endsWith("/0")
        )
    }

    @Serializable
    data class Account(
        val id: Int,

        val username: String,

        @Suppress("PropertyName")
        val tokens_spent: Int,
        val inventory: Map<String, Int>
    )
}
