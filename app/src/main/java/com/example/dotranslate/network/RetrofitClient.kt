package com.example.dotranslate.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "https://fanyi-api.baidu.com/"
    val suggestApi: SuggestApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://suggestion.baidu.com/")
            .build()
            .create(SuggestApi::class.java)
    }

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val voiceService: VoiceTranslateService =
        retrofit.create(VoiceTranslateService::class.java)

    val api: BaiduTranslateApi =
        retrofit.create(BaiduTranslateApi::class.java)

}
