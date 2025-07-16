package com.example.dotranslate.network

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Query

interface SuggestApi {
    @GET("su")
    suspend fun getSuggestions(
        @Query("wd") keyword: String,
        @Query("cb") callback: String = "cb"
    ): ResponseBody
}
