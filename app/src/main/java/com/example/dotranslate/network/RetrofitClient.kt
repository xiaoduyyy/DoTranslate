package com.example.dotranslate.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "https://fanyi-api.baidu.com/"

    val api: BaiduTranslateApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())  // 自动解析JSON
            .build()
            .create(BaiduTranslateApi::class.java)
    }

    val suggestApi: SuggestApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://suggestion.baidu.com/")
            .build()
            .create(SuggestApi::class.java)
    }

}
