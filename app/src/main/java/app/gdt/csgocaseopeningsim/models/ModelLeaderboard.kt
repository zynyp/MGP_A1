package app.gdt.csgocaseopeningsim.models

import androidx.lifecycle.ViewModel

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

import app.gdt.csgocaseopeningsim.apis.APISupabase

import app.gdt.csgocaseopeningsim.managers.MNSuccess
import app.gdt.csgocaseopeningsim.managers.MNError

import app.gdt.csgocaseopeningsim.utils.ModelState

class ModelLeaderboard : ViewModel() {
    lateinit var rankings: Map<String, Int> private set

    private val _state = MutableStateFlow<ModelState>(ModelState.Loading)
            val  state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            load()
        }
    }

    suspend fun load() {
        _state.value = ModelState.Loading

        when (val res = APISupabase.getAllTokensSpent()) {
            is MNSuccess -> {
                rankings = res.data.entries.associate { it.value.first to it.value.second }
            }

            is MNError -> { _state.value = ModelState.Failure(res); return }
        }

        if (_state.value is ModelState.Loading) _state.value = ModelState.Success
    }
}
