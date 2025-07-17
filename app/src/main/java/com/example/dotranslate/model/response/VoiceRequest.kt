package com.example.dotranslate.model.response

data class VoiceRequest(
    val from: String,
    val to: String,
    val format: String,
    val voice: String
)