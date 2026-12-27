package com.damedast.app

import android.os.Bundle
import android.app.Activity
import android.content.Intent
import android.content.Context
import android.net.Uri
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.provider.OpenableColumns
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.animation.animateContentSize
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

private val Accent = Color(0xFF167D8D)
private val Muted = Color(0xFF71808A)
private val ToolItems = listOf(
    ToolItem("ابزارهای روزمره", "تبدیل واحد و ابزارهای سریع", "ابزارهای پایه"),
    ToolItem("اسکن QR کد", "خواندن کدهای QR با دوربین", "QR و کدها"),
    ToolItem("ساخت QR کد", "تبدیل متن و لینک به QR کد", "QR و کدها"),
    ToolItem("مدیریت فایل‌ها", "انتخاب، مشاهده و اشتراک فایل", "فایل و ذخیره‌سازی"),
    ToolItem("ذخیره فایل", "نگهداری فایل‌های شخصی با عنوان دلخواه", "فایل و ذخیره‌سازی"),
    ToolItem("نمایش PDF", "مشاهده صفحات فایل PDF در خود برنامه", "PDF و اسناد"),
    ToolItem("ابزارهای متنی", "ساخت و پردازش متن", "متن و نوشتار"),
    ToolItem("ابزارهای تصویری", "انتخاب و پیش‌نمایش تصویر", "تصویر و رسانه"),
    ToolItem("ماشین حساب", "محاسبات چهار عمل اصلی و عبارت‌های ریاضی", "محاسبه"),
    ToolItem("ابزارهای محاسباتی", "محاسبات و تبدیل واحدها", "محاسبه"),
    ToolItem("ابزارهای برنامه‌ریزی", "مدیریت کارها و زمان", "برنامه‌ریزی")
)
private data class ToolItem(val title: String, val description: String, val category: String)
private data class PlannerTask(val title: String, val done: Boolean = false, val time: String = "", val id: Long = System.currentTimeMillis())
private data class PdfPagePreview(val bitmap: android.graphics.Bitmap, val pageCount: Int)

private fun renderPdfPreview(context: Context, uri: Uri, pageIndex: Int): PdfPagePreview? {
    val descriptor = context.contentResolver.openFileDescriptor(uri, "r") ?: return null
    return descriptor.use { file ->
        PdfRenderer(file).use { renderer ->
            if (renderer.pageCount <= 0) {
                null
            } else {
                val safeIndex = pageIndex.coerceIn(0, renderer.pageCount - 1)
                renderer.openPage(safeIndex).use { page ->
                    val scale = minOf(1.5f, 1600f / maxOf(page.width, page.height).toFloat())
                    val width = (page.width * scale).toInt().coerceAtLeast(1)
                    val height = (page.height * scale).toInt().coerceAtLeast(1)
                    val bitmap = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    PdfPagePreview(bitmap, renderer.pageCount)
                }
            }
        }
    }
}

private fun saveCompressedImage(context: Context, source: android.graphics.Bitmap): Boolean {
    val maxEdge = 1600
    val scale = minOf(1f, maxEdge.toFloat() / maxOf(source.width, source.height).toFloat())
    val outputBitmap = if (scale < 1f) {
        android.graphics.Bitmap.createScaledBitmap(
            source,
            (source.width * scale).toInt().coerceAtLeast(1),
            (source.height * scale).toInt().coerceAtLeast(1),
            true
        )
    } else source

    val values = android.content.ContentValues().apply {
        put(android.provider.MediaStore.Images.Media.DISPLAY_NAME, "damedast-" + System.currentTimeMillis() + ".jpg")
        put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(android.provider.MediaStore.Images.Media.RELATIVE_PATH, android.os.Environment.DIRECTORY_PICTURES + "/DAMEDAST")
            put(android.provider.MediaStore.Images.Media.IS_PENDING, 1)
        }
    }
    val uri = context.contentResolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
    if (uri == null) {
        if (outputBitmap !== source) outputBitmap.recycle()
        return false
    }

    val saved = runCatching {
        context.contentResolver.openOutputStream(uri)?.use { output ->
            outputBitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 80, output)
        } ?: false
    }.getOrDefault(false)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        if (saved) {
            val ready = android.content.ContentValues().apply {
                put(android.provider.MediaStore.Images.Media.IS_PENDING, 0)
            }
            context.contentResolver.update(uri, ready, null, null)
        } else {
            context.contentResolver.delete(uri, null, null)
        }
    } else if (!saved) {
        context.contentResolver.delete(uri, null, null)
    }

    if (outputBitmap !== source) outputBitmap.recycle()
    return saved
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.attributes = window.attributes.apply { preferredRefreshRate = 60f }
        ReminderScheduler.createChannel(this)
        setContent { DamedastApp() }
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 901)
        }
    }
}

