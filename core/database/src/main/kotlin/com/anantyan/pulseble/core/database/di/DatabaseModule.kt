package com.anantyan.pulseble.core.database.di

import android.content.Context
import androidx.room.Room
import com.anantyan.pulseble.core.database.PulseBleDatabase
import com.anantyan.pulseble.core.database.dao.DeviceDao
import com.anantyan.pulseble.core.database.repository.BleDeviceRepositoryImpl
import com.anantyan.pulseble.core.model.repository.BleDeviceRepository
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
    fun providePulseBleDatabase(
        @ApplicationContext context: Context,
    ): PulseBleDatabase = Room.databaseBuilder(
        context,
        PulseBleDatabase::class.java,
        PulseBleDatabase.DATABASE_NAME,
    ).fallbackToDestructiveMigration(true).build()

    @Provides
    @Singleton
    fun provideDeviceDao(database: PulseBleDatabase): DeviceDao = database.deviceDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindBleDeviceRepository(
        impl: BleDeviceRepositoryImpl,
    ): BleDeviceRepository
}
