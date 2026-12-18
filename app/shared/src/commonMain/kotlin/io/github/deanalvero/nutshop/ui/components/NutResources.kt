package io.github.deanalvero.nutshop.ui.components

import io.github.deanalvero.nutshop.core.model.NutId
import nutshop.app.shared.generated.resources.Res
import nutshop.app.shared.generated.resources.nut_almond
import nutshop.app.shared.generated.resources.nut_almond_description
import nutshop.app.shared.generated.resources.nut_almond_name
import nutshop.app.shared.generated.resources.nut_brazil_nut
import nutshop.app.shared.generated.resources.nut_brazil_nut_description
import nutshop.app.shared.generated.resources.nut_brazil_nut_name
import nutshop.app.shared.generated.resources.nut_cashew
import nutshop.app.shared.generated.resources.nut_cashew_description
import nutshop.app.shared.generated.resources.nut_cashew_name
import nutshop.app.shared.generated.resources.nut_chestnut
import nutshop.app.shared.generated.resources.nut_chestnut_description
import nutshop.app.shared.generated.resources.nut_chestnut_name
import nutshop.app.shared.generated.resources.nut_hazelnut
import nutshop.app.shared.generated.resources.nut_hazelnut_description
import nutshop.app.shared.generated.resources.nut_hazelnut_name
import nutshop.app.shared.generated.resources.nut_macadamia
import nutshop.app.shared.generated.resources.nut_macadamia_description
import nutshop.app.shared.generated.resources.nut_macadamia_name
import nutshop.app.shared.generated.resources.nut_peanut
import nutshop.app.shared.generated.resources.nut_peanut_description
import nutshop.app.shared.generated.resources.nut_peanut_name
import nutshop.app.shared.generated.resources.nut_pecan
import nutshop.app.shared.generated.resources.nut_pecan_description
import nutshop.app.shared.generated.resources.nut_pecan_name
import nutshop.app.shared.generated.resources.nut_pistachio
import nutshop.app.shared.generated.resources.nut_pistachio_description
import nutshop.app.shared.generated.resources.nut_pistachio_name
import nutshop.app.shared.generated.resources.nut_walnut
import nutshop.app.shared.generated.resources.nut_walnut_description
import nutshop.app.shared.generated.resources.nut_walnut_name
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

val NutId.art: DrawableResource
    get() = when (this) {
        NutId.ALMOND -> Res.drawable.nut_almond
        NutId.BRAZIL_NUT -> Res.drawable.nut_brazil_nut
        NutId.CASHEW -> Res.drawable.nut_cashew
        NutId.CHESTNUT -> Res.drawable.nut_chestnut
        NutId.HAZELNUT -> Res.drawable.nut_hazelnut
        NutId.MACADAMIA -> Res.drawable.nut_macadamia
        NutId.PEANUT -> Res.drawable.nut_peanut
        NutId.PECAN -> Res.drawable.nut_pecan
        NutId.PISTACHIO -> Res.drawable.nut_pistachio
        NutId.WALNUT -> Res.drawable.nut_walnut
    }

val NutId.nameRes: StringResource
    get() = when (this) {
        NutId.ALMOND -> Res.string.nut_almond_name
        NutId.BRAZIL_NUT -> Res.string.nut_brazil_nut_name
        NutId.CASHEW -> Res.string.nut_cashew_name
        NutId.CHESTNUT -> Res.string.nut_chestnut_name
        NutId.HAZELNUT -> Res.string.nut_hazelnut_name
        NutId.MACADAMIA -> Res.string.nut_macadamia_name
        NutId.PEANUT -> Res.string.nut_peanut_name
        NutId.PECAN -> Res.string.nut_pecan_name
        NutId.PISTACHIO -> Res.string.nut_pistachio_name
        NutId.WALNUT -> Res.string.nut_walnut_name
    }

val NutId.descriptionRes: StringResource
    get() = when (this) {
        NutId.ALMOND -> Res.string.nut_almond_description
        NutId.BRAZIL_NUT -> Res.string.nut_brazil_nut_description
        NutId.CASHEW -> Res.string.nut_cashew_description
        NutId.CHESTNUT -> Res.string.nut_chestnut_description
        NutId.HAZELNUT -> Res.string.nut_hazelnut_description
        NutId.MACADAMIA -> Res.string.nut_macadamia_description
        NutId.PEANUT -> Res.string.nut_peanut_description
        NutId.PECAN -> Res.string.nut_pecan_description
        NutId.PISTACHIO -> Res.string.nut_pistachio_description
        NutId.WALNUT -> Res.string.nut_walnut_description
    }
