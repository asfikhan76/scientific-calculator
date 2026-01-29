package com.example.scicalc.di

import android.content.Context
import com.example.scicalc.data.AIRepository
import com.example.scicalc.data.GeminiClient
import com.example.scicalc.data.OpenAIClient
import com.example.scicalc.data.DefaultAIRepository
import com.example.scicalc.util.EncryptedPreferencesManager
import com.example.scicalc.util.PreferencesManager
import com.example.scicalc.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideEncryptedPrefs(@ApplicationContext context: Context): PreferencesManager = EncryptedPreferencesManager(context)

    @Provides
    @Singleton
    fun provideGeminiClient(prefs: PreferencesManager): GeminiClient? {
        val key = prefs.getString("GEMINI_API_KEY") ?: BuildConfig.GEMINI_API_KEY ?: ""
        return if (key.isNotBlank()) GeminiClient(key) else null
    }

    @Provides
    @Singleton
    fun provideOpenAIClient(prefs: PreferencesManager): OpenAIClient? {
        val key = prefs.getString("OPENAI_API_KEY") ?: BuildConfig.OPENAI_API_KEY ?: ""
        return if (key.isNotBlank()) OpenAIClient(apiKey = key) else null
    }

    @Provides
    @Singleton
    fun provideAIRepository(prefs: PreferencesManager, gemini: GeminiClient?, openai: OpenAIClient?): AIRepository {
        val useGemini = prefs.getBoolean("USE_GEMINI", true)
        return DefaultAIRepository(useGemini, gemini, openai)
    }
}