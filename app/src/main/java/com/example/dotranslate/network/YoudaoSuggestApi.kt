package com.example.dotranslate.network

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Query

interface YoudaoSuggestApi {
    @GET("suggest")
    suspend fun getSuggestions(
        @Query("q") keyword: String,
        @Query("type") type: String = "DESKTOP",
        @Query("num") num: Int = 5,
        @Query("le") le: String = "eng"
    ): ResponseBody
}
