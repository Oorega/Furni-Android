package com.example.furni.ui.chat

import com.example.furni.data.entity.Product

data class ChatMessage(
    val id: Long,
    val formUser: Boolean,
    val text: String,
    val products: List<Product> = emptyList(),
    val isError: Boolean = false
)

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false
)
