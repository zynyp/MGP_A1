package app.gdt.csgocaseopeningsim.apis

import java.net.URI

import kotlinx.serialization.Serializable

import app.gdt.csgocaseopeningsim.managers.MN
import app.gdt.csgocaseopeningsim.managers.MNResult
import app.gdt.csgocaseopeningsim.utils.addQueryParameters

object APISupabase {
    private val ENDPOINT_ROOT = URI("https://cotulsixkekbaibpsjgb.supabase.co/rest/v1/")

    private val URL_ACCOUNTS = ENDPOINT_ROOT.resolve("accounts")

    private const val API_KEY: String = "sb_publishable__HHjJJG8gzoTPbrUk6r2Qw_l1qgUJIt"
    private const val PROP_API_KEY: String = "apikey"

    suspend fun getAccounts(): MNResult<List<Account>> {
        println(URL_ACCOUNTS.addQueryParameters("select" to "id,username"))

        return MN.fetchJSON<List<Account>>(
            URL_ACCOUNTS.addQueryParameters("select" to "id,username"),
            headers = listOf(
                PROP_API_KEY to API_KEY
            )
        )
    }

    @Serializable
    data class Account(
        val id: Int,
        val username: String
    )
}
