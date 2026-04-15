package com.guardian.track.di

import android.app.NotificationManager
import android.content.Context
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.guardian.track.data.local.datastore.PreferencesManager
import com.guardian.track.service.EmergencySmsService
import com.guardian.track.service.EmergencySmsServiceImpl
import com.guardian.track.service.ExportService
import com.guardian.track.service.ExportServiceImpl
import com.guardian.track.service.LocationProvider
import com.guardian.track.service.LocationProviderImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun providePreferencesManager(@ApplicationContext context: Context): PreferencesManager {
        return PreferencesManager(context)
    }

    @Provides
    @Singleton
    fun provideFusedLocationClient(@ApplicationContext context: Context): FusedLocationProviderClient {
        return LocationServices.getFusedLocationProviderClient(context)
    }

    @Provides
    @Singleton
    fun provideLocationProvider(
        @ApplicationContext context: Context,
        fusedLocationClient: FusedLocationProviderClient
    ): LocationProvider {
        return LocationProviderImpl(context, fusedLocationClient)
    }

    @Provides
    @Singleton
    fun provideNotificationManager(@ApplicationContext context: Context): NotificationManager {
        return context.getSystemService(NotificationManager::class.java)
    }

    @Provides
    @Singleton
    fun provideEmergencySmsService(
        @ApplicationContext context: Context,
        notificationManager: NotificationManager
    ): EmergencySmsService {
        return EmergencySmsServiceImpl(context, notificationManager)
    }

    @Provides
    @Singleton
    fun provideExportService(@ApplicationContext context: Context): ExportService {
        return ExportServiceImpl(context)
    }
}
