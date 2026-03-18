package com.tv.network.preference

import android.content.Context
import android.content.SharedPreferences
import com.tv.network.Constants.PREFS_TOKEN_FILE
import com.tv.network.Constants.SESSION_ID
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class PreferenceManager @Inject constructor(@ApplicationContext context: Context) {
    private var prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_TOKEN_FILE, Context.MODE_PRIVATE)

    var sessionId: String
        get() = prefs.getString(SESSION_ID, "") ?: ""
        set(value) {
            val editor = prefs.edit()
            editor.putString(SESSION_ID, value)
            editor.apply()
        }

    fun clearAll(){
        val editor = prefs.edit()
        editor.clear()
        editor.apply()
    }
}