package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.languageDataStore: DataStore<Preferences> by preferencesDataStore(name = "zero_to_gulf_prefs")

class LanguagePreferences(private val context: Context) {
    private val langKey = stringPreferencesKey("selected_language")

    val languageFlow: Flow<AppLanguage> = context.applicationContext.languageDataStore.data
        .map { prefs -> AppLanguage.fromCode(prefs[langKey]) }

    suspend fun setLanguage(language: AppLanguage) {
        context.applicationContext.languageDataStore.edit { prefs ->
            prefs[langKey] = language.code
        }
    }
}
