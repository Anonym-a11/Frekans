package com.example.data.ai

import com.example.model.RadioGenre
import com.example.model.RadioStation

enum class MessageSender {
    ASSISTANT,
    USER
}

data class AssistantMessage(
    val id: String,
    val sender: MessageSender,
    val text: String,
    val suggestedStation: RadioStation? = null,
    val suggestionReason: String? = null,
    val suggestedGenre: RadioGenre? = null,
    val isError: Boolean = false
)

data class AssistantTurnResult(
    val replyText: String,
    val quickReplies: List<String>,
    val recommendedGenre: RadioGenre? = null,
    val recommendedStation: RadioStation? = null,
    val recommendationReason: String? = null,
    val isConversationComplete: Boolean = false
)

interface AiAssistantRepository {
    val isUsingPlaceholder: Boolean

    fun createGreeting(userName: String): AssistantTurnResult

    suspend fun respond(
        userName: String,
        history: List<AssistantMessage>,
        userInput: String,
        availableStations: List<RadioStation>,
        resolveStationByGenre: suspend (RadioGenre) -> RadioStation?
    ): AssistantTurnResult
}
