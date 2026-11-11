package app.gdt.csgocaseopeningsim.apis

import java.net.URI

import kotlinx.serialization.json.JsonElement

import app.gdt.csgocaseopeningsim.managers.MN
import app.gdt.csgocaseopeningsim.managers.MNResult

object APICSGO {
    private val ENDPOINT_ROOT = URI("https://raw.githubusercontent.com/ByMykel/CSGO-API/main/public/api/en/")

    private val URL_SKINS = ENDPOINT_ROOT.resolve("skins.json")

    suspend fun getSkins(): MNResult<List<JsonElement>> =
        MN.fetchJSON<List<JsonElement>>(URL_SKINS)
}
