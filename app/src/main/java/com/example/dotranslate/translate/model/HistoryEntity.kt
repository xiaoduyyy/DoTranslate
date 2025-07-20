package com.example.dotranslate.translate.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val query: String,
    val result: String,
    val timestamp: Long = System.currentTimeMillis()
)
