package com.wayne.database.di

import android.content.Context
import androidx.room.Room
import com.wayne.database.db.AppDatabase
import com.wayne.database.db.dao.LocationDao
import com.wayne.database.db.dao.LocusDao
import com.wayne.database.db.dao.LocusTransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** DB 模組 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    @DatabaseName
    fun provideDatabaseName(): String = "ntp-db"

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        @DatabaseName dbName: String
    ): AppDatabase = Room.databaseBuilder(
        context, AppDatabase::class.java, dbName
    ).build()

    @Provides
    fun provideLocusDao(
        database: AppDatabase
    ): LocusDao = database.locusDao()

    @Provides
    fun provideLocationDao(
        database: AppDatabase
    ): LocationDao = database.locationDao()

    @Provides
    fun provideLocusTransactionDao(
        database: AppDatabase
    ): LocusTransactionDao = database.locusTransactionDao()
}