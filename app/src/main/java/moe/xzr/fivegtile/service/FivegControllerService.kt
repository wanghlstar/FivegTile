package moe.xzr.fivegtile.service

import android.content.Intent
import com.topjohnwu.superuser.ipc.RootService

class FivegControllerService : RootService() {
    override fun onBind(intent: Intent) = TelephonyFivegController()
}
