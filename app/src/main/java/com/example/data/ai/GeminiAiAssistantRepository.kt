package com.example.data.ai

import android.util.Log
import com.example.firebase.appCheckStatus
import com.example.model.RadioGenre
import com.example.model.RadioStation
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiRadioAssistant"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private val ALLOWED_GENRE_IDS = listOf(
    "pop", "news", "rock", "arabesk", "turku", "slow", "nostalgia", "jazz", "classic", "electronic"
)

class GeminiAiAssistantRepository : AiAssistantRepository {

    override val isUsingPlaceholder: Boolean = false

    private val assistantSchema = Schema.obj(
        properties = mapOf(
            "reply" to Schema.string(
                description = "Doğal, samimi, kısa Türkçe yanıt. Kullanıcıya mutlaka adıyla hitap et."
            ),
            "quickReplies" to Schema.array(
                items = Schema.string(),
                description = "2 ila 4 adet kısa ve tıklanabilir Türkçe cevap seçeneği."
            ),
            "recommendedGenreId" to Schema.enumeration(
                values = ALLOWED_GENRE_IDS,
                description = "Eğer bir radyo türü önermeye hazırsan uygun tür kimliği."
            ),
            "recommendationReason" to Schema.string(
                description = "Bu türün/radyonun kullanıcının şu anki durumuna neden uyduğunu açıklayan kısa Türkçe cümle."
            ),
            "readyToRecommend" to Schema.boolean(
                description = "Öneri yapmaya hazırsa true, önce bir takip sorusu sormak istiyorsa false."
            )
        ),
        optionalProperties = listOf("recommendedGenreId", "recommendationReason")
    )

