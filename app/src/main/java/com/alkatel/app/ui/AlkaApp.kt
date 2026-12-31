package com.alkatel.app.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.animateItem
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
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

private data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(Screen.Dashboard, "داشبورد", Icons.Filled.Home),
    BottomNavItem(Screen.CountryFilter, "فیلتر", Icons.Filled.Search),
    BottomNavItem(Screen.Generator, "تولید شماره", Icons.Filled.Phone),
    BottomNavItem(Screen.Backup, "پشتیبان", Icons.Filled.Share),
    BottomNavItem(Screen.Settings, "تنظیمات", Icons.Filled.Settings)
)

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
        delay(1600)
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
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    if (screen == Screen.Dashboard) {
                        AlkaLogo(fontSize = 24.sp)
                    } else {
                        Text(screen.title, fontWeight = FontWeight.Bold)
                    }
                },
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
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                tonalElevation = 6.dp
            ) {
                bottomNavItems.forEach { item ->
                    val selected = screen == item.screen ||
                        (item.screen == Screen.CountryFilter &&
                            (screen == Screen.KeywordFilter || screen == Screen.Selection))
                    NavigationBarItem(
                        selected = selected,
                        onClick = { screen = item.screen },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label, fontSize = 11.sp) },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        )
                    )
                )
        ) {
            AnimatedContent(
                targetState = screen,
                transitionSpec = {
                    (fadeIn(tween(320)) + slideInHorizontally(
                        animationSpec = spring(dampingRatio = 0.9f, stiffness = 320f),
                        initialOffsetX = { it / 7 }
                    )) togetherWith (fadeOut(tween(200)) + slideOutHorizontally(
                        animationSpec = tween(260),
                        targetOffsetX = { -it / 7 }
                    ))
                },
                label = "screenTransition"
            ) { current ->
                when (current) {
                    Screen.Dashboard -> DashboardScreen(
                        state = state,
                        hasPermission = hasPermission,
                        onRequestPermission = onRequestPermission,
                        onNavigate = { screen = it },
                        onRefresh = { viewModel.refresh() }
                    )
                    Screen.CountryFilter -> CountryFilterScreen(
                        onNavigate = { screen = it },
                        onApply = { input ->
                            viewModel.applyCountryCodeFilter(input)
                            screen = Screen.Selection
                        }
                    )
                    Screen.KeywordFilter -> KeywordFilterScreen(
                        onNavigate = { screen = it },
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
            }

            AnimatedVisibility(
                visible = state.isLoading || state.isDeleting,
                enter = fadeIn(tween(200)),
                exit = fadeOut(tween(200))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                strokeWidth = 4.dp,
                                strokeCap = StrokeCap.Round
                            )
                            Spacer(Modifier.height(14.dp))
                            Text(
                                if (state.isDeleting) "در حال حذف مخاطب‌ها…" else "در حال بارگذاری مخاطب‌ها…",
                                fontWeight = FontWeight.SemiBold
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
            shape = RoundedCornerShape(28.dp),
            title = { Text("مشکلی پیش آمد", fontWeight = FontWeight.Bold) },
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
    var taglineVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible = true
        delay(450)
        taglineVisible = true
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AlkaHeroGradient),
        contentAlignment = Alignment.Center
    ) {
        // Soft decorative glows.
        Box(
            modifier = Modifier
                .size(320.dp)
                .offset(x = (-120).dp, y = (-220).dp)
                .clip(CircleShape)
                .background(AlkaBright.copy(alpha = 0.14f))
        )
        Box(
            modifier = Modifier
                .size(260.dp)
                .offset(x = 130.dp, y = 240.dp)
                .clip(CircleShape)
                .background(Color(0xFF2DD4BF).copy(alpha = 0.12f))
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(600)) + scaleIn(
                    animationSpec = spring(dampingRatio = 0.65f, stiffness = 180f),
                    initialScale = 0.82f
                )
            ) {
                AlkaLogo(fontSize = 64.sp, onDark = true, animateBar = true)
            }
            Spacer(Modifier.height(18.dp))
            AnimatedVisibility(visible = taglineVisible, enter = fadeIn(tween(500))) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "ALKA TEL",
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 4.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "مخاطب‌های تو، کنترل تو",
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 15.sp
                    )
                }
            }
        }
        Text(
            "نسخه 1.2",
            color = Color.White.copy(alpha = 0.55f),
            fontSize = 12.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        )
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
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        StaggeredItem(index = 0) {
            // Hero header with gradient, logo and glass stat chips.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(30.dp))
                    .background(AlkaHeroGradient)
            ) {
                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .offset(x = (-70).dp, y = (-80).dp)
                        .clip(CircleShape)
                        .background(AlkaBright.copy(alpha = 0.16f))
                )
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .offset(x = 230.dp, y = 90.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2DD4BF).copy(alpha = 0.14f))
                )
                Column(Modifier.padding(22.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AlkaLogo(fontSize = 34.sp, onDark = true)
                        Spacer(Modifier.weight(1f))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.16f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                "ALKA TEL",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "مدیریت مخاطب‌ها",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "مخاطب‌ها را با کد کشور یا کلمه کلیدی فیلتر کن، پشتیبان بگیر و " +
                            "فقط همان‌هایی را حذف کن که تأیید می‌کنی. همه‌چیز روی همین گوشی می‌ماند.",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassStat(
                            modifier = Modifier.weight(1f),
                            value = state.allContacts.size,
                            label = "مخاطب بارگذاری‌شده"
                        )
                        GlassStat(
                            modifier = Modifier.weight(1f),
                            value = state.filteredContacts.size,
                            label = "نتیجه فعلی"
                        )
                        GlassStat(
                            modifier = Modifier.weight(1f),
                            value = state.selectedRawIds.size,
                            label = "انتخاب‌شده"
                        )
                    }
                }
            }
        }

        if (!hasPermission) {
            StaggeredItem(index = 1) {
                AlkaCard {
                    Text("دسترسی مخاطب لازم است", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "ALKA TEL دفترچه تلفن را مستقیم از همین گوشی می‌خواند " +
                            "(گوگل، سیم‌کارت و حساب‌های همگام دیگر). هیچ چیزی آپلود نمی‌شود."
                    )
                    Spacer(Modifier.height(14.dp))
                    GradientButton(onClick = onRequestPermission) {
                        Text("دادن دسترسی", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = state.statusMessage != null,
            enter = fadeIn(tween(300)) + expandVertically(),
            exit = fadeOut(tween(200))
        ) {
            state.statusMessage?.let { message ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        StaggeredItem(index = 2) { SectionTitle("ابزارها") }

        StaggeredItem(index = 3) {
            NavCard(
                icon = Icons.Filled.Phone,
                title = "تولید شماره",
                subtitle = "از روی شماره نمونه یا کد کشور، شماره‌های هم‌پیش‌شماره بساز و در مخاطب‌ها ذخیره کن",
                onClick = { onNavigate(Screen.Generator) }
            )
        }
        StaggeredItem(index = 4) {
            NavCard(
                icon = Icons.Filled.Search,
                title = "فیلتر کد کشور",
                subtitle = "پیدا کردن مخاطب‌ها با پیش‌شماره‌هایی مثل ‎+7 و ‎+98 و ‎+44",
                onClick = { onNavigate(Screen.CountryFilter) }
            )
        }
        StaggeredItem(index = 5) {
            NavCard(
                icon = Icons.Filled.Person,
                title = "فیلتر کلمه کلیدی",
                subtitle = "پیدا کردن مخاطب‌هایی که نامشان unknown یا spam یا test دارد",
                onClick = { onNavigate(Screen.KeywordFilter) }
            )
        }
        StaggeredItem(index = 6) {
            NavCard(
                icon = Icons.Filled.CheckCircle,
                title = "بررسی نتایج",
                subtitle = "پیش‌نمایش، انتخاب و حذف با تأیید",
                onClick = { onNavigate(Screen.Selection) }
            )
        }
        StaggeredItem(index = 7) {
            NavCard(
                icon = Icons.Filled.Share,
                title = "پشتیبان‌گیری و خروجی",
                subtitle = "ذخیره مخاطب‌ها به صورت CSV یا VCF پیش از حذف",
                onClick = { onNavigate(Screen.Backup) }
            )
        }

        StaggeredItem(index = 8) {
            OutlinedButton(
                onClick = onRefresh,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50)
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text("به‌روزرسانی مخاطب‌ها از گوشی")
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun GlassStat(modifier: Modifier, value: Int, label: String) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.14f))
            .padding(vertical = 12.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CountUpText(value = value, fontSize = 22.sp, color = Color.White)
            Spacer(Modifier.height(2.dp))
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.82f),
                textAlign = TextAlign.Center
            )
        }
    }
}

/** Segmented switch between the two filter screens. */
@Composable
private fun FilterTabs(current: Screen, onNavigate: (Screen) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
            .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        listOf(
            Screen.CountryFilter to "کد کشور",
            Screen.KeywordFilter to "کلمه کلیدی"
        ).forEach { (target, label) ->
            val selected = current == target
            val container by animateColorAsState(
                targetValue = if (selected) MaterialTheme.colorScheme.primary
                else Color.Transparent,
                animationSpec = tween(260),
                label = "filterTab"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(container)
                    .clickable { if (!selected) onNavigate(target) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun alkaTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
    focusedLabelColor = MaterialTheme.colorScheme.primary
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AlkaChip(selected: Boolean, label: String, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        shape = RoundedCornerShape(50),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outlineVariant,
            selectedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        )
    )
}

@Composable
private fun CountryFilterScreen(
    onNavigate: (Screen) -> Unit,
    onApply: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val examples = listOf(98, 7, 61, 44, 1, 49)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        FilterTabs(current = Screen.CountryFilter, onNavigate = onNavigate)
        AlkaCard {
            Text(
                "یک یا چند کد کشور را با ویرگول جدا کن و وارد کن. " +
                    "شماره‌هایی که با 0044 ذخیره شده‌اند خودکار مثل ‎+44 حساب می‌شوند.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("کدهای کشور") },
                placeholder = { Text("+98, +7, +44, +1") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = alkaTextFieldColors(),
                singleLine = false,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                examples.forEach { code ->
                    AlkaChip(
                        selected = input.contains("+$code"),
                        label = "${NumberGenerator.flagForCallingCode(code)} +$code",
                        onClick = {
                            input = if (input.isBlank()) "+$code" else "$input, +$code"
                        }
                    )
                }
            }
        }
        GradientButton(
            onClick = { onApply(input) },
            modifier = Modifier.fillMaxWidth(),
            enabled = input.isNotBlank()
        ) {
            Icon(Icons.Filled.Search, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text("پیدا کردن مخاطب‌های منطبق", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun KeywordFilterScreen(
    onNavigate: (Screen) -> Unit,
    onApply: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val examples = listOf("unknown", "spam", "test", "unwanted")
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        FilterTabs(current = Screen.KeywordFilter, onNavigate = onNavigate)
        AlkaCard {
            Text(
                "یک یا چند کلمه کلیدی را با ویرگول جدا کن و وارد کن. جستجو به بزرگی و " +
                    "کوچکی حروف حساس نیست و هم نام دقیق و هم بخشی از نام را پیدا می‌کند.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("کلمه‌های کلیدی") },
                placeholder = { Text("unknown, spam, test") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = alkaTextFieldColors(),
                singleLine = false
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                examples.forEach { keyword ->
                    AlkaChip(
                        selected = input.contains(keyword, ignoreCase = true),
                        label = keyword,
                        onClick = {
                            input = if (input.isBlank()) keyword else "$input, $keyword"
                        }
                    )
                }
            }
        }
        GradientButton(
            onClick = { onApply(input) },
            modifier = Modifier.fillMaxWidth(),
            enabled = input.isNotBlank()
        ) {
            Icon(Icons.Filled.Search, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text("پیدا کردن مخاطب‌های منطبق", fontWeight = FontWeight.Bold)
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
            .padding(horizontal = 20.dp, vertical = 12.dp),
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
                    AlkaChip(
                        selected = sampleInput.trim() == "+$code",
                        label = "${NumberGenerator.flagForCallingCode(code)} +$code " +
                            NumberGenerator.countryNameForCallingCode(code),
                        onClick = { sampleInput = "+$code" }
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
                shape = RoundedCornerShape(18.dp),
                colors = alkaTextFieldColors(),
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
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(info.flagEmoji, fontSize = 30.sp)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                "${info.countryNameFa} ‎(+${info.callingCode})",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "نوع شماره: ${info.typeLabelFa} • " +
                                    if (info.isValid) "شماره معتبر است" else "شماره نمونه معتبر نیست",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    LtrText(info.e164, fontWeight = FontWeight.SemiBold)
                    if (info.fromCountryCodeOnly) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "فقط کد کشور داده شد؛ از شماره نمونه همین کشور برای طول و پیش‌شماره استفاده می‌شود.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
                    Spacer(Modifier.height(6.dp))
                    val fixed = info.nationalDigits.take(keepDigits)
                    val randomCount = info.nationalDigits.length - keepDigits
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        LtrText(
                            "+${info.callingCode} $fixed" + "•".repeat(randomCount),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "پیش‌شماره ثابت می‌ماند و $randomCount رقم آخر تصادفی ساخته می‌شود.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (info.maxKeepDigits > 0) {
                        Slider(
                            value = keepDigits.toFloat(),
                            onValueChange = { keepDigits = it.toInt() },
                            valueRange = 0f..info.maxKeepDigits.toFloat(),
                            steps = (info.maxKeepDigits - 1).coerceAtLeast(0),
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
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
                    shape = RoundedCornerShape(18.dp),
                    colors = alkaTextFieldColors(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                GradientButton(
                    onClick = { generate() },
                    enabled = info != null && requestedCount > 0 && !isGenerating
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.5.dp,
                            strokeCap = StrokeCap.Round
                        )
                        Spacer(Modifier.size(8.dp))
                        Text("در حال تولید…", fontWeight = FontWeight.Bold)
                    } else {
                        Text("تولید شماره", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Column {
                OutlinedButton(
                    onClick = { onlinePrefixSearch() },
                    enabled = sampleInput.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(50)
                ) {
                    Icon(Icons.Filled.Search, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text("جستجوی اینترنتی پیش‌شماره")
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "فقط با زدن این دکمه، جستجو در مرورگر گوشی باز می‌شود؛ شماره‌ها خودکار جایی فرستاده نمی‌شوند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        statusMessage?.let { message ->
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        if (generated.isNotEmpty()) {
            item {
                AlkaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(generatedFlag, fontSize = 22.sp)
                        Spacer(Modifier.width(8.dp))
                        CountUpText(
                            value = generated.size,
                            fontSize = 20.sp
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "شماره تولیدشده",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value = namePrefix,
                        onValueChange = { namePrefix = it },
                        label = { Text("پیشوند نام مخاطب‌ها") },
                        placeholder = { Text("ALKA") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = alkaTextFieldColors(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "مخاطب‌ها با نام‌هایی مثل «${namePrefix.trim().ifBlank { "ALKA" }} 1» ذخیره می‌شوند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))
                    if (!hasPermission) {
                        GradientButton(
                            onClick = onRequestPermission,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("دادن دسترسی مخاطب برای ذخیره", fontWeight = FontWeight.Bold) }
                        Spacer(Modifier.height(10.dp))
                    }
                    GradientButton(
                        onClick = { showSaveConfirm = true },
                        enabled = hasPermission && !isSaving,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Person, contentDescription = null)
                        Spacer(Modifier.size(8.dp))
                        Text(
                            "ذخیره در مخاطب‌ها (${generated.size} شماره)",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    AnimatedVisibility(
                        visible = isSaving,
                        enter = fadeIn(tween(250)) + expandVertically(),
                        exit = fadeOut(tween(200))
                    ) {
                        Column {
                            Spacer(Modifier.height(14.dp))
                            val progress = saveProgress
                            if (progress != null && progress.second > 0) {
                                LinearProgressIndicator(
                                    progress = { progress.first.toFloat() / progress.second },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    strokeCap = StrokeCap.Round
                                )
                                Spacer(Modifier.height(8.dp))
                                Text("در حال ذخیره… ${progress.first} از ${progress.second}")
                            } else {
                                LinearProgressIndicator(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    strokeCap = StrokeCap.Round
                                )
                                Spacer(Modifier.height(8.dp))
                                Text("در حال ذخیره…")
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(generated.joinToString("\n")))
                                statusMessage = "همه شماره‌ها کپی شد."
                            },
                            shape = RoundedCornerShape(50)
                        ) { Text("کپی همه") }
                        OutlinedButton(
                            onClick = {
                                export.exportCsv(
                                    "alka-tel-generated-numbers.csv",
                                    ContactExport.generatedToCsv(
                                        namePrefix.trim().ifBlank { "ALKA" },
                                        generated
                                    )
                                )
                            },
                            shape = RoundedCornerShape(50)
                        ) { Text("خروجی CSV") }
                        OutlinedButton(
                            onClick = {
                                export.exportVcf(
                                    "alka-tel-generated-numbers.vcf",
                                    ContactExport.generatedToVcf(
                                        namePrefix.trim().ifBlank { "ALKA" },
                                        generated
                                    )
                                )
                            },
                            shape = RoundedCornerShape(50)
                        ) { Text("خروجی VCF") }
                    }
                }
            }

            itemsIndexed(generated, key = { _, number -> number }) { index, number ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                    ),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(generatedFlag)
                        Spacer(Modifier.width(10.dp))
                        LtrText(
                            number,
                            modifier = Modifier.weight(1f),
                            fontWeight = FontWeight.SemiBold
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Text(
                                "${index + 1}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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
            Spacer(Modifier.height(4.dp))
        }
    }

    if (showSaveConfirm) {
        AlertDialog(
            onDismissRequest = { showSaveConfirm = false },
            shape = RoundedCornerShape(28.dp),
            title = { Text("ذخیره در مخاطب‌ها؟", fontWeight = FontWeight.Bold) },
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
                }) { Text("ذخیره کن", fontWeight = FontWeight.Bold) }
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
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AlkaCard(contentPadding = 16.dp) {
            if (state.filterDescription.isNotBlank()) {
                Text(state.filterDescription, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                CountUpText(value = state.filteredContacts.size, fontSize = 20.sp)
                Spacer(Modifier.width(6.dp))
                Text(
                    "مخاطب منطبق",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(14.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(AlkaGradient)
                )
                Spacer(Modifier.width(14.dp))
                CountUpText(value = state.selectedRawIds.size, fontSize = 20.sp)
                Spacer(Modifier.width(6.dp))
                Text(
                    "انتخاب‌شده",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        AnimatedVisibility(
            visible = state.lastDeletionReport != null,
            enter = fadeIn(tween(300)) + expandVertically(),
            exit = fadeOut(tween(200))
        ) {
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
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { viewModel.selectAllFiltered() },
                enabled = state.filteredContacts.isNotEmpty(),
                shape = RoundedCornerShape(50)
            ) { Text("انتخاب همه") }
            OutlinedButton(
                onClick = { viewModel.clearSelection() },
                enabled = state.selectedRawIds.isNotEmpty(),
                shape = RoundedCornerShape(50)
            ) { Text("پاک کردن انتخاب") }
            OutlinedButton(
                onClick = {
                    export.exportCsv(
                        "alka-tel-selected-backup.csv",
                        ContactExport.toCsv(state.selectedContacts)
                    )
                },
                enabled = state.selectedRawIds.isNotEmpty(),
                shape = RoundedCornerShape(50)
            ) { Text("پشتیبان از انتخاب‌شده‌ها") }
        }

        if (state.filteredContacts.isEmpty()) {
            AlkaCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        "هنوز نتیجه‌ای نیست. اول فیلتر کد کشور یا کلمه کلیدی را اجرا کن، " +
                            "یا از صفحه اصلی مخاطب‌ها را به‌روزرسانی کن.",
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.weight(1f))
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(
                    state.filteredContacts,
                    key = { _, contact -> contact.rawContactId }
                ) { _, contact ->
                    Box(Modifier.animateItem()) {
                        ContactRow(
                            contact = contact,
                            selected = contact.rawContactId in state.selectedRawIds,
                            onToggle = { viewModel.toggleSelection(contact.rawContactId) }
                        )
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onOpenBackup,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(50)
        ) {
            Text("پشتیبان‌گیری / خروجی پیش از حذف")
        }
        GradientButton(
            onClick = { showConfirm = true },
            enabled = state.selectedRawIds.isNotEmpty() && !state.isDeleting,
            brush = AlkaDangerGradient,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.Delete, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text(
                "حذف ${state.selectedRawIds.size} مخاطب انتخاب‌شده",
                fontWeight = FontWeight.Bold
            )
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            shape = RoundedCornerShape(28.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.errorContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            },
            title = { Text("مخاطب‌های انتخاب‌شده حذف شوند؟", fontWeight = FontWeight.Bold) },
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
                    Text(
                        "حذف کن",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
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
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            "پیش از حذف، پشتیبان بگیر. محل ذخیره فایل را خودت انتخاب می‌کنی؛ " +
                "ALKA TEL هیچ‌وقت مخاطب‌هایت را آپلود نمی‌کند.",
            style = MaterialTheme.typography.bodyMedium
        )

        StaggeredItem(index = 0) {
            BackupCard(
                title = "همه مخاطب‌های بارگذاری‌شده",
                count = state.allContacts.size,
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
        }
        StaggeredItem(index = 1) {
            BackupCard(
                title = "مخاطب‌های انتخاب‌شده",
                count = state.selectedRawIds.size,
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
        }
        StaggeredItem(index = 2) {
            BackupCard(
                title = "نتایج فعلی",
                count = state.filteredContacts.size,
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
}

@Composable
private fun BackupCard(
    title: String,
    count: Int,
    enabled: Boolean,
    onCsv: () -> Unit,
    onVcf: () -> Unit
) {
    AlkaCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AlkaGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Share,
                    contentDescription = null,
                    tint = Color.White
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CountUpText(value = count, fontSize = 15.sp)
                    Spacer(Modifier.width(5.dp))
                    Text(
                        "مخاطب",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GradientButton(onClick = onCsv, enabled = enabled) {
                Text("خروجی CSV", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onVcf,
                enabled = enabled,
                shape = RoundedCornerShape(50)
            ) { Text("خروجی VCF") }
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
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        StaggeredItem(index = 0) {
            AlkaCard {
                SectionTitle("ظاهر برنامه")
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = themeMode == mode
                        val container by animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.primary
                            else Color.Transparent,
                            animationSpec = tween(260),
                            label = "themeTab"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(container)
                                .clickable { onThemeModeChange(mode) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                when (mode) {
                                    ThemeMode.SYSTEM -> "سیستم"
                                    ThemeMode.LIGHT -> "روشن"
                                    ThemeMode.DARK -> "تیره"
                                },
                                fontWeight = FontWeight.Bold,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "حالت فعلی: " + when (themeMode) {
                        ThemeMode.SYSTEM -> "پیش‌فرض سیستم"
                        ThemeMode.LIGHT -> "روشن"
                        ThemeMode.DARK -> "تیره"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        StaggeredItem(index = 1) {
            AlkaCard {
                SectionTitle("حریم خصوصی")
                Spacer(Modifier.height(10.dp))
                Text(
                    "همه پردازش مخاطب‌ها و تولید شماره روی همین گوشی و آفلاین انجام می‌شود. " +
                        "برنامه دسترسی خواندن و نوشتن مخاطب می‌گیرد و دسترسی اینترنت فقط برای " +
                        "دکمه اختیاری «جستجوی اینترنتی پیش‌شماره» است که جستجو را در مرورگر باز می‌کند. " +
                        "مخاطب‌ها و شماره‌های تولیدشده هیچ‌وقت خودکار جایی فرستاده نمی‌شوند و " +
                        "هیچ مخاطبی بدون تأیید صریح تو حذف نمی‌شود."
                )
            }
        }

        StaggeredItem(index = 2) {
            AlkaCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AlkaLogo(fontSize = 40.sp)
                    Spacer(Modifier.height(14.dp))
                    Text("درباره برنامه", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "ALKA TEL نسخه 1.2 — مدیریت مخاطب‌های اندروید",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

private val avatarGradients = listOf(
    Brush.linearGradient(listOf(Color(0xFF075E54), Color(0xFF25D366))),
    Brush.linearGradient(listOf(Color(0xFF0F766E), Color(0xFF2DD4BF))),
    Brush.linearGradient(listOf(Color(0xFF047857), Color(0xFF4ADE80))),
    Brush.linearGradient(listOf(Color(0xFF065F46), Color(0xFF34D399))),
    Brush.linearGradient(listOf(Color(0xFF128C7E), Color(0xFF6EE7B7)))
)

@Composable
private fun ContactRow(contact: ContactItem, selected: Boolean, onToggle: () -> Unit) {
    val flag = remember(contact.primaryPhone) {
        NumberGenerator.flagForPhoneNumber(contact.primaryPhone)
    }
    val avatarBrush = remember(contact.displayName) {
        avatarGradients[
            (contact.displayName.hashCode() and Int.MAX_VALUE) % avatarGradients.size
        ]
    }
    val container by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
        },
        animationSpec = tween(260),
        label = "contactRowContainer"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        },
        animationSpec = tween(260),
        label = "contactRowBorder"
    )
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = container),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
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
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(avatarBrush),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    contact.displayName.trim().firstOrNull()?.uppercase() ?: "?",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 18.sp
                )
            }
            Spacer(Modifier.size(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(contact.displayName, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(flag)
                    Spacer(Modifier.width(6.dp))
                    LtrText(
                        contact.phones.joinToString(" • "),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    contact.accountLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Checkbox(
                checked = selected,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                    checkmarkColor = MaterialTheme.colorScheme.onPrimary,
                    uncheckedColor = MaterialTheme.colorScheme.outline
                )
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
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
        ),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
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
                    .size(52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(AlkaGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White)
            }
            Spacer(Modifier.size(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(3.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.Filled.ArrowBack,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                // Chevron pointing "forward" in RTL.
                modifier = Modifier.graphicsLayer(scaleX = -1f)
            )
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
