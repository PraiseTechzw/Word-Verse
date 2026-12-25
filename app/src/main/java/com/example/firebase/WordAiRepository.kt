package com.example.firebase

import android.util.Log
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

private const val TAG = "WordAiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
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

data class AiWordEvaluation(
    val score: Int,
    val title: String,
    val feedback: String,
    val bonusWord: String
)

data class AiRiddleChallenge(
    val answer: String,
    val clue: String,
    val hint: String,
    val options: List<String>
)

class WordAiRepository {

    private fun createTextModel(modelName: String, level: ThinkingLevel, systemText: String): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(systemText) },
            generationConfig = generationConfig {
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val masterSystem = "You are the WordVerse AI Word Master: a witty, encouraging, sharp word-game opponent and English coach. Keep replies punchy, under 45 words, and strictly family-friendly."

    private val primaryMasterModel by lazy {
        createTextModel("gemini-4-hydrogen", ThinkingLevel.LOW, masterSystem)
    }

    private val fallbackMasterModel by lazy {
        createTextModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, masterSystem)
    }

    private val storyEvalSchema = Schema.obj(
        properties = mapOf(
            "score" to Schema.integer(description = "Score between 10 and 100"),
            "title" to Schema.string(description = "Short 2-4 word praise title"),
            "feedback" to Schema.string(description = "Encouraging 1-2 sentence critique"),
            "bonusWord" to Schema.string(description = "One advanced vocabulary word inspired by the story")
        )
    )

    private fun createStoryModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = storyEvalSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryStoryModel by lazy { createStoryModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackStoryModel by lazy { createStoryModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    private val riddleSchema = Schema.obj(
        properties = mapOf(
            "answer" to Schema.string(description = "Single uppercase English word answer"),
            "clue" to Schema.string(description = "Clever riddle or mystery clue describing the word"),
            "hint" to Schema.string(description = "Short subtle hint without revealing the answer"),
            "options" to Schema.array(items = Schema.string(), description = "Exactly 4 uppercase single-word choices including the answer")
        )
    )

    private fun createRiddleModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = riddleSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryRiddleModel by lazy { createRiddleModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackRiddleModel by lazy { createRiddleModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_REGEX.containsMatchIn(message) ||
                TRANSIENT_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamMasterDuelTurn(
        historyTurns: List<Pair<String, String>>,
        userWord: String,
        difficulty: String,
        onChunk: (String) -> Unit
    ): Result<String> {
        return try {
            val reply = runWithFallback(primaryMasterModel, fallbackMasterModel) { model ->
                val history = historyTurns.flatMap { (userMsg, aiMsg) ->
                    listOf(
                        content("user") { text(userMsg) },
                        content("model") { text(aiMsg) }
                    )
                }
                val chat = model.startChat(history = history)
                val prompt = "Difficulty: $difficulty. Player played the word '$userWord'. " +
                    "Briefly judge its vocabulary punch (1 short sentence), then counter-play with a stronger word starting with the LAST letter of '$userWord' and give a crisp 1-sentence definition."
                val sb = StringBuilder()
                chat.sendMessageStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        sb.append(delta)
                        onChunk(sb.toString())
                    }
                }
                sb.toString()
            }
            if (reply.isBlank()) Result.failure(IllegalStateException("AI returned an empty response."))
            else Result.success(reply)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Master duel timed out", e)
            Result.failure(Exception("AI Master took too long to reply. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Master duel failed", e)
            Result.failure(e)
        }
    }

    suspend fun getSmartHint(
        gameTitle: String,
        targetHintContext: String
    ): Result<String> {
        return try {
            val reply = runWithFallback(primaryMasterModel, fallbackMasterModel) { model ->
                val sb = StringBuilder()
                val prompt = "In the word game '$gameTitle', give one clever, concise clue (max 18 words) to help the player without spelling out the exact answer. Context: $targetHintContext"
                model.generateContentStream(prompt).collect { chunk ->
                    chunk.text?.let { if (it.isNotEmpty()) sb.append(it) }
                }
                sb.toString()
            }
            if (reply.isBlank()) Result.failure(IllegalStateException("Empty hint received."))
            else Result.success(reply.trim())
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Hint generation timed out", e)
            Result.failure(Exception("Hint request timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Hint generation failed", e)
            Result.failure(e)
        }
    }

    suspend fun evaluateWordStory(
        requiredWords: List<String>,
        storyText: String
    ): Result<AiWordEvaluation> {
        return try {
            val rawJson = runWithFallback(primaryStoryModel, fallbackStoryModel) { model ->
                val sb = StringBuilder()
                val prompt = "Evaluate this mini-story written using target words [${requiredWords.joinToString(", ")}]. " +
                    "Story: \"$storyText\". Score creativity, grammar, and target-word usage from 10 to 100."
                model.generateContentStream(prompt).collect { chunk ->
                    sb.append(chunk.text.orEmpty())
                }
                sb.toString()
            }
            if (rawJson.isBlank()) return Result.failure(IllegalStateException("Model returned empty JSON."))
            val obj = JSONObject(rawJson)
            Result.success(
                AiWordEvaluation(
                    score = obj.optInt("score", 70).coerceIn(10, 100),
                    title = obj.optString("title", "Creative Spark"),
                    feedback = obj.optString("feedback", "Nice storytelling flow!"),
                    bonusWord = obj.optString("bonusWord", "ELOQUENT").uppercase()
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Story evaluation timed out", e)
            Result.failure(Exception("Story grading timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Story evaluation failed", e)
            Result.failure(e)
        }
    }

    suspend fun generateMysteryRiddle(difficulty: String, theme: String): Result<AiRiddleChallenge> {
        return try {
            val rawJson = runWithFallback(primaryRiddleModel, fallbackRiddleModel) { model ->
                val sb = StringBuilder()
                val prompt = "Create a fun original $difficulty-level word mystery riddle about '$theme'. " +
                    "Return a single uppercase word answer, a clever clue, a brief hint, and exactly 4 distinct uppercase single-word options containing the answer."
                model.generateContentStream(prompt).collect { chunk ->
                    sb.append(chunk.text.orEmpty())
                }
                sb.toString()
            }
            if (rawJson.isBlank()) return Result.failure(IllegalStateException("Model returned empty JSON."))
            val obj = JSONObject(rawJson)
            val answer = obj.getString("answer").trim().uppercase()
            val arr = obj.getJSONArray("options")
            val opts = (0 until arr.length()).map { arr.getString(it).trim().uppercase() }.distinct().toMutableList()
            if (answer !in opts) opts.add(0, answer)
            Result.success(
                AiRiddleChallenge(
                    answer = answer,
                    clue = obj.getString("clue"),
                    hint = obj.optString("hint", "Think carefully about the imagery."),
                    options = opts.take(4).shuffled()
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Riddle generation timed out", e)
            Result.failure(Exception("Puzzle generation timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Riddle generation failed", e)
            Result.failure(e)
        }
    }
}
