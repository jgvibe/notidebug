package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.model.NormalModeState
import com.example.model.NotificationConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class DebuggerUiState(
  val activePage: Int = PAGE_NORMAL,
  val normalState: NormalModeState = NormalModeState(),
  val godConfig: NotificationConfig = NotificationConfig(),
  val hasPermission: Boolean = true,
  val activeCount: Int = 0,
) {
  companion object {
    const val PAGE_NORMAL = 0
    const val PAGE_GOD_MODE = 1
  }
}

/**
 * Holds session-scoped state for both Normal mode and God Mode, keeping the active page
 * and form inputs intact across backgrounding and notification taps until app closure.
 */
class NotificationDebuggerViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(DebuggerUiState())
  val uiState: StateFlow<DebuggerUiState> = _uiState.asStateFlow()

  fun setActivePage(page: Int) {
    val clamped = page.coerceIn(DebuggerUiState.PAGE_NORMAL, DebuggerUiState.PAGE_GOD_MODE)
    _uiState.update { state ->
      if (state.activePage == clamped) state else state.copy(activePage = clamped)
    }
  }

  fun updateNormalTitle(title: String) {
    _uiState.update { it.copy(normalState = it.normalState.copy(title = title)) }
  }

  fun updateNormalMessage(message: String) {
    _uiState.update { it.copy(normalState = it.normalState.copy(message = message)) }
  }

  fun clearNormalInputs() {
    _uiState.update {
      it.copy(normalState = it.normalState.copy(title = "", message = ""))
    }
  }

  fun consumeNormalNotificationId() {
    _uiState.update {
      it.copy(
        normalState =
          it.normalState.copy(nextNotificationId = it.normalState.nextNotificationId + 1)
      )
    }
  }

  fun updateGodConfig(config: NotificationConfig) {
    _uiState.update { it.copy(godConfig = config) }
  }

  fun resetGodDefaults() {
    _uiState.update { it.copy(godConfig = NotificationConfig()) }
  }

  fun updateSystemStatus(hasPermission: Boolean, activeCount: Int) {
    _uiState.update { it.copy(hasPermission = hasPermission, activeCount = activeCount) }
  }

  fun updateActiveCount(activeCount: Int) {
    _uiState.update { it.copy(activeCount = activeCount) }
  }

  fun updatePermission(hasPermission: Boolean) {
    _uiState.update { it.copy(hasPermission = hasPermission) }
  }
}
