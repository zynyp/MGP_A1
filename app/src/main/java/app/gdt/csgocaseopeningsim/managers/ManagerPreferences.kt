package app.gdt.csgocaseopeningsim.managers

import android.content.SharedPreferences
import androidx.core.content.edit

import androidx.compose.runtime.mutableIntStateOf

object ManagerPreferences {
    private const val KEY_COUNT: String = "count"

    private lateinit var prefs: SharedPreferences

    private val _count = mutableIntStateOf(0)
            var  count: Int
                get() = _count.intValue
                set(count) {
                    _count.intValue = count
                    prefs.edit { putInt(KEY_COUNT, count) }
                }

    fun init(prefs: SharedPreferences) {
        this.prefs = prefs

        _count.intValue = prefs.getInt(KEY_COUNT, 0)
    }
}

typealias MP = ManagerPreferences
