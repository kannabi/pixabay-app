package com.revolut.prepare.di

import com.revolut.prepare.main.data.PixabayApiRepository
import com.revolut.prepare.main.data.impl.PixabayApiRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface BindingModule {
}