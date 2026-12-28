package com.neoswype.keyboard.ui.settings

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.neoswype.keyboard.NeoSwypeApp
import com.neoswype.keyboard.R
import com.neoswype.keyboard.data.AddWordResult
import com.neoswype.keyboard.data.KeyboardLanguage
import com.neoswype.keyboard.data.KeyboardSettings
import com.neoswype.keyboard.data.KeyboardThemeMode
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class SettingsScreenRoute {
    MAIN,
    PERSONAL_DICTIONARY
}

class SettingsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as NeoSwypeApp

        setContent {
            val scheme = darkColorScheme(
                primary = Color(0xFF38BDF8),
                onPrimary = Color(0xFF082032),
                primaryContainer = Color(0xFF0C4A6E),
                onPrimaryContainer = Color(0xFFE0F2FE),
                secondary = Color(0xFF7DD3FC),
                onSecondary = Color(0xFF082032),
                secondaryContainer = Color(0xFF163A59),
                onSecondaryContainer = Color(0xFFE0F2FE),
                background = Color(0xFF0B121B),
                surface = Color(0xFF131D2A),
                surfaceVariant = Color(0xFF1D2B3D)
            )

            MaterialTheme(colorScheme = scheme) {
                var route by remember { mutableStateOf(SettingsScreenRoute.MAIN) }
                val settings by app.settingsRepository.settingsFlow.collectAsState(initial = KeyboardSettings())
                val personalWords by app.userDictionaryRepository.words.collectAsState()

                when (route) {
                    SettingsScreenRoute.MAIN -> MainSettingsScreen(
                        settings = settings,
                        personalWordCount = personalWords.size,
                        onOpenDictionary = { route = SettingsScreenRoute.PERSONAL_DICTIONARY },
                        app = app
                    )

                    SettingsScreenRoute.PERSONAL_DICTIONARY -> PersonalDictionaryScreen(
                        words = personalWords,
                        activeLanguage = settings.language,
                        app = app,
                        onBack = { route = SettingsScreenRoute.MAIN }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainSettingsScreen(
    settings: KeyboardSettings,
    personalWordCount: Int,
    onOpenDictionary: () -> Unit,
    app: NeoSwypeApp
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    var isImeEnabled by remember { mutableStateOf(false) }
    var isImeSelected by remember { mutableStateOf(false) }
    var testInput by remember { mutableStateOf("") }

    fun refreshImeStatus() {
        val imm = context.getSystemService(InputMethodManager::class.java)
        val pkg = context.packageName
        isImeEnabled = imm?.enabledInputMethodList?.any { it.packageName == pkg } == true
        val currentDefault = Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        isImeSelected = currentDefault?.startsWith("$pkg/") == true
    }

    DisposableEffect(lifecycleOwner) {
        refreshImeStatus()
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshImeStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("NeoSwype", fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Setup status card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isImeSelected) Icons.Rounded.CheckCircle else Icons.Rounded.Keyboard,
                                contentDescription = null,
                                tint = if (isImeSelected) Color(0xFF66BB6A) else MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    isImeSelected -> "NeoSwype đang là bàn phím mặc định"
                                    isImeEnabled -> "Đã bật NeoSwype — hãy chọn làm bàn phím mặc định"
                                    else -> "Thiết lập bàn phím NeoSwype"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("1. Bật bàn phím", maxLines = 1)
                            }
                            Button(
                                onClick = {
                                    context.getSystemService(InputMethodManager::class.java)
                                        ?.showInputMethodPicker()
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("2. Chọn bàn phím", maxLines = 1)
                            }
                        }

                        OutlinedTextField(
                            value = testInput,
                            onValueChange = { testInput = it },
                            label = { Text("Thử gõ / vuốt tiếng Việt tại đây") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3
                        )
                    }
                }
            }

            // Personal dictionary entry
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenDictionary)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Book,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Từ điển cá nhân",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Quản lý từ đã thêm ($personalWordCount từ)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Language & Theme
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Ngôn ngữ & Giao diện",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            KeyboardLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = settings.language == lang,
                                    onClick = { scope.launch { app.settingsRepository.setLanguage(lang) } },
                                    label = { Text(lang.displayName) }
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            KeyboardThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.themeMode == mode,
                                    onClick = { scope.launch { app.settingsRepository.setThemeMode(mode) } },
                                    label = { Text(mode.displayName, maxLines = 1) }
                                )
                            }
                        }

                        Column {
                            val pct = (settings.keyboardHeightScale * 100f).roundToInt()
                            Text(
                                text = "Chiều cao bàn phím: $pct%",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Slider(
                                value = settings.keyboardHeightScale,
                                onValueChange = { value ->
                                    scope.launch { app.settingsRepository.setKeyboardHeightScale(value) }
                                },
                                valueRange = 0.8f..1.3f,
                                steps = 9
                            )
                        }
                    }
                }
            }

            // Typing & Feedback switches
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SettingsSwitchRow(
                            title = "Vuốt để nhập (Swipe Typing)",
                            subtitle = "Lướt ngón tay qua các chữ cái để nhập nhanh",
                            checked = settings.swipeTypingEnabled,
                            onCheckedChange = { scope.launch { app.settingsRepository.setSwipeTypingEnabled(it) } }
                        )
                        HorizontalDivider()
                        SettingsSwitchRow(
                            title = "Hiển thị vệt vuốt",
                            subtitle = "Vẽ đường sáng theo chuyển động ngón tay",
                            checked = settings.showSwipeTrail,
                            onCheckedChange = { scope.launch { app.settingsRepository.setShowSwipeTrail(it) } }
                        )
                        HorizontalDivider()
                        SettingsSwitchRow(
                            title = "Gợi ý từ & thêm vào từ điển",
                            subtitle = "Hiện thanh gợi ý phía trên bàn phím",
                            checked = settings.wordSuggestionsEnabled,
                            onCheckedChange = { scope.launch { app.settingsRepository.setWordSuggestionsEnabled(it) } }
                        )
                        HorizontalDivider()
                        SettingsSwitchRow(
                            title = "Tự động thêm dấu cách",
                            subtitle = "Tự chèn khoảng trắng giữa các từ đã vuốt",
                            checked = settings.autoSpaceEnabled,
                            onCheckedChange = { scope.launch { app.settingsRepository.setAutoSpaceEnabled(it) } }
                        )
                        HorizontalDivider()
                        SettingsSwitchRow(
                            title = "Tự động viết hoa",
                            subtitle = "Viết hoa chữ cái đầu câu",
                            checked = settings.autoCapsEnabled,
                            onCheckedChange = { scope.launch { app.settingsRepository.setAutoCapsEnabled(it) } }
                        )
                        HorizontalDivider()
                        SettingsSwitchRow(
                            title = "Rung khi bấm phím",
                            subtitle = "Phản hồi xúc giác nhẹ mỗi lần chạm",
                            checked = settings.hapticFeedbackEnabled,
                            onCheckedChange = { scope.launch { app.settingsRepository.setHapticFeedbackEnabled(it) } }
                        )
                        HorizontalDivider()
                        SettingsSwitchRow(
                            title = "Âm thanh bấm phím",
                            subtitle = "Phát tiếng click hệ thống khi chạm phím",
                            checked = settings.soundEffectsEnabled,
                            onCheckedChange = { scope.launch { app.settingsRepository.setSoundEffectsEnabled(it) } }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PersonalDictionaryScreen(
    words: List<String>,
    activeLanguage: KeyboardLanguage,
    app: NeoSwypeApp,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var searchQuery by remember { mutableStateOf("") }
    var editingWord by remember { mutableStateOf<String?>(null) }
    var showAddOrEditDialog by remember { mutableStateOf(false) }
    var dialogWordInput by remember { mutableStateOf("") }
    var showClearConfirm by remember { mutableStateOf(false) }

    val filtered = remember(words, searchQuery) {
        if (searchQuery.isBlank()) words
        else words.filter { it.contains(searchQuery.trim(), ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Từ điển cá nhân (${words.size})") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                actions = {
                    if (words.isNotEmpty()) {
                        IconButton(onClick = { showClearConfirm = true }) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = "Xóa tất cả")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingWord = null
                    dialogWordInput = ""
                    showAddOrEditDialog = true
                }
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Thêm từ")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Tìm từ trong từ điển cá nhân...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (words.isEmpty()) {
                            "Chưa có từ cá nhân nào.\nBấm dấu + để thêm hoặc thêm trực tiếp từ thanh gợi ý khi gõ."
                        } else {
                            "Không tìm thấy từ khớp với “$searchQuery”"
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 84.dp)
                ) {
                    items(filtered, key = { it }) { word ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    editingWord = word
                                    dialogWordInput = word
                                    showAddOrEditDialog = true
                                }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = word,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = {
                                app.userDictionaryRepository.deleteWords(listOf(word))
                            }) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Xóa",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
    }

    if (showAddOrEditDialog) {
        val isEdit = editingWord != null
        AlertDialog(
            onDismissRequest = { showAddOrEditDialog = false },
            title = { Text(if (isEdit) "Sửa từ" else "Thêm từ mới") },
            text = {
                OutlinedTextField(
                    value = dialogWordInput,
                    onValueChange = { value ->
                        // Disallow whitespace inside single dictionary word
                        dialogWordInput = value.filterNot { it.isWhitespace() }.take(32)
                    },
                    singleLine = true,
                    label = { Text("Từ (không chứa dấu cách)") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = dialogWordInput.isNotBlank(),
                    onClick = {
                        val wordToSave = dialogWordInput.trim()
                        val existsInSystem: (String) -> Boolean = { w ->
                            app.dictionaryEngine.isInSystemDictionary(w, activeLanguage)
                        }
                        val result = if (isEdit) {
                            app.userDictionaryRepository.replaceWord(editingWord!!, wordToSave, existsInSystem)
                        } else {
                            app.userDictionaryRepository.addWord(wordToSave, existsInSystem)
                        }
                        showAddOrEditDialog = false
                        val msg = when (result) {
                            AddWordResult.ADDED -> context.getString(R.string.word_added_to_dictionary, wordToSave)
                            AddWordResult.ALREADY_IN_SYSTEM_DICTIONARY -> context.getString(R.string.word_exists_in_dictionary, wordToSave)
                            AddWordResult.ALREADY_IN_PERSONAL_DICTIONARY -> context.getString(R.string.word_exists_in_personal_dictionary, wordToSave)
                            AddWordResult.INVALID -> "Từ không hợp lệ"
                        }
                        scope.launch { snackbarHostState.showSnackbar(msg) }
                    }
                ) {
                    Text("Lưu")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddOrEditDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Xóa toàn bộ từ điển cá nhân?") },
            text = { Text("Tất cả ${words.size} từ bạn đã thêm sẽ bị xóa vĩnh viễn.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        app.userDictionaryRepository.clearAll()
                        showClearConfirm = false
                    }
                ) {
                    Text("Xóa hết", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Hủy")
                }
            }
        )
    }
}