@Composable
private fun DamedastApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("damedast_settings", 0) }
    var darkMode by rememberSaveable { mutableStateOf(prefs.getBoolean("dark_mode", false)) }
    val savedTools = remember {
        mutableStateListOf<String>().apply {
            addAll(prefs.getStringSet("saved_tools", emptySet()) ?: emptySet())
        }
    }
    fun toggleSaved(title: String) {
        if (savedTools.contains(title)) savedTools.remove(title) else savedTools.add(title)
        prefs.edit().putStringSet("saved_tools", savedTools.toSet()).apply()
    }
    val colors = if (darkMode) darkColorScheme(
        primary = Color(0xFF65C5CE),
        onPrimary = Color(0xFF082B31),
        background = Color(0xFF101A20),
        surface = Color(0xFF1B2931),
        onSurface = Color(0xFFE7EFF2),
        secondary = Color(0xFFB7C9D0)
    ) else lightColorScheme(
        primary = Accent,
        onPrimary = Color.White,
        background = Color(0xFFF4F7F8),
        surface = Color.White,
        onSurface = Color(0xFF172B3A),
        secondary = Color(0xFF172B3A)
    )
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(colorScheme = colors) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                MainShell(
                    darkMode = darkMode,
                    onDarkModeChange = {
                        darkMode = it
                        prefs.edit().putBoolean("dark_mode", it).apply()
                    },
                    savedTools = savedTools,
                    onToggleSaved = ::toggleSaved
                )
            }
        }
    }
}

@Composable
private fun MainShell(
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    savedTools: List<String>,
    onToggleSaved: (String) -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var search by rememberSaveable { mutableStateOf("") }
    var selectedTool by rememberSaveable { mutableStateOf<String?>(null) }
    val tabs = listOf("خانه", "ابزارها", "ذخیره‌شده", "حساب")
    BackHandler(enabled = selectedTool != null) { selectedTool = null }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                val icons = listOf(Icons.Outlined.Home, Icons.Outlined.Apps, Icons.Outlined.BookmarkBorder, Icons.Outlined.AccountCircle)
                tabs.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index; selectedTool = null },
                        icon = { Icon(icons[index], contentDescription = label) },
                        label = { Text(label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
        }
    ) { padding ->
        if (selectedTool != null) {
            ToolDetailScreen(selectedTool!!, padding, savedTools.contains(selectedTool), { onToggleSaved(selectedTool!!) }) {
                selectedTool = null
            }
        } else when (selectedTab) {
            0 -> HomeScreen(padding, search, { search = it }, { selectedTab = 1 }, savedTools, onToggleSaved, { selectedTool = it })
            1 -> ToolsScreen(padding, search, { search = it }, savedTools, onToggleSaved, { selectedTool = it })
            2 -> SavedScreen(padding, savedTools, onToggleSaved, { selectedTool = it })
            else -> AccountScreen(padding, darkMode, onDarkModeChange)
        }
    }
}

@Composable
private fun HomeScreen(
    padding: PaddingValues, search: String, onSearch: (String) -> Unit, onOpenTools: () -> Unit,
    saved: List<String>, onToggleSaved: (String) -> Unit, onSelect: (String) -> Unit
) {
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Column {
                Text("دم‌دست", color = MaterialTheme.colorScheme.onSurface, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("ابزارهای کاربردی در یک محیط ساده", color = Muted, fontSize = 13.sp)
            }
        }
        item { SearchBox(search, onSearch) }
        item {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF172B3A))) {
                Column(Modifier.padding(22.dp)) {
                    Text("DAMEDAST", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(7.dp))
                    Text("نسخه اندروید ۱۰", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(7.dp))
                    Text("ساختار بومی اندروید با رابط فارسی و راست‌چین", color = Color(0xFFD4E0E5), fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("10.0.0", color = Color(0xFF8DD3D8), fontSize = 12.sp)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("دسته‌های ابزار", color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("مشاهده همه", color = Accent, fontSize = 12.sp, modifier = Modifier.clickable { onOpenTools() }.padding(4.dp))
            }
        }
        items(ToolItems.take(4)) { tool -> ToolCard(tool, saved.contains(tool.title), { onToggleSaved(tool.title) }) { onSelect(tool.title) } }
        
    }
}

@Composable
private fun ToolsScreen(
    padding: PaddingValues, search: String, onSearch: (String) -> Unit, saved: List<String>,
    onToggleSaved: (String) -> Unit, onSelect: (String) -> Unit
) {
    val filtered = ToolItems.filter { it.title.contains(search.trim(), true) || it.description.contains(search.trim(), true) || it.category.contains(search.trim(), true) }
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        item {
            Text("ابزارها", color = MaterialTheme.colorScheme.onSurface, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(13.dp))
            SearchBox(search, onSearch)
        }
        if (filtered.isEmpty()) item { Text("موردی پیدا نشد.", color = Muted, modifier = Modifier.padding(20.dp)) }
        else items(filtered) { tool -> ToolCard(tool, saved.contains(tool.title), { onToggleSaved(tool.title) }) { onSelect(tool.title) } }
    }
}

@Composable
private fun SavedScreen(padding: PaddingValues, saved: List<String>, onToggleSaved: (String) -> Unit, onSelect: (String) -> Unit) {
    val items = ToolItems.filter { saved.contains(it.title) }
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        item { Text("ذخیره‌شده‌ها", color = MaterialTheme.colorScheme.onSurface, fontSize = 25.sp, fontWeight = FontWeight.Bold) }
        if (items.isEmpty()) item {
            Text("هنوز ابزاری ذخیره نکرده‌ای.", color = Muted, modifier = Modifier.padding(vertical = 28.dp))
            Text("برای ذخیره، علامت نشانک کنار هر ابزار را انتخاب کن.", color = Muted, fontSize = 12.sp)
        } else items(items) { tool -> ToolCard(tool, true, { onToggleSaved(tool.title) }) { onSelect(tool.title) } }
    }
}

@Composable
private fun SearchBox(value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(value, onValueChange, Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(16.dp),
        placeholder = { Text("جست‌وجو در ابزارها") }, leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = Muted) })
}

