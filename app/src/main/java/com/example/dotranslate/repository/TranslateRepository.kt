package com.example.dotranslate.repository

import com.example.dotranslate.model.TransApiResponse
import com.example.dotranslate.network.BaiduTranslateApi
import com.example.dotranslate.utils.Md5Util

class TranslateRepository(private val api: BaiduTranslateApi, private val appid: String, private val appkey: String) {

    suspend fun translateText(query: String, targetLang: String): TransApiResponse {
        val salt = System.currentTimeMillis().toString()  // 生成随机数
        val signStr = appid + query + salt + appkey        // 拼接字符串
        val sign = Md5Util.md5(signStr)                    // 生成md5签名

        return api.translate(
            q = query,
            from = "auto",
            to = targetLang,
            appid = appid,
            salt = salt,
            sign = sign
        )
    }

}
