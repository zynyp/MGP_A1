package app.gdt.csgocaseopeningsim.apis

import java.net.URI

import kotlinx.serialization.Serializable

import app.gdt.csgocaseopeningsim.managers.MN
import app.gdt.csgocaseopeningsim.managers.MNResult

object APICSGO {
    private val ENDPOINT_ROOT = URI("https://raw.githubusercontent.com/ByMykel/CSGO-API/main/public/api/en/")

    private val URL_BASE_WEAPONS = ENDPOINT_ROOT.resolve("base_weapons.json")
    private val URL_SKINS        = ENDPOINT_ROOT.resolve(       "skins.json")

    suspend fun getSkins(): MNResult<List<Skin>> =
        MN.fetchJSON<List<Skin>>(URL_SKINS)

    suspend fun getBaseWeapons(): MNResult<List<BaseWeapon>> =
        MN.fetchJSON<List<BaseWeapon>>(URL_BASE_WEAPONS)

    @Serializable
    data class BaseWeapon(
        val id: String,

        val name: String,
        val description: String?,

        @Suppress("PropertyName")
        val def_index: Int,

        val category: Category,

        val image: String?
    )

    @Serializable
    data class Skin(
        val id: String,

        val name: String,
        val description: String,

        val category: Category,
        val rarity: Rarity,

        @Suppress("PropertyName")
        val paint_index: Int?,

        val image: String
    )

    @Serializable
    data class Category(
        val id: String,
        val name: String
    )

    @Serializable
    data class Rarity(
        val id: String,

        val name: String,
        val color: String
    )
}
