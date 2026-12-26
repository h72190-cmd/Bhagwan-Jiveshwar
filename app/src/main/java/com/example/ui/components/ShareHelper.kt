package com.example.ui.components

import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.AartiSectionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Shares the actual Bhagwan Jiveshwar APK file via Android FileProvider (supporting Quick Share /
 * Nearby Share, Bluetooth, Zapya, SHAREit, and file-transfer apps), and also shares individual
 * Marathi Aarti/Stuti texts from the reading screen.
 */
object ShareHelper {

    private const val SHARED_APK_FILE_NAME = "Bhagwan_Jiveshwar.apk"
    private const val APK_MIME_TYPE = "application/vnd.android.package-archive"

    suspend fun shareAppApk(context: Context): Boolean {
        val apkUri = withContext(Dispatchers.IO) {
            runCatching {
                val sourceApk = File(context.applicationInfo.sourceDir)
                if (!sourceApk.exists() || !sourceApk.canRead()) return@runCatching null

                val shareDir = File(context.cacheDir, "share").apply { mkdirs() }
                val destApk = File(shareDir, SHARED_APK_FILE_NAME)

                // Reuse cached copy when unchanged to make repeat shares instant
                if (!destApk.exists() || destApk.length() != sourceApk.length()) {
                    sourceApk.inputStream().use { input ->
                        destApk.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                }

                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    destApk
                )
            }.getOrNull()
        }

        return if (apkUri != null) {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = APK_MIME_TYPE
                putExtra(Intent.EXTRA_STREAM, apkUri)
                putExtra(Intent.EXTRA_SUBJECT, "Bhagwan Jiveshwar.apk")
                clipData = ClipData.newRawUri("Bhagwan Jiveshwar", apkUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(sendIntent, "अॅप (APK) शेअर करा").apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            runCatching {
                context.startActivity(chooser)
                true
            }.getOrDefault(false)
        } else {
            shareAppLink(context)
            false
        }
    }

    fun shareAppLink(context: Context) {
        val playStoreUrl = "https://play.google.com/store/apps/details?id=${context.packageName}"
        val message = buildString {
            appendLine("॥ श्री जिव्हेश्वर भगवान नित्यसेवा ॥")
            appendLine()
            appendLine("दैनिक पूजेसाठी सर्व ६ आरती आणि स्तुती असलेले पारंपारिक मराठी डिजिटल आरती पुस्तक (ऑफलाईन वाचन सुविधेसह) — Bhagwan Jiveshwar अॅप:")
            appendLine()
            append(playStoreUrl)
        }
        launchTextChooser(context, message, "अॅप लिंक शेअर करा")
    }

    fun shareAarti(context: Context, section: AartiSectionEntity) {
        val playStoreUrl = "https://play.google.com/store/apps/details?id=${context.packageName}"
        val message = buildString {
            appendLine(section.screenTitle)
            if (section.subtitle.isNotBlank()) {
                appendLine(section.subtitle)
            }
            appendLine()
            appendLine(section.lyrics)
            appendLine()
            appendLine("— Bhagwan Jiveshwar नित्यसेवा अॅप")
            append(playStoreUrl)
        }
        launchTextChooser(context, message, "${section.menuTitle} शेअर करा")
    }

    private fun launchTextChooser(context: Context, text: String, chooserTitle: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(sendIntent, chooserTitle)
        runCatching {
            context.startActivity(chooser)
        }
    }
}
