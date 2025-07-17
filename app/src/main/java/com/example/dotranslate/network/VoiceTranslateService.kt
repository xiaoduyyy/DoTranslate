package com.example.dotranslate.network

import com.example.dotranslate.model.response.VoiceRequest
import com.example.dotranslate.model.response.VoiceResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface VoiceTranslateService {
    @POST("api/trans/v2/voicetrans")
    fun translateVoice(
        @Body body: VoiceRequest,
        @Header("Content-Type") contentType: String = "application/json",
        @Header("X-Appid") appId: String,
        @Header("X-Timestamp") timestamp: String,
        @Header("X-Sign") sign: String
    ): Call<VoiceResponse>
}
