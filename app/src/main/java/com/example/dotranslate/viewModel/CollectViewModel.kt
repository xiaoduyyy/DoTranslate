package com.example.dotranslate.viewModel

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.dotranslate.model.TransModel
import com.example.dotranslate.model.response.CollectItem
import com.example.dotranslate.model.response.HistoryEntity
import com.example.dotranslate.utils.SPUtil

class CollectViewModel : ViewModel() {
    private val TAG = "CollectViewModel"

    private val _collectList = MutableLiveData<List<CollectItem>>()
    val collectList: LiveData<List<CollectItem>> get() = _collectList

    fun loadCollects(context: Context) {
        val prefs = SPUtil.getAll(context)
        val collectItems = prefs.filterKeys { it.startsWith("collect_") }
            .map { (_, value) ->
                val query = value.toString().split(":")
                CollectItem(query = query[0], result = query[1])
            }
        Log.d(TAG, "loadCollects: " + collectItems)
        _collectList.postValue(collectItems)
    }
}
