package com.shieldos.app

import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService
import android.telecom.CallScreeningService.CallResponse
import android.telecom.Connection
import android.telecom.TelecomManager
import android.util.Log

/**
 * Android calls this for every incoming call once ShieldOS holds the Call Screening role.
 * ShieldOS never blocks a call on its own: it scores the caller, logs the event, raises a
 * warning banner, and always lets the call through so a false positive cannot hide a real call.
 */
class ScamCallScreeningService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        // Reply before optional local contact lookup or UI work so the phone can ring promptly.
        respondToCall(callDetails, CallResponse.Builder().build())

        try {
            val incoming = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                callDetails.callDirection == Call.Details.DIRECTION_INCOMING

            if (incoming) {
                val number = callDetails.handle?.schemeSpecificPart
                val hidden = number.isNullOrBlank() ||
                    callDetails.handlePresentation != TelecomManager.PRESENTATION_ALLOWED
                val spoofed = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
                    callDetails.callerNumberVerificationStatus == Connection.VERIFICATION_STATUS_FAILED

                val savedContact = if (FeaturePreferences.isContactScoringEnabled(applicationContext)) {
                    ContactLookup.isSavedContact(applicationContext, number)
                } else {
                    null
                }
                val event = ThreatPipeline.handleCall(
                    applicationContext,
                    number,
                    hidden,
                    spoofed,
                    savedContact = savedContact
                )
                if (
                    event?.level == RiskLevel.DANGEROUS &&
                    FeaturePreferences.isFullScreenCallWarningEnabled(applicationContext)
                ) {
                    runCatching {
                        CallWarningActivity.show(applicationContext, event.origin, event.riskScore, event.reason)
                    }.onFailure { Log.w("ShieldOS", "Could not show full-screen call warning", it) }
                }
            }
        } catch (t: Throwable) {
            Log.e("ShieldOS", "Call screening failed", t)
        }
    }
}
