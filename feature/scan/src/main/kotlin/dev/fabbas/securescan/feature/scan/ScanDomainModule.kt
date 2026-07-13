package dev.fabbas.securescan.feature.scan

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.fabbas.securescan.core.domain.AnalyzeScanTextUseCase
import dev.fabbas.securescan.core.domain.ScanResultStore
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ScanDomainModule {

    @Provides
    @Singleton
    fun provideAnalyzeScanTextUseCase(): AnalyzeScanTextUseCase = AnalyzeScanTextUseCase()

    @Provides
    @Singleton
    fun provideScanResultStore(): ScanResultStore = ScanResultStore()
}
