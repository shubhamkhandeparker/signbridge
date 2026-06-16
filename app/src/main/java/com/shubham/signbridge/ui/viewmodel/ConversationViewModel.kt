package com.shubham.signbridge.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel

// One line in the conversation
data class ConversationMessage(
    val text: String,
    val fromSigner: Boolean   // true = signed (camera), false = spoken (voice)
)

class ConversationViewModel : ViewModel() {

    // The running conversation, observable by Compose
    val messages = mutableStateListOf<ConversationMessage>()

    // Call when a sign is recognized
    fun addSignedText(text: String) {
        if (text.isBlank()) return
        messages.add(ConversationMessage(text, fromSigner = true))
    }

    // Call when speech is recognized
    fun addSpokenText(text: String) {
        if (text.isBlank()) return
        messages.add(ConversationMessage(text, fromSigner = false))
    }

    fun clear() {
        messages.clear()
    }
}