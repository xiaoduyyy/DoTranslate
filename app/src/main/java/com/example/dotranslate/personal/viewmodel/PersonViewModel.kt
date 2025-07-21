package com.example.dotranslate.personal.viewmodel

import androidx.lifecycle.ViewModel
import com.example.dotranslate.R
import com.example.dotranslate.personal.model.SettingItem

class PersonViewModel : ViewModel() {

    fun getSettingList(): List<SettingItem> {
        return listOf(
            SettingItem("历史查询", R.drawable.ic_history_find),
            SettingItem("我的收藏", R.drawable.ic_person_collect),
            SettingItem("学习时长", R.drawable.ic_person_time),
            SettingItem("设置", R.drawable.ic_setting),
        )
    }
}