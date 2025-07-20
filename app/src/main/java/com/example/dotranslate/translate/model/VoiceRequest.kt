package com.example.dotranslate.translate.model

data class VoiceRequest(
    val from: String,
    val to: String,
    val format: String,
    val voice: String
)