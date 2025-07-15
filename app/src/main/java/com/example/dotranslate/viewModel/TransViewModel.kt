package com.example.dotranslate.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

import com.example.dotranslate.model.TransHistory


class TransViewModel : ViewModel() {

    private val TAG = "TransViewModel"
    private val _historyList = MutableLiveData<List<TransHistory>>()
    val historyList: LiveData<List<TransHistory>> get() = _historyList

    // 加载数据
    fun loadHistoryRecyclerView() {
        _historyList.value = listOf(
            TransHistory("hello", "你好"),
            TransHistory("world", "世界"),
            TransHistory("hello", "你好"),
            TransHistory("world", "世界"),
            TransHistory("hello", "你好"),
            TransHistory("world", "世界"),
            TransHistory("hello", "你好"),
            TransHistory("world", "世界"),
            TransHistory("hello", "你好"),
            TransHistory("world", "世界"),
            TransHistory("hello", "你好"),
            TransHistory("world", "世界"),
            TransHistory("hello", "你好"),
            TransHistory("world", "世界"),
        )
    }
}
