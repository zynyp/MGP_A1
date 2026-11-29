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
    lateinit var skins: List<APICSGO.Skin> private set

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

        when (val res = APICSGO.getSkins()) {
            is MNSuccess -> {
                skins = res.data
                rarities = res.data.associate { it.rarity.id to it.rarity }
            }

            is MNError -> { _state.value = ModelState.Failure(res); return }
        }

        when (val res = APICSGO.getBaseWeapons()) {
            is MNSuccess -> {
                categories = res.data.associate { it.category.id to it.category.name }
            }

            is MNError -> { _state.value = ModelState.Failure(res); return }
        }

        if (_state.value is ModelState.Loading) _state.value = ModelState.Success
    }
}
