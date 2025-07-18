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

import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.example.dotranslate.viewModel.FindViewModel

class FindBottomSheetFragment : BottomSheetDialogFragment() {
    private val TAG = "FindBottomSheetFragment"
    private lateinit var binding: FragmentFindBinding
    private var intent = Intent()
    private lateinit var adapter: SuggestionAdapter

    private val viewModel: FindViewModel by viewModels()

    override fun onStart() {
        super.onStart()
        dialog?.let { dialog ->
            val bottomSheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.let {
                val behavior = BottomSheetBehavior.from(it)
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
                behavior.peekHeight = resources.displayMetrics.heightPixels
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
        observeViewModel()
    }

    companion object {
        fun newInstance(text: String): FindBottomSheetFragment {
            val fragment = FindBottomSheetFragment()
            val bundle = Bundle()
            bundle.putString("text_key", text)
            fragment.arguments = bundle
            return fragment
        }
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
            val targetLang = "auto"
            if (textToTranslate.isEmpty()) {
                Toast.makeText(requireContext(), "请输入要翻译的文本", Toast.LENGTH_SHORT).show()
            } else {
                viewModel.translateText(textToTranslate, targetLang)
            }
        }

        binding.etTransFind.requestFocus()

        binding.etTransFind.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.requestSuggestions(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {
                if (s.isNullOrBlank()) adapter.updateData(emptyList())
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

    private fun observeViewModel() {
        viewModel.suggestions.observe(viewLifecycleOwner) { list ->
            adapter.updateData(list)
        }
        viewModel.translateResult.observe(viewLifecycleOwner) { (query, result) ->
            intent.putExtra("result", result)
            intent.putExtra("query", query)
            startActivity(intent)
            Log.d(TAG, "translateText: $query : $result")
        }
        viewModel.errorMsg.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
