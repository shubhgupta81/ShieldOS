package com.shieldos.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract.PhoneLookup
import androidx.core.content.ContextCompat

/** Looks up one incoming number locally. It never copies or stores the user's address book. */
object ContactLookup {

    fun isSavedContact(context: Context, number: String?): Boolean? {
        val app = context.applicationContext
        if (number.isNullOrBlank()) return null
        if (ContextCompat.checkSelfPermission(app, Manifest.permission.READ_CONTACTS) !=
            PackageManager.PERMISSION_GRANTED
        ) return null

        return runCatching {
            val lookupUri = Uri.withAppendedPath(PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number))
            app.contentResolver.query(
                lookupUri,
                arrayOf(PhoneLookup.NUMBER),
                null,
                null,
                null
            )?.use { cursor -> cursor.moveToFirst() } ?: false
        }.getOrNull()
    }
}
