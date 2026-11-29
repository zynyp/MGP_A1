package app.gdt.csgocaseopeningsim.apis

import java.net.URI

import kotlinx.serialization.Serializable

import app.gdt.csgocaseopeningsim.managers.MN
import app.gdt.csgocaseopeningsim.managers.MNError
import app.gdt.csgocaseopeningsim.managers.MNResult
import app.gdt.csgocaseopeningsim.managers.MNSuccess

object APICSGO {
    private val ENDPOINT_ROOT = URI("https://raw.githubusercontent.com/ByMykel/CSGO-API/main/public/api/en/")

    private val URL_BASE_WEAPONS = ENDPOINT_ROOT.resolve("base_weapons.json")
    private val URL_SKINS        = ENDPOINT_ROOT.resolve(       "skins.json")

    private var resBaseWeapons: MNResult<List<StructBaseWeapons>>? = null
    private var resSkins      : MNResult<List<StructSkin       >>? = null

    suspend fun getSkins(): MNResult<List<StructSkin>> {
        if (resSkins == null || resSkins is MNError) resSkins = MN.fetchJSON<List<StructSkin>>(URL_SKINS)

        val res = resSkins
        if (res !is MNSuccess<List<StructSkin>>) return res as MNError

        return res
    }

    suspend fun getCategories(): MNResult<Map<String, String>> {
        if (resBaseWeapons == null || resBaseWeapons is MNError) resBaseWeapons = MN.fetchJSON<List<StructBaseWeapons>>(URL_BASE_WEAPONS)

        val res = resBaseWeapons
        if (res !is MNSuccess<List<StructBaseWeapons>>) return res as MNError

        return MNSuccess(res.data.associate { it.category.id to it.category.name })
    }

    suspend fun getRarities(): MNResult<Map<String, Rarity>> {
        if (resSkins == null || resSkins is MNError) resSkins = MN.fetchJSON<List<StructSkin>>(URL_SKINS)

        val res = resSkins
        if (res !is MNSuccess<List<StructSkin>>) return res as MNError

        return MNSuccess(res.data.associate { it.rarity.id to it.rarity })
    }

    fun invalidateCachedResults() {
        resBaseWeapons = null
        resSkins       = null
    }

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

    @Serializable
    private data class StructBaseWeapons(
        val id: String,

        val name: String,
        val description: String?,

        @Suppress("PropertyName")
        val def_index: Int,

        val category: Category,

        val image: String?
    )

    @Serializable
    data class StructSkin(
        val id: String,

        val name: String,
        val description: String,

        val category: Category,
        val rarity: Rarity,

        @Suppress("PropertyName")
        val paint_index: Int?,

        val image: String
    )
}
