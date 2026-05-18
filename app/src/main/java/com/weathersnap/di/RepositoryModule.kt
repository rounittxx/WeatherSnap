package com.weathersnap.di

import com.weathersnap.data.repository.DraftRepositoryImpl
import com.weathersnap.data.repository.ReportRepositoryImpl
import com.weathersnap.data.repository.WeatherRepositoryImpl
import com.weathersnap.domain.repository.DraftRepository
import com.weathersnap.domain.repository.ReportRepository
import com.weathersnap.domain.repository.WeatherRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindWeatherRepository(impl: WeatherRepositoryImpl): WeatherRepository

    @Binds
    @Singleton
    abstract fun bindReportRepository(impl: ReportRepositoryImpl): ReportRepository

    @Binds
    @Singleton
    abstract fun bindDraftRepository(impl: DraftRepositoryImpl): DraftRepository
}
