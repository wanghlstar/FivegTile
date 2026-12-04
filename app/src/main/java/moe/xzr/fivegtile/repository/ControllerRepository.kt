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

    suspend fun acquire(context: Context, requestShizukuPermission: Boolean): IFivegController? =
        mutex.withLock {
            controller?.takeIf { isAlive(it) }?.let { return@withLock it }

            ShizukuServiceRepository.acquire(context, requestShizukuPermission)?.let {
                controller = it
                backend = Backend.SHIZUKU
                return@withLock it
            }
            RootControllerRepository.acquire(context)?.let {
                controller = it
                backend = Backend.ROOT
                return@withLock it
            }

            controller = null
            backend = Backend.NONE
            null
        }

    fun backend(): Backend = backend

    fun release() {
        controller = null
        backend = Backend.NONE
        RootControllerRepository.release()
    }

    private fun isAlive(controller: IFivegController): Boolean =
        runCatching { controller.asBinder().pingBinder() }.getOrDefault(false)
}
