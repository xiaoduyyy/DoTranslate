package com.example.dotranslate.viewModel

import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dotranslate.model.AppDatabase
import com.example.dotranslate.model.HistoryEntity
import com.example.dotranslate.model.TransModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class TransViewModel : ViewModel() {

    private val transModel = TransModel()
    private val _historyList = MutableLiveData<List<HistoryEntity>>()
    val historyList: LiveData<List<HistoryEntity>> get() = _historyList

    fun observeHistory(context: Context) {
        transModel.getHistoryList(context).observeForever {
            _historyList.postValue(it)
        }
    }

    suspend fun deleteHistory(context: Context, history: HistoryEntity) {
        transModel.deleteHistory(context, history)
    }
}