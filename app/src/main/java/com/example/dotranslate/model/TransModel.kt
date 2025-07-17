package com.example.dotranslate.model

import android.content.Context
import androidx.lifecycle.LiveData
import com.example.dotranslate.model.response.HistoryEntity

class TransModel {
    fun getHistoryList(context: Context): LiveData<List<HistoryEntity>> {
        return AppDatabase.getInstance(context).historyDao().getAllHistory()
    }

    suspend fun deleteHistory(context: Context, history: HistoryEntity) {
        AppDatabase.getInstance(context).historyDao().deleteByQuery(history.query)
    }
}

