package com.example.dotranslate.translate.model

data class VoiceResponse(
    val code: Int,
    val msg: String,
    val data: VoiceData?
)