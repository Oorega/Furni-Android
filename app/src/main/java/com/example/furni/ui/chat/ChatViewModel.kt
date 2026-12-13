package com.example.furni.ui.chat

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.furni.ai.CartTools
import com.example.furni.ai.GeminiService
import com.example.furni.data.database.FurniDatabase
import com.example.furni.data.entity.Product
import com.example.furni.ui.cart.CartViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val db = FurniDatabase.getInstance(application)

    private var service: GeminiService? = null
    private var nextId = 1L

    private val _uiState = MutableStateFlow(ChatUiState(messages = listOf(welcomeMessage())))
    val uiState: StateFlow<ChatUiState> = _uiState

    fun connectCart(cartViewModel: CartViewModel) {
        if (service == null) {
            val app = getApplication<Application>()
            service = GeminiService(app, CartTools(app, cartViewModel))
        }
    }

    fun sendMessage(text: String) {
        val message = text.trim()
        val gemini = service ?: return
        if (message.isEmpty() || _uiState.value.isLoading) return

        addMessage(fromUser = true, text = message)
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            val reply = gemini.getResponse(message)

            if (looksLikeError(reply)) {
                Log.e(TAG, "Gemini error: $reply")
                addMessage(
                    fromUser = false,
                    text = "Sorry, I couldn't reach the assistant right now. " +
                            "Please check your connection and try again.",
                    isError = true
                )
            } else {
                val products = loadRecommended(gemini.lastProductsIds, reply)
                addMessage(
                    fromUser = false,
                    text = cleanMarkdown(reply),
                    products = products
                )
            }

            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun newChat() {
        if (_uiState.value.isLoading) return
        service?.resetConversation()
        _uiState.value = ChatUiState(messages = listOf(welcomeMessage()))
    }

    // Cards for the products Gemini actually talked about
    private suspend fun loadRecommended(ids: List<Long>, reply: String): List<Product> {
        if (ids.isEmpty()) return emptyList()

        val found = ids.mapNotNull { db.productDao().getProductById(it) }
        val mentioned = found.filter { reply.contains(it.name, ignoreCase = true) }

        return mentioned.ifEmpty() { found }.take(MAX_CARDS)
    }

    private fun addMessage(
        fromUser: Boolean,
        text: String,
        products: List<Product> = emptyList(),
        isError: Boolean = false
    ) {
        val message = ChatMessage(nextId++, fromUser, text, products, isError)
        _uiState.update { it.copy(messages = it.messages + message) }
    }

    private fun welcomeMessage() = ChatMessage(
        id = 0L,
        formUser = false,
        text = "Hi! I'm Furni, your furniture assistant. Tell me what you're looking " +
                "for, your budget, or the style you like, and I'll find options for you."
    )

    private fun cleanMarkdown(text: String): String =
        text.replace("**", "")
            .replace(Regex("(?m)^\\s*[*-]\\s+"), "• ")
            .trim()

    private fun looksLikeError(reply: String): Boolean =
        reply.startsWith("Error:") ||
                reply.startsWith("API error") ||
                reply.startsWith("Network error") ||
                reply.startsWith("Empty response") ||
                reply.startsWith("No response") ||
                reply.startsWith("Gemini returned no") ||
                reply.startsWith("Gemini exceeded") ||
                reply.startsWith("Missing interaction") ||
                reply.startsWith("Invalid function")

    companion object {
        private const val TAG = "ChatViewModel"
        private const val MAX_CARDS = 5
    }
}