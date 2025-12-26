package com.example.postgradofen.di

import com.example.postgradofen.data.repository.AuthRepositoryImpl
import com.example.postgradofen.data.repository.PublicRepositoryImpl
import com.example.postgradofen.domain.repository.AuthRepository
import com.example.postgradofen.domain.repository.PublicRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    
    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository
    
    @Binds
    @Singleton
    abstract fun bindPublicRepository(
        publicRepositoryImpl: PublicRepositoryImpl
    ): PublicRepository
}

