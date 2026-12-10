package com.magiclite.calculator.core.ui

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Centralizes Lite-demo -> Pro-app promotion and external redirects to https://magiccalcs.in/.
 * Uses ACTION_VIEW so the app requires no INTERNET permission and never breaks the disguise
 * without user confirmation.
 */
object ProPromoHelper {

    const val PRO_URL = "https://magiccalcs.in/"

    fun confirmAndOpenPro(
        context: Context,
        title: String = "Get Magic Calculator Pro",
        message: String = "You are using the Lite Demo.\n\nOpen magiccalcs.in in your browser to get the full Pro app with all 12+ tricks, Dialer & Gallery disguises, Clap/Fingerprint triggers, and Launcher Icon stealth?"
    ) {
        AlertDialog.Builder(context)
            .setTitle(title)
            .setMessage(message)
            .setNegativeButton("Stay in Demo", null)
            .setPositiveButton("Open magiccalcs.in") { _, _ -> openProSite(context) }
            .show()
    }

    fun showProLockedDialog(
        context: Context,
        featureName: String,
        description: String
    ) {
        AlertDialog.Builder(context)
            .setTitle("🔒 $featureName (Pro Feature)")
            .setMessage(
                "$description\n\n" +
                    "This Lite app is a free demo with 3 core tricks and 9 sensor triggers. " +
                    "Get the full Pro version at magiccalcs.in."
            )
            .setNegativeButton("Stay in Demo", null)
            .setPositiveButton("Get Pro → magiccalcs.in") { _, _ -> openProSite(context) }
            .show()
    }

    fun openProSite(context: Context) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRO_URL)))
        } catch (_: Exception) {
            // Device has no browser installed.
        }
    }
}
