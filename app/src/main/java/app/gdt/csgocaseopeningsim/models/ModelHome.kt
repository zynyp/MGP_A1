package app.gdt.csgocaseopeningsim.models

import androidx.lifecycle.ViewModel

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

import app.gdt.csgocaseopeningsim.apis.APICSGO
import app.gdt.csgocaseopeningsim.apis.APISupabase

import app.gdt.csgocaseopeningsim.managers.MLS
import app.gdt.csgocaseopeningsim.managers.MNSuccess
import app.gdt.csgocaseopeningsim.managers.MNError
import app.gdt.csgocaseopeningsim.managers.MR

import app.gdt.csgocaseopeningsim.utils.ModelState

class ModelHome : ViewModel() {
    lateinit var skins: List<APICSGO.Skin> private set

    private val _state = MutableStateFlow<ModelState>(ModelState.Loading)
            val  state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            load()
        }
    }

    suspend fun load() {
        _state.value = ModelState.Loading

        val idAccount = MLS.idAccount

        val resSkins = APICSGO.getSkins()
        if (resSkins !is MNSuccess) { _state.value = ModelState.Failure(resSkins as MNError); return }

        skins = resSkins.data

        if (idAccount != 0) {
            val resAccount = APISupabase.getAccountInfo(idAccount)

            if (resAccount is MNSuccess) {
                APISupabase.useTokens(idAccount, MLS.nTokensUsed)
                MLS.nTokensUsed = 0

                APISupabase.updateInventory(idAccount, resAccount.data.inventory + MLS.inventoryGet())
                MLS.inventoryClear()
            }
        }

        _state.value = ModelState.Success
    }

    suspend fun addSkin(idSkin: String) {
        val idAccount = MLS.idAccount

        var isLoggedIn: Boolean

        val inventory = MLS.inventoryGet().toMutableMap()
        if (idAccount == 0) isLoggedIn = false
        else {
            val resAccount = APISupabase.getAccountInfo(idAccount)

            isLoggedIn = resAccount is MNSuccess
            if (resAccount is MNSuccess) inventory += resAccount.data.inventory
        }

        inventory += idSkin to if (inventory.containsKey(idSkin)) inventory[idSkin]!! + 1 else 1

        MR.markStale()

        val hasInserted = MLS.inventoryUpdateOrInsert(idSkin, inventory[idSkin]!!)

        if (isLoggedIn) {
            val res = APISupabase.updateInventory(idAccount, inventory)

            if (res is MNSuccess) {
                if (hasInserted) MLS.inventoryRemove(idSkin)
                else             MLS.inventoryUpdateOrInsert(idSkin, inventory[idSkin]!! - 1)
            }
        }
    }

    suspend fun useTokens(nTokens: Int, onUse: () -> Unit = {}) {
        val idAccount = MLS.idAccount

        MLS.nTokens     -= nTokens
        MLS.nTokensUsed += nTokens

        MR.markStale()

        onUse()

        val res = APISupabase.useTokens(idAccount, MLS.nTokensUsed)
        if (res is MNSuccess) MLS.nTokensUsed = 0
    }
}
