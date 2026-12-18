package io.github.deanalvero.nutshop.core.model

enum class NutId(val key: String) {
    ALMOND("almond"),
    BRAZIL_NUT("brazil_nut"),
    CASHEW("cashew"),
    CHESTNUT("chestnut"),
    HAZELNUT("hazelnut"),
    MACADAMIA("macadamia"),
    PEANUT("peanut"),
    PECAN("pecan"),
    PISTACHIO("pistachio"),
    WALNUT("walnut");

    companion object {
        fun fromKey(key: String): NutId? = entries.firstOrNull { it.key == key }
    }
}

data class Nut(
    val id: NutId,
    val botanicalName: String
)
