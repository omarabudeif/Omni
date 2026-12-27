package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.OmniPreferences
import com.example.data.PreferencesRepository
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
  private val prefsRepo: PreferencesRepository,
) : ViewModel() {
  val preferences: StateFlow<OmniPreferences> = prefsRepo.preferences.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000L),
    initialValue = OmniPreferences(),
  )

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { prefsRepo.setThemeMode(mode) }
  }

  fun setCurrencySymbol(symbol: String) {
    viewModelScope.launch { prefsRepo.setCurrencySymbol(symbol) }
  }

  fun updateTally(count: Int) {
    viewModelScope.launch { prefsRepo.setTallyCount(count) }
  }
}
