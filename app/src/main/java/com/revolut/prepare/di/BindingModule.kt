package com.revolut.prepare.di

import com.revolut.prepare.main.data.KeyStoreRepository
import com.revolut.prepare.main.data.PixabayApiRepository
import com.revolut.prepare.main.data.impl.KeyStoreRepositoryImpl
import com.revolut.prepare.main.data.impl.PixabayApiRepositoryImpl
import com.revolut.prepare.main.domain.interactor.PixabayImageInteractor
import com.revolut.prepare.main.domain.usecase.PixabayUseCase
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