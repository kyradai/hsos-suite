package com.hsos.apphost

import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.ContactsContract
import android.provider.MediaStore
import android.provider.Settings
import android.widget.EditText
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.hsos.designsystem.HSOSTheme

class AppHostActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appInfo = packageManager.getApplicationInfo(packageName, android.content.pm.PackageManager.GET_META_DATA)
        val appId = appInfo.metaData?.getString("com.hsos.APP_ID")
            ?: packageName.substringAfterLast('.')
        val profile = AppCatalog.find(appId)
        if (profile == null) {
            Toast.makeText(this, "HSOS app profile is missing.", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        setContent {
            HSOSTheme {
                if (profile.id == "weather") {
                    WeatherScreen()
                } else {
                    AppHostScreen(profile = profile, onAction = ::runAction)
                }
            }
        }
    }

    private fun runAction(action: AppAction) {
        if (action.kind == ActionKind.HOME_ASSISTANT) {
            configureHomeAssistant()
            return
        }
        if (action.kind == ActionKind.INFO) {
            Toast.makeText(this, action.description, Toast.LENGTH_LONG).show()
            return
        }
        val intent = createIntent(action)
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "No compatible Android app is installed for this action.", Toast.LENGTH_LONG).show()
        } catch (_: SecurityException) {
            Toast.makeText(this, "Android did not allow this action. Check the system permission or role.", Toast.LENGTH_LONG).show()
        }
    }


    private fun configureHomeAssistant() {
        val preferences = getSharedPreferences("hsos_service_preferences", MODE_PRIVATE)
        val input = EditText(this).apply {
            hint = "http://homeassistant.local:8123"
            setSingleLine(true)
            setText(preferences.getString("home_assistant_url", "http://homeassistant.local:8123"))
            setSelection(text.length)
        }
        AlertDialog.Builder(this)
            .setTitle("Home Assistant server")
            .setMessage("Enter the address of your own Home Assistant instance.")
            .setView(input)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save and open") { _, _ ->
                val raw = input.text.toString().trim().trimEnd('/')
                val uri = runCatching { Uri.parse(raw) }.getOrNull()
                if (uri == null || uri.host.isNullOrBlank() || uri.scheme !in setOf("http", "https")) {
                    Toast.makeText(this, "Enter a valid http:// or https:// server address.", Toast.LENGTH_LONG).show()
                    return@setPositiveButton
                }
                preferences.edit().putString("home_assistant_url", raw).apply()
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, uri))
                } catch (_: ActivityNotFoundException) {
                    Toast.makeText(this, "No browser is available to open Home Assistant.", Toast.LENGTH_LONG).show()
                }
            }
            .show()
    }

    private fun createIntent(action: AppAction): Intent {
        return when (action.kind) {
            ActionKind.DIAL -> Intent(Intent.ACTION_DIAL, Uri.parse("tel:"))
            ActionKind.SMS -> Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"))
            ActionKind.CONTACTS -> Intent(Intent.ACTION_VIEW, ContactsContract.Contacts.CONTENT_URI)
            ActionKind.HOME_SETTINGS -> Intent(Settings.ACTION_HOME_SETTINGS)
            ActionKind.SETTINGS -> Intent(Settings.ACTION_SETTINGS)
            ActionKind.KEYBOARD_SETTINGS -> Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
            ActionKind.CAMERA -> Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            ActionKind.ALARMS -> Intent(AlarmClock.ACTION_SHOW_ALARMS)
            ActionKind.CREATE_DOCUMENT -> Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = action.mimeType ?: "application/octet-stream"
                putExtra(Intent.EXTRA_TITLE, action.suggestedFileName ?: "New file")
            }
            ActionKind.OPEN_DOCUMENT -> Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = action.mimeType ?: "*/*"
            }
            ActionKind.PICK_IMAGE -> Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
            }
            ActionKind.PICK_AUDIO -> Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "audio/*"
            }
            ActionKind.PICK_VIDEO -> Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "video/*"
            }
            ActionKind.OPEN_TREE -> Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
            ActionKind.SHARE -> Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "Shared using HSOS Share.")
                },
                "Share using",
            )
            ActionKind.RECORD_AUDIO -> Intent(MediaStore.Audio.Media.RECORD_SOUND_ACTION)
            ActionKind.CALENDAR -> Intent(Intent.ACTION_INSERT).setData(CalendarContract.Events.CONTENT_URI)
            ActionKind.MAPS -> Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q="))
            ActionKind.WIFI_SETTINGS -> Intent(Settings.ACTION_WIFI_SETTINGS)
            ActionKind.BLUETOOTH_SETTINGS -> Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
            ActionKind.VPN_SETTINGS -> Intent(Settings.ACTION_VPN_SETTINGS)
            ActionKind.DISPLAY_SETTINGS -> Intent(Settings.ACTION_DISPLAY_SETTINGS)
            ActionKind.BATTERY_SETTINGS -> Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)
            ActionKind.STORAGE_SETTINGS -> Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)
            ActionKind.APP_SETTINGS -> Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", packageName, null),
            )
            ActionKind.ACCESSIBILITY_SETTINGS -> Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            ActionKind.NOTIFICATION_SETTINGS -> Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra("android.provider.extra.APP_PACKAGE", packageName)
            }
            ActionKind.SECURITY_SETTINGS -> Intent(Settings.ACTION_SECURITY_SETTINGS)
            ActionKind.DEVICE_SETTINGS -> Intent(Settings.ACTION_DEVICE_INFO_SETTINGS)
            ActionKind.MAIL -> Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))
            ActionKind.OPEN_URL -> Intent(Intent.ACTION_VIEW, Uri.parse(action.targetUrl ?: error("Missing service URL.")))
            ActionKind.HOME_ASSISTANT -> error("Home Assistant requires a server address.")
            ActionKind.INFO -> Intent(Settings.ACTION_SETTINGS)
        }
    }
}
