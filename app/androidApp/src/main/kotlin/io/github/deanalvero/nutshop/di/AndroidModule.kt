package io.github.deanalvero.nutshop.di

import io.github.deanalvero.nutshop.data.EncryptedSessionStorage
import io.github.deanalvero.nutshop.data.auth.AuthDataSource
import io.github.deanalvero.nutshop.data.auth.FakeAuthDataSource
import io.github.deanalvero.nutshop.data.auth.SessionStorage
import io.github.deanalvero.nutshop.data.favorites.FAVORITES_DATASTORE_FILE
import io.github.deanalvero.nutshop.data.favorites.createFavoritesDataStore
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val androidModule = module {
    single<AuthDataSource> { FakeAuthDataSource() }
    single<SessionStorage> { EncryptedSessionStorage(androidContext()) }
    single { createFavoritesDataStore(androidContext().filesDir.resolve("datastore/$FAVORITES_DATASTORE_FILE").absolutePath) }
}
