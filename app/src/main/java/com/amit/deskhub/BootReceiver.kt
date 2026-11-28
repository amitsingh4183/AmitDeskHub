package com.amit.deskhub

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Automatically opens AMIT DeskHub when the Samsung Tab S6 Lite boots up
 * so it is ready on the table stand without manual launching.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val launchIntent = Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            context.startActivity(launchIntent)
        }
    }
}
