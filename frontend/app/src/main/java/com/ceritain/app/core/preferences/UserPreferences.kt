package com.ceritain.app.core.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import com.ceritain.app.data.model.User

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserPreferences private constructor(private val context: Context) {

    companion object {
        private val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        private val KEY_TOKEN = stringPreferencesKey("auth_token")
        private val KEY_USER_ID = stringPreferencesKey("user_id")
        private val KEY_FULL_NAME = stringPreferencesKey("full_name")
        private val KEY_USERNAME = stringPreferencesKey("username")
        private val KEY_PHONE_NUMBER = stringPreferencesKey("phone_number")
        private val KEY_EMAIL = stringPreferencesKey("email")

        @Volatile
        private var INSTANCE: UserPreferences? = null

        fun getInstance(context: Context): UserPreferences {
            return INSTANCE ?: synchronized(this) {
                val instance = UserPreferences(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_IS_LOGGED_IN] ?: false
    }

    val authToken: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_TOKEN]
    }

    val userId: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_USER_ID]
    }

    val fullName: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_FULL_NAME]
    }

    val username: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_USERNAME]
    }

    val phoneNumber: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_PHONE_NUMBER]
    }

    val email: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_EMAIL]
    }

    val backendUser: Flow<User?> = context.dataStore.data.map { preferences ->
        val id = preferences[KEY_USER_ID]
        val name = preferences[KEY_FULL_NAME]
        val email = preferences[KEY_EMAIL]
        if (id != null && name != null && email != null) {
            User(id, name, email, preferences[KEY_PHONE_NUMBER].orEmpty(), email)
        } else null
    }

    suspend fun saveBackendUser(user: User) {
        context.dataStore.edit { preferences ->
            preferences[KEY_IS_LOGGED_IN] = true
            preferences.remove(KEY_TOKEN)
            preferences[KEY_USER_ID] = user.id
            preferences[KEY_FULL_NAME] = user.fullName
            preferences[KEY_USERNAME] = user.username
            preferences[KEY_PHONE_NUMBER] = user.phoneNumber
            preferences[KEY_EMAIL] = user.email
        }
    }

    suspend fun saveUserSession(
        token: String,
        userId: String,
        fullName: String,
        username: String,
        phoneNumber: String,
        email: String
    ) {
        context.dataStore.edit { preferences ->
            preferences[KEY_IS_LOGGED_IN] = true
            preferences[KEY_TOKEN] = token
            preferences[KEY_USER_ID] = userId
            preferences[KEY_FULL_NAME] = fullName
            preferences[KEY_USERNAME] = username
            preferences[KEY_PHONE_NUMBER] = phoneNumber
            preferences[KEY_EMAIL] = email
        }
    }

    suspend fun updateProfile(fullName: String, phoneNumber: String, email: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_FULL_NAME] = fullName
            preferences[KEY_PHONE_NUMBER] = phoneNumber
            preferences[KEY_EMAIL] = email
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
