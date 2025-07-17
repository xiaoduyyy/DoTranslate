package com.example.dotranslate.view

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dotranslate.R
import com.example.dotranslate.adapter.SuggestionAdapter
import com.example.dotranslate.databinding.FragmentFindBinding
import com.example.dotranslate.network.RetrofitClient
import com.example.dotranslate.utils.Md5Util.md5
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import kotlin.random.Random

class FindBottomSheetFragment : BottomSheetDialogFragment() {
    private val TAG = "FindBottomSheetFragment"

    private lateinit var binding: FragmentFindBinding
    private var intent = Intent()
    private lateinit var adapter: SuggestionAdapter

    companion object {
        fun newInstance(text: String): FindBottomSheetFragment {
            val fragment = FindBottomSheetFragment()
            val bundle = Bundle()
            bundle.putString("text_key", text)
            fragment.arguments = bundle
            return fragment
        }
    }


    override fun onStart() {
        super.onStart()
        dialog?.let { dialog ->
            val bottomSheet =
                dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.let {
                val behavior = BottomSheetBehavior.from(it)
                // 设置展开
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
                // 设置最大高度为屏幕高度
                behavior.peekHeight = resources.displayMetrics.heightPixels
                // 可选：设置跳过折叠状态
                behavior.skipCollapsed = true
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_find, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val text = arguments?.getString("text_key") ?: ""
        binding.etTransFind.setText(text)
        initView()
        initListener()
    }

    private fun initView() {
        intent = Intent(requireContext(), FindDetailsActivity::class.java)
        adapter = SuggestionAdapter(emptyList())
        binding.rvFindSuggest.layoutManager = LinearLayoutManager(requireContext())
        binding.rvFindSuggest.adapter = adapter

    }

    private fun initListener() {
        binding.ivTransFind2.setOnClickListener {
            val textToTranslate = binding.etTransFind.text.toString()
            val targetLang = "auto" // 或根据需求选择语言
            if (textToTranslate.isEmpty()) {
                Toast.makeText(requireContext(), "请输入要翻译的文本", Toast.LENGTH_SHORT).show()
            } else {
                translateText(textToTranslate, targetLang)
            }
        }
        binding.etTransFind.requestFocus()

        binding.etTransFind.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val keyword = s.toString()
                if (keyword.isNotBlank()) {
                    lifecycleScope.launch {
                        try {
                            val response = RetrofitClient.youdaoApi.getSuggestions(keyword).string()
                            val list = parseXmlSuggestions(response)
                            getAllTranslate(list)
                            Log.d(TAG, "联想词接口返回：$response")
                        } catch (e: Exception) {
                            Log.e(TAG, "联想词请求失败: ${e.message}")
                        }
                    }
                }
            }
            override fun afterTextChanged(s: Editable?) {
                if (s.isNullOrBlank()) {
                    adapter.updateData(emptyList())
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        })

        adapter.setOnItemClickListener(object : SuggestionAdapter.OnItemClickListener {
            override fun onItemClick(item: Pair<String, String>) {
                intent.putExtra("result", item.first)
                intent.putExtra("query", item.second)
                startActivity(intent)
            }
        })
    }

    //翻译申请与结果打印
    private fun translateText(query: String, toLang: String) {
        val appId = "20250714002406297"
        val appKey = "o3R9wRGNUAhphOAu_A5J"
        val salt = Random.nextInt(10000).toString()
        val sign = md5(appId + query + salt + appKey)

        lifecycleScope.launch {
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
                    intent.putExtra("result", result)
                    intent.putExtra("query", query)
                    startActivity(intent)
                    Log.d(TAG, "translateText: " + query + ":" + result)
                } else {
                    Log.d(TAG, "翻译失败: ${response.error_msg}")
                }
            } catch (e: Exception) {
                Log.d(TAG, "请求异常: ${e.message}")
            }
        }
    }

    //联想词处理
    fun parseSuggestion(response: String): List<String> {
        val start = response.indexOf('[')
        val end = response.lastIndexOf(']')
        if (start == -1 || end == -1) return emptyList()

        val json = response.substring(start, end + 1)
        return try {
            val array = org.json.JSONArray(json)
            List(array.length()) { array.getString(it) }
        } catch (e: Exception) {
            emptyList()
        }
    }
    fun parseXmlSuggestions(xml: String): List<String> {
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
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return suggestions
    }

    //获取所有的翻译
    suspend fun getAllTranslate(list: List<String>) {
        val query = list.joinToString(separator = "\n")
        val appId = "20250714002406297"
        val appKey = "o3R9wRGNUAhphOAu_A5J"
        val salt = Random.nextInt(10000).toString()
        val sign = md5(appId + query + salt + appKey)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.translate(
                    q = query,
                    to = "auto",
                    appid = appId,
                    salt = salt,
                    sign = sign
                )

                val result = response.trans_result?.firstOrNull()?.dst
                if (!result.isNullOrEmpty()) {
                    val translations = response.trans_result?.map { it.dst } ?: emptyList()
                    adapter.updateData(translations.zip(list))
                    Log.d(TAG, "translateText: " + query + ":" + result)
                } else {
                    Log.d(TAG, "翻译失败: ${response.error_msg}")
                }
            } catch (e: Exception) {
                Log.d(TAG, "请求异常: ${e.message}")
            }
        }
    }


}
