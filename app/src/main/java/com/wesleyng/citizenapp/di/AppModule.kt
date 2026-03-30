package com.wesleyng.citizenapp.di

import com.wesleyng.citizenapp.data.audio.AndroidTtsEngine
import com.wesleyng.citizenapp.domain.repository.TextToSpeechEngine
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindTextToSpeechEngine(
        impl: AndroidTtsEngine
    ): TextToSpeechEngine
}

