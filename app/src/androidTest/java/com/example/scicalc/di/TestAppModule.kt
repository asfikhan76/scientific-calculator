package com.example.scicalc.di

import com.example.scicalc.data.AIRepository
import com.example.scicalc.data.AiExplainResponse
import com.example.scicalc.data.Step
import com.example.scicalc.util.PreferencesManager
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [com.example.scicalc.di.AppModule::class])
object TestAppModule {

    @Provides
    @Singleton
    fun providePreferences(): PreferencesManager = object : PreferencesManager {
        private val map = mutableMapOf<String, Any>()
        override fun getString(key: String): String? = map[key] as? String
        override fun putString(key: String, value: String) { map[key] = value }
        override fun getBoolean(key: String, default: Boolean): Boolean = map[key] as? Boolean ?: default
        override fun putBoolean(key: String, value: Boolean) { map[key] = value }
    }

    @Provides
    @Singleton
    fun provideFakeAIRepository(): AIRepository = object : AIRepository {
        override suspend fun explainExpressionStructured(expression: String, mode: String): AiExplainResponse {
            // Deterministic fake response used in instrumentation tests
            val steps = listOf(Step(desc = "FakeStep for: $expression", value = "42", latex = null))
            return AiExplainResponse(steps = steps, summary = "Fake explanation for tests")
        }
    }
}
