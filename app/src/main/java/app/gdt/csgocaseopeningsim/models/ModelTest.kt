package app.gdt.csgocaseopeningsim.models

import androidx.lifecycle.ViewModel

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

import kotlinx.serialization.json.JsonElement

import app.gdt.csgocaseopeningsim.apis.APICSGO
import app.gdt.csgocaseopeningsim.apis.APISupabase

import app.gdt.csgocaseopeningsim.managers.MNSuccess
import app.gdt.csgocaseopeningsim.managers.MNError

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
        _state.value = State.Loading

        when (val res = APICSGO.getSkins()) {
            is MNSuccess -> { skins = res.data; }
            is MNError -> _state.value = State.Failure(res.err)
        }

        when (val res = APISupabase.getAccounts()) {
            is MNSuccess -> { accounts = res.data; }
            is MNError -> _state.value = State.Failure(if (_state.value is State.Failure) "${(_state.value as State.Failure).msg}, ${res.err}" else res.err)
        }

        if (_state.value is State.Loading) _state.value = State.Success
    }

    sealed interface State {
        object Loading: State

        object Success: State
        data class Failure(val msg: String?): State
    }
}
