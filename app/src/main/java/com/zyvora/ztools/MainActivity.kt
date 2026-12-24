package com.zyvora.ztools

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import java.security.SecureRandom

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Python.isStarted()) Python.start(AndroidPlatform(this))
        setContent { ZToolsApp() }
    }
}
private val Navy = Color(0xFF101A2C)
private val Blue = Color(0xFF3678F6)

@Composable
fun ZToolsApp() {
    var page by remember { mutableStateOf("Home") }
    MaterialTheme(colorScheme = darkColorScheme(primary = Blue, background = Navy, surface = Color(0xFF1B2940))) {
        Scaffold(containerColor = Navy, bottomBar = {
            NavigationBar(containerColor = Color(0xFF172338)) {
                listOf("Home", "Security", "Notes", "Python").forEach {
                    NavigationBarItem(selected = page == it, onClick = { page = it }, icon = {}, label = { Text(it) })
                }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp)) {
                Text("ZTools", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Offline toolbox by ZYVORA", color = Color.LightGray, fontSize = 13.sp)
                Spacer(Modifier.height(22.dp))
                when (page) {
                    "Security" -> SecurityPage()
                    "Notes" -> NotesPage()
                    "Python" -> PythonPage()
                    else -> HomePage { page = it }
                }
            }
        }
    }
}
@Composable
fun ToolCard(title: String, description: String, action: () -> Unit) {
    Card(onClick = action, modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2940))) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
            Text(description, color = Color.LightGray, fontSize = 12.sp)
        }
    }
}
@Composable
fun HomePage(onOpen: (String) -> Unit) {
    Text("ابزارهای آفلاین", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    ToolCard("امنیت و رمزها", "تولید رمز و سنجش قدرت آن") { onOpen("Security") }
    ToolCard("یادداشت‌ها", "یادداشت‌های ذخیره‌شده روی دستگاه") { onOpen("Notes") }
    ToolCard("اجرای Python", "اجرای کد Python به‌صورت محلی و آفلاین") { onOpen("Python") }
    ToolCard("تایمر و کرنومتر", "در نسخه بعدی") { }
    ToolCard("QR و بارکد", "در نسخه بعدی") { }
    ToolCard("رمزنگاری فایل و گاوصندوق", "در نسخه بعدی") { }
    Text("نسخه توسعه‌ای 0.1.0 — قابلیت‌ها به‌تدریج تکمیل می‌شوند.", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.padding(top = 18.dp))
}
@Composable
fun SecurityPage() {
    var password by remember { mutableStateOf("") }
    var length by remember { mutableFloatStateOf(20f) }
    var candidate by remember { mutableStateOf("") }
    var strength by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("تولید رمز عبور", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("طول رمز: ${length.toInt()}", color = Color.White)
        Slider(value = length, onValueChange = { length = it }, valueRange = 8f..64f)
        Button(onClick = { password = Passwords.generate(length.toInt()) }) { Text("تولید رمز امن") }
        if (password.isNotEmpty()) Text(password, color = Color(0xFF8DB4FF), fontSize = 16.sp)
        HorizontalDivider(color = Color.Gray)
        Text("بررسی قدرت رمز", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(value = candidate, onValueChange = { candidate = it }, label = { Text("رمز موردنظر") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = { strength = Passwords.strength(candidate) }, enabled = candidate.isNotBlank()) { Text("بررسی قدرت") }
        if (strength.isNotEmpty()) Text(strength, color = Color.White)
    }
}
@Composable
fun NotesPage() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("ztools_notes", android.content.Context.MODE_PRIVATE) }
    var note by remember { mutableStateOf(prefs.getString("note", "") ?: "") }
    var status by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("یادداشت آفلاین", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(value = note, onValueChange = { note = it }, modifier = Modifier.fillMaxWidth().height(220.dp), label = { Text("یادداشت شما") })
        Button(onClick = { prefs.edit().putString("note", note).apply(); status = "ذخیره شد" }) { Text("ذخیره روی دستگاه") }
        Text(status, color = Color(0xFF8BE0A2))
    }
}
@Composable
fun PythonPage() {
    var code by remember { mutableStateOf("print('Hello from ZTools!')\nprint(2 + 2)") }
    var output by remember { mutableStateOf("خروجی اینجا نمایش داده می‌شود.") }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Python Runner", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(value = code, onValueChange = { code = it }, modifier = Modifier.fillMaxWidth().height(220.dp), label = { Text("کد Python") })
        Button(onClick = {
            output = try { Python.getInstance().getModule("ztools_runner").callAttr("run_code", code).toString() }
            catch (e: Exception) { "خطا: ${e.message}" }
        }) { Text("▶ اجرای کد") }
        Text("خروجی", color = Color.White, fontWeight = FontWeight.Bold)
        Surface(color = Color(0xFF07111F), shape = MaterialTheme.shapes.medium) {
            Text(output, color = Color(0xFF9FE6B0), modifier = Modifier.fillMaxWidth().padding(12.dp))
        }
    }
}
private object Passwords {
    private const val CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%&*+-_"
    fun generate(length: Int): String {
        val random = SecureRandom()
        return buildString { repeat(length) { append(CHARS[random.nextInt(CHARS.length)]) } }
    }
    fun strength(value: String): String {
        var score = 0
        if (value.length >= 8) score++
        if (value.length >= 12) score++
        if (value.any { it.isLowerCase() } && value.any { it.isUpperCase() }) score++
        if (value.any { it.isDigit() }) score++
        if (value.any { !it.isLetterOrDigit() }) score++
        return when (score) { in 0..1 -> "ضعیف"; 2 -> "متوسط"; 3, 4 -> "خوب"; else -> "قوی" }
    }
}
