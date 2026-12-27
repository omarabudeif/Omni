package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.omniDataStore by preferencesDataStore(name = "omni_prefs")

data class OmniPreferences(
  val themeMode: ThemeMode = ThemeMode.DARK,
  val currencySymbol: String = "$",
  val tallyCount: Int = 0,
)

class PreferencesRepository(private val context: Context) {
  private object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
    val TALLY_COUNT = intPreferencesKey("tally_count")
  }

  val preferences: Flow<OmniPreferences> = context.omniDataStore.data.map { prefs ->
    val modeName = prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name
    val mode = ThemeMode.entries.firstOrNull { it.name == modeName } ?: ThemeMode.DARK
    OmniPreferences(
      themeMode = mode,
      currencySymbol = prefs[Keys.CURRENCY_SYMBOL] ?: "$",
      tallyCount = prefs[Keys.TALLY_COUNT] ?: 0,
    )
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.omniDataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setCurrencySymbol(symbol: String) {
    context.omniDataStore.edit { it[Keys.CURRENCY_SYMBOL] = symbol }
  }

  suspend fun setTallyCount(count: Int) {
    context.omniDataStore.edit { it[Keys.TALLY_COUNT] = count }
  }
}
