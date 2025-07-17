package com.example.dotranslate.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL_FANYI = "https://fanyi-api.baidu.com/"
    private const val BASE_URL_YOUDAO = "https://dict.youdao.com/"
    private val retrofit1 = Retrofit.Builder()
        .baseUrl(BASE_URL_FANYI)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val retrofit2 = Retrofit.Builder()
        .baseUrl(BASE_URL_YOUDAO)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val voiceService: VoiceTranslateService =
        retrofit1.create(VoiceTranslateService::class.java)

    val api: BaiduTranslateApi =
        retrofit1.create(BaiduTranslateApi::class.java)

    val youdaoApi: YoudaoSuggestApi =
        retrofit2.create(YoudaoSuggestApi::class.java)

}
