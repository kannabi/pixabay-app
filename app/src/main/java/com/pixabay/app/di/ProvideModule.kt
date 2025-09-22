package com.pixabay.app.di

import com.pixabay.app.common.DispatchersProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers

@Module
@InstallIn(SingletonComponent::class)
class ProvideModule {
    @Provides
    fun provideDispatcherProvider() = DispatchersProvider(
        io = Dispatchers.IO,
        main = Dispatchers.Main
    )
}