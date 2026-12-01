package app.gdt.csgocaseopeningsim.models

import androidx.lifecycle.ViewModel

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest

import app.gdt.csgocaseopeningsim.apis.APICSGO
import app.gdt.csgocaseopeningsim.apis.APISupabase
import app.gdt.csgocaseopeningsim.managers.MLS

import app.gdt.csgocaseopeningsim.managers.MNSuccess
import app.gdt.csgocaseopeningsim.managers.MNError
import app.gdt.csgocaseopeningsim.managers.MNResult
import app.gdt.csgocaseopeningsim.managers.MR

import app.gdt.csgocaseopeningsim.utils.ModelState

class ModelInventory : ViewModel() {
    var isLoggedIn: Boolean = false
        private set

    lateinit var inventory: Map<String, Map<APICSGO.Skin, Int>> private set

    lateinit var categories: Map<String,         String> private set
    lateinit var   rarities: Map<String, APICSGO.Rarity> private set

    private val _state = MutableStateFlow<ModelState>(ModelState.Loading)
            val  state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            MR.versionInventory.collectLatest { load() }
        }
    }

    suspend fun load() {
        _state.value = ModelState.Loading

        val idAccount = MLS.idAccount

        val resSkins       = APICSGO.getSkins()
        if (resSkins       !is MNSuccess) { _state.value = ModelState.Failure(resSkins       as MNError); return }

        val resBaseWeapons = APICSGO.getBaseWeapons()
        if (resBaseWeapons !is MNSuccess) { _state.value = ModelState.Failure(resBaseWeapons as MNError); return }

        categories = resBaseWeapons.data.associate { it.category.id to it.category.name }
          rarities = resSkins      .data.associate { it.  rarity.id to it.rarity        }

        inventory =
            (if (idAccount == 0) {
                isLoggedIn = false
                MLS.inventoryGet()
            } else {
                val resAccount = APISupabase.getAccountInfo(idAccount)

                isLoggedIn = resAccount is MNSuccess

                if (resAccount is MNSuccess) resAccount.data.inventory
                else MLS.inventoryGet()
            })
                .mapKeys { resSkins.data.find { skin -> skin.id == it.key }!! }
                .entries.groupBy { it.key.category.name }
                .entries.sortedBy { categories.values.indexOf(it.key) }
                .map { it.toPair() }
                .associate { it }
                .mapValues { (_, skins) ->
                    skins
                        .sortedBy { rarities.keys.indexOf(it.key.rarity.id) }
                        .map { it.toPair() }
                        .associate { it }
                }

        _state.value = ModelState.Success
    }

    suspend fun login(username: String, passwordHash: String): MNResult<Int> {
        val res = APISupabase.tryLogin(username, passwordHash)
        if (res !is MNSuccess) return res as MNError

        val idAccount = res.data.id

        MLS.idAccount = idAccount
        load()

        return MNSuccess(idAccount)
    }

    suspend fun logout() {
        MLS.idAccount = 0
        load()
    }
}
