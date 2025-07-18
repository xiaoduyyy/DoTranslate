package com.example.dotranslate.viewModel

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.dotranslate.model.TransModel
import com.example.dotranslate.model.response.CollectItem
import com.example.dotranslate.model.response.HistoryEntity
import com.example.dotranslate.utils.SPUtil

class CollectViewModel : ViewModel() {
    private val _collectList = MutableLiveData<List<CollectItem>>(emptyList())
    val collectList: LiveData<List<CollectItem>> get() = _collectList

    private lateinit var sharedPref: SharedPreferences
    private lateinit var listener: SharedPreferences.OnSharedPreferenceChangeListener

    fun init(context: Context) {
        sharedPref = context.getSharedPreferences("my_pref", Context.MODE_PRIVATE)

        updateList()

        listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key != null && key.startsWith("collect_")) {
                updateList()
            }
        }
        sharedPref.registerOnSharedPreferenceChangeListener(listener)
    }

    fun release() {
        if (::sharedPref.isInitialized && ::listener.isInitialized) {
            sharedPref.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    private fun updateList() {
        val all = sharedPref.all
        val list = all.filterKeys { it.startsWith("collect_") }
            .map { (_, value) ->
                val query = value.toString().split(":")
                CollectItem(query = query[0], result = query[1])
            }
        _collectList.postValue(list)
    }
}


