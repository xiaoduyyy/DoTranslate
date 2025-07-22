package com.example.dotranslate.utils

import android.content.Context
import android.content.SharedPreferences
import kotlin.math.floor
import kotlin.math.roundToInt

object StudyTimeManager {
    private const val PREFS_NAME = "StudyPrefs"
    private const val KEY_TOTAL_MINUTES = "total_minutes"
    private const val KEY_START_TIME = "start_time"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // 开始学习时调用
    fun startStudy(context: Context) {
        val prefs = getPrefs(context)
        val editor = prefs.edit()
        editor.putLong(KEY_START_TIME, System.currentTimeMillis())
        editor.apply()
    }

    // 停止学习时调用，自动累加分钟数
    fun stopStudy(context: Context) {
        val prefs = getPrefs(context)
        val startTime = prefs.getLong(KEY_START_TIME, 0L)
        if (startTime > 0L) {
            val now = System.currentTimeMillis()
            val minutes = ((now - startTime) / 1000.0 / 60).roundToInt() // 四舍五入
            val total = prefs.getInt(KEY_TOTAL_MINUTES, 0)
            prefs.edit()
                .putInt(KEY_TOTAL_MINUTES, total + minutes)
                .remove(KEY_START_TIME)
                .apply()

        }
    }

    // 获取累计学习分钟数
    fun getTotalMinutes(context: Context): Int {
        return getPrefs(context).getInt(KEY_TOTAL_MINUTES, 0)
    }
}