package com.example.dotranslate.utils

import android.content.Context
import android.content.SharedPreferences

object SPUtil {
    private const val PREF_NAME = "my_pref"

    private fun getPref(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun saveString(context: Context, key: String, value: String) {
        getPref(context).edit().putString(key, value).apply()
    }

    fun getString(context: Context, key: String, default: String = ""): String {
        return getPref(context).getString(key, default) ?: default
    }

    fun removeKey(context: Context, key: String) {
        getPref(context).edit().remove(key).apply()
    }

    fun getAll(context: Context): Map<String, *> {
        return getPref(context).all
    }


    fun clear(context: Context) {
        getPref(context).edit().clear().apply()
    }
}
