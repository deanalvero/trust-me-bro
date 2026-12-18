package io.github.deanalvero.nutshop.data.nuts

import io.github.deanalvero.nutshop.core.catalog.NutCatalog
import io.github.deanalvero.nutshop.core.model.Nut
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

interface NutRepository {
    val nuts: Flow<List<Nut>>
}

class CatalogNutRepository(catalog: List<Nut> = NutCatalog.all) : NutRepository {
    override val nuts: Flow<List<Nut>> = flowOf(catalog)
}
