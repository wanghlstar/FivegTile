package moe.xzr.fivegtile.repository

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.IBinder
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import moe.xzr.fivegtile.BuildConfig
import moe.xzr.fivegtile.IFivegController
import moe.xzr.fivegtile.R
import moe.xzr.fivegtile.service.ShizukuControllerService
import rikka.shizuku.Shizuku
import kotlin.coroutines.resume

object ShizukuServiceRepository {
    private const val PERMISSION_REQUEST_ID = 8
    private const val DEFAULT_TIMEOUT_MILLIS = 5_000L

    private val mutex = Mutex()
    private var userService: IFivegController? = null

    suspend fun acquire(
        context: Context,
        requestPermission: Boolean,
        timeoutMillis: Long = DEFAULT_TIMEOUT_MILLIS,
    ): IFivegController? = mutex.withLock {
        if (!isBinderAlive()) return@withLock null
        if (!ensurePermission(requestPermission, timeoutMillis)) return@withLock null
        userService?.takeIf { isAlive(it) }?.let { return@withLock it }
        bind(context.applicationContext, timeoutMillis)
    }

    private fun isBinderAlive(): Boolean = runCatching {
        Shizuku.pingBinder() && !Shizuku.isPreV11()
    }.getOrDefault(false)

    private suspend fun ensurePermission(requestPermission: Boolean, timeoutMillis: Long): Boolean {
        if (runCatching {
                Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
            }.getOrDefault(false)
        ) {
            return true
        }
        if (!requestPermission) return false
        if (runCatching { Shizuku.shouldShowRequestPermissionRationale() }.getOrDefault(false)) {
            return false
        }

        return withTimeoutOrNull(timeoutMillis) {
            suspendCancellableCoroutine<Boolean> { continuation ->
                val listener = object : Shizuku.OnRequestPermissionResultListener {
                    override fun onRequestPermissionResult(requestCode: Int, grantResult: Int) {
                        if (requestCode != PERMISSION_REQUEST_ID) return
                        Shizuku.removeRequestPermissionResultListener(this)
                        if (continuation.isActive) {
                            continuation.resume(grantResult == PackageManager.PERMISSION_GRANTED)
                        }
                    }
                }
                Shizuku.addRequestPermissionResultListener(listener)
                continuation.invokeOnCancellation {
                    Shizuku.removeRequestPermissionResultListener(listener)
                }
                try {
                    Shizuku.requestPermission(PERMISSION_REQUEST_ID)
                } catch (_: Throwable) {
                    Shizuku.removeRequestPermissionResultListener(listener)
                    if (continuation.isActive) continuation.resume(false)
                }
            }
        } ?: false
    }

    private suspend fun bind(context: Context, timeoutMillis: Long): IFivegController? {
        val args = buildServiceArgs(context)
        return withTimeoutOrNull(timeoutMillis) {
            suspendCancellableCoroutine<IFivegController?> { continuation ->
                val connection = object : ServiceConnection {
                    override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                        val service = IFivegController.Stub.asInterface(binder)
                        userService = service
                        if (continuation.isActive) continuation.resume(service)
                    }

                    override fun onServiceDisconnected(name: ComponentName?) {
                        userService = null
                    }
                }
                continuation.invokeOnCancellation {
                    runCatching { Shizuku.unbindUserService(args, connection, false) }
                }
                try {
                    Shizuku.bindUserService(args, connection)
                } catch (_: Throwable) {
                    if (continuation.isActive) continuation.resume(null)
                }
            }
        }
    }

    private fun buildServiceArgs(context: Context) =
        Shizuku.UserServiceArgs(
            ComponentName(context, ShizukuControllerService::class.java),
        )
            .processNameSuffix("service")
            .debuggable(BuildConfig.DEBUG)
            .version(BuildConfig.VERSION_CODE)
            .tag(context.getString(R.string.app_name))

    private fun isAlive(controller: IFivegController): Boolean =
        runCatching { controller.asBinder().pingBinder() }.getOrDefault(false)
}
