package moe.xzr.fivegtile.repository

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import com.topjohnwu.superuser.ipc.RootService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import moe.xzr.fivegtile.IFivegController
import moe.xzr.fivegtile.Utils
import moe.xzr.fivegtile.service.FivegControllerService
import kotlin.coroutines.resume

object RootControllerRepository {
    private var userService: IFivegController? = null
    private var connection: ServiceConnection? = null

    suspend fun acquire(context: Context, timeoutMillis: Long = 5_000): IFivegController? {
        val appContext = context.applicationContext
        if (!withContext(Dispatchers.IO) { Utils.isRootGranted() }) return null

        return withContext(Dispatchers.Main.immediate) {
            userService?.takeIf { isAlive(it) }?.let { return@withContext it }

            withTimeoutOrNull(timeoutMillis) {
                suspendCancellableCoroutine<IFivegController?> { continuation ->
                    val conn = object : ServiceConnection {
                        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                            val service = IFivegController.Stub.asInterface(binder)
                            userService = service
                            if (continuation.isActive) continuation.resume(service)
                        }

                        override fun onServiceDisconnected(name: ComponentName?) {
                            userService = null
                        }
                    }
                    connection = conn
                    continuation.invokeOnCancellation {
                        runCatching { RootService.unbind(conn) }
                        if (connection === conn) connection = null
                    }
                    try {
                        RootService.bind(
                            Intent(appContext, FivegControllerService::class.java),
                            conn,
                        )
                    } catch (_: Throwable) {
                        if (continuation.isActive) continuation.resume(null)
                    }
                }
            }
        }
    }

    fun release() {
        connection?.let { runCatching { RootService.unbind(it) } }
        connection = null
        userService = null
    }

    private fun isAlive(controller: IFivegController): Boolean =
        runCatching { controller.asBinder().pingBinder() }.getOrDefault(false)
}
