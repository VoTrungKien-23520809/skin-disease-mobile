package vn.edu.uit.skindisease.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import vn.edu.uit.skindisease.AndroidImageProcessor
import vn.edu.uit.skindisease.data.LocalSettingsRepository
import vn.edu.uit.skindisease.data.RemoteAnalysisRepository
import vn.edu.uit.skindisease.domain.repository.AnalysisRepository
import vn.edu.uit.skindisease.domain.repository.SettingsRepository
import vn.edu.uit.skindisease.domain.usecase.AnalyzeImageUseCase
import vn.edu.uit.skindisease.domain.usecase.CheckServerUseCase
import vn.edu.uit.skindisease.domain.usecase.LoadClassesUseCase
import vn.edu.uit.skindisease.domain.usecase.SaveHistoryUseCase
import vn.edu.uit.skindisease.domain.usecase.ValidateServerUrlUseCase
import vn.edu.uit.skindisease.storage.AndroidAppStorage
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton
    fun settings(@ApplicationContext context: Context): SettingsRepository =
        LocalSettingsRepository(AndroidAppStorage(context))

    @Provides @Singleton
    fun analysisRepository(): AnalysisRepository = RemoteAnalysisRepository()

    @Provides fun analyze(repository: AnalysisRepository) = AnalyzeImageUseCase(repository)
    @Provides fun checkServer(repository: AnalysisRepository) = CheckServerUseCase(repository)
    @Provides fun loadClasses(repository: AnalysisRepository) = LoadClassesUseCase(repository)
    @Provides fun saveHistory() = SaveHistoryUseCase()
    @Provides fun validateServerUrl() = ValidateServerUrlUseCase()
    @Provides fun imageProcessor(@ApplicationContext context: Context) = AndroidImageProcessor(context)
}
