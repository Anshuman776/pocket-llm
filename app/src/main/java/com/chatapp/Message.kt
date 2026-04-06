package com.chatapp

enum class MessageType { USER, BOT }

data class Message(
    val text: String,
    val type: MessageType,
    val timestamp: Long = System.currentTimeMillis(),
    val isTyping: Boolean = false
)
