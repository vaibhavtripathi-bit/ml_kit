package com.vaibhav.mlkit.features.languagedetection

import com.google.mlkit.nl.languageid.LanguageIdentification
import kotlinx.coroutines.tasks.await

class LanguageDetectionRepository {

    private val identifier = LanguageIdentification.getClient()

    /**
     * Returns the BCP-47 language tag (e.g. "en", "fr") or "und" if undetermined.
     */
    suspend fun detectLanguage(text: String): Result<String> = runCatching {
        identifier.identifyLanguage(text).await()
    }

    /**
     * Returns top N language candidates with confidence scores.
     */
    suspend fun detectPossibleLanguages(text: String): Result<List<Pair<String, Float>>> = runCatching {
        identifier.identifyPossibleLanguages(text).await()
            .map { it.languageTag to it.confidence }
    }

    fun close() = identifier.close()
}

