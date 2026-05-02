package com.example.Laboratorio8.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// 1. Extensión de el contexto para tener una única instancia
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class DataStoreManager(private val context: Context) {

    // 2. Clave para el contenido del borrador
    companion object {
        val DRAFT_CONTENT = stringPreferencesKey("draft_content")
    }

    // 3. Flujo de lectura
    val draftContentFlow: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[DRAFT_CONTENT] ?: ""
        }

    // 4. Función de escritura
    suspend fun saveDraftContent(content: String) {
        context.dataStore.edit { preferences ->
            preferences[DRAFT_CONTENT] = content
        }
    }
}
