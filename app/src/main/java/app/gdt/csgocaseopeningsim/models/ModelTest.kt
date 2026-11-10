package app.gdt.csgocaseopeningsim.models

import androidx.lifecycle.ViewModel

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

import kotlinx.serialization.json.JsonElement

import app.gdt.csgocaseopeningsim.apis.APICSGO
import app.gdt.csgocaseopeningsim.apis.APISupabase

class ModelTest : ViewModel() {
    lateinit var skins: List<JsonElement> private set
    lateinit var accounts: List<APISupabase.Account> private set

    private val _state = MutableStateFlow<State>(State.Loading)
            val  state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            load()
        }
    }

    suspend fun load() {
        try {
            skins = APICSGO.getSkins()
            accounts = APISupabase.getAccounts()

            _state.value = State.Success
        } catch (e: Exception) { _state.value = State.Failure(e.message) }
    }

    sealed interface State {
        object Loading: State

        object Success: State
        data class Failure(val msg: String?): State
    }
}
