package com.example.dotranslate.personal.viewmodel

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import com.example.dotranslate.R
import com.example.dotranslate.personal.model.SettingItem

class PersonViewModel : ViewModel() {
    private lateinit var sharedPref: SharedPreferences

    fun init(context: Context) {
        sharedPref = context.getSharedPreferences("my_pref", Context.MODE_PRIVATE)
    }

    fun getSettingList(): List<SettingItem> {
        return listOf(
            SettingItem("历史查询", R.drawable.ic_history_find),
            SettingItem("我的收藏", R.drawable.ic_person_collect),
            SettingItem("设置", R.drawable.ic_setting),
        )
    }

    fun getCollectCount(): Int {
        if (::sharedPref.isInitialized) {
            return sharedPref.all.keys.count { it.startsWith("collect_") }
        }
        return 0
    }
}
