package com.pixabay.app.di

import com.pixabay.app.main.data.KeyStoreRepository
import com.pixabay.app.main.data.PixabayApiRepository
import com.pixabay.app.main.data.impl.KeyStoreRepositoryImpl
import com.pixabay.app.main.data.impl.PixabayApiRepositoryImpl
import com.pixabay.app.main.domain.interactor.PixabayImageInteractor
import com.pixabay.app.main.domain.usecase.PixabayUseCase
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface BindingModule {

    @Binds
    fun bindKeyStoreRepository(impl: KeyStoreRepositoryImpl): KeyStoreRepository

    @Binds
    fun bindPixabayApiRepository(impl: PixabayApiRepositoryImpl): PixabayApiRepository

    @Binds
    fun bindPixabayUseCase(impl: PixabayImageInteractor): PixabayUseCase
}