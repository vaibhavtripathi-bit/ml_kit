package com.vaibhav.mlkit.features.translation

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.tasks.await

class TranslationRepository {

    private var currentTranslator = buildTranslator(TranslateLanguage.ENGLISH, TranslateLanguage.FRENCH)
    private var currentSource = TranslateLanguage.ENGLISH
    private var currentTarget = TranslateLanguage.FRENCH

    fun switchLanguages(source: String, target: String) {
        if (source == currentSource && target == currentTarget) return
        currentTranslator.close()
        currentTranslator = buildTranslator(source, target)
        currentSource = source
        currentTarget = target
    }

    suspend fun ensureModelDownloaded(): Result<Unit> = runCatching {
        val conditions = DownloadConditions.Builder().build()
        currentTranslator.downloadModelIfNeeded(conditions).await()
    }

    suspend fun translate(text: String): Result<String> = runCatching {
        currentTranslator.translate(text).await()
    }

    fun close() = currentTranslator.close()

    private fun buildTranslator(source: String, target: String) =
        Translation.getClient(
            TranslatorOptions.Builder()
                .setSourceLanguage(source)
                .setTargetLanguage(target)
                .build()
        )

    companion object {
        /** Subset of popular languages for the demo spinner. */
        val supportedLanguages = listOf(
            "en" to "English",
            "fr" to "French",
            "de" to "German",
            "es" to "Spanish",
            "it" to "Italian",
            "ja" to "Japanese",
            "ko" to "Korean",
            "zh" to "Chinese",
            "hi" to "Hindi",
            "ar" to "Arabic",
            "pt" to "Portuguese",
            "ru" to "Russian"
        )
    }
}

