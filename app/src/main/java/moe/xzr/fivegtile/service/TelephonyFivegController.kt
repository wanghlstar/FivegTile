package moe.xzr.fivegtile.service

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.os.ServiceManager
import com.android.internal.telephony.ITelephony
import moe.xzr.fivegtile.IFivegController

open class TelephonyFivegController : IFivegController.Stub() {

    companion object {
        private val iTelephony by lazy {
            ITelephony.Stub.asInterface(ServiceManager.getService(Context.TELEPHONY_SERVICE))
        }

        private val reasonUser by lazy {
            Class.forName("android.telephony.TelephonyManager")
                .getDeclaredField("ALLOWED_NETWORK_TYPES_REASON_USER")
                .getInt(null)
        }

        private val typeNr by lazy {
            Class.forName("android.telephony.TelephonyManager")
                .getDeclaredField("NETWORK_TYPE_BITMASK_NR")
                .getLong(null)
        }

        @delegate:SuppressLint("PrivateApi", "BlockedPrivateApi")
        private val modeLte by lazy {
            Class.forName("com.android.internal.telephony.RILConstants")
                .getDeclaredField("NETWORK_MODE_LTE_TDSCDMA_CDMA_EVDO_GSM_WCDMA")
                .getInt(null)
        }

        @delegate:SuppressLint("PrivateApi", "BlockedPrivateApi")
        private val modeNr by lazy {
            Class.forName("com.android.internal.telephony.RILConstants")
                .getDeclaredField("NETWORK_MODE_NR_LTE_TDSCDMA_CDMA_EVDO_GSM_WCDMA")
                .getInt(null)
        }

        private fun legacyFivegEnabled(subId: Int): Boolean =
            iTelephony.getPreferredNetworkType(subId) == modeNr
    }

    override fun compatibilityCheck(subId: Int): Boolean {
        if (subId < 0) return false
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                reasonUser
                typeNr
                iTelephony.getAllowedNetworkTypesForReason(subId, reasonUser)
            } else {
                modeLte
                modeNr
                iTelephony.getPreferredNetworkType(subId)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    override fun getFivegEnabled(subId: Int): Boolean {
        if (subId < 0) return false
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                iTelephony.getAllowedNetworkTypesForReason(subId, reasonUser) and typeNr != 0L
            } else {
                legacyFivegEnabled(subId)
            }
        } catch (_: Exception) {
            try {
                legacyFivegEnabled(subId)
            } catch (_: Exception) {
                false
            }
        }
    }

    override fun setFivegEnabled(subId: Int, enabled: Boolean) {
        if (subId < 0) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                var current = iTelephony.getAllowedNetworkTypesForReason(subId, reasonUser)
                current = if (enabled) {
                    current or typeNr
                } else {
                    current and typeNr.inv()
                }
                iTelephony.setAllowedNetworkTypesForReason(subId, reasonUser, current)
                return
            } catch (_: Exception) {
                // Fall back to the legacy preferred-network mode below.
            }
        }
        try {
            iTelephony.setPreferredNetworkType(subId, if (enabled) modeNr else modeLte)
        } catch (_: Exception) {
            // Keep the tile available; the next state refresh will show the real value.
        }
    }

    override fun destroy() = Unit
}
