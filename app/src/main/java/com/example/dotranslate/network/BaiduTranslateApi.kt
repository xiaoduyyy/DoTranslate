package com.example.dotranslate.network

import com.example.dotranslate.model.TransApiResponse
import com.example.dotranslate.repository.TranslateRepository
import retrofit2.http.Field
import retrofit2.http.POST
import retrofit2.http.FormUrlEncoded as FormUrlEncoded1

interface BaiduTranslateApi {
    @FormUrlEncoded1
    @POST("api/trans/vip/translate")
    suspend fun translate(
        @Field("q") q: String,
        @Field("from") from: String = "auto",
        @Field("to") to: String,
        @Field("appid") appid: String,
        @Field("salt") salt: String,
        @Field("sign") sign: String
    ): TransApiResponse
}

