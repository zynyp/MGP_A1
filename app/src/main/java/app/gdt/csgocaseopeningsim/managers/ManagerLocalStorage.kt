package app.gdt.csgocaseopeningsim.managers

import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.toImmutableMap

import kotlinx.serialization.json.Json

import android.content.SharedPreferences
import androidx.core.content.edit

import androidx.compose.runtime.mutableIntStateOf

object ManagerLocalStorage {
    private const val KEY_ID_ACCOUNT: String = "id-account"

    private const val KEY_N_TOKENS      : String =      "token-count"
    private const val KEY_N_TOKENS_USED : String = "token-used-count"

    private const val KEY_INVENTORY: String = "inventory"

    private lateinit var prefs: SharedPreferences

    private val _idAccount = mutableIntStateOf(0)
            var  idAccount: Int
                get() = _idAccount.intValue
                set(idAccount) {
                    _idAccount.intValue = idAccount
                    prefs.edit { putInt(KEY_ID_ACCOUNT, idAccount) }
                }

    private val _nTokens = mutableIntStateOf(0)
            var  nTokens: Int
                get() = _nTokens.intValue
                set(nTokens) {
                    _nTokens.intValue = nTokens
                    prefs.edit { putInt(KEY_N_TOKENS, nTokens) }
                }

    private val _nTokensUsed = mutableIntStateOf(0)
            var  nTokensUsed: Int
                get() = _nTokensUsed.intValue
                set(nTokens) {
                    _nTokensUsed.intValue = nTokens
                    prefs.edit { putInt(KEY_N_TOKENS_USED, nTokens) }
                }

    private var inventory = mapOf<String, Int>()

    fun init(prefs: SharedPreferences) {
        this.prefs = prefs

        _idAccount.intValue = prefs.getInt(KEY_ID_ACCOUNT, 0)

        _nTokens    .intValue = prefs.getInt(KEY_N_TOKENS     , 100)
        _nTokensUsed.intValue = prefs.getInt(KEY_N_TOKENS_USED, 0)

        inventory = Json.decodeFromString<Map<String, Int>>(prefs.getString(KEY_INVENTORY, "{}")!!)
    }

    fun inventoryGet(): ImmutableMap<String, Int> {
        return inventory.toImmutableMap()
    }

    fun inventoryUpdateOrInsert(k: String, v: Int): Boolean {
        val hasInserted = !inventory.containsKey(k)

        inventory += k to v
        prefs.edit { putString(KEY_INVENTORY, Json.encodeToString(inventory)) }

        return hasInserted
    }

    fun inventoryRemove(k: String): Boolean {
        val hasKey = inventory.containsKey(k)

        inventory -= k
        prefs.edit { putString(KEY_INVENTORY, Json.encodeToString(inventory)) }

        return hasKey
    }

    fun inventoryClear(): Boolean {
        val hasItems = inventory.isNotEmpty()

        inventory = emptyMap()
        prefs.edit { putString(KEY_INVENTORY, Json.encodeToString(inventory)) }

        return hasItems
    }
}

typealias MLS = ManagerLocalStorage
