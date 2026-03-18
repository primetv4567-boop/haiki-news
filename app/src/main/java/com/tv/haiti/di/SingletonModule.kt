package com.tv.haiti.di

import com.tv.domain.main.model.VideoRepository
import com.tv.domain.main.model.VideoRepositoryImpl
import com.tv.network.api.API
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SingletonModule {
    @Provides
    @Singleton
    fun provideVideoRepository(
        api: API,
    ): VideoRepository = VideoRepositoryImpl(
        api = api,
        Dispatchers.IO,
    )
}