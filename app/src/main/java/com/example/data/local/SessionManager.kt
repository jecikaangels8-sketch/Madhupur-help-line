package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "roktoseba_session")

class SessionManager(private val context: Context) {
  private val activeDonorIdKey = stringPreferencesKey("active_donor_id")

  val activeDonorId: Flow<String?> =
    context.sessionDataStore.data.map { prefs -> prefs[activeDonorIdKey] }

  suspend fun setActiveDonorId(donorId: String) {
    context.sessionDataStore.edit { prefs -> prefs[activeDonorIdKey] = donorId }
  }

  suspend fun clearSession() {
    context.sessionDataStore.edit { prefs -> prefs.remove(activeDonorIdKey) }
  }
}
