package com.example.dotranslate.network

import com.example.dotranslate.translate.model.VoiceRequest
import com.example.dotranslate.translate.model.VoiceResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface VoiceTranslateService {
    @POST("api/trans/v2/voicetrans")
    fun translateVoice(
        @Header("X-Appid") appId: String,
        @Header("X-Timestamp") timestamp: String,
        @Header("X-Sign") sign: String,
        @Body body: VoiceRequest
    ): Call<VoiceResponse>

}
