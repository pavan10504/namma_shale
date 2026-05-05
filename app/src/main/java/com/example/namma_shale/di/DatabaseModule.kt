package com.example.namma_shale.di

import android.content.Context
import androidx.room.Room
import com.example.namma_shale.data.local.AppDatabase
import com.example.namma_shale.data.local.dao.AssetDao
import com.example.namma_shale.data.local.dao.HealthCheckDao
import com.example.namma_shale.data.local.dao.IssueLogDao
import com.example.namma_shale.data.local.dao.RepairRequestDao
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
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "namma_shale_inventory.db"
        ).build()
    }

    @Provides
    fun provideAssetDao(database: AppDatabase): AssetDao = database.assetDao()

    @Provides
    fun provideHealthCheckDao(database: AppDatabase): HealthCheckDao = database.healthCheckDao()

    @Provides
    fun provideIssueLogDao(database: AppDatabase): IssueLogDao = database.issueLogDao()

    @Provides
    fun provideRepairRequestDao(database: AppDatabase): RepairRequestDao = database.repairRequestDao()
}
