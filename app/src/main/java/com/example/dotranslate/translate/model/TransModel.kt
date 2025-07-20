package com.example.dotranslate.translate.model

import android.content.Context
import androidx.lifecycle.LiveData

class TransModel {
    fun getHistoryList(context: Context): LiveData<List<HistoryEntity>> {
        return AppDatabase.getInstance(context).historyDao().getAllHistory()
    }

    suspend fun deleteHistory(context: Context, history: HistoryEntity) {
        AppDatabase.getInstance(context).historyDao().deleteByQuery(history.query)
    }
}

