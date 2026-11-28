package com.davidsimba.vintbeats.core.data.importer

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ImportModule {

    @Binds
    @Singleton
    abstract fun importRepository(impl: RoutingImportRepository): ImportRepository
}
