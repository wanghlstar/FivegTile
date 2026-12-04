package moe.xzr.fivegtile.util

import android.content.Context
import android.telephony.SubscriptionManager

object TelephonyUtils {
    fun resolveSubId(context: Context): Int {
        val candidates = intArrayOf(
            SubscriptionManager.getDefaultDataSubscriptionId(),
            SubscriptionManager.getDefaultSubscriptionId(),
        )
        candidates.firstOrNull { SubscriptionManager.isValidSubscriptionId(it) }?.let {
            return it
        }
        return try {
            context.getSystemService(SubscriptionManager::class.java)
                ?.activeSubscriptionInfoList
                ?.firstOrNull()
                ?.subscriptionId
                ?: SubscriptionManager.INVALID_SUBSCRIPTION_ID
        } catch (_: Exception) {
            SubscriptionManager.INVALID_SUBSCRIPTION_ID
        }
    }
}
