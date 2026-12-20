package com.damedast.app

import android.net.Uri
import android.content.Intent
import androidx.core.content.FileProvider
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

private data class StoredUserFile(val id: String, val title: String, val name: String, val mime: String, val size: Long)

@Composable
fun SavedFilesPanel() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("damedast_saved_files", 0) }
    val directory = remember { File(context.filesDir, "saved_files").apply { mkdirs() } }
    val saved = remember {
        mutableStateListOf<StoredUserFile>().apply {
            val array = runCatching { JSONArray(prefs.getString("items", "[]") ?: "[]") }.getOrNull() ?: JSONArray()
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                add(StoredUserFile(item.optString("id"), item.optString("title"), item.optString("name"), item.optString("mime"), item.optLong("size")))
            }
        }
    }
    var pendingUri by remember { mutableStateOf<Uri?>(null) }
    var pendingName by remember { mutableStateOf("") }
    var pendingMime by remember { mutableStateOf("*/*") }
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }

    fun persist() {
        val array = JSONArray()
        saved.forEach { item ->
            array.put(JSONObject().put("id", item.id).put("title", item.title).put("name", item.name).put("mime", item.mime).put("size", item.size))
        }
        prefs.edit().putString("items", array.toString()).apply()
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            pendingUri = uri
            pendingName = runCatching {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
            }.getOrNull() ?: uri.lastPathSegment?.substringAfterLast('/') ?: "file"
            pendingMime = context.contentResolver.getType(uri) ?: "*/*"
            title = pendingName.substringBeforeLast('.', pendingName)
        }
    }

    if (pendingUri != null) {
        AlertDialog(
            onDismissRequest = { pendingUri = null },
            title = { Text("عنوان فایل") },
            text = { OutlinedTextField(value = title, onValueChange = { title = it }, singleLine = true, label = { Text("مثلاً عکس برای کارم") }) },
            confirmButton = {
                TextButton(onClick = {
                    val uri = pendingUri
                    val cleanTitle = title.trim()
                    if (uri != null && cleanTitle.isNotEmpty()) {
                        runCatching {
                            val id = UUID.randomUUID().toString()
                            val extension = pendingName.substringAfterLast('.', "").filter { it.isLetterOrDigit() }.take(8)
                            val destination = File(directory, id + if (extension.isNotEmpty()) ".$extension" else ".bin")
                            context.contentResolver.openInputStream(uri)?.use { input ->
                                destination.outputStream().use { output -> input.copyTo(output) }
                            } ?: error("Unable to read selected file")
                            saved.add(StoredUserFile(id, cleanTitle, pendingName, pendingMime, destination.length()))
                            persist()
                            message = "فایل ذخیره شد."
                        }.onFailure { message = "ذخیره فایل انجام نشد. فضای خالی دستگاه را بررسی کن." }
                    }
                    pendingUri = null
                }) { Text("ذخیره") }
            },
            dismissButton = { TextButton(onClick = { pendingUri = null }) { Text("انصراف") } }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("فایل‌ها فقط روی همین دستگاه و در حافظه خصوصی برنامه نگهداری می‌شوند.")
        Button(onClick = { picker.launch(arrayOf("*/*")) }, modifier = Modifier.fillMaxWidth()) { Text("انتخاب فایل از گوشی") }
        message?.let { Text(it) }
        if (saved.isEmpty()) {
            Text("هنوز فایلی ذخیره نشده است.")
        } else {
            saved.toList().forEach { item ->
                Card(colors = CardDefaults.cardColors(containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(item.title, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                        Text(item.name, style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                        Text(String.format(java.util.Locale.US, "%.1f KB · %s", item.size / 1024.0, item.mime), style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = {
                                val file = directory.listFiles()?.firstOrNull { it.name.startsWith(item.id) }
                                if (file != null) runCatching {
                                    val contentUri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
                                    val view = Intent(Intent.ACTION_VIEW).setDataAndType(contentUri, item.mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    context.startActivity(view)
                                }.onFailure { message = "برنامه‌ای برای بازکردن این نوع فایل پیدا نشد." }
                            }) { Text("باز کردن") }
                            TextButton(onClick = {
                                directory.listFiles()?.firstOrNull { it.name.startsWith(item.id) }?.delete()
                                saved.removeAll { it.id == item.id }
                                persist()
                            }) { Text("حذف") }
                        }
                    }
                }
            }
        }
    }
}
