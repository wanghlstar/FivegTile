package moe.xzr.fivegtile.ui.activity.main

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import moe.xzr.fivegtile.repository.ControllerRepository
import moe.xzr.fivegtile.util.TelephonyUtils

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val checkCompatibility: Flow<CompatibilityState> = flow {
        val controller = ControllerRepository.acquire(getApplication(), true)
        if (controller == null) {
            emit(CompatibilityState.SHIZUKU_DENIED)
            return@flow
        }

        val subId = TelephonyUtils.resolveSubId(getApplication())
        val compatible = withContext(Dispatchers.IO) {
            subId >= 0 && controller.compatibilityCheck(subId)
        }
        emit(
            if (compatible) CompatibilityState.COMPATIBLE
            else CompatibilityState.NOT_COMPATIBLE,
        )
    }

    enum class CompatibilityState {
        PENDING,
        SHIZUKU_DENIED,
        NOT_COMPATIBLE,
        COMPATIBLE,
    }
}