@Composable
private fun ToolCard(tool: ToolItem, isSaved: Boolean, onToggleSaved: () -> Unit, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().animateContentSize().clickable(onClick = onClick), shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 7.dp, top = 12.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(11.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)) {
                Icon(Icons.Outlined.Apps, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(11.dp).size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(tool.title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
                Text(tool.description, color = Muted, fontSize = 11.sp)
            }
            IconButton(onClick = onToggleSaved) {
                Icon(if (isSaved) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (isSaved) "حذف از ذخیره‌شده‌ها" else "ذخیره ابزار",
                    tint = if (isSaved) Accent else Muted)
            }
        }
    }
}

@Composable
private fun ToolDetailScreen(title: String, padding: PaddingValues, isSaved: Boolean, onToggleSaved: () -> Unit, onBack: () -> Unit) {
    var textInput by rememberSaveable { mutableStateOf("") }
    var amountInput by rememberSaveable { mutableStateOf("") }
    var percentInput by rememberSaveable { mutableStateOf("") }
    var calculationResult by rememberSaveable { mutableStateOf<String?>(null) }
    var unitValue by rememberSaveable { mutableStateOf("") }
    var unitCategory by rememberSaveable { mutableStateOf("طول") }
    var unitFrom by rememberSaveable { mutableStateOf("متر") }
    var unitTo by rememberSaveable { mutableStateOf("کیلومتر") }
    var unitResult by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedUri by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedFileName by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedFileSize by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedImage by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var qrInput by rememberSaveable { mutableStateOf("") }
    var qrBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var scannedQr by rememberSaveable { mutableStateOf<String?>(null) }
    var qrError by rememberSaveable { mutableStateOf<String?>(null) }
    var pdfPreview by remember { mutableStateOf<PdfPagePreview?>(null) }
    var pdfPageIndex by rememberSaveable { mutableIntStateOf(0) }
    var pdfError by rememberSaveable { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            selectedUri = uri.toString()
            val fileDetails = runCatching {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val name = cursor.getString(0)
                        val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                        val size = if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) cursor.getLong(sizeIndex) else -1L
                        name to size
                    } else null
                }
            }.getOrNull()
            selectedFileName = fileDetails?.first ?: uri.lastPathSegment
            selectedFileSize = fileDetails?.second?.takeIf { it >= 0 }?.let { size ->
                if (size < 1024L * 1024L) String.format(java.util.Locale.US, "%.1f KB", size / 1024.0)
                else String.format(java.util.Locale.US, "%.2f MB", size / (1024.0 * 1024.0))
            }
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            if (title == "ابزارهای تصویری") {
                selectedImage = runCatching {
                    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                }.getOrNull()
            }
            if (title == "نمایش PDF") {
                pdfPageIndex = 0
                pdfError = null
                pdfPreview = runCatching { renderPdfPreview(context, uri, 0) }.getOrNull()
                if (pdfPreview == null) pdfError = "فایل PDF قابل خواندن نیست."
            }
        }
    }
    val plannerPrefs = remember { context.getSharedPreferences("damedast_planner", 0) }
    val plannerTasks = remember {
        mutableStateListOf<PlannerTask>().apply {
            val stored = runCatching {
                JSONArray(plannerPrefs.getString("tasks", "[]") ?: "[]")
            }.getOrNull()
            if (stored != null) {
                for (index in 0 until stored.length()) {
                    val item = stored.optJSONObject(index) ?: continue
                    val taskTitle = item.optString("title").trim()
                    if (taskTitle.isNotEmpty()) {
                        val restored = PlannerTask(taskTitle, item.optBoolean("done", false), item.optString("time", ""), item.optLong("id", (taskTitle + index).hashCode().toLong()))
                        add(restored)
                        if (!restored.done && restored.time.isNotBlank()) {
                            ReminderScheduler.schedule(context, restored.id, restored.title, restored.time)
                        }
                    }
                }
            }
        }
    }
    var newTask by rememberSaveable { mutableStateOf("") }
    var newTaskTime by rememberSaveable { mutableStateOf("") }
    var editingTaskId by rememberSaveable { mutableStateOf<Long?>(null) }
    var editingTitle by rememberSaveable { mutableStateOf("") }
    var editingTime by rememberSaveable { mutableStateOf("") }
    var showNewTimeDial by rememberSaveable { mutableStateOf(false) }
    var showEditTimeDial by rememberSaveable { mutableStateOf(false) }
    fun savePlannerTasks() {
        val array = JSONArray()
        plannerTasks.forEach { task ->
            array.put(JSONObject().put("id", task.id).put("title", task.title).put("done", task.done).put("time", task.time))
        }
        plannerPrefs.edit().putString("tasks", array.toString()).apply()
    }

    if (editingTaskId != null) {
        AlertDialog(
            onDismissRequest = { editingTaskId = null },
            title = { Text("ویرایش کار") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = editingTitle, onValueChange = { editingTitle = it }, label = { Text("عنوان کار") }, singleLine = true)
                    Button(onClick = { showEditTimeDial = true }) {
                        Text(if (editingTime.isBlank()) "انتخاب ساعت" else "ساعت: $editingTime")
                    }
                    TextButton(onClick = { editingTime = "" }) { Text("حذف ساعت") }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val index = plannerTasks.indexOfFirst { it.id == editingTaskId }
                    if (index >= 0 && editingTitle.isNotBlank()) {
                        val updated = plannerTasks[index].copy(title = editingTitle.trim(), time = editingTime)
                        plannerTasks[index] = updated
                        if (updated.done || updated.time.isBlank()) ReminderScheduler.cancel(context, updated.id)
                        else ReminderScheduler.schedule(context, updated.id, updated.title, updated.time)
                        savePlannerTasks()
                    }
                    editingTaskId = null
                }) { Text("ذخیره") }
            },
            dismissButton = { TextButton(onClick = { editingTaskId = null }) { Text("انصراف") } }
        )
    }

    if (showEditTimeDial) {
        TimeDialDialog(
            initialTime = editingTime,
            onDismiss = { showEditTimeDial = false },
            onConfirm = { editingTime = it; showEditTimeDial = false }
        )
    }
    if (showNewTimeDial) {
        TimeDialDialog(
            initialTime = newTaskTime,
            onDismiss = { showNewTimeDial = false },
            onConfirm = { newTaskTime = it; showNewTimeDial = false }
        )
    }

    LazyColumn(
        Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("بازگشت", color = Accent, modifier = Modifier.clickable { onBack() }.padding(vertical = 5.dp))
            Text(title, color = MaterialTheme.colorScheme.onSurface, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(
                if (isSaved) "این دسته در ذخیره‌شده‌ها قرار دارد." else "می‌توانی این دسته را ذخیره کنی.",
                color = Muted, fontSize = 12.sp
            )
            Text(
                if (isSaved) "حذف از ذخیره‌شده‌ها" else "افزودن به ذخیره‌شده‌ها",
                color = Accent,
                modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { onToggleSaved() }.padding(vertical = 9.dp)
            )
        }

        if (title == "اسکن QR کد") {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("اسکن کد QR", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("با اسکنر امن Google Play Services، کد QR را با دوربین بخوان.", color = Muted, fontSize = 12.sp)
                        Button(onClick = {
                            qrError = null
                            GmsBarcodeScanning.getClient(context).startScan()
                                .addOnSuccessListener { barcode -> scannedQr = barcode.rawValue ?: "محتوایی در کد پیدا نشد." }
                                .addOnCanceledListener { }
                                .addOnFailureListener { qrError = "اسکن انجام نشد. سرویس‌های Google Play را بررسی کن." }
                        }, modifier = Modifier.fillMaxWidth()) { Text("شروع اسکن") }
                        scannedQr?.let { result ->
                            Text("نتیجه اسکن", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                            Text(result, color = MaterialTheme.colorScheme.primary)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = {
                                    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                    clipboard.setPrimaryClip(android.content.ClipData.newPlainText("QR", result))
                                }, modifier = Modifier.weight(1f)) { Text("کپی نتیجه") }
                                androidx.compose.material3.OutlinedButton(onClick = { scannedQr = null }, modifier = Modifier.weight(1f)) { Text("پاک کردن") }
                            }
                        }
                        qrError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    }
                }
            }
        } else if (title == "ساخت QR کد") {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("ساخت کد QR", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        OutlinedTextField(
                            value = qrInput, onValueChange = { qrInput = it; qrBitmap = null; qrError = null },
                            modifier = Modifier.fillMaxWidth(), minLines = 2,
                            label = { Text("متن یا لینک") }, placeholder = { Text("https://example.com") }
                        )
                        Button(onClick = {
                            qrError = null
                            qrBitmap = runCatching {
                                val matrix = QRCodeWriter().encode(qrInput.trim(), BarcodeFormat.QR_CODE, 900, 900)
                                android.graphics.Bitmap.createBitmap(900, 900, android.graphics.Bitmap.Config.ARGB_8888).also { bitmap ->
                                    val pixels = IntArray(900 * 900)
                                    for (y in 0 until 900) for (x in 0 until 900) {
                                        pixels[y * 900 + x] = if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                                    }
                                    bitmap.setPixels(pixels, 0, 900, 0, 0, 900, 900)
                                }
                            }.getOrElse { qrError = "ساخت QR کد ممکن نشد."; null }
                        }, modifier = Modifier.fillMaxWidth(), enabled = qrInput.isNotBlank()) { Text("ساخت QR کد") }
                        qrBitmap?.let { bitmap ->
                            Image(bitmap.asImageBitmap(), contentDescription = "QR code", modifier = Modifier.fillMaxWidth().height(260.dp), contentScale = ContentScale.Fit)
                            Button(onClick = {
                                val values = android.content.ContentValues().apply {
                                    put(android.provider.MediaStore.Images.Media.DISPLAY_NAME, "damedast-qr-${System.currentTimeMillis()}.png")
                                    put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/png")
                                    put(android.provider.MediaStore.Images.Media.RELATIVE_PATH, android.os.Environment.DIRECTORY_PICTURES + "/DAMEDAST")
                                }
                                val uri = context.contentResolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                                if (uri != null) runCatching {
                                    context.contentResolver.openOutputStream(uri)?.use { out -> bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out) }
                                }
                            }, modifier = Modifier.fillMaxWidth()) { Text("ذخیره تصویر QR") }
                        }
                        qrError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    }
                }
            }
        } else if (title == "ابزارهای متنی") {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("شمارشگر متن", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        OutlinedTextField(
                            value = textInput,
                            onValueChange = { textInput = it },
                            modifier = Modifier.fillMaxWidth().height(170.dp),
                            placeholder = { Text("متن خود را اینجا وارد کن") },
                            minLines = 5
                        )
                        val words = textInput.trim().split(Regex("\\s+")).count { it.isNotBlank() }
                        val lines = if (textInput.isEmpty()) 0 else textInput.count { it == '\n' } + 1
                        Text("تعداد نویسه‌ها: ${textInput.length}", color = MaterialTheme.colorScheme.onSurface)
                        Text("تعداد کلمه‌ها: $words", color = MaterialTheme.colorScheme.onSurface)
                        Text("تعداد خط‌ها: $lines", color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        } else if (title == "ابزارهای روزمره") {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("تبدیل واحد", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        androidx.compose.material3.OutlinedButton(onClick = { unitCategory = "طول"; unitFrom = "متر"; unitTo = "کیلومتر"; unitResult = null }, modifier = Modifier.fillMaxWidth()) { Text("طول") }
                        androidx.compose.material3.OutlinedButton(onClick = { unitCategory = "وزن"; unitFrom = "کیلوگرم"; unitTo = "گرم"; unitResult = null }, modifier = Modifier.fillMaxWidth()) { Text("وزن") }
                        androidx.compose.material3.OutlinedButton(onClick = { unitCategory = "دما"; unitFrom = "سلسیوس"; unitTo = "فارنهایت"; unitResult = null }, modifier = Modifier.fillMaxWidth()) { Text("دما") }
                        Text("گروه انتخاب‌شده: $unitCategory", color = Muted, fontSize = 12.sp)
                        OutlinedTextField(value = unitValue, onValueChange = { unitValue = it; unitResult = null }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("مقدار") })
                        val options = when (unitCategory) { "طول" -> listOf("متر", "کیلومتر", "سانتی‌متر", "میلی‌متر"); "وزن" -> listOf("کیلوگرم", "گرم", "تن"); else -> listOf("سلسیوس", "فارنهایت", "کلوین") }
                        androidx.compose.material3.OutlinedButton(onClick = { unitFrom = options[(options.indexOf(unitFrom) + 1).mod(options.size)] ; unitResult = null }, modifier = Modifier.fillMaxWidth()) { Text("واحد مبدأ: $unitFrom (برای تغییر بزن)") }
                        androidx.compose.material3.OutlinedButton(onClick = { unitTo = options[(options.indexOf(unitTo) + 1).mod(options.size)]; unitResult = null }, modifier = Modifier.fillMaxWidth()) { Text("واحد مقصد: $unitTo (برای تغییر بزن)") }
                        Button(onClick = {
                            val value = unitValue.replace(',', '.').toDoubleOrNull()
                            unitResult = if (value == null) "مقدار معتبر وارد کن." else {
                                val base = when (unitCategory) {
                                    "طول" -> value * when (unitFrom) { "کیلومتر" -> 1000.0; "سانتی‌متر" -> 0.01; "میلی‌متر" -> 0.001; else -> 1.0 }
                                    "وزن" -> value * when (unitFrom) { "گرم" -> 0.001; "تن" -> 1000.0; else -> 1.0 }
                                    else -> when (unitFrom) { "فارنهایت" -> (value - 32) * 5 / 9 + 273.15; "کلوین" -> value; else -> value + 273.15 }
                                }
                                val output = when (unitCategory) {
                                    "طول" -> base / when (unitTo) { "کیلومتر" -> 1000.0; "سانتی‌متر" -> 0.01; "میلی‌متر" -> 0.001; else -> 1.0 }
                                    "وزن" -> base / when (unitTo) { "گرم" -> 0.001; "تن" -> 1000.0; else -> 1.0 }
                                    else -> when (unitTo) { "فارنهایت" -> (base - 273.15) * 9 / 5 + 32; "کلوین" -> base; else -> base - 273.15 }
                                }
                                "نتیجه: ${"%.4f".format(java.util.Locale.US, output).trimEnd('0').trimEnd('.') } $unitTo"
                            }
                        }, modifier = Modifier.fillMaxWidth()) { Text("تبدیل") }
                        unitResult?.let { Text(it, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold) }
                    }
                }
            }
        } else if (title == "ماشین حساب") {
            item { CalculatorPanel() }
        } else if (title == "ابزارهای محاسباتی") {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("محاسبه درصد", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("مقدار و درصد را وارد کن تا مقدار درصد محاسبه شود.", color = Muted, fontSize = 12.sp)
                        OutlinedTextField(
                            value = amountInput,
                            onValueChange = { amountInput = it; calculationResult = null },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("مقدار اصلی") }
                        )
                        OutlinedTextField(
                            value = percentInput,
                            onValueChange = { percentInput = it; calculationResult = null },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("درصد") }
                        )
                        Button(
                            onClick = {
                                val amount = amountInput.replace(',', '.').toDoubleOrNull()
                                val percent = percentInput.replace(',', '.').toDoubleOrNull()
                                calculationResult = if (amount == null || percent == null) {
                                    "لطفاً هر دو مقدار را به‌درستی وارد کن."
                                } else {
                                    "نتیجه: ${amount * percent / 100.0}"
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("محاسبه") }
                        calculationResult?.let {
                            Text(it, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("محاسبه‌گر", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("چهار عمل اصلی", color = Muted, fontSize = 12.sp)
                        OutlinedTextField(value = amountInput, onValueChange = { amountInput = it; calculationResult = null }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("عدد اول") })
                        OutlinedTextField(value = percentInput, onValueChange = { percentInput = it; calculationResult = null }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("عدد دوم") })
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("+", "−", "×", "÷").forEach { op ->
                                Button(onClick = {
                                    val a = amountInput.replace(',', '.').toDoubleOrNull(); val b = percentInput.replace(',', '.').toDoubleOrNull()
                                    calculationResult = if (a == null || b == null) "هر دو عدد را درست وارد کن." else if (op == "÷" && b == 0.0) "تقسیم بر صفر ممکن نیست." else "نتیجه: ${when(op) { "+" -> a+b; "−" -> a-b; "×" -> a*b; else -> a/b }}"
                                }, modifier = Modifier.weight(1f)) { Text(op) }
                            }
                        }
                        calculationResult?.let { Text(it, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold) }
                    }
                }
            }
        } else if (title == "ابزارهای متنی") {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("ابزارهای متن", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        OutlinedTextField(value = textInput, onValueChange = { textInput = it }, modifier = Modifier.fillMaxWidth().height(170.dp), placeholder = { Text("متن خود را وارد کن") }, minLines = 5)
                        val words = textInput.trim().split(Regex("\\s+")).count { it.isNotBlank() }
                        Text("نویسه: ${textInput.length}  |  کلمه: $words  |  خط: ${if (textInput.isEmpty()) 0 else textInput.count { it == '\n' } + 1}", color = MaterialTheme.colorScheme.onSurface)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { textInput = textInput.replace(Regex("\\s+"), " ").trim() }, modifier = Modifier.weight(1f)) { Text("پاک‌سازی فاصله‌ها") }
                            Button(onClick = { val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager; clipboard.setPrimaryClip(android.content.ClipData.newPlainText("متن", textInput)) }, modifier = Modifier.weight(1f)) { Text("کپی متن") }
                        }
                    }
                }
            }
        } else if (title == "نمایش PDF") {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("نمایشگر PDF", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("فایل PDF را انتخاب کن تا صفحات آن همین‌جا نمایش داده شوند.", color = Muted, fontSize = 12.sp)
                        Button(onClick = { filePicker.launch(arrayOf("application/pdf")) }, modifier = Modifier.fillMaxWidth()) {
                            Text("انتخاب فایل PDF")
                        }
                        selectedFileName?.let { Text("فایل: $it", color = MaterialTheme.colorScheme.onSurface) }
                        pdfPreview?.let { preview ->
                            Text("صفحه ${pdfPageIndex + 1} از ${preview.pageCount}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                            Image(
                                preview.bitmap.asImageBitmap(),
                                contentDescription = "صفحه PDF",
                                modifier = Modifier.fillMaxWidth().height(440.dp),
                                contentScale = ContentScale.Fit
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                androidx.compose.material3.OutlinedButton(
                                    onClick = {
                                        val nextIndex = (pdfPageIndex - 1).coerceAtLeast(0)
                                        val uri = selectedUri?.let { Uri.parse(it) }
                                        val next = uri?.let { runCatching { renderPdfPreview(context, it, nextIndex) }.getOrNull() }
                                        if (next != null) { pdfPageIndex = nextIndex; pdfPreview = next }
                                    },
                                    enabled = pdfPageIndex > 0,
                                    modifier = Modifier.weight(1f)
                                ) { Text("صفحه قبل") }
                                Button(
                                    onClick = {
                                        val nextIndex = (pdfPageIndex + 1).coerceAtMost(preview.pageCount - 1)
                                        val uri = selectedUri?.let { Uri.parse(it) }
                                        val next = uri?.let { runCatching { renderPdfPreview(context, it, nextIndex) }.getOrNull() }
                                        if (next != null) { pdfPageIndex = nextIndex; pdfPreview = next }
                                    },
                                    enabled = pdfPageIndex < preview.pageCount - 1,
                                    modifier = Modifier.weight(1f)
                                ) { Text("صفحه بعد") }
                            }
                        }
                        pdfError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    }
                }
            }
        } else if (title == "مدیریت فایل‌ها" || title == "ابزارهای تصویری") {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(if (title == "مدیریت فایل‌ها") "انتخاب فایل از دستگاه" else "انتخاب تصویر از دستگاه", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Button(onClick = { filePicker.launch(if (title == "مدیریت فایل‌ها") arrayOf("*/*") else arrayOf("image/*")) }, modifier = Modifier.fillMaxWidth()) { Text(if (title == "مدیریت فایل‌ها") "انتخاب فایل" else "انتخاب تصویر") }
                        selectedFileName?.let {
                            Text("انتخاب‌شده: $it", color = MaterialTheme.colorScheme.onSurface)
                            selectedFileSize?.let { size -> Text("حجم فایل: $size", color = Muted, fontSize = 12.sp) }
                            Text("پاک کردن انتخاب", color = Accent, modifier = Modifier.clickable {
                                selectedUri = null
                                selectedFileName = null
                                selectedFileSize = null
                                selectedImage = null
                            }.padding(vertical = 5.dp))
                        }
                        selectedImage?.let { bitmap ->
                            Image(bitmap.asImageBitmap(), contentDescription = "پیش‌نمایش تصویر", modifier = Modifier.fillMaxWidth().height(220.dp), contentScale = ContentScale.Fit)
                            if (title == "ابزارهای تصویری") {
                                Text("ذخیره نسخه کم‌حجم‌تر؛ اندازه ضلع بلند حداکثر ۱۶۰۰ پیکسل و کیفیت JPEG برابر ۸۰٪.", color = Muted, fontSize = 11.sp)
                                Button(
                                    onClick = {
                                        val saved = saveCompressedImage(context, bitmap)
                                        android.widget.Toast.makeText(
                                            context,
                                            if (saved) "تصویر فشرده‌شده در پوشه Pictures/DAMEDAST ذخیره شد." else "ذخیره تصویر انجام نشد.",
                                            android.widget.Toast.LENGTH_LONG
                                        ).show()
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("فشرده‌سازی و ذخیره تصویر") }
                            }
                        }
                        if (selectedUri != null) {
                            Button(onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse(selectedUri), context.contentResolver.getType(Uri.parse(selectedUri))).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)) } }, modifier = Modifier.fillMaxWidth()) { Text("باز کردن فایل") }
                            Button(onClick = { val uri = Uri.parse(selectedUri); val share = Intent(Intent.ACTION_SEND).setType(context.contentResolver.getType(uri) ?: "*/*").putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION); context.startActivity(Intent.createChooser(share, "اشتراک‌گذاری فایل")) }, modifier = Modifier.fillMaxWidth()) { Text("اشتراک‌گذاری") }
                        }
                    }
                }
            }
        } else if (title == "ذخیره فایل") {
            item { SavedFilesPanel() }
        } else if (title == "ابزارهای برنامه‌ریزی") {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("فهرست کارها", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("کارها روی همین دستگاه ذخیره می‌شوند.", color = Muted, fontSize = 12.sp)
                        OutlinedTextField(
                            value = newTask,
                            onValueChange = { newTask = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("عنوان کار جدید") }
                        )
                        Button(
                            onClick = { showNewTimeDial = true },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (newTaskTime.isBlank()) "انتخاب ساعت (اختیاری)" else "ساعت انتخاب‌شده: $newTaskTime") }
                        Button(
                            onClick = {
                                val value = newTask.trim()
                                if (value.isNotEmpty()) {
                                    val created = PlannerTask(value, time = newTaskTime)
                                    plannerTasks.add(created)
                                    if (created.time.isNotBlank()) ReminderScheduler.schedule(context, created.id, created.title, created.time)
                                    newTask = ""
                                    newTaskTime = ""
                                    savePlannerTasks()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = newTask.isNotBlank()
                        ) { Text("افزودن کار") }
                        if (plannerTasks.isEmpty()) {
                            Text("هنوز کاری ثبت نشده است.", color = Muted, fontSize = 13.sp)
                        } else {
                            Text(
                                "انجام‌شده: ${plannerTasks.count { it.done }} از ${plannerTasks.size}",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("انجام", color = Muted, fontSize = 11.sp)
                                Text("عنوان کار", color = Muted, fontSize = 11.sp)
                                Text("ساعت", color = Muted, fontSize = 11.sp)
                                Text("عملیات", color = Muted, fontSize = 11.sp)
                            }
                            plannerTasks.sortedWith(compareBy<PlannerTask> { if (it.time.isBlank()) "99:99" else it.time }.thenBy { it.title }).forEach { task ->
                                val index = plannerTasks.indexOfFirst { it.id == task.id }
                                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = task.done, onCheckedChange = { checked ->
                                        plannerTasks[index] = task.copy(done = checked)
                                        if (checked) ReminderScheduler.cancel(context, task.id)
                                        else if (task.time.isNotBlank()) ReminderScheduler.schedule(context, task.id, task.title, task.time)
                                        savePlannerTasks()
                                    })
                                    Column(Modifier.weight(1.7f)) {
                                        OutlinedTextField(value = task.title, onValueChange = { typed ->
                                            plannerTasks[index] = task.copy(title = typed)
                                            if (!task.done && task.time.isNotBlank()) ReminderScheduler.schedule(context, task.id, typed, task.time)
                                            savePlannerTasks()
                                        }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("عنوان") })
                                    }
                                    Column(Modifier.weight(0.8f)) {
                                        OutlinedTextField(
                                            value = task.time,
                                            onValueChange = { typedTime ->
                                                if (typedTime.length <= 5 && typedTime.all { it.isDigit() || it == ':' }) {
                                                    plannerTasks[index] = task.copy(time = typedTime)
                                                    val valid = Regex("^([01]?[0-9]|2[0-3]):[0-5][0-9]$").matches(typedTime)
                                                    if (!task.done && valid) ReminderScheduler.schedule(context, task.id, task.title, typedTime)
                                                    else ReminderScheduler.cancel(context, task.id)
                                                    savePlannerTasks()
                                                }
                                            },
                                            modifier = Modifier.width(92.dp),
                                            singleLine = true,
                                            placeholder = { Text("HH:mm") }
                                        )
                                    }
                                    Column {
                                        Text("ویرایش", color = MaterialTheme.colorScheme.primary, modifier = Modifier.clickable {
                                            editingTaskId = task.id
                                            editingTitle = task.title
                                            editingTime = task.time
                                        }.padding(5.dp))
                                        Text("حذف", color = Accent, modifier = Modifier.clickable {
                                            ReminderScheduler.cancel(context, task.id)
                                            plannerTasks.removeAt(index)
                                            savePlannerTasks()
                                        }.padding(5.dp))
                                    }
                                }
                                HorizontalDivider(color = Muted.copy(alpha = 0.15f))
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("این بخش هنوز آماده نشده است.", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                        Text(
                            "برای پیاده‌سازی دقیق امکانات قبلی، سورس نسخه وب DAMEDAST باید به پروژه اضافه شود. در این نسخه ابزار تأییدنشده به‌عنوان قابلیت فعال نمایش داده نمی‌شود.",
                            color = Muted, fontSize = 12.sp, lineHeight = 20.sp
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun TimeDialDialog(
    initialTime: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val parts = initialTime.split(":")
    var selectedHour by rememberSaveable(initialTime) {
        mutableIntStateOf(parts.getOrNull(0)?.toIntOrNull()?.takeIf { it in 0..23 } ?: 12)
    }
    var selectedMinute by rememberSaveable(initialTime) {
        mutableIntStateOf(parts.getOrNull(1)?.toIntOrNull()?.takeIf { it in 0..59 } ?: 0)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("انتخاب زمان") },
        text = {
            Column(
                Modifier.fillMaxWidth().height(440.dp).verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("ساعت", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                CircularNumberDial(
                    values = (12..23).toList() + listOf(0) + (1..11).toList(),
                    selected = selectedHour,
                    formatter = { it.toString().padStart(2, '0') },
                    label = "ساعت",
                    onSelect = { selectedHour = it }
                )
                Text("دقیقه", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                CircularNumberDial(
                    values = (0..59).toList(),
                    selected = selectedMinute,
                    formatter = { it.toString().padStart(2, '0') },
                    label = "دقیقه",
                    onSelect = { selectedMinute = it }
                )
                Text(
                    "زمان انتخاب‌شده: %02d:%02d".format(java.util.Locale.US, selectedHour, selectedMinute),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirm("%02d:%02d".format(java.util.Locale.US, selectedHour, selectedMinute))
            }) { Text("تأیید") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } }
    )
}

@Composable
private fun CircularNumberDial(
    values: List<Int>,
    selected: Int,
    formatter: (Int) -> String,
    label: String,
    onSelect: (Int) -> Unit
) {
    val dialSize = 252.dp
    val center = 126f
    val radius = 105f
    Box(Modifier.size(dialSize), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(216.dp).background(
                MaterialTheme.colorScheme.primary.copy(alpha = 0.06f),
                CircleShape
            )
        )
        values.forEachIndexed { index, value ->
            val angle = (2.0 * Math.PI * index / values.size) - Math.PI / 2.0
            val x = center + radius * kotlin.math.cos(angle).toFloat() - 13f
            val y = center + radius * kotlin.math.sin(angle).toFloat() - 13f
            val isSelected = value == selected
            Box(
                Modifier.offset(x.dp, y.dp).size(26.dp)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        CircleShape
                    )
                    .clickable { onSelect(value) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    formatter(value),
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    fontSize = if (values.size > 24) 7.sp else 10.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = Muted, fontSize = 10.sp)
            Text(
                formatter(selected),
                color = MaterialTheme.colorScheme.primary,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun AccountScreen(padding: PaddingValues, darkMode: Boolean, onDarkModeChange: (Boolean) -> Unit) {
    val context = LocalContext.current
    val settings = remember { context.getSharedPreferences("damedast_settings", 0) }
    val planner = remember { context.getSharedPreferences("damedast_planner", 0) }
    val exportBackup = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) runCatching {
            val saved = JSONArray().apply { (settings.getStringSet("saved_tools", emptySet()) ?: emptySet()).forEach { put(it) } }
            val backup = JSONObject()
                .put("format", "damedast-backup")
                .put("version", 1)
                .put("dark_mode", darkMode)
                .put("saved_tools", saved)
                .put("tasks", JSONArray(planner.getString("tasks", "[]") ?: "[]"))
            context.contentResolver.openOutputStream(uri)?.use { it.write(backup.toString(2).toByteArray(Charsets.UTF_8)) }
        }
    }
    val importBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: error("empty")
            val backup = JSONObject(raw)
            require(backup.optString("format") == "damedast-backup")
            val saved = backup.optJSONArray("saved_tools") ?: JSONArray()
            val savedSet = buildSet { for (i in 0 until saved.length()) add(saved.optString(i)) }
            settings.edit().putStringSet("saved_tools", savedSet).putBoolean("dark_mode", backup.optBoolean("dark_mode", false)).apply()
            planner.edit().putString("tasks", (backup.optJSONArray("tasks") ?: JSONArray()).toString()).apply()
            (context as? Activity)?.recreate()
        }
    }
    Column(Modifier.fillMaxSize().padding(padding).padding(22.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("حساب کاربری", color = MaterialTheme.colorScheme.onSurface, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        ProSubscriptionCard()
        AccountLoginPanel()
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("پشتیبان‌گیری روی دستگاه", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                Text("از فهرست کارها، ابزارهای ذخیره‌شده و تنظیمات یک فایل پشتیبان بساز یا آن را بازیابی کن.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                Button(onClick = { exportBackup.launch("damedast-backup.json") }, modifier = Modifier.fillMaxWidth()) { Text("ساخت فایل پشتیبان") }
                androidx.compose.material3.OutlinedButton(onClick = { importBackup.launch(arrayOf("application/json", "text/*")) }, modifier = Modifier.fillMaxWidth()) { Text("بازیابی فایل پشتیبان") }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(17.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Settings, contentDescription = null, tint = Accent)
                    Spacer(Modifier.width(10.dp))
                    Text("تنظیمات ظاهری", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                }
                HorizontalDivider(Modifier.padding(vertical = 14.dp), color = Muted.copy(alpha = 0.2f))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text("حالت تیره", color = MaterialTheme.colorScheme.onSurface)
                        Text("انتخاب در اجرای بعدی هم حفظ می‌شود", color = Muted, fontSize = 11.sp)
                    }
                    Switch(checked = darkMode, onCheckedChange = onDarkModeChange)
                }
            }
        }
        Text("DAMEDAST Android · 10.0.0", color = Muted, fontSize = 11.sp)
    }
}
