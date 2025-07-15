package com.example.dotranslate.custom

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import com.example.dotranslate.R
import com.example.dotranslate.databinding.FragmentFindBinding
import com.example.dotranslate.network.RetrofitClient
import com.example.dotranslate.utils.Md5Util.md5
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch
import kotlin.random.Random

class FindBottomSheetFragment : BottomSheetDialogFragment() {

    private lateinit var binding: FragmentFindBinding
    override fun onStart() {
        super.onStart()
        dialog?.let { dialog ->
            val bottomSheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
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

        initView()
        initListener()
    }

    private fun initView() {

    }

    private fun initListener() {
        binding.ivTransFind2.setOnClickListener {
            val textToTranslate = binding.etTransFind.text.toString()
            val targetLang = "en" // 或根据需求选择语言
            translateText(textToTranslate, targetLang)
        }
    }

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
                    Toast.makeText(context, "翻译结果: $result", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "翻译失败: ${response.error_msg}", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "请求异常: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
