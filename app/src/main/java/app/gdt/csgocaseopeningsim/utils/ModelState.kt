package app.gdt.csgocaseopeningsim.utils

import app.gdt.csgocaseopeningsim.managers.MNError

sealed interface ModelState {
    object Success: ModelState
    data class Failure(val res: MNError): ModelState

    object Loading: ModelState
}
