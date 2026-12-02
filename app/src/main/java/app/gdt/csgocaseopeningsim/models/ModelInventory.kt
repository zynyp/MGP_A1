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
    var accountInfo: APISupabase.Account? = null; private set

             var nTokensUsed: Int = 0; private set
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
          rarities =
              resSkins.data
                  .groupBy { it.rarity.id }
                  .entries
                  .sortedByDescending { it.value.size }
                  .associate { it.toPair() }
                  .mapValues { it.value[0].rarity }

        nTokensUsed = MLS.nTokensUsed
        val inventoryBasic = MLS.inventoryGet().toMutableMap()

        if (idAccount == 0) accountInfo = null
        else {
            val resAccount = APISupabase.getAccountInfo(idAccount)
            if (resAccount is MNSuccess) {
                accountInfo = resAccount.data

                nTokensUsed += resAccount.data.tokens_spent
                inventoryBasic += resAccount.data.inventory
            } else accountInfo = null
        }

        inventory =
            inventoryBasic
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
        val res = APISupabase.tryLoginOrRegister(username, passwordHash)
        if (res !is MNSuccess) return res as MNError

        val idAccount = res.data

        MLS.idAccount = idAccount
        load()

        return MNSuccess(idAccount)
    }

    suspend fun logout() {
        MLS.idAccount = 0
        load()
    }
}
