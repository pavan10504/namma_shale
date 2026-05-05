package com.example.namma_shale.data.local.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val USER_NAME = stringPreferencesKey("user_name")
    private val USER_EMAIL = stringPreferencesKey("user_email")
    private val LAST_AUDIT_TIME = longPreferencesKey("last_audit_time")

    val userFlow: Flow<UserData?> = context.dataStore.data.map { preferences ->
        val name = preferences[USER_NAME]
        val email = preferences[USER_EMAIL]
        val lastAudit = preferences[LAST_AUDIT_TIME] ?: 0L
        if (name != null && email != null) {
            UserData(name, email, lastAudit)
        } else null
    }

    suspend fun saveUser(name: String, email: String) {
        context.dataStore.edit { preferences ->
            preferences[USER_NAME] = name
            preferences[USER_EMAIL] = email
        }
    }

    suspend fun updateLastAuditTime(timestamp: Long) {
        context.dataStore.edit { preferences ->
            preferences[LAST_AUDIT_TIME] = timestamp
        }
    }

    suspend fun clearUser() {
        context.dataStore.edit { it.clear() }
    }
}

data class UserData(val name: String, val email: String, val lastAuditTime: Long = 0L)
