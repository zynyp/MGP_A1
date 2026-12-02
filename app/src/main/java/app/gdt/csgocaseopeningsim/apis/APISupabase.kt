package app.gdt.csgocaseopeningsim.apis

import java.net.URI

import kotlinx.serialization.Serializable

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.encodeToJsonElement

import at.favre.lib.crypto.bcrypt.BCrypt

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

    suspend fun useTokens(idAccount: Int, nTokens: Int): MNResult<Unit> {
        val resAccountInfo = getAccountInfo(idAccount)
        if (resAccountInfo !is MNSuccess) return resAccountInfo as MNError

        val res = MN.fetchNoOutput(
            URL_ACCOUNTS.addQueryParameters("id" to "eq.$idAccount"),

            method = "PATCH",

            body = buildJsonObject { put("tokens_spent", resAccountInfo.data.tokens_spent + nTokens) }.toString(),
            headers = HEADERS + listOf(
                "Content-Type" to "application/json"
            )
        )

        return res
    }

    suspend fun updateInventory(idAccount: Int, inventory: Map<String, Int>): MNResult<Unit> {
        val resAccountInfo = getAccountInfo(idAccount)
        if (resAccountInfo !is MNSuccess) return resAccountInfo as MNError

        val res = MN.fetchNoOutput(
            URL_ACCOUNTS.addQueryParameters("id" to "eq.$idAccount"),

            method = "PATCH",

            body = buildJsonObject { put("inventory", Json.encodeToJsonElement(inventory)) }.toString(),
            headers = HEADERS + listOf(
                "Content-Type" to "application/json"
            )
        )

        return res
    }

    @Suppress("HighComplexityLevel")
    suspend fun tryLoginOrRegister(username: String, password: String): MNResult<Int> {
        @Serializable
        data class IdAndPasswordHash(
            val id: Int,

            @Suppress("PropertyName")
            val password_hash: String
        )

        val resIdAndPasswordHash = MN.fetchJSON<List<IdAndPasswordHash>>(
            URL_ACCOUNTS.addQueryParameters(
                "select" to "id,password_hash",
                "username" to "eq.$username"
            ),

            headers = HEADERS
        )

        if (resIdAndPasswordHash !is MNSuccess) return resIdAndPasswordHash as MNError
        if (resIdAndPasswordHash.data.isEmpty()) {
            if (password.length < 8) return MNError("Password must be at least 8 characters")

            val hasLowercase = password.any { it.isLowerCase() }
            if (!hasLowercase) return MNError("Password must have at least 1 lowercase character")

            val hasUppercase = password.any { it.isUpperCase() }
            if (!hasUppercase) return MNError("Password must have at least 1 uppercase character")

            val hasNumber    = password.any { it.isDigit() }
            if (!hasNumber) return MNError("Password must have at least 1 number")

            val hasSymbol    = password.any { !it.isLetter() && !it.isDigit() }
            if (!hasSymbol) return MNError("Password must have at least 1 symbol")

            val resAccountInfo = MN.fetchNoOutput(
                URL_ACCOUNTS,

                method = "POST",
                body =
                    buildJsonObject {
                        put("username", username as String?)
                        put("password_hash", BCrypt.withDefaults().hashToString(12, password.toCharArray()))
                    }.toString(),

                headers = HEADERS + listOf(
                    "Content-Type" to "application/json"
                )
            )

            if (resAccountInfo !is MNSuccess) return resAccountInfo as MNError

            @Serializable
            data class Id(val id: Int)

            val resId = MN.fetchJSON<List<Id>>(
                URL_ACCOUNTS.addQueryParameters(
                    "select" to "id",
                    "username" to "eq.$username"
                ),

                headers = HEADERS
            )

            if (resId !is MNSuccess) return resId as MNError
            if (resId.data.isEmpty()) return MNError("Unable to register an account")

            return MNSuccess(resId.data[0].id)
        }

        val arePasswordsIdentical = BCrypt.verifyer().verify(password.toCharArray(), resIdAndPasswordHash.data[0].password_hash).verified

        return (
            if (arePasswordsIdentical) MNSuccess(resIdAndPasswordHash.data[0].id)
            else                       MNError  ("Unable to log into your account")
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
