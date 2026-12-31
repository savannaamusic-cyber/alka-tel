package com.alkatel.app.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alkatel.app.R
import com.alkatel.app.data.ContactExport
import com.alkatel.app.data.ContactItem
import com.alkatel.app.data.ContactsRepository
import com.alkatel.app.data.NumberGenerator
import com.alkatel.app.data.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class Screen(val title: String) {
    Splash("ALKA TEL"),
    Dashboard("ALKA TEL"),
    CountryFilter("فیلتر کد کشور"),
    KeywordFilter("فیلتر کلمه کلیدی"),
    Generator("تولید شماره"),
    Selection("انتخاب مخاطب‌ها"),
    Backup("پشتیبان‌گیری و خروجی"),
    Settings("تنظیمات")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlkaApp(
    viewModel: ContactsViewModel,
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit
) {
    val state by viewModel.state.collectAsState()
    var screen by remember { mutableStateOf(Screen.Splash) }

    LaunchedEffect(Unit) {
        delay(1300)
        screen = Screen.Dashboard
    }
    LaunchedEffect(hasPermission) {
        if (hasPermission) viewModel.refresh()
    }

    if (screen == Screen.Splash) {
        SplashScreen()
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(screen.title, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    if (screen != Screen.Dashboard) {
                        IconButton(onClick = { screen = Screen.Dashboard }) {
                            Icon(
                                Icons.Filled.ArrowBack,
                                contentDescription = "بازگشت",
                                // In RTL the back arrow points right.
                                modifier = Modifier.graphicsLayer(scaleX = -1f)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "به‌روزرسانی مخاطب‌ها")
                    }
                    IconButton(onClick = { screen = Screen.Settings }) {
                        Icon(Icons.Filled.Settings, contentDescription = "تنظیمات")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (screen) {
                Screen.Dashboard -> DashboardScreen(
                    state = state,
                    hasPermission = hasPermission,
                    onRequestPermission = onRequestPermission,
                    onNavigate = { screen = it },
                    onRefresh = { viewModel.refresh() }
                )
                Screen.CountryFilter -> CountryFilterScreen(
                    onApply = { input ->
                        viewModel.applyCountryCodeFilter(input)
                        screen = Screen.Selection
                    }
                )
                Screen.KeywordFilter -> KeywordFilterScreen(
                    onApply = { input ->
                        viewModel.applyKeywordFilter(input)
                        screen = Screen.Selection
                    }
                )
                Screen.Generator -> GeneratorScreen(
                    hasPermission = hasPermission,
                    onRequestPermission = onRequestPermission,
                    onContactsSaved = { viewModel.refresh() }
                )
                Screen.Selection -> SelectionScreen(
                    state = state,
                    viewModel = viewModel,
                    onOpenBackup = { screen = Screen.Backup }
                )
                Screen.Backup -> BackupScreen(state = state)
                Screen.Settings -> SettingsScreen(
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange
                )
                Screen.Splash -> Unit
            }

            if (state.isLoading || state.isDeleting) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Card(shape = RoundedCornerShape(20.dp)) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator()
                            Spacer(Modifier.height(12.dp))
                            Text(
                                if (state.isDeleting) "در حال حذف مخاطب‌ها…" else "در حال بارگذاری مخاطب‌ها…"
                            )
                        }
                    }
                }
            }
        }
    }

    state.errorMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { viewModel.clearMessages() },
            title = { Text("مشکلی پیش آمد") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearMessages() }) { Text("باشه") }
            }
        )
    }
}

