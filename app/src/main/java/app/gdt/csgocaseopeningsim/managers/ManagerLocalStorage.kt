package app.gdt.csgocaseopeningsim.managers

import android.content.SharedPreferences
import androidx.core.content.edit

import androidx.compose.runtime.mutableIntStateOf

object ManagerLocalStorage {
    private const val KEY_N_TOKENS: String = "token-count"

    private lateinit var prefs: SharedPreferences

    private val _nTokens = mutableIntStateOf(0)
            var  nTokens: Int
                get() = _nTokens.intValue
                set(count) {
                    _nTokens.intValue = count
                    prefs.edit { putInt(KEY_N_TOKENS, count) }
                }

    fun init(prefs: SharedPreferences) {
        this.prefs = prefs

        _nTokens.intValue = prefs.getInt(KEY_N_TOKENS, 0)
    }
}

typealias MLS = ManagerLocalStorage
