package com.example.dotranslate.model.response

data class VoiceResponse(
    val code: Int,
    val msg: String,
    val data: VoiceData?
)