package com.wesleyng.citizenapp.di

import android.content.Context
import androidx.room.Room
import com.wesleyng.citizenapp.data.dao.BookmarkDao
import com.wesleyng.citizenapp.data.dao.FlashcardReviewDao
import com.wesleyng.citizenapp.data.dao.FlashcardStatsDao
import com.wesleyng.citizenapp.data.dao.ProgressDao
import com.wesleyng.citizenapp.data.dao.QuizResultDao
import com.wesleyng.citizenapp.data.dao.WritingTestResultDao
import com.wesleyng.citizenapp.data.database.CitizenDatabase
import com.wesleyng.citizenapp.data.datastore.UserPreferencesDataStore
import com.wesleyng.citizenapp.data.repository.BookmarkRepository
import com.wesleyng.citizenapp.data.repository.BookmarkRepositoryImpl
import com.wesleyng.citizenapp.data.repository.CivicsRepository
import com.wesleyng.citizenapp.data.repository.CivicsRepositoryImpl
import com.wesleyng.citizenapp.data.repository.DashboardRepository
import com.wesleyng.citizenapp.data.repository.DashboardRepositoryImpl
import com.wesleyng.citizenapp.data.repository.DictionaryRepository
import com.wesleyng.citizenapp.data.repository.DictionaryRepositoryImpl
import com.wesleyng.citizenapp.data.repository.FlashcardStatsRepository
import com.wesleyng.citizenapp.data.repository.FlashcardStatsRepositoryImpl
import com.wesleyng.citizenapp.data.repository.ProgressRepository
import com.wesleyng.citizenapp.data.repository.ProgressRepositoryImpl
import com.wesleyng.citizenapp.data.repository.UserPreferencesRepository
import com.wesleyng.citizenapp.data.repository.UserPreferencesRepositoryImpl
import com.wesleyng.citizenapp.data.repository.WritingTestRepository
import com.wesleyng.citizenapp.data.repository.WritingTestRepositoryImpl
import com.wesleyng.citizenapp.data.util.parser.GsonJsonParser
import com.wesleyng.citizenapp.data.util.parser.JsonParser
import com.wesleyng.citizenapp.data.util.resolver.DynamicAnswerResolver
import com.wesleyng.citizenapp.data.util.resolver.DynamicAnswerResolverImpl
import com.wesleyng.citizenapp.data.util.resolver.StateDataProvider
import com.wesleyng.citizenapp.data.util.resolver.StateDataProviderImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): CitizenDatabase {
        return Room.databaseBuilder(
            context,
            CitizenDatabase::class.java,
            "citizen_database"
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    @Provides
    @Singleton
    fun provideBookmarkDao(database: CitizenDatabase): BookmarkDao {
        return database.bookmarkDao()
    }

    @Provides
    @Singleton
    fun provideProgressDao(database: CitizenDatabase): ProgressDao {
        return database.progressDao()
    }

    @Provides
    @Singleton
    fun provideFlashcardStatsDao(database: CitizenDatabase): FlashcardStatsDao {
        return database.flashcardStatsDao()
    }

    @Provides
    @Singleton
    fun provideQuizResultDao(database: CitizenDatabase): QuizResultDao {
        return database.quizResultDao()
    }

    @Provides
    @Singleton
    fun provideWritingTestResultDao(database: CitizenDatabase): WritingTestResultDao {
        return database.writingTestResultDao()
    }

    @Provides
    @Singleton
    fun provideUserPreferencesDataStore(
        @ApplicationContext context: Context
    ): UserPreferencesDataStore {
        return UserPreferencesDataStore(context)
    }

    @Provides
    @Singleton
    fun provideFlashcardReviewDao(database: CitizenDatabase): FlashcardReviewDao {
        return database.flashcardReviewDao()
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCivicsRepository(
        impl: CivicsRepositoryImpl
    ): CivicsRepository

    @Binds
    @Singleton
    abstract fun bindBookmarkRepository(
        impl: BookmarkRepositoryImpl
    ): BookmarkRepository

    @Binds
    @Singleton
    abstract fun bindProgressRepository(
        impl: ProgressRepositoryImpl
    ): ProgressRepository

    @Binds
    @Singleton
    abstract fun bindFlashcardStatsRepository(
        impl: FlashcardStatsRepositoryImpl
    ): FlashcardStatsRepository

    @Binds
    @Singleton
    abstract fun bindDashboardRepository(
        impl: DashboardRepositoryImpl
    ): DashboardRepository

    @Binds
    @Singleton
    abstract fun bindStateDataProvider(
        impl: StateDataProviderImpl
    ): StateDataProvider

    @Binds
    @Singleton
    abstract fun bindDynamicAnswerResolver(
        impl: DynamicAnswerResolverImpl
    ): DynamicAnswerResolver

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(
        impl: UserPreferencesRepositoryImpl
    ): UserPreferencesRepository

    @Binds
    @Singleton
    abstract fun bindWritingTestRepository(
        impl: WritingTestRepositoryImpl
    ): WritingTestRepository

    @Binds
    @Singleton
    abstract fun bindJsonParser(
        impl: GsonJsonParser
    ): JsonParser

    @Binds
    @Singleton
    abstract fun bindDictionaryRepository(
        impl: DictionaryRepositoryImpl
    ): DictionaryRepository
}