@Composable
private fun SplashScreen() {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0B1220), Color(0xFF0B3B5E), Color(0xFF0284C7))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(visible = visible, enter = fadeIn()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(R.drawable.alka_logo),
                    contentDescription = "نشان ALKA",
                    modifier = Modifier.height(280.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "ALKA TEL",
                    color = Color.White,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "مخاطب‌های تو، کنترل تو",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
private fun DashboardScreen(
    state: ContactsUiState,
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    onNavigate: (Screen) -> Unit,
    onRefresh: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.alka_logo),
                    contentDescription = "نشان ALKA",
                    modifier = Modifier.height(88.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "مدیریت مخاطب‌ها",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "مخاطب‌ها را با کد کشور یا کلمه کلیدی فیلتر کن، پشتیبان بگیر و " +
                            "فقط همان‌هایی را حذف کن که تأیید می‌کنی. همه‌چیز روی همین گوشی می‌ماند.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        if (!hasPermission) {
            AlkaCard {
                Text("دسترسی مخاطب لازم است", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    "ALKA TEL دفترچه تلفن را مستقیم از همین گوشی می‌خواند " +
                        "(گوگل، سیم‌کارت و حساب‌های همگام دیگر). هیچ چیزی آپلود نمی‌شود."
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = onRequestPermission) { Text("دادن دسترسی") }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                modifier = Modifier.weight(1f),
                value = state.allContacts.size.toString(),
                label = "مخاطب بارگذاری‌شده"
            )
            StatCard(
                modifier = Modifier.weight(1f),
                value = state.filteredContacts.size.toString(),
                label = "نتیجه فعلی"
            )
            StatCard(
                modifier = Modifier.weight(1f),
                value = state.selectedRawIds.size.toString(),
                label = "انتخاب‌شده"
            )
        }

        state.statusMessage?.let { message ->
            Text(message, style = MaterialTheme.typography.bodyMedium)
        }

        NavCard(
            icon = Icons.Filled.Phone,
            title = "تولید شماره",
            subtitle = "از روی شماره نمونه یا کد کشور، شماره‌های هم‌پیش‌شماره بساز و در مخاطب‌ها ذخیره کن",
            onClick = { onNavigate(Screen.Generator) }
        )
        NavCard(
            icon = Icons.Filled.Search,
            title = "فیلتر کد کشور",
            subtitle = "پیدا کردن مخاطب‌ها با پیش‌شماره‌هایی مثل ‎+7 و ‎+98 و ‎+44",
            onClick = { onNavigate(Screen.CountryFilter) }
        )
        NavCard(
            icon = Icons.Filled.Person,
            title = "فیلتر کلمه کلیدی",
            subtitle = "پیدا کردن مخاطب‌هایی که نامشان unknown یا spam یا test دارد",
            onClick = { onNavigate(Screen.KeywordFilter) }
        )
        NavCard(
            icon = Icons.Filled.CheckCircle,
            title = "بررسی نتایج",
            subtitle = "پیش‌نمایش، انتخاب و حذف با تأیید",
            onClick = { onNavigate(Screen.Selection) }
        )
        NavCard(
            icon = Icons.Filled.Refresh,
            title = "پشتیبان‌گیری و خروجی",
            subtitle = "ذخیره مخاطب‌ها به صورت CSV یا VCF پیش از حذف",
            onClick = { onNavigate(Screen.Backup) }
        )

        OutlinedButton(onClick = onRefresh, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Refresh, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text("به‌روزرسانی مخاطب‌ها از گوشی")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CountryFilterScreen(onApply: (String) -> Unit) {
    var input by remember { mutableStateOf("") }
    val examples = listOf(98, 7, 61, 44, 1, 49)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "یک یا چند کد کشور را با ویرگول جدا کن و وارد کن. " +
                "شماره‌هایی که با 0044 ذخیره شده‌اند خودکار مثل ‎+44 حساب می‌شوند.",
            style = MaterialTheme.typography.bodyMedium
        )
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("کدهای کشور") },
            placeholder = { Text("+98, +7, +44, +1") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = false,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            examples.forEach { code ->
                val label = "${NumberGenerator.flagForCallingCode(code)} +$code"
                FilterChip(
                    selected = input.contains("+$code"),
                    onClick = {
                        input = if (input.isBlank()) "+$code" else "$input, +$code"
                    },
                    label = { Text(label) }
                )
            }
        }
        Button(
            onClick = { onApply(input) },
            modifier = Modifier.fillMaxWidth(),
            enabled = input.isNotBlank()
        ) {
            Icon(Icons.Filled.Search, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text("پیدا کردن مخاطب‌های منطبق")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KeywordFilterScreen(onApply: (String) -> Unit) {
    var input by remember { mutableStateOf("") }
    val examples = listOf("unknown", "spam", "test", "unwanted")
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "یک یا چند کلمه کلیدی را با ویرگول جدا کن و وارد کن. جستجو به بزرگی و " +
                "کوچکی حروف حساس نیست و هم نام دقیق و هم بخشی از نام را پیدا می‌کند.",
            style = MaterialTheme.typography.bodyMedium
        )
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("کلمه‌های کلیدی") },
            placeholder = { Text("unknown, spam, test") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = false
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            examples.forEach { keyword ->
                FilterChip(
                    selected = input.contains(keyword, ignoreCase = true),
                    onClick = {
                        input = if (input.isBlank()) keyword else "$input, $keyword"
                    },
                    label = { Text(keyword) }
                )
            }
        }
        Button(
            onClick = { onApply(input) },
            modifier = Modifier.fillMaxWidth(),
            enabled = input.isNotBlank()
        ) {
            Icon(Icons.Filled.Search, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text("پیدا کردن مخاطب‌های منطبق")
        }
    }
}

/** Phone numbers always render left-to-right inside the RTL UI. */
@Composable
private fun LtrText(
    text: String,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight? = null,
    color: Color = Color.Unspecified
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(text, modifier = modifier, fontWeight = fontWeight, color = color)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GeneratorScreen(
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    onContactsSaved: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val export = rememberExporter()
    val repository = remember(context) { ContactsRepository(context.applicationContext) }

    var sampleInput by remember { mutableStateOf("") }
    val info = remember(sampleInput) { NumberGenerator.analyze(sampleInput) }
    var keepDigits by remember(info) {
        mutableStateOf(info?.defaultKeepDigits ?: 0)
    }
    var countInput by remember { mutableStateOf("100") }
    var namePrefix by remember { mutableStateOf("ALKA") }
    var generated by remember { mutableStateOf<List<String>>(emptyList()) }
    var generatedFlag by remember { mutableStateOf("🌐") }
    var isGenerating by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var saveProgress by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var showSaveConfirm by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val requestedCount = countInput.filter { it.isDigit() }.toIntOrNull()
        ?.coerceIn(1, 5000) ?: 0

    fun generate() {
        val current = info ?: return
        if (requestedCount <= 0 || isGenerating) return
        isGenerating = true
        statusMessage = null
        scope.launch {
            val result = withContext(Dispatchers.Default) {
                NumberGenerator.generate(current, keepDigits, requestedCount)
            }
            generated = result
            generatedFlag = current.flagEmoji
            isGenerating = false
            statusMessage = if (result.isEmpty()) {
                "شماره معتبری با این پیش‌شماره ساخته نشد؛ رقم‌های ثابت را کمتر کن."
            } else {
                "${result.size} شماره ساخته شد."
            }
        }
    }

    fun saveToContacts() {
        if (generated.isEmpty() || isSaving) return
        isSaving = true
        saveProgress = 0 to generated.size
        statusMessage = null
        val prefix = namePrefix.trim().ifBlank { "ALKA" }
        val numbers = generated
        scope.launch {
            try {
                val report = repository.insertGeneratedContacts(prefix, numbers) { done, total ->
                    saveProgress = done to total
                }
                statusMessage = buildString {
                    append("${report.successCount} مخاطب با نام «$prefix» ذخیره شد.")
                    if (report.failureCount > 0) {
                        append(" ذخیره ${report.failureCount} مخاطب ناموفق بود.")
                    }
                }
                onContactsSaved()
            } catch (e: SecurityException) {
                statusMessage = "برای ذخیره در مخاطب‌ها، دسترسی مخاطب لازم است."
            } catch (e: Exception) {
                statusMessage = "ذخیره ناموفق بود: ${e.message ?: "خطای نامشخص"}"
            } finally {
                isSaving = false
                saveProgress = null
            }
        }
    }

    fun onlinePrefixSearch() {
        val current = info
        val query = if (current != null) {
            val fixed = current.nationalDigits.take(keepDigits)
            "+${current.callingCode} $fixed operator prefix"
        } else {
            sampleInput.trim()
        }
        if (query.isBlank()) return
        try {
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/search?q=" + Uri.encode(query))
            )
            context.startActivity(intent)
        } catch (e: Exception) {
            statusMessage = "مرورگری برای باز کردن جستجو پیدا نشد."
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                "یک شماره نمونه بده (مثل ‎+79123456789) یا فقط کد کشور را وارد کن (مثل ‎+7). " +
                    "برنامه کد کشور و پیش‌شماره اپراتور را ثابت نگه می‌دارد و بقیه رقم‌ها را " +
                    "به‌صورت تصادفی و معتبر تولید می‌کند. تولید شماره کاملاً آفلاین و روی گوشی انجام می‌شود.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(98, 7, 1, 44, 49, 971, 90).forEach { code ->
                    FilterChip(
                        selected = sampleInput.trim() == "+$code",
                        onClick = { sampleInput = "+$code" },
                        label = {
                            Text(
                                "${NumberGenerator.flagForCallingCode(code)} +$code " +
                                    NumberGenerator.countryNameForCallingCode(code)
                            )
                        }
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = sampleInput,
                onValueChange = { sampleInput = it },
                label = { Text("شماره نمونه یا کد کشور") },
                placeholder = { Text("+79123456789 یا +7") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )
        }

        if (sampleInput.isNotBlank() && info == null) {
            item {
                Text(
                    "این ورودی شناخته نشد. شماره را با کد کشور وارد کن؛ مثلاً ‎+989123456789 یا فقط ‎+98.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        if (info != null) {
            item {
                AlkaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(info.flagEmoji, fontSize = 30.sp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                "${info.countryNameFa} ‎(+${info.callingCode})",
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "نوع شماره: ${info.typeLabelFa} • " +
                                    if (info.isValid) "شماره معتبر است" else "شماره نمونه معتبر نیست",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    LtrText(info.e164, fontWeight = FontWeight.SemiBold)
                    if (info.fromCountryCodeOnly) {
                        Text(
                            "فقط کد کشور داده شد؛ از شماره نمونه همین کشور برای طول و پیش‌شماره استفاده می‌شود.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            item {
                AlkaCard {
                    Text(
                        "رقم‌های ثابت بعد از کد کشور: $keepDigits رقم",
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    val fixed = info.nationalDigits.take(keepDigits)
                    val randomCount = info.nationalDigits.length - keepDigits
                    LtrText(
                        "+${info.callingCode} $fixed" + "•".repeat(randomCount),
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "پیش‌شماره ثابت می‌ماند و $randomCount رقم آخر تصادفی ساخته می‌شود.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (info.maxKeepDigits > 0) {
                        Slider(
                            value = keepDigits.toFloat(),
                            onValueChange = { keepDigits = it.toInt() },
                            valueRange = 0f..info.maxKeepDigits.toFloat(),
                            steps = (info.maxKeepDigits - 1).coerceAtLeast(0)
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = countInput,
                    onValueChange = { countInput = it.filter { ch -> ch.isDigit() }.take(4) },
                    label = { Text("تعداد شماره (تا 5000)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Button(
                    onClick = { generate() },
                    enabled = info != null && requestedCount > 0 && !isGenerating
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.size(8.dp))
                        Text("در حال تولید…")
                    } else {
                        Text("تولید شماره")
                    }
                }
            }
        }

        item {
            Column {
                OutlinedButton(
                    onClick = { onlinePrefixSearch() },
                    enabled = sampleInput.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Search, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text("جستجوی اینترنتی پیش‌شماره")
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "فقط با زدن این دکمه، جستجو در مرورگر گوشی باز می‌شود؛ شماره‌ها خودکار جایی فرستاده نمی‌شوند.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        statusMessage?.let { message ->
            item { Text(message, style = MaterialTheme.typography.bodyMedium) }
        }

        if (generated.isNotEmpty()) {
            item {
                AlkaCard {
                    Text(
                        "$generatedFlag ${generated.size} شماره تولیدشده",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = namePrefix,
                        onValueChange = { namePrefix = it },
                        label = { Text("پیشوند نام مخاطب‌ها") },
                        placeholder = { Text("ALKA") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "مخاطب‌ها با نام‌هایی مثل «${namePrefix.trim().ifBlank { "ALKA" }} 1» ذخیره می‌شوند.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(12.dp))
                    if (!hasPermission) {
                        Button(
                            onClick = onRequestPermission,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("دادن دسترسی مخاطب برای ذخیره") }
                        Spacer(Modifier.height(8.dp))
                    }
                    Button(
                        onClick = { showSaveConfirm = true },
                        enabled = hasPermission && !isSaving,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Person, contentDescription = null)
                        Spacer(Modifier.size(8.dp))
                        Text("ذخیره در مخاطب‌ها (${generated.size} شماره)")
                    }
                    if (isSaving) {
                        Spacer(Modifier.height(12.dp))
                        val progress = saveProgress
                        if (progress != null && progress.second > 0) {
                            LinearProgressIndicator(
                                progress = { progress.first.toFloat() / progress.second },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(6.dp))
                            Text("در حال ذخیره… ${progress.first} از ${progress.second}")
                        } else {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            Text("در حال ذخیره…")
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            clipboard.setText(AnnotatedString(generated.joinToString("\n")))
                            statusMessage = "همه شماره‌ها کپی شد."
                        }) { Text("کپی همه") }
                        OutlinedButton(onClick = {
                            export.exportCsv(
                                "alka-tel-generated-numbers.csv",
                                ContactExport.generatedToCsv(
                                    namePrefix.trim().ifBlank { "ALKA" },
                                    generated
                                )
                            )
                        }) { Text("خروجی CSV") }
                        OutlinedButton(onClick = {
                            export.exportVcf(
                                "alka-tel-generated-numbers.vcf",
                                ContactExport.generatedToVcf(
                                    namePrefix.trim().ifBlank { "ALKA" },
                                    generated
                                )
                            )
                        }) { Text("خروجی VCF") }
                    }
                }
            }

            itemsIndexed(generated) { index, number ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(generatedFlag)
                        Spacer(Modifier.width(10.dp))
                        LtrText(number, modifier = Modifier.weight(1f))
                        Text(
                            "${index + 1}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Text(
                "شماره‌های تولیدشده نمونه‌های تصادفی برای تست هستند و ممکن است متعلق به افراد واقعی باشند؛ مسئولانه استفاده کن.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showSaveConfirm) {
        AlertDialog(
            onDismissRequest = { showSaveConfirm = false },
            title = { Text("ذخیره در مخاطب‌ها؟") },
            text = {
                Text(
                    "${generated.size} شماره با نام‌هایی مثل " +
                        "«${namePrefix.trim().ifBlank { "ALKA" }} 1» تا " +
                        "«${namePrefix.trim().ifBlank { "ALKA" }} ${generated.size}» " +
                        "به مخاطب‌های گوشی اضافه می‌شود."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showSaveConfirm = false
                    saveToContacts()
                }) { Text("ذخیره کن") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveConfirm = false }) { Text("انصراف") }
            }
        )
    }
}

@Composable
private fun SelectionScreen(
    state: ContactsUiState,
    viewModel: ContactsViewModel,
    onOpenBackup: () -> Unit
) {
    var showConfirm by remember { mutableStateOf(false) }
    val export = rememberExporter()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (state.filterDescription.isNotBlank()) {
            Text(state.filterDescription, fontWeight = FontWeight.SemiBold)
        }
        Text(
            "${state.filteredContacts.size} مخاطب منطبق • ${state.selectedRawIds.size} انتخاب‌شده",
            style = MaterialTheme.typography.bodyMedium
        )

        state.lastDeletionReport?.let { report ->
            AlkaCard {
                Text("نتیجه حذف", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("حذف‌شده: ${report.successCount} • ناموفق: ${report.failureCount}")
                report.results.filter { !it.success }.take(5).forEach { result ->
                    Text(
                        "• ${result.contact.displayName}: ${result.error ?: "ناموفق"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { viewModel.selectAllFiltered() },
                enabled = state.filteredContacts.isNotEmpty()
            ) { Text("انتخاب همه") }
            OutlinedButton(
                onClick = { viewModel.clearSelection() },
                enabled = state.selectedRawIds.isNotEmpty()
            ) { Text("پاک کردن انتخاب") }
            OutlinedButton(
                onClick = {
                    export.exportCsv(
                        "alka-tel-selected-backup.csv",
                        ContactExport.toCsv(state.selectedContacts)
                    )
                },
                enabled = state.selectedRawIds.isNotEmpty()
            ) { Text("پشتیبان از انتخاب‌شده‌ها") }
        }

        if (state.filteredContacts.isEmpty()) {
            AlkaCard {
                Text(
                    "هنوز نتیجه‌ای نیست. اول فیلتر کد کشور یا کلمه کلیدی را اجرا کن، " +
                        "یا از صفحه اصلی مخاطب‌ها را به‌روزرسانی کن.",
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(
                    state.filteredContacts,
                    key = { _, contact -> contact.rawContactId }
                ) { _, contact ->
                    ContactRow(
                        contact = contact,
                        selected = contact.rawContactId in state.selectedRawIds,
                        onToggle = { viewModel.toggleSelection(contact.rawContactId) }
                    )
                }
            }
        }

        OutlinedButton(onClick = onOpenBackup, modifier = Modifier.fillMaxWidth()) {
            Text("پشتیبان‌گیری / خروجی پیش از حذف")
        }
        Button(
            onClick = { showConfirm = true },
            enabled = state.selectedRawIds.isNotEmpty() && !state.isDeleting,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError
            )
        ) {
            Icon(Icons.Filled.Delete, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text("حذف ${state.selectedRawIds.size} مخاطب انتخاب‌شده")
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("مخاطب‌های انتخاب‌شده حذف شوند؟") },
            text = {
                Text(
                    "${state.selectedRawIds.size} مخاطب برای همیشه از دفترچه تلفن این گوشی " +
                        "(از جمله حساب‌های همگام) حذف می‌شود. اگر ممکن است بعداً لازمشان داشته باشی، " +
                        "اول پشتیبان بگیر.\n\n" +
                        state.selectedContacts.take(8).joinToString("\n") {
                            "• ${NumberGenerator.flagForPhoneNumber(it.primaryPhone)} " +
                                "${it.displayName} — \u200E${it.primaryPhone}"
                        } +
                        if (state.selectedRawIds.size > 8) {
                            "\n• …و ${state.selectedRawIds.size - 8} مخاطب دیگر"
                        } else {
                            ""
                        }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirm = false
                        viewModel.deleteSelected()
                    }
                ) {
                    Text("حذف کن", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text("انصراف") }
            }
        )
    }
}

@Composable
private fun BackupScreen(state: ContactsUiState) {
    val export = rememberExporter()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "پیش از حذف، پشتیبان بگیر. محل ذخیره فایل را خودت انتخاب می‌کنی؛ " +
                "ALKA TEL هیچ‌وقت مخاطب‌هایت را آپلود نمی‌کند.",
            style = MaterialTheme.typography.bodyMedium
        )

        BackupCard(
            title = "همه مخاطب‌های بارگذاری‌شده (${state.allContacts.size})",
            enabled = state.allContacts.isNotEmpty(),
            onCsv = {
                export.exportCsv(
                    "alka-tel-contacts-backup.csv",
                    ContactExport.toCsv(state.allContacts)
                )
            },
            onVcf = {
                export.exportVcf(
                    "alka-tel-contacts-backup.vcf",
                    ContactExport.toVcf(state.allContacts)
                )
            }
        )
        BackupCard(
            title = "مخاطب‌های انتخاب‌شده (${state.selectedRawIds.size})",
            enabled = state.selectedRawIds.isNotEmpty(),
            onCsv = {
                export.exportCsv(
                    "alka-tel-selected-backup.csv",
                    ContactExport.toCsv(state.selectedContacts)
                )
            },
            onVcf = {
                export.exportVcf(
                    "alka-tel-selected-backup.vcf",
                    ContactExport.toVcf(state.selectedContacts)
                )
            }
        )
        BackupCard(
            title = "نتایج فعلی (${state.filteredContacts.size})",
            enabled = state.filteredContacts.isNotEmpty(),
            onCsv = {
                export.exportCsv(
                    "alka-tel-matches-backup.csv",
                    ContactExport.toCsv(state.filteredContacts)
                )
            },
            onVcf = {
                export.exportVcf(
                    "alka-tel-matches-backup.vcf",
                    ContactExport.toVcf(state.filteredContacts)
                )
            }
        )
    }
}

@Composable
private fun BackupCard(
    title: String,
    enabled: Boolean,
    onCsv: () -> Unit,
    onVcf: () -> Unit
) {
    AlkaCard {
        Text(title, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onCsv, enabled = enabled) { Text("خروجی CSV") }
            OutlinedButton(onClick = onVcf, enabled = enabled) { Text("خروجی VCF") }
        }
    }
}

@Composable
private fun SettingsScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AlkaCard {
            Text("ظاهر برنامه", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            ThemeMode.entries.forEach { mode ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onThemeModeChange(mode) }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = themeMode == mode,
                        onClick = { onThemeModeChange(mode) }
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(
                        when (mode) {
                            ThemeMode.SYSTEM -> "پیش‌فرض سیستم"
                            ThemeMode.LIGHT -> "روشن"
                            ThemeMode.DARK -> "تیره"
                        }
                    )
                }
            }
        }

        AlkaCard {
            Text("حریم خصوصی", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "همه پردازش مخاطب‌ها و تولید شماره روی همین گوشی و آفلاین انجام می‌شود. " +
                    "برنامه دسترسی خواندن و نوشتن مخاطب می‌گیرد و دسترسی اینترنت فقط برای " +
                    "دکمه اختیاری «جستجوی اینترنتی پیش‌شماره» است که جستجو را در مرورگر باز می‌کند. " +
                    "مخاطب‌ها و شماره‌های تولیدشده هیچ‌وقت خودکار جایی فرستاده نمی‌شوند و " +
                    "هیچ مخاطبی بدون تأیید صریح تو حذف نمی‌شود."
            )
        }

        AlkaCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.alka_logo),
                    contentDescription = "نشان ALKA",
                    modifier = Modifier.height(64.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("درباره برنامه", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("ALKA TEL نسخه 1.1 — مدیریت مخاطب‌های اندروید")
                }
            }
        }
    }
}

@Composable
private fun ContactRow(contact: ContactItem, selected: Boolean, onToggle: () -> Unit) {
    val flag = remember(contact.primaryPhone) {
        NumberGenerator.flagForPhoneNumber(contact.primaryPhone)
    }
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    contact.displayName.trim().firstOrNull()?.uppercase() ?: "?",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(contact.displayName, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(flag)
                    Spacer(Modifier.width(6.dp))
                    LtrText(contact.phones.joinToString(" • "))
                }
                Text(
                    contact.accountLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Checkbox(checked = selected, onCheckedChange = { onToggle() })
        }
    }
}

@Composable
private fun AlkaCard(content: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(18.dp)) { content() }
    }
}

@Composable
private fun StatCard(modifier: Modifier, value: String, label: String) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun NavCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.size(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/** Storage Access Framework exporter (CSV + VCF), no storage permission. */
private class Exporter(
    val exportCsv: (fileName: String, content: String) -> Unit,
    val exportVcf: (fileName: String, content: String) -> Unit
)

@Composable
private fun rememberExporter(): Exporter {
    val context = LocalContext.current
    var pendingContent by remember { mutableStateOf<String?>(null) }

    fun writeTo(uri: Uri?) {
        val content = pendingContent
        pendingContent = null
        if (uri == null || content == null) return
        try {
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(content.toByteArray(Charsets.UTF_8))
            }
        } catch (_: Exception) {
            // The system file picker already surfaces write failures to the user.
        }
    }

    val csvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> writeTo(uri) }
    val vcfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/x-vcard")
    ) { uri -> writeTo(uri) }

    return remember(csvLauncher, vcfLauncher) {
        Exporter(
            exportCsv = { fileName, content ->
                pendingContent = content
                csvLauncher.launch(fileName)
            },
            exportVcf = { fileName, content ->
                pendingContent = content
                vcfLauncher.launch(fileName)
            }
        )
    }
}
