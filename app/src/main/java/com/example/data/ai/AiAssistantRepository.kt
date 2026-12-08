package com.example.data.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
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

private const val TAG = "ViksitBharatAI"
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
    "deadline exceeded"
)

enum class AiMode(val title: String, val subtitle: String, val promptPrefix: String) {
    GENERAL_QA(
        "Explain & Explore",
        "Clear, factual explanations of complex 2047 subjects",
        "Explain the following Viksit Bharat 2047 topic clearly, neutrally, and concisely with verified context, official policy references, and practical citizen takeaways:"
    ),
    TOPIC_BRIEF(
        "Generate Topic Brief",
        "Generate structured GD points, facts & questions",
        "Generate a balanced Viksit Bharat 2047 Group Discussion brief with background, present situation, arguments in favour, counterarguments, practical solutions, and 5 probing GD questions for:"
    ),
    SPEECH_WRITER(
        "Speech Prep",
        "Prepare 1, 2, 3, or 5-minute speeches",
        "Write a well-structured, inspiring, politically neutral, evidence-based speech suitable for an educational Viksit Bharat 2047 group discussion or debate on:"
    ),
    DEBATE_BALANCE(
        "For & Against",
        "Balanced supporting & counter arguments",
        "Present balanced, respectful Arguments in Favour, Counterarguments/Trade-offs, and a Constructive Synthesis for the debate motion:"
    ),
    SIMULATED_GD(
        "Simulated GD",
        "Practice live multi-participant GD with AI",
        "Act as a neutral GD Moderator and two constructive co-participants (Aarav and Meera) discussing Viksit Bharat 2047. Respond respectfully to the user's point, add one new factual angle, and ask one sharp follow-up question:"
    ),
    EVALUATE_RESPONSE(
        "Evaluate Practice",
        "Score & improve your practice GD response",
        "Evaluate the user's practice Group Discussion response fairly across Subject Knowledge, Logic, Communication, Balance, and Constructive Solutions. Give a score out of 100 and 3 specific improvement tips:"
    ),
    TRANSLATE_SUMMARY(
        "Translate / Summarize",
        "Translate into Indian languages or summarize notes",
        "Translate or summarize the following Viksit Bharat 2047 discussion material accurately in the requested language while preserving factual neutrality and native script clarity:"
    ),
    IDEA_GENERATOR(
        "Development Proposal",
        "Generate structured 2047 innovation proposals",
        "Draft a realistic, structured Viksit Bharat 2047 development proposal covering Problem, Innovative Solution, Implementation Methodology, Estimated Resources, Expected Benefits, Social/Environmental Impact, and Timeline for:"
    )
}

class AiAssistantRepository {

    private val sharedSystemInstruction = content {
        text(
            """
            You are the AI Discussion Assistant for 'Viksit Bharat 2047 – Vision & Dialogue', an independent educational and civic dialogue application.
            Mandatory Principles:
            1. Remain strictly factual, constructive, politically neutral, and respectful of diverse regional and economic viewpoints across India.
            2. Never fabricate statistics, fake citations, or unverified numbers. Clearly distinguish verified achievements from announced policy targets, projections, or proposed ideas.
            3. Prioritize reliable official references (NITI Aayog, PIB, MoSPI, Economic Survey, Union Budget, RBI, India.gov.in, UN, World Bank).
            4. Never claim official Government of India endorsement or affiliation.
            5. Respond clearly in the user's preferred Indian language when requested, using clean Unicode native script.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = sharedSystemInstruction
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen requires ThinkingLevel.LOW (never MINIMAL)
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
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun streamReply(
        history: List<Content>,
        userPrompt: String,
        targetLanguageName: String,
        mode: AiMode,
        onChunk: (String) -> Unit
    ): String {
        val fullPrompt = buildString {
            append(mode.promptPrefix)
            append("\nPreferred Response Language: ")
            append(targetLanguageName)
            append("\n\nUser Request:\n")
            append(userPrompt)
        }
        return runWithFallback { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(fullPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun generateOneShot(
        prompt: String,
        targetLanguageName: String,
        onChunk: (String) -> Unit
    ): String {
        val fullPrompt = "Respond in $targetLanguageName using clean Unicode script.\n\n$prompt"
        return runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(fullPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }
}
