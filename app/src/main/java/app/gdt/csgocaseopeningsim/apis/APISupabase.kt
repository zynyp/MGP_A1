package app.gdt.csgocaseopeningsim.apis

import java.net.URI

import kotlinx.serialization.Serializable

import app.gdt.csgocaseopeningsim.managers.MN
import app.gdt.csgocaseopeningsim.managers.MNResult

import app.gdt.csgocaseopeningsim.utils.addQueryParameters

object APISupabase {
    private val ENDPOINT_ROOT = URI("https://cotulsixkekbaibpsjgb.supabase.co/rest/v1/")
    private val URL_ACCOUNTS = ENDPOINT_ROOT.resolve("accounts")

    private val HEADERS = listOf("apikey" to "sb_publishable__HHjJJG8gzoTPbrUk6r2Qw_l1qgUJIt") // i love leaking API keys :D

    suspend fun getAccounts(): MNResult<List<Account>> =
        MN.fetchJSON<List<Account>>(
            URL_ACCOUNTS.addQueryParameters("select" to "id,username,tokens_spent,inventory"),
            headers = HEADERS
        )

    @Serializable
    data class Account(
        val id: Int,

        val username: String,

        @Suppress("PropertyName")
        val tokens_spent: Int,
        val inventory: Map<String, Int>
    )
}
