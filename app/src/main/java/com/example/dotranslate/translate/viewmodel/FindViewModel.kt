package com.example.dotranslate.translate.viewmodel

import androidx.lifecycle.*
import com.example.dotranslate.network.RetrofitClient
import com.example.dotranslate.utils.Md5Util.md5
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import kotlin.random.Random

class FindViewModel : ViewModel() {

    private val appId = "20250714002406297"
    private val appKey = "o3R9wRGNUAhphOAu_A5J"

    var targetLang: String = "auto"
        set(value) {
            field = value
        }


    private val _suggestions = MutableLiveData<List<Pair<String, String>>>()
    val suggestions: LiveData<List<Pair<String, String>>> = _suggestions

    private val _translateResult = MutableLiveData<Pair<String, String>>()
    val translateResult: LiveData<Pair<String, String>> = _translateResult

    private val _errorMsg = MutableLiveData<String?>()
    val errorMsg: LiveData<String?> = _errorMsg
    // 请求联想词并翻译
    fun requestSuggestions(keyword: String) {
        if (keyword.isBlank()) {
            _suggestions.value = emptyList()
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.youdaoApi.getSuggestions(keyword).string()
                val list = parseXmlSuggestions(response)
                getAllTranslate(list)
            } catch (e: Exception) {
                _errorMsg.postValue("联想词请求失败: ${e.message}")
            }
        }
    }

    // 解析XML联想词
    private fun parseXmlSuggestions(xml: String): List<String> {
        val suggestions = mutableListOf<String>()
        try {
            val factory = XmlPullParserFactory.newInstance()
            val parser = factory.newPullParser()
            parser.setInput(xml.reader())

            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG && parser.name == "title") {
                    parser.next()  // 移动到 CDATA 内容
                    suggestions.add(parser.text.trim())
                }
                eventType = parser.next()
            }
        } catch (_: Exception) {}
        return suggestions
    }

    // 翻译所有联想词，更新建议列表
    private suspend fun getAllTranslate(list: List<String>) {
        if (list.isEmpty()) {
            _suggestions.postValue(emptyList())
            return
        }
        val query = list.joinToString(separator = "\n")
        val salt = Random.nextInt(10000).toString()
        val sign = md5(appId + query + salt + appKey)

        try {
            val response = RetrofitClient.api.translate(
                q = query,
                to = targetLang,
                appid = appId,
                salt = salt,
                sign = sign
            )
            val translations = response.trans_result?.map { it.dst } ?: emptyList()
            val pairs = translations.zip(list)
            _suggestions.postValue(pairs)
        } catch (e: Exception) {
            _errorMsg.postValue("翻译失败: ${e.message}")
        }
    }

    // 单次翻译请求
    fun translateText(query: String, toLang: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val salt = Random.nextInt(10000).toString()
            val sign = md5(appId + query + salt + appKey)
            try {
                val response = RetrofitClient.api.translate(
                    q = query,
                    to = toLang,
                    appid = appId,
                    salt = salt,
                    sign = sign
                )
                val result = response.trans_result?.firstOrNull()?.dst
                if (!result.isNullOrEmpty()) {
                    _translateResult.postValue(query to result)
                } else {
                    _errorMsg.postValue("翻译失败: ${response.error_msg}")
                }
            } catch (e: Exception) {
                _errorMsg.postValue("请求异常: ${e.message}")
            }
        }
    }
}
