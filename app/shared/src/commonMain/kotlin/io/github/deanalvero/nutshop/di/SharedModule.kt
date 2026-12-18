package io.github.deanalvero.nutshop.di

import io.github.deanalvero.nutshop.AppViewModel
import io.github.deanalvero.nutshop.data.auth.AuthRepository
import io.github.deanalvero.nutshop.data.auth.DefaultAuthRepository
import io.github.deanalvero.nutshop.data.favorites.DataStoreFavoritesDataSource
import io.github.deanalvero.nutshop.data.favorites.DefaultFavoritesRepository
import io.github.deanalvero.nutshop.data.favorites.FavoritesDataSource
import io.github.deanalvero.nutshop.data.favorites.FavoritesRepository
import io.github.deanalvero.nutshop.data.nuts.CatalogNutRepository
import io.github.deanalvero.nutshop.data.nuts.NutRepository
import io.github.deanalvero.nutshop.domain.DeleteMyDataUseCase
import io.github.deanalvero.nutshop.ui.favorites.FavoritesViewModel
import io.github.deanalvero.nutshop.ui.login.LoginViewModel
import io.github.deanalvero.nutshop.ui.more.MoreViewModel
import io.github.deanalvero.nutshop.ui.nuts.NutsViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val sharedModule = module {
    single<CoroutineScope> { CoroutineScope(SupervisorJob() + Dispatchers.Default) }
    single<AuthRepository> { DefaultAuthRepository(get(), get(), get()) }
    single<NutRepository> { CatalogNutRepository() }
    single<FavoritesDataSource> { DataStoreFavoritesDataSource(get()) }
    single<FavoritesRepository> { DefaultFavoritesRepository(get(), get()) }
    factoryOf(::DeleteMyDataUseCase)
    viewModelOf(::AppViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::NutsViewModel)
    viewModelOf(::FavoritesViewModel)
    viewModelOf(::MoreViewModel)
}
