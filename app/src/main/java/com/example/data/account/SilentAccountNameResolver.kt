package com.example.data.account

import android.Manifest
import android.accounts.AccountManager
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract
import androidx.core.content.ContextCompat
import java.util.Locale

/**
 * Silently reads an already-accessible device account name with zero popups,
 * zero pickers, and zero runtime permission prompts.
 *
 * Priority:
 * 1. Samsung account (`com.osp.app.signin`) via AccountManager (if visible to the app)
 * 2. Google account (`com.google`) via AccountManager (if visible to the app)
 * 3. Device owner profile display name (only if READ_CONTACTS is already granted)
 */
object SilentAccountNameResolver {

  private const val SAMSUNG_ACCOUNT_TYPE = "com.osp.app.signin"
  private const val GOOGLE_ACCOUNT_TYPE = "com.google"

  fun detectDisplayName(context: Context): String? {
    readAccountName(context, SAMSUNG_ACCOUNT_TYPE)?.let { raw ->
      return formatDisplayName(raw).takeIf { it.isNotBlank() }
    }
    readAccountName(context, GOOGLE_ACCOUNT_TYPE)?.let { raw ->
      return formatDisplayName(raw).takeIf { it.isNotBlank() }
    }
    readOwnerProfileName(context)?.let { profileName ->
      return profileName.trim().takeIf { it.isNotBlank() }
    }
    return null
  }

  private fun readAccountName(context: Context, accountType: String): String? {
    return try {
      val manager = AccountManager.get(context)
      manager
        .getAccountsByType(accountType)
        .firstOrNull { !it.name.isNullOrBlank() }
        ?.name
        ?.trim()
    } catch (_: SecurityException) {
      null
    } catch (_: Exception) {
      null
    }
  }

  private fun readOwnerProfileName(context: Context): String? {
    val hasPermission =
      ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
        PackageManager.PERMISSION_GRANTED
    if (!hasPermission) return null

    return try {
      context.contentResolver
        .query(
          ContactsContract.Profile.CONTENT_URI,
          arrayOf(ContactsContract.Profile.DISPLAY_NAME_PRIMARY),
          null,
          null,
          null,
        )
        ?.use { cursor ->
          if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    } catch (_: Exception) {
      null
    }
  }

  /**
   * Formats an email or handle into a clean greeting name.
   * Example: "asif.iqbal@gmail.com" -> "Asif Iqbal", "hammad8899@gmail.com" -> "Hammad".
   */
  fun formatDisplayName(rawAccountName: String): String {
    val cleaned = rawAccountName.trim()
    if (cleaned.isEmpty()) return ""
    val localPart = cleaned.substringBefore("@").trim()
    val words =
      localPart
        .replace(Regex("[._\\-]+"), " ")
        .trim()
        .split(Regex("\\s+"))
        .mapNotNull { token ->
          val lettersOnly = token.replace(Regex("\\d+$"), "")
          val candidate = if (lettersOnly.length >= 2) lettersOnly else token
          candidate.takeIf { it.isNotBlank() }
        }

    if (words.isEmpty()) return localPart
    return words.take(3).joinToString(" ") { word ->
      word.lowercase(Locale.getDefault()).replaceFirstChar { ch ->
        if (ch.isLowerCase()) ch.titlecase(Locale.getDefault()) else ch.toString()
      }
    }
  }
}
