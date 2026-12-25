package com.anantyan.pulseble.core.ble.di

import com.anantyan.pulseble.core.ble.BleScannerDataSource
import com.anantyan.pulseble.core.ble.NativeBleScannerDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BleModule {

    @Binds
    @Singleton
    abstract fun bindBleScannerDataSource(
        impl: NativeBleScannerDataSource,
    ): BleScannerDataSource
}
