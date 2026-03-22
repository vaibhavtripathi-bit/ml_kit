package com.vaibhav.mlkit.features.smartreply

import com.google.mlkit.nl.smartreply.SmartReply
import com.google.mlkit.nl.smartreply.SmartReplySuggestionResult
import com.google.mlkit.nl.smartreply.TextMessage
import kotlinx.coroutines.tasks.await

class SmartReplyRepository {

    private val smartReply = SmartReply.getClient()

    /**
     * @param conversation list of (text, isLocalUser) tuples
     * @return list of reply suggestion strings, empty if none available
     */
    suspend fun getSuggestions(conversation: List<Pair<String, Boolean>>): Result<List<String>> = runCatching {
        val messages = conversation.map { (text, isLocal) ->
            if (isLocal) TextMessage.createForLocalUser(text, System.currentTimeMillis())
            else TextMessage.createForRemoteUser(text, System.currentTimeMillis(), "remote_user")
        }
        val result = smartReply.suggestReplies(messages).await()
        when (result.status) {
            SmartReplySuggestionResult.STATUS_SUCCESS -> result.suggestions.map { it.text }
            SmartReplySuggestionResult.STATUS_NOT_SUPPORTED_LANGUAGE -> listOf("Language not supported for smart reply.")
            else -> emptyList()
        }
    }

    fun close() = smartReply.close()
}

