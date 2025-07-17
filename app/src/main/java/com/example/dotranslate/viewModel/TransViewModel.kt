package com.example.dotranslate.viewModel

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.dotranslate.model.response.HistoryEntity
import com.example.dotranslate.model.TransModel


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