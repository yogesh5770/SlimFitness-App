package com.slimfitness.app

data class ChatMessage(
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isAdmin: Boolean = false,
    val type: String = "TEXT", // TEXT, IMAGE, VIDEO
    val mediaUrl: String? = null,
    val mediaThumbnail: String? = null
)
