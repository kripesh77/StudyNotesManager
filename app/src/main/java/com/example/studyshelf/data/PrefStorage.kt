package com.example.studyshelf.data

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.preference.PreferenceManager

const val PREFS_URI_KEY = "studyshelf_root_uri"
const val PREFS_PERM_KEY = "studyshelf_uri_permission_taken"

class PrefStorage private constructor(private val prefs: SharedPreferences) {
    companion object {
        @Volatile private var instance: PrefStorage? = null
        fun init(context: Context): PrefStorage {
            return instance ?: synchronized(this) {
                instance ?: PrefStorage(PreferenceManager.getDefaultSharedPreferences(context)).also { instance = it }
            }
        }
        fun instance(): PrefStorage = instance ?: throw IllegalStateException("PrefStorage not initialized")
    }

    fun saveRootUri(uri: Uri?) {
        prefs.edit().putString(PREFS_URI_KEY, uri?.toString()).apply()
    }

    fun loadRootUri(): Uri? = prefs.getString(PREFS_URI_KEY, null)?.let { Uri.parse(it) }

    fun savePermissionTaken(taken: Boolean) {
        prefs.edit().putBoolean(PREFS_PERM_KEY, taken).apply()
    }

    fun isPermissionTaken(): Boolean = prefs.getBoolean(PREFS_PERM_KEY, false)
}
