package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiAssistantRepository
import com.example.data.ai.AiMode
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "AiAssistantVM"

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val modeLabel: String = "",
    val isAiGenerated: Boolean = !isUser
)

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val partialText: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

class AiAssistantViewModel(
    private val aiRepository: AiAssistantRepository = AiAssistantRepository()
) : ViewModel() {

    private val _selectedMode = MutableStateFlow(AiMode.GENERAL_QA)
    val selectedMode: StateFlow<AiMode> = _selectedMode.asStateFlow()

    private val _messages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val messages: StateFlow<List<AiChatMessage>> = _messages.asStateFlow()

    private val _uiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val uiState: StateFlow<AiUiState> = _uiState.asStateFlow()

    private val conversationHistory = mutableListOf<Content>()

    fun selectMode(mode: AiMode) {
        _selectedMode.value = mode
    }

    fun clearConversation() {
        conversationHistory.clear()
        _messages.value = emptyList()
        _uiState.value = AiUiState.Idle
    }

    fun sendPrompt(userText: String, targetLanguageName: String) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty()) return
        val mode = _selectedMode.value

        val userMsg = AiChatMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = trimmed,
            modeLabel = mode.title,
            isAiGenerated = false
        )
        _messages.value = _messages.value + userMsg
        _uiState.value = AiUiState.Loading

        viewModelScope.launch {
            try {
                val reply = aiRepository.streamReply(
                    history = conversationHistory.toList(),
                    userPrompt = trimmed,
                    targetLanguageName = targetLanguageName,
                    mode = mode,
                    onChunk = { partial ->
                        _uiState.value = AiUiState.Streaming(partial)
                    }
                )
                if (reply.isNotBlank()) {
                    conversationHistory.add(content("user") { text(trimmed) })
                    conversationHistory.add(content("model") { text(reply) })
                    // Keep history bounded so token budgets stay crisp
                    if (conversationHistory.size > 16) {
                        conversationHistory.removeAt(0)
                        conversationHistory.removeAt(0)
                    }
                    _messages.value = _messages.value + AiChatMessage(
                        id = "a_${System.currentTimeMillis()}",
                        isUser = false,
                        text = reply,
                        modeLabel = mode.title,
                        isAiGenerated = true
                    )
                    _uiState.value = AiUiState.Idle
                } else {
                    _uiState.value = AiUiState.Error("The AI assistant returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI generation timed out", e)
                _uiState.value = AiUiState.Error("Request timed out. Check your internet connection and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI generation failed", e)
                _uiState.value = AiUiState.Error(e.localizedMessage ?: "AI service unavailable right now. Please try again.")
            }
        }
    }
}
