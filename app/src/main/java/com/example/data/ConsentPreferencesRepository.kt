package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.consentDataStore by preferencesDataStore(name = "studio_consent_prefs")

class ConsentPreferencesRepository(private val context: Context) {

    private object Keys {
        val AGE_AND_SAFETY_VERIFIED = booleanPreferencesKey("age_and_safety_verified")
    }

    val isVerifiedFlow: Flow<Boolean> = context.consentDataStore.data.map { prefs ->
        prefs[Keys.AGE_AND_SAFETY_VERIFIED] ?: false
    }

    suspend fun setVerified(verified: Boolean) {
        context.consentDataStore.edit { prefs ->
            prefs[Keys.AGE_AND_SAFETY_VERIFIED] = verified
        }
    }
}
