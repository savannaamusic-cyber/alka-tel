package com.alkatel.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alkatel.app.data.ContactExport
import com.alkatel.app.data.ContactItem
import com.alkatel.app.data.ThemeMode
import kotlinx.coroutines.delay

enum class Screen(val title: String) {
    Splash("ALKA TEL"),
    Dashboard("ALKA TEL"),
    CountryFilter("Country Code Filter"),
    KeywordFilter("Keyword Filter"),
    Selection("Contact Selection"),
    Backup("Backup & Export"),
    Settings("Settings")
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
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh contacts")
                    }
                    IconButton(onClick = { screen = Screen.Settings }) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings")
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
                                if (state.isDeleting) "Deleting contacts…" else "Loading contacts…"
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
            title = { Text("Something went wrong") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearMessages() }) { Text("OK") }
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
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("A", color = Color.White, fontSize = 52.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(20.dp))
                Text(
                    "ALKA TEL",
                    color = Color.White,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Your contacts. Your control.",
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
            Column(Modifier.padding(20.dp)) {
                Text(
                    "Contact Manager",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Filter contacts by country code or keyword, back them up, " +
                        "then delete only what you confirm. Everything stays on this device.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        if (!hasPermission) {
            AlkaCard {
                Text("Contacts permission needed", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    "ALKA TEL reads your address book directly from this device " +
                        "(Google, SIM and other synced accounts). Nothing is uploaded."
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = onRequestPermission) { Text("Grant permission") }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                modifier = Modifier.weight(1f),
                value = state.allContacts.size.toString(),
                label = "Contacts loaded"
            )
            StatCard(
                modifier = Modifier.weight(1f),
                value = state.filteredContacts.size.toString(),
                label = "Current matches"
            )
            StatCard(
                modifier = Modifier.weight(1f),
                value = state.selectedRawIds.size.toString(),
                label = "Selected"
            )
        }

        state.statusMessage?.let { message ->
            Text(message, style = MaterialTheme.typography.bodyMedium)
        }

        NavCard(
            icon = Icons.Filled.Search,
            title = "Country Code Filter",
            subtitle = "Find contacts by prefixes like +7, +61, +44, +1",
            onClick = { onNavigate(Screen.CountryFilter) }
        )
        NavCard(
            icon = Icons.Filled.Person,
            title = "Keyword Filter",
            subtitle = "Find contacts whose names contain unknown, spam, test…",
            onClick = { onNavigate(Screen.KeywordFilter) }
        )
        NavCard(
            icon = Icons.Filled.CheckCircle,
            title = "Review Matches",
            subtitle = "Preview, select and delete with confirmation",
            onClick = { onNavigate(Screen.Selection) }
        )
        NavCard(
            icon = Icons.Filled.Refresh,
            title = "Backup & Export",
            subtitle = "Save contacts as CSV or VCF before deleting",
            onClick = { onNavigate(Screen.Backup) }
        )

        OutlinedButton(onClick = onRefresh, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Refresh, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text("Refresh contacts from device")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CountryFilterScreen(onApply: (String) -> Unit) {
    var input by remember { mutableStateOf("") }
    val examples = listOf("+7", "+61", "+44", "+1", "+98", "+49")
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Enter one or more country codes, separated by commas. " +
                "Numbers saved as 0044… are matched as +44… automatically.",
            style = MaterialTheme.typography.bodyMedium
        )
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("Country codes") },
            placeholder = { Text("+7, +61, +44, +1") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = false
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            examples.take(3).forEach { code ->
                FilterChip(
                    selected = input.contains(code),
                    onClick = {
                        input = if (input.isBlank()) code else "$input, $code"
                    },
                    label = { Text(code) }
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            examples.drop(3).forEach { code ->
                FilterChip(
                    selected = input.contains(code),
                    onClick = {
                        input = if (input.isBlank()) code else "$input, $code"
                    },
                    label = { Text(code) }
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
            Text("Find matching contacts")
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
            "Enter one or more keywords, separated by commas. Matching is " +
                "case-insensitive and finds both exact names and partial matches.",
            style = MaterialTheme.typography.bodyMedium
        )
        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("Keywords") },
            placeholder = { Text("unknown, spam, test") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = false
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
            Text("Find matching contacts")
        }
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
            "${state.filteredContacts.size} matching contacts • " +
                "${state.selectedRawIds.size} selected",
            style = MaterialTheme.typography.bodyMedium
        )

        state.lastDeletionReport?.let { report ->
            AlkaCard {
                Text("Deletion results", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("Deleted: ${report.successCount} • Failed: ${report.failureCount}")
                report.results.filter { !it.success }.take(5).forEach { result ->
                    Text(
                        "• ${result.contact.displayName}: ${result.error ?: "failed"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { viewModel.selectAllFiltered() },
                enabled = state.filteredContacts.isNotEmpty()
            ) { Text("Select all") }
            OutlinedButton(
                onClick = { viewModel.clearSelection() },
                enabled = state.selectedRawIds.isNotEmpty()
            ) { Text("Clear") }
            OutlinedButton(
                onClick = {
                    export.exportCsv(
                        "alka-tel-selected-backup.csv",
                        ContactExport.toCsv(state.selectedContacts)
                    )
                },
                enabled = state.selectedRawIds.isNotEmpty()
            ) { Text("Backup selected") }
        }

        if (state.filteredContacts.isEmpty()) {
            AlkaCard {
                Text(
                    "No matches yet. Run a country-code or keyword filter first, " +
                        "or refresh contacts from the dashboard.",
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.filteredContacts, key = { it.rawContactId }) { contact ->
                    ContactRow(
                        contact = contact,
                        selected = contact.rawContactId in state.selectedRawIds,
                        onToggle = { viewModel.toggleSelection(contact.rawContactId) }
                    )
                }
            }
        }

        OutlinedButton(onClick = onOpenBackup, modifier = Modifier.fillMaxWidth()) {
            Text("Backup / export before deleting")
        }
        Button(
            onClick = { showConfirm = true },
            enabled = state.selectedRawIds.isNotEmpty() && !state.isDeleting,
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError
            )
        ) {
            Icon(Icons.Filled.Delete, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text("Delete ${state.selectedRawIds.size} selected contacts")
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("Delete selected contacts?") },
            text = {
                Text(
                    "This permanently deletes ${state.selectedRawIds.size} contacts " +
                        "from this device's address book (including synced accounts). " +
                        "Make a backup first if you might need them again.\n\n" +
                        state.selectedContacts.take(8).joinToString("\n") {
                            "• ${it.displayName} — ${it.primaryPhone}"
                        } +
                        if (state.selectedRawIds.size > 8) {
                            "\n• …and ${state.selectedRawIds.size - 8} more"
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
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text("Cancel") }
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
            "Export a backup before deleting. You choose where the file is saved; " +
                "ALKA TEL never uploads your contacts.",
            style = MaterialTheme.typography.bodyMedium
        )

        AlkaCard {
            Text("All loaded contacts (${state.allContacts.size})", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        export.exportCsv(
                            "alka-tel-contacts-backup.csv",
                            ContactExport.toCsv(state.allContacts)
                        )
                    },
                    enabled = state.allContacts.isNotEmpty()
                ) { Text("Export CSV") }
                OutlinedButton(
                    onClick = {
                        export.exportVcf(
                            "alka-tel-contacts-backup.vcf",
                            ContactExport.toVcf(state.allContacts)
                        )
                    },
                    enabled = state.allContacts.isNotEmpty()
                ) { Text("Export VCF") }
            }
        }

        AlkaCard {
            Text("Selected contacts (${state.selectedRawIds.size})", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        export.exportCsv(
                            "alka-tel-selected-backup.csv",
                            ContactExport.toCsv(state.selectedContacts)
                        )
                    },
                    enabled = state.selectedRawIds.isNotEmpty()
                ) { Text("Export CSV") }
                OutlinedButton(
                    onClick = {
                        export.exportVcf(
                            "alka-tel-selected-backup.vcf",
                            ContactExport.toVcf(state.selectedContacts)
                        )
                    },
                    enabled = state.selectedRawIds.isNotEmpty()
                ) { Text("Export VCF") }
            }
        }

        AlkaCard {
            Text("Current matches (${state.filteredContacts.size})", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        export.exportCsv(
                            "alka-tel-matches-backup.csv",
                            ContactExport.toCsv(state.filteredContacts)
                        )
                    },
                    enabled = state.filteredContacts.isNotEmpty()
                ) { Text("Export CSV") }
                OutlinedButton(
                    onClick = {
                        export.exportVcf(
                            "alka-tel-matches-backup.vcf",
                            ContactExport.toVcf(state.filteredContacts)
                        )
                    },
                    enabled = state.filteredContacts.isNotEmpty()
                ) { Text("Export VCF") }
            }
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
            Text("Appearance", fontWeight = FontWeight.Bold)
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
                            ThemeMode.SYSTEM -> "System default"
                            ThemeMode.LIGHT -> "Light"
                            ThemeMode.DARK -> "Dark"
                        }
                    )
                }
            }
        }

        AlkaCard {
            Text("Privacy", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "All contact processing happens locally on this device. " +
                    "ALKA TEL requests only READ_CONTACTS and WRITE_CONTACTS, " +
                    "never uploads contacts to external servers, and never deletes " +
                    "anything without your explicit confirmation."
            )
        }

        AlkaCard {
            Text("About", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("ALKA TEL 1.0.0 — Android Contact Manager")
        }
    }
}

@Composable
private fun ContactRow(contact: ContactItem, selected: Boolean, onToggle: () -> Unit) {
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
                Text(
                    contact.phones.joinToString(" • "),
                    style = MaterialTheme.typography.bodyMedium
                )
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
            Column {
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

    fun writeTo(uri: android.net.Uri?) {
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
