package com.damedast.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF172B3A)
private val Accent = Color(0xFF167D8D)
private val Canvas = Color(0xFFF4F7F8)
private val Muted = Color(0xFF71808A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DamedastApp() }
    }
}

@Composable
private fun DamedastApp() {
    val colors = lightColorScheme(
        primary = Accent,
        onPrimary = Color.White,
        background = Canvas,
        surface = Color.White,
        onSurface = Ink,
        secondary = Ink
    )
    MaterialTheme(colorScheme = colors) {
        Surface(modifier = Modifier.fillMaxSize(), color = Canvas) {
            MainShell()
        }
    }
}

@Composable
private fun MainShell() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("خانه", "ابزارها", "ذخیره‌شده", "حساب")
    Scaffold(
        containerColor = Canvas,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                val icons = listOf(
                    Icons.Outlined.Home,
                    Icons.Outlined.Apps,
                    Icons.Outlined.BookmarkBorder,
                    Icons.Outlined.AccountCircle
                )
                tabs.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(icons[index], contentDescription = label) },
                        label = { Text(label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Accent,
                            selectedTextColor = Accent,
                            indicatorColor = Color(0xFFE4F1F2),
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
        }
    ) { padding ->
        when (selectedTab) {
            0 -> HomeScreen(padding)
            1 -> PlaceholderScreen("ابزارها", "ابزارهای دم‌دست پس از بررسی نسخه قبلی اینجا قرار می‌گیرند.", padding)
            2 -> PlaceholderScreen("ذخیره‌شده‌ها", "محتوایی که ذخیره می‌کنی در این بخش نمایش داده می‌شود.", padding)
            else -> PlaceholderScreen("حساب کاربری", "اطلاعات حساب و تنظیمات اشتراک در این بخش قرار می‌گیرد.", padding)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(padding: PaddingValues) {
    var search by remember { mutableStateOf("") }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("دم‌دست", color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                    Text("ابزارهای کاربردی، در یک محیط ساده", color = Muted, fontSize = 13.sp)
                }
                Surface(shape = CircleShape, color = Color.White) {
                    Icon(
                        Icons.Outlined.AccountCircle,
                        contentDescription = "حساب کاربری",
                        tint = Accent,
                        modifier = Modifier.padding(10.dp).size(28.dp)
                    )
                }
            }
        }
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                placeholder = { Text("جست‌وجو در ابزارها") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = Muted) }
            )
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Ink)
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text("فضای کاری تو", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "ابزارهای موردنیازت را از بخش ابزارها پیدا کن.",
                        color = Color(0xFFD4E0E5),
                        fontSize = 13.sp,
                        lineHeight = 21.sp
                    )
                    Spacer(Modifier.height(18.dp))
                    Text("نسخه ۸٫۰", color = Color(0xFF8DD3D8), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        item {
            Text("دسترسی سریع", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickToolCard("ابزارهای روزمره", "دسترسی به مجموعه ابزارهای کاربردی", "01")
                QuickToolCard("مدیریت فایل‌ها", "بخش فایل‌ها پس از اتصال قابلیت‌های قبلی فعال می‌شود", "02")
                QuickToolCard("تنظیمات", "زبان، ظاهر و تنظیمات برنامه", "03")
            }
        }
        item {
            Text(
                "این صفحه فعلاً اسکلت رابط نسخه ۸ است؛ ابزارها تا زمان بررسی سورس نسخه قبلی به‌صورت آزمایشی نمایش داده می‌شوند.",
                color = Muted,
                fontSize = 11.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Start
            )
        }
    }
}

@Composable
private fun QuickToolCard(title: String, description: String, number: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(Modifier.height(5.dp))
                Text(description, color = Muted, fontSize = 11.sp, lineHeight = 17.sp)
            }
            Spacer(Modifier.width(12.dp))
            BoxNumber(number)
        }
    }
}

@Composable
private fun BoxNumber(number: String) {
    Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFE8F2F3)) {
        Text(number, color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp))
    }
}

@Composable
private fun PlaceholderScreen(title: String, description: String, padding: PaddingValues) {
    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(description, color = Muted, fontSize = 14.sp, lineHeight = 22.sp, textAlign = TextAlign.Center)
    }
}
