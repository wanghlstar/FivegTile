package moe.xzr.fivegtile.repository

import android.content.Context
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import moe.xzr.fivegtile.IFivegController

object ControllerRepository {
    enum class Backend {
        NONE,
        SHIZUKU,
        ROOT,
    }

    private val mutex = Mutex()
    private var controller: IFivegController? = null
    private var backend = Backend.NONE

    suspend fun acquire(
        context: Context,
        requestShizukuPermission: Boolean,
        preference: BackendPreference = BackendSettings.get(context),
    ): IFivegController? = mutex.withLock {
        controller?.takeIf { isAlive(it) && isAllowed(preference, backend) }?.let {
            return@withLock it
        }
        releaseController()

        if (preference != BackendPreference.ROOT) {
            ShizukuServiceRepository.acquire(context, requestShizukuPermission)?.let {
                controller = it
                backend = Backend.SHIZUKU
                return@withLock it
            }
        }
        if (preference != BackendPreference.SHIZUKU) {
            RootControllerRepository.acquire(context)?.let {
                controller = it
                backend = Backend.ROOT
                return@withLock it
            }
        }

        null
    }

    fun backend(): Backend = backend

    fun release() {
        releaseController()
        RootControllerRepository.release()
    }

    private fun releaseController() {
        controller = null
        backend = Backend.NONE
    }

    private fun isAllowed(preference: BackendPreference, backend: Backend): Boolean =
        when (preference) {
            BackendPreference.AUTO -> backend == Backend.SHIZUKU || backend == Backend.ROOT
            BackendPreference.SHIZUKU -> backend == Backend.SHIZUKU
            BackendPreference.ROOT -> backend == Backend.ROOT
        }

    private fun isAlive(controller: IFivegController): Boolean =
        runCatching { controller.asBinder().pingBinder() }.getOrDefault(false)
}
