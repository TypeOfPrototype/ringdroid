package com.ringdroidNG.di

import com.ringdroidNG.data.repository.AudioRepository
import com.ringdroidNG.data.repository.LegacyAudioRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    abstract fun bindAudioRepository(
        legacyAudioRepository: LegacyAudioRepository
    ): AudioRepository
}
