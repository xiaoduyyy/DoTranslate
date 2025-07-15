package com.example.dotranslate.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dotranslate.R
import com.example.dotranslate.adapter.TransHistoryRecyclerViewAdapter
import com.example.dotranslate.custom.FindBottomSheetFragment
import com.example.dotranslate.databinding.FragmentTransBinding
import com.example.dotranslate.viewModel.TransViewModel

class TransFragment : Fragment() {

    private lateinit var binding: FragmentTransBinding
    private lateinit var adapter: TransHistoryRecyclerViewAdapter

    private val viewModel: TransViewModel by viewModels()
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // 绑定DataBinding，绑定ViewModel和生命周期
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_trans, container, false)
        binding.transViewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
        initListener()
    }

    private fun initView() {
        // 初始化RecyclerView适配器，绑定数据
        adapter = TransHistoryRecyclerViewAdapter(viewModel.historyList.value ?: listOf())
        binding.rvTransHistory.adapter = adapter
        binding.rvTransHistory.layoutManager = LinearLayoutManager(requireContext())

        // 监听LiveData更新，刷新RecyclerView
        viewModel.historyList.observe(viewLifecycleOwner) { list ->
            adapter.updateData(list)
        }
        // 加载历史数据
        viewModel.loadHistoryRecyclerView()
    }

    private fun initListener() {
        binding.tvTransFind1.setOnClickListener {
            FindBottomSheetFragment().show(childFragmentManager, "FindBottomSheetFragment")
        }
    }
}
