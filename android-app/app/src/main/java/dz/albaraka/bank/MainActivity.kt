package dz.albaraka.bank

import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private val BankGreen = Color(0xFF087443)
private val Ink = Color(0xFF18352A)
private val Soft = Color(0xFFF4F7F5)
private const val OFFICIAL_SITE = "https://www.albaraka-bank.dz/?lang=ar"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BankApp() }
    }
}

@Composable
fun BankApp() {
    var page by remember { mutableStateOf("الرئيسية") }
    MaterialTheme(
        colorScheme = lightColorScheme(primary = BankGreen, background = Soft, surface = Color.White)
    ) {
        Scaffold(
            containerColor = Soft,
            topBar = {
                Column(Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 20.dp, vertical = 16.dp)) {
                    Text("بنك البركة الجزائري", color = BankGreen, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("حلول مصرفية متوافقة مع مبادئ الصيرفة الإسلامية", color = Ink.copy(alpha = .7f), fontSize = 12.sp)
                }
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf(
                        Triple("الرئيسية", Icons.Default.Home, "الرئيسية"),
                        Triple("الخدمات", Icons.Default.AccountBalance, "الخدمات"),
                        Triple("الوكالات", Icons.Default.LocationOn, "الوكالات"),
                        Triple("الموقع", Icons.Default.Language, "الموقع")
                    ).forEach { (label, icon, target) ->
                        NavigationBarItem(
                            selected = page == target,
                            onClick = { page = target },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            when (page) {
                "الموقع" -> OfficialWebsite(Modifier.padding(padding))
                "الخدمات" -> ServicesPage(Modifier.padding(padding))
                "الوكالات" -> InfoPage(
                    Modifier.padding(padding),
                    "شبكة الوكالات",
                    "للاطلاع على عناوين الوكالات ومعلومات الاتصال المحدثة، انتقل إلى الموقع الرسمي.",
                    "فتح الموقع الرسمي"
                ) { page = "الموقع" }
                else -> HomePage(
                    Modifier.padding(padding),
                    onServices = { page = "الخدمات" },
                    onWebsite = { page = "الموقع" },
                    onBranches = { page = "الوكالات" }
                )
            }
        }
    }
}

@Composable
private fun HomePage(modifier: Modifier, onServices: () -> Unit, onWebsite: () -> Unit, onBranches: () -> Unit) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = BankGreen)) {
                Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("مرحباً بكم", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text("اكتشفوا خدمات ومنتجات بنك البركة الجزائري.", color = Color.White, fontSize = 15.sp)
                    Button(onClick = onWebsite, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = BankGreen)) {
                        Text("زيارة الموقع الرسمي")
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                }
            }
        }
        item { Text("اكتشف خدماتنا", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
        item { ActionCard("الخدمات المصرفية", "تعرف على الخدمات والحلول المتاحة", Icons.Default.AccountBalance, onServices) }
        item { ActionCard("الوكالات وأجهزة الصراف", "ابحث عن معلومات الوكالات عبر الموقع الرسمي", Icons.Default.LocationOn, onBranches) }
        item { ActionCard("الموقع الرسمي", "الأخبار والمنتجات والمعلومات المحدثة", Icons.Default.Language, onWebsite) }
        item {
            Text("تنبيه: هذا تطبيق معلوماتي تجريبي مستقل، وليس قناة لإجراء المعاملات البنكية أو إدخال بيانات الحسابات.", color = Color.Gray, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ServicesPage(modifier: Modifier) {
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("الخدمات والمنتجات", fontSize = 22.sp, color = Ink, fontWeight = FontWeight.Bold) }
        item { ActionCard("الحسابات والخدمات", "معلومات حول الحسابات والخدمات المصرفية.", Icons.Default.AccountBalance) { } }
        item { ActionCard("التمويل", "تعرف على حلول التمويل المتاحة وشروطها من المصدر الرسمي.", Icons.Default.Payments) { } }
        item { ActionCard("الخدمات الرقمية", "اطلع على الخدمات الرقمية وطرق الاستفادة منها.", Icons.Default.PhoneAndroid) { } }
        item { Text("للحصول على التفاصيل الدقيقة والمحدثة، يرجى زيارة الموقع الرسمي.", color = Color.Gray, fontSize = 12.sp) }
        item {
            Button(onClick = { openOfficialSite.value?.invoke() }) { Text("زيارة الموقع الرسمي") }
        }
    }
}

private object openOfficialSite { var value: (() -> Unit)? = null }

@Composable
private fun InfoPage(modifier: Modifier, title: String, description: String, action: String, onAction: () -> Unit) {
    Column(modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(title, fontSize = 23.sp, color = Ink, fontWeight = FontWeight.Bold)
        Text(description, fontSize = 15.sp, color = Ink)
        Button(onClick = onAction) { Text(action) }
    }
}

@Composable
private fun ActionCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Icon(icon, contentDescription = null, tint = BankGreen, modifier = Modifier.size(30.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(subtitle, color = Color.Gray, fontSize = 12.sp)
            }
            Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = BankGreen)
        }
    }
}

@Composable
private fun OfficialWebsite(modifier: Modifier) {
    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                webViewClient = WebViewClient()
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                loadUrl(OFFICIAL_SITE)
            }
        },
        update = { }
    )
}
