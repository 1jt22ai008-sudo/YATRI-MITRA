package com.yatrimitra.app.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.yatrimitra.app.data.local.UserPreferencesDataStore
import com.yatrimitra.app.data.repository.*
import com.yatrimitra.app.domain.repository.*
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository
    @Binds abstract fun bindRouteRepository(impl: RouteRepositoryImpl): RouteRepository
    @Binds abstract fun bindPrefsRepository(impl: UserPreferencesDataStore): UserPreferencesRepository
    @Binds abstract fun bindGeminiRepository(impl: GeminiRepositoryImpl): GeminiRepository
}

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {
    @Provides @Singleton fun auth(): FirebaseAuth = FirebaseAuth.getInstance()
    @Provides @Singleton fun database(): FirebaseDatabase = FirebaseDatabase.getInstance()
}
