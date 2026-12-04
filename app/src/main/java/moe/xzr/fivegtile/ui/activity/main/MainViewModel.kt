package moe.xzr.fivegtile.ui.activity.main

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import moe.xzr.fivegtile.repository.BackendPreference
import moe.xzr.fivegtile.repository.BackendSettings
import moe.xzr.fivegtile.repository.ControllerRepository
import moe.xzr.fivegtile.util.TelephonyUtils

class MainViewModel(application: Application) : AndroidViewModel(application) {

    data class UiState(
        val compatibility: CompatibilityState = CompatibilityState.PENDING,
        val backend: ControllerRepository.Backend = ControllerRepository.Backend.NONE,
        val preference: BackendPreference = BackendPreference.AUTO,
    )

    private val _uiState = MutableStateFlow(
        UiState(preference = BackendSettings.get(application)),
    )
    val uiState: StateFlow<UiState> = _uiState

    private var refreshJob: Job? = null

    init {
        refresh()
    }

    fun setPreference(preference: BackendPreference) {
        BackendSettings.set(getApplication(), preference)
        ControllerRepository.release()
        refresh(preference)
    }

    fun refresh(preference: BackendPreference = _uiState.value.preference) {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            _uiState.value = UiState(
                compatibility = CompatibilityState.PENDING,
                backend = ControllerRepository.Backend.NONE,
                preference = preference,
            )

            val controller = ControllerRepository.acquire(
                getApplication(),
                preference != BackendPreference.ROOT,
                preference,
            )
            if (controller == null) {
                _uiState.value = UiState(
                    compatibility = CompatibilityState.SHIZUKU_DENIED,
                    backend = ControllerRepository.Backend.NONE,
                    preference = preference,
                )
                return@launch
            }

            val subId = TelephonyUtils.resolveSubId(getApplication())
            val compatible = withContext(Dispatchers.IO) {
                subId >= 0 && controller.compatibilityCheck(subId)
            }
            _uiState.value = UiState(
                compatibility = if (compatible) {
                    CompatibilityState.COMPATIBLE
                } else {
                    CompatibilityState.NOT_COMPATIBLE
                },
                backend = ControllerRepository.backend(),
                preference = preference,
            )
        }
    }

    enum class CompatibilityState {
        PENDING,
        SHIZUKU_DENIED,
        NOT_COMPATIBLE,
        COMPATIBLE,
    }
}
