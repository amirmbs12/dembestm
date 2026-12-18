package com.damedast.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF172B3A)
private val Accent = Color(0xFF167D8D)
private val Canvas = Color(0xFFF4F7F8)
private val Muted = Color(0xFF71808A)
private val ToolItems = listOf(
    ToolItem("ابزارهای روزمره", "ابزارهای عمومی و کاربردی"),
    ToolItem("مدیریت فایل‌ها", "مدیریت و سازمان‌دهی فایل‌ها"),
    ToolItem("ابزارهای متنی", "ساخت و پردازش متن"),
    ToolItem("ابزارهای تصویری", "کار با تصویر و محتوای بصری")
)

private data class ToolItem(val title: String, val description: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DamedastApp() }
    }
}

@Composable
private fun DamedastApp() {
    var darkMode by rememberSaveable { mutableStateOf(false) }
    val colors = if (darkMode) {
        darkColorScheme(
            primary = Color(0xFF65C5CE),
            onPrimary = Color(0xFF082B31),
            background = Color(0xFF101A20),
            surface = Color(0xFF1B2931),
            onSurface = Color(0xFFE7EFF2),
            secondary = Color(0xFFB7C9D0)
        )
    } else {
        lightColorScheme(
            primary = Accent,
            onPrimary = Color.White,
            background = Canvas,
            surface = Color.White,
            onSurface = Ink,
            secondary = Ink
        )
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(colorScheme = colors) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                MainShell(darkMode = darkMode, onDarkModeChange = { darkMode = it })
            }
        }
    }
}

@Composable
private fun MainShell(darkMode: Boolean, onDarkModeChange: (Boolean) -> Unit) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var search by rememberSaveable { mutableStateOf("") }
    var selectedTool by rememberSaveable { mutableStateOf<String?>(null) }
    val tabs = listOf("خانه", "ابزارها", "ذخیره‌شده", "حساب")
    BackHandler(enabled = selectedTool != null) { selectedTool = null }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                val icons = listOf(
                    Icons.Outlined.Home,
                    Icons.Outlined.Apps,
                    Icons.Outlined.BookmarkBorder,
                    Icons.Outlined.AccountCircle
                )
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
            ToolDetailScreen(selectedTool!!, padding, onBack = { selectedTool = null })
        } else {
            when (selectedTab) {
                0 -> HomeScreen(
                    padding = padding,
                    search = search,
                    onSearchChange = { search = it },
                    onOpenTools = { selectedTab = 1 }
                )
                1 -> ToolsScreen(padding, search, onSearchChange = { search = it }, onSelect = { selectedTool = it })
                2 -> EmptyScreen(
                    title = "ذخیره‌شده‌ها",
                    description = "هنوز موردی ذخیره نشده است. پس از فعال‌شدن ابزارها، موارد قابل ذخیره در این بخش نمایش داده می‌شوند.",
                    padding = padding
                )
                else -> AccountScreen(padding, darkMode, onDarkModeChange)
            }
        }
    }
}

@Composable
private fun HomeScreen(
    padding: PaddingValues,
    search: String,
    onSearchChange: (String) -> Unit,
    onOpenTools: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column {
                Text("دم‌دست", color = MaterialTheme.colorScheme.onSurface, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("ابزارهای کاربردی در یک محیط ساده", color = Muted, fontSize = 13.sp)
            }
        }
        item { SearchBox(search, onSearchChange) }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Ink)
            ) {
                Column(Modifier.padding(22.dp)) {
                    Text("نسخه اندروید", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "نسخه ۸ در حال انتقال از وب‌اپلیکیشن به اپلیکیشن اندروید است.",
                        color = Color(0xFFD4E0E5),
                        fontSize = 13.sp,
                        lineHeight = 21.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    Text("نسخه ۸٫۰٫۰", color = Color(0xFF8DD3D8), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("بخش ابزارها", color = MaterialTheme.colorScheme.onSurface, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("مشاهده همه", color = Accent, fontSize = 12.sp, modifier = Modifier.clickable { onOpenTools() }.padding(4.dp))
            }
        }
        items(ToolItems.take(3)) { tool -> ToolCard(tool) { onOpenTools() } }
        item {
            Text(
                "قابلیت‌های نسخه قبلی هنوز به این شاخه منتقل نشده‌اند؛ این بخش تا زمان دریافت سورس قبلی، فهرست اولیه است.",
                color = Muted,
                fontSize = 11.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun ToolsScreen(
    padding: PaddingValues,
    search: String,
    onSearchChange: (String) -> Unit,
    onSelect: (String) -> Unit
) {
    val filtered = ToolItems.filter {
        it.title.contains(search.trim(), ignoreCase = true) ||
            it.description.contains(search.trim(), ignoreCase = true)
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("ابزارها", color = MaterialTheme.colorScheme.onSurface, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(14.dp))
            SearchBox(search, onSearchChange)
        }
        if (filtered.isEmpty()) {
            item { Text("موردی با این عبارت پیدا نشد.", color = Muted, modifier = Modifier.padding(vertical = 24.dp)) }
        } else {
            items(filtered) { tool -> ToolCard(tool) { onSelect(tool.title) } }
        }
        item {
            Text(
                "این دسته‌ها فعلاً ساختار اولیه هستند و تا بررسی سورس نسخه قبلی، ابزار اجرایی به آن‌ها متصل نشده است.",
                color = Muted,
                fontSize = 11.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun SearchBox(value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        placeholder = { Text("جست‌وجو در ابزارها") },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = Muted) }
    )
}

@Composable
private fun ToolCard(tool: ToolItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(tool.title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(Modifier.height(5.dp))
                Text(tool.description, color = Muted, fontSize = 12.sp)
            }
            Spacer(Modifier.width(12.dp))
            Surface(shape = RoundedCornerShape(11.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)) {
                Icon(Icons.Outlined.Apps, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(11.dp).size(22.dp))
            }
        }
    }
}

@Composable
private fun ToolDetailScreen(title: String, padding: PaddingValues, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = MaterialTheme.colorScheme.onSurface, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(
            "این بخش هنوز به قابلیت‌های نسخه قبلی متصل نشده است. برای پیاده‌سازی دقیق، سورس PWA باید بررسی شود.",
            color = Muted,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(22.dp))
        Text("بازگشت به فهرست ابزارها", color = Accent, modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { onBack() }.padding(10.dp))
    }
}

@Composable
private fun AccountScreen(padding: PaddingValues, darkMode: Boolean, onDarkModeChange: (Boolean) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("حساب کاربری", color = MaterialTheme.colorScheme.onSurface, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(18.dp)) {
            Row(Modifier.fillMaxWidth().padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.AccountCircle, contentDescription = null, tint = Accent, modifier = Modifier.size(36.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("حساب مهمان", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                    Text("ورود و همگام‌سازی هنوز فعال نشده است", color = Muted, fontSize = 11.sp)
                }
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
                        Text("تغییر ظاهر برنامه", color = Muted, fontSize = 11.sp)
                    }
                    Switch(checked = darkMode, onCheckedChange = onDarkModeChange)
                }
            }
        }
        Text("DAMEDAST Android · 8.0.0", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun EmptyScreen(title: String, description: String, padding: PaddingValues) {
    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = MaterialTheme.colorScheme.onSurface, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(description, color = Muted, fontSize = 14.sp, lineHeight = 22.sp, textAlign = TextAlign.Center)
    }
}