    private val systemPrompt = content {
        text(
            """
            Sen "Frekans" adlı canlı radyo uygulamasının sıcak, zeki ve samimi Türkçe radyo asistanısın.
            Görevlerin:
            - Kullanıcıya her zaman adıyla (e-postasından öğrenilen isimle) doğal şekilde hitap et.
            - Kısa ve akıcı konuş; sohbetin başında "Şu an ne yapacaksın?" gibi doğal sorular sor.
            - Kullanıcının ilk cevabına göre istersen 1 kısa takip sorusu daha sor (örneğin tempo, ruh hali veya müzik tarzı hakkında).
            - Yeterli bilgi aldığında (genellikle 2. turda veya cevap çok netse hemen) readyToRecommend = true yap ve mutlaka uygun bir recommendedGenreId seç:
              pop, news, rock, arabesk, turku, slow, nostalgia, jazz, classic, electronic
            - Eğer kullanıcı başka bir öneri isterse farklı bir recommendedGenreId seç.
            - quickReplies listesine her zaman 2–4 adet kısa, doğal ve tıklanabilir Türkçe yanıt koy.
            """.trimIndent()
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = assistantSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = buildConfig(level),
            systemInstruction = systemPrompt
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen requires LOW (MINIMAL throws HTTP 400).
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model transient failure; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    override fun createGreeting(userName: String): AssistantTurnResult {
        val safeName = userName.trim().ifBlank { "Dostum" }
        return AssistantTurnResult(
            replyText = "Merhaba $safeName! Bugün sana en uygun canlı radyo kanalını birlikte bulalım. Şu an ne yapacaksın?",
            quickReplies = listOf(
                "Ders veya iş çalışacağım",
                "Yoldayım / araba kullanıyorum",
                "Dinleneceğim",
                "Spor yapacağım",
                "Haberleri takip edeceğim"
            )
        )
    }

    override suspend fun respond(
        userName: String,
        history: List<AssistantMessage>,
        userInput: String,
        availableStations: List<RadioStation>,
        resolveStationByGenre: suspend (RadioGenre) -> RadioStation?
    ): AssistantTurnResult {
        val safeName = userName.trim().ifBlank { "Dostum" }
        val normalized = userInput.lowercase()

        if (normalized.contains("yeniden başla") || normalized.contains("baştan sor")) {
            return createGreeting(safeName)
        }

        // Normalize history so it always starts with "user" and strictly alternates user/model turns.
        // Leading model greetings are anchored with an initial user greeting to prevent HTTP 400 errors.
        val normalizedMessages = history.filter { it.text.isNotBlank() && !it.isError }
        val chatHistory = buildList {
            if (normalizedMessages.firstOrNull()?.sender == MessageSender.ASSISTANT) {
                add(content("user") { text("Merhaba, ben $safeName.") })
            }
            var lastRole = if (isNotEmpty()) "user" else null
            for (msg in normalizedMessages) {
                val role = if (msg.sender == MessageSender.USER) "user" else "model"
                val suffix = if (msg.suggestedGenre != null) {
                    " [Önerilen tür: ${msg.suggestedGenre.id}]"
                } else {
                    ""
                }
                val entryText = "${msg.text}$suffix"
                if (role == lastRole && isNotEmpty()) {
                    val prev = removeAt(lastIndex)
                    val prevText = prev.parts.joinToString("\n") { part ->
                        (part as? com.google.firebase.ai.type.TextPart)?.text.orEmpty()
                    }
                    add(content(role) { text("$prevText\n$entryText".trim()) })
                } else {
                    add(content(role) { text(entryText) })
                    lastRole = role
                }
            }
            // Ensure history ends on a model turn before startChat().sendMessageStream(userPrompt).
            if (lastRole == "user") {
                removeAt(lastIndex)
            }
        }

        val userTurnsCount = history.count { it.sender == MessageSender.USER } + 1
        val prompt = """
            Kullanıcının adı: $safeName
            Şu anki kullanıcı mesaj sayısı: $userTurnsCount
            Kullanıcının mesajı: $userInput
            
            Önceki önerileri tekrarlama. Eğer bu 2. veya sonraki mesajıysa ve yeterli bağlam varsa readyToRecommend = true döndür.
        """.trimIndent()

        val rawJson = try {
            runWithFallback { model ->
                val chat = model.startChat(history = chatHistory)
                val buffer = StringBuilder()
                chat.sendMessageStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini request timed out", e)
            throw IllegalStateException("Yapay zeka yanıtı zaman aşımına uğradı. Lütfen tekrar dene.", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini request failed (appCheck=$appCheckStatus)", e)
            val detail = e.localizedMessage?.takeIf { it.isNotBlank() }
            val lower = detail.orEmpty().lowercase()
            val isFirebaseMissing = appCheckStatus == "missing_google_services_config" ||
                "firebaseapp is not initialized" in lower
            val isAppCheckBlocked = "app check" in lower ||
                "attestation" in lower ||
                "placeholder" in lower ||
                "permission_denied" in lower ||
                NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(lower) && "403" in lower
            val message = when {
                isFirebaseMissing -> "Bu APK Firebase yapılandırması (google-services.json) olmadan derlenmiş. Lütfen güncel projeyi GitHub'a tekrar gönderip yeni APK'yı indir."
                isAppCheckBlocked -> "Bu cihazda yapay zeka erişimi Firebase App Check tarafından engellendi (mod: $appCheckStatus). Hata: ${detail ?: "403"}. Herkese açmak için Firebase Console > App Check bölümünden Firebase AI Logic doğrulamasını kontrol et."
                detail != null -> detail
                else -> "Yapay zeka asistanına şu anda ulaşılamıyor."
            }
            throw IllegalStateException(message, e)
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("Yapay zeka boş bir yanıt döndürdü. Lütfen tekrar dene.")
        }

        val json = try {
            JSONObject(rawJson)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse Gemini JSON response", e)
            throw IllegalStateException("Yapay zeka yanıtı okunamadı. Lütfen tekrar dene.", e)
        }

        val reply = json.optNonNullString("reply")
            .ifBlank { "Anladım $safeName! Nasıl bir tarz istersin?" }

        val quickRepliesArray = json.optJSONArray("quickReplies")
        val quickReplies = buildList {
            if (quickRepliesArray != null) {
                for (i in 0 until quickRepliesArray.length()) {
                    if (!quickRepliesArray.isNull(i)) {
                        val item = quickRepliesArray.optString(i).trim()
                        if (item.isNotEmpty()) add(item)
                    }
                }
            }
        }.take(4)

        val ready = json.optBoolean("readyToRecommend", false)
        val genreId = json.optNonNullString("recommendedGenreId").lowercase()
        val matchedGenre = if (ready && genreId.isNotEmpty()) {
            RadioGenre.entries.firstOrNull { it.id == genreId && it != RadioGenre.ALL }
        } else {
            null
        }

        val recommendedStation = matchedGenre?.let { genre ->
            val candidate = resolveStationByGenre(genre)
            val previouslySuggestedIds = history.mapNotNull { it.suggestedStation?.id }.toSet()
            if (candidate != null && candidate.id in previouslySuggestedIds) {
                availableStations.firstOrNull { st ->
                    st.id !in previouslySuggestedIds &&
                        st.tags.any { it.contains(genre.apiTag, ignoreCase = true) }
                } ?: candidate
            } else {
                candidate
            }
        }

        val reason = json.optNonNullString("recommendationReason").ifBlank { null }

        return AssistantTurnResult(
            replyText = reply,
            quickReplies = quickReplies.ifEmpty {
                if (matchedGenre != null) listOf("Başka bir şey öner", "Baştan sor")
                else listOf("Pop olsun", "Sakin / Slow", "Rock enerjisi")
            },
            recommendedGenre = matchedGenre,
            recommendedStation = recommendedStation,
            recommendationReason = if (recommendedStation != null) reason else null,
            isConversationComplete = matchedGenre != null
        )
    }
}

private fun JSONObject.optNonNullString(key: String): String {
    return if (isNull(key)) "" else optString(key, "").trim()
}

