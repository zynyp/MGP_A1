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

import app.gdt.csgocaseopeningsim.utils.ModelState

class ModelHome : ViewModel() {
    lateinit var     skins: List<APICSGO.Skin> private set
    lateinit var inventory: Map<String, Int> private set

    var isLoggedIn: Boolean = false
        private set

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
        if (resSkins !is MNSuccess) { _state.value = ModelState.Failure(resSkins       as MNError); return }

        skins = resSkins.data

        inventory =
            if (idAccount == 0) {
                isLoggedIn = false
                MLS.inventoryGet()
            } else {
                val resAccount = APISupabase.getAccountInfo(idAccount)

                isLoggedIn = resAccount is MNSuccess

                if (resAccount is MNSuccess) resAccount.data.inventory
                else MLS.inventoryGet()
            }

        _state.value = ModelState.Success
    }

    suspend fun addSkin(idSkin: String) {
        inventory += idSkin to if (inventory.containsKey(idSkin)) inventory[idSkin]!! + 1 else 1

        val idAccount = MLS.idAccount

        if (isLoggedIn) APISupabase.updateInventory(idAccount, inventory)
        else MLS.inventoryUpdateOrInsert(idSkin, inventory[idSkin]!!)
    }
}
