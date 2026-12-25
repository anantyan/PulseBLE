package com.anantyan.pulseble.core.datastore.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.anantyan.pulseble.core.datastore.PulsePreferencesDataSource
import com.anantyan.pulseble.core.model.repository.PulsePreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    private const val PREFS_NAME = "pulseble_prefs"

    @Provides
    @Singleton
    fun providePreferencesDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = PreferenceDataStoreFactory.create(
        produceFile = { context.preferencesDataStoreFile(PREFS_NAME) },
    )
}

@Module
@InstallIn(SingletonComponent::class)
abstract class PreferencesBindingsModule {

    @Binds
    @Singleton
    abstract fun bindPulsePreferencesRepository(
        impl: PulsePreferencesDataSource,
    ): PulsePreferencesRepository
}
