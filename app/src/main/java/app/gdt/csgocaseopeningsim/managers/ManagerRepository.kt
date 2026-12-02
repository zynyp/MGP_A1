package app.gdt.csgocaseopeningsim.managers

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object ManagerRepository {
    private val _versionInventory = MutableStateFlow(0)
            val  versionInventory = _versionInventory.asStateFlow()

    private val _versionLeaderboard = MutableStateFlow(0)
            val  versionLeaderboard = _versionLeaderboard.asStateFlow()

    fun markStale() {
        _versionInventory  .value++
        _versionLeaderboard.value++
    }
}

typealias MR = ManagerRepository
