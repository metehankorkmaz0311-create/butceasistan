package com.butceasistan.app.data

import android.content.Context
import com.butceasistan.app.model.AppState
import com.google.gson.Gson

class StorageManager(context: Context) {
    private val prefs = context.getSharedPreferences("butce_asistan_secure_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun loadState(): AppState {
        val json = prefs.getString("app_state_v1", null) ?: return AppState()
        return try {
            gson.fromJson(json, AppState::class.java) ?: AppState()
        } catch (e: Exception) {
            AppState()
        }
    }

    fun saveState(state: AppState) {
        val json = gson.toJson(state)
        prefs.edit().putString("app_state_v1", json).apply()
    }
}
