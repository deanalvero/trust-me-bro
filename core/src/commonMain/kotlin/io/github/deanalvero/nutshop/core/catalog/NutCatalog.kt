package io.github.deanalvero.nutshop.core.catalog

import io.github.deanalvero.nutshop.core.model.Nut
import io.github.deanalvero.nutshop.core.model.NutId

object NutCatalog {
    val all: List<Nut> = listOf(
        Nut(NutId.ALMOND, "Prunus dulcis"),
        Nut(NutId.BRAZIL_NUT, "Bertholletia excelsa"),
        Nut(NutId.CASHEW, "Anacardium occidentale"),
        Nut(NutId.CHESTNUT, "Castanea sativa"),
        Nut(NutId.HAZELNUT, "Corylus avellana"),
        Nut(NutId.MACADAMIA, "Macadamia integrifolia"),
        Nut(NutId.PEANUT, "Arachis hypogaea"),
        Nut(NutId.PECAN, "Carya illinoinensis"),
        Nut(NutId.PISTACHIO, "Pistacia vera"),
        Nut(NutId.WALNUT, "Juglans regia")
    )
}
