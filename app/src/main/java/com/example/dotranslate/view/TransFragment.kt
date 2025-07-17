package com.example.dotranslate.view

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupWindow
import android.widget.TextView
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dotranslate.R
import com.example.dotranslate.adapter.TransHistoryRecyclerViewAdapter
import com.example.dotranslate.custom.FindBottomSheetFragment
import com.example.dotranslate.databinding.FragmentTransBinding
import com.example.dotranslate.model.response.HistoryEntity
import com.example.dotranslate.utils.AnimationUtils
import com.example.dotranslate.viewModel.TransViewModel
import kotlinx.coroutines.launch

class TransFragment : Fragment() {
    private val TAG = "TransFragment"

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
        viewModel.observeHistory(this.requireContext())
    }

    private fun initListener() {
        binding.cvFind.setOnClickListener {
            FindBottomSheetFragment().show(childFragmentManager, "FindBottomSheetFragment")
        }

        binding.ivTransFind1.setOnClickListener {
            VoiceRecordFragment().show(childFragmentManager, "FindBottomSheetFragment")
        }
        adapter.setOnItemClickListener(object :
            TransHistoryRecyclerViewAdapter.OnItemClickListener {
            override fun onItemClick(item: HistoryEntity) {
                val fragment = FindBottomSheetFragment.newInstance(item.query)
                fragment.show(childFragmentManager, "FindBottomSheetFragment")
            }

            override fun onItemLongClick(item: HistoryEntity, anchorView: View) {

                val popupView =
                    LayoutInflater.from(requireContext()).inflate(R.layout.popup_menu_custom, null)
                val popupWindow = PopupWindow(
                    popupView,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    true
                )

                popupWindow.elevation = 10f
                popupWindow.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                popupWindow.isOutsideTouchable = true

                //弹出位置设置
                val location = IntArray(2)
                anchorView.getLocationOnScreen(location)
                val anchorX = location[0]
                val anchorY = location[1]
                popupWindow.showAtLocation(
                    anchorView,
                    0,
                    anchorX + anchorView.width - 160,
                    anchorY - 80
                )

                AnimationUtils.applyPopupEnterAnimation(popupWindow.contentView)

                // 点击事件
                popupView.findViewById<TextView>(R.id.tv_delete).setOnClickListener {
                    lifecycleScope.launch {
                        viewModel.deleteHistory(requireContext(), item)
                        Toast.makeText(requireContext(), "删除成功", Toast.LENGTH_SHORT).show()
                    }
                    popupWindow.dismiss()
                }

            }
        })
    }
}
