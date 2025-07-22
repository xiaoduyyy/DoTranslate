package com.example.dotranslate.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.dotranslate.translate.model.HistoryEntity

@Dao
interface HistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: HistoryEntity)

    @Query("SELECT * FROM history ORDER BY timestamp DESC")
    fun getAllHistory(): LiveData<List<HistoryEntity>>

    @Query("DELETE FROM history")
    suspend fun clearAll()

    @Query("DELETE FROM history WHERE `query` = :query")
    suspend fun deleteByQuery(query: String)

    @Query("SELECT EXISTS(SELECT 1 FROM history WHERE `query` = :query)")
    suspend fun isQueryExists(query: String): Boolean

    @Query("SELECT * FROM history ORDER BY timestamp DESC")
    suspend fun getAllHistoryList(): List<HistoryEntity>

    @Query("SELECT `query` FROM history ORDER BY timestamp DESC")
    suspend fun getAllQueries(): List<String>

}
