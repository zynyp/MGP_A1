package app.gdt.csgocaseopeningsim.models

import androidx.lifecycle.ViewModel

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

import app.gdt.csgocaseopeningsim.apis.APICSGO

import app.gdt.csgocaseopeningsim.managers.MNSuccess
import app.gdt.csgocaseopeningsim.managers.MNError

import app.gdt.csgocaseopeningsim.utils.ModelState

class ModelInventory : ViewModel() {
    lateinit var skins: Map<String, List<APICSGO.Skin>> private set

    lateinit var categories: Map<String,         String> private set
    lateinit var   rarities: Map<String, APICSGO.Rarity> private set

    private val _state = MutableStateFlow<ModelState>(ModelState.Loading)
    val  state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            load()
        }
    }

    suspend fun load() {
        _state.value = ModelState.Loading

        val resSkins       = APICSGO.getSkins()
        if (resSkins       !is MNSuccess) { _state.value = ModelState.Failure(resSkins       as MNError); return }

        val resBaseWeapons = APICSGO.getBaseWeapons()
        if (resBaseWeapons !is MNSuccess) { _state.value = ModelState.Failure(resBaseWeapons as MNError); return }

        categories = resBaseWeapons.data.associate { it.category.id to it.category.name }
          rarities = resSkins      .data.associate { it.  rarity.id to it.rarity        }

        skins =
            resSkins.data
                .groupBy { it.category.name }

                .entries.sortedBy { categories.values.indexOf(it.key) }
                .map { (nameCategory, skins) -> Pair(nameCategory, skins.sortedBy { rarities.keys.indexOf(it.rarity.id) }) }

                .associate { it }

        _state.value = ModelState.Success
    }
}
