package app.gdt.csgocaseopeningsim.apis

import java.net.URI

import kotlinx.serialization.Serializable

import app.gdt.csgocaseopeningsim.managers.MN
import app.gdt.csgocaseopeningsim.managers.MNError
import app.gdt.csgocaseopeningsim.managers.MNResult
import app.gdt.csgocaseopeningsim.managers.MNSuccess

import app.gdt.csgocaseopeningsim.utils.addQueryParameters

object APISupabase {
    private val ENDPOINT_ROOT = URI("https://cotulsixkekbaibpsjgb.supabase.co/rest/v1/")
    private val URL_ACCOUNTS = ENDPOINT_ROOT.resolve("accounts")

    private val HEADERS = listOf("apikey" to "sb_publishable__HHjJJG8gzoTPbrUk6r2Qw_l1qgUJIt")

    private var resAccounts: MNResult<List<Account>>? = null

    suspend fun getRankings(): MNResult<Map<String, Int>> {
        if (resAccounts == null || resAccounts is MNError)
            resAccounts = MN.fetchJSON<List<Account>>(
                URL_ACCOUNTS.addQueryParameters("select" to "id,username,tokens_spent,inventory"),
                headers = HEADERS
            )

        val res = resAccounts
        if (res !is MNSuccess<List<Account>>) return res as MNError

        return MNSuccess(res.data.associate { it.username to it.tokens_spent })
    }

    fun invalidateCachedResults() {
        resAccounts = null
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
