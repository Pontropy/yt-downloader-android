package com.pontropy.ytplayer

import android.Manifest
import android.app.PictureInPictureParams
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Rational
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.pontropy.ytplayer.data.AppSettings
import com.pontropy.ytplayer.data.ChannelProfileUiState
import com.pontropy.ytplayer.data.MediaEntry
import com.pontropy.ytplayer.data.PendingDownloadSpec
import com.pontropy.ytplayer.data.PreviewState
import com.pontropy.ytplayer.data.UrlValidator
import com.pontropy.ytplayer.ui.download.DownloadPickerSheet
import com.pontropy.ytplayer.ui.download.DownloadTabScreen
import com.pontropy.ytplayer.ui.library.LibraryTabScreen
import com.pontropy.ytplayer.ui.player.FullPlayerOverlay
import com.pontropy.ytplayer.ui.player.MiniPlayerBar
import com.pontropy.ytplayer.ui.search.SearchTabScreen
import com.pontropy.ytplayer.ui.settings.SettingsTabScreen
import com.pontropy.ytplayer.ui.theme.YTPlayerTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

private enum class AppTab(val title: String, val icon: ImageVector) {
    DOWNLOAD("Загрузка", Icons.Default.Download),
    SEARCH("Поиск", Icons.Default.Search),
    LIBRARY("Медиатека", Icons.Default.VideoLibrary),
    SETTINGS("Настройки", Icons.Default.Settings),
}

class MainActivity : ComponentActivity() {

    private var pendingSharedUrl by mutableStateOf<String?>(null)
    private var isInPipState by mutableStateOf(false)
    private var activeVideoInFullPlayer = false

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Notification permission handled cleanly by Foreground services if granted. */ }

    private val pickVideoTreeLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            runCatching {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                )
            }
            val app = application as YTPlayerApplication
            lifecycleScope.launch { app.settingsRepository.setVideoTreeUri(uri.toString()) }
        }
    }

    private val pickMusicTreeLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            runCatching {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                )
            }
            val app = application as YTPlayerApplication
            lifecycleScope.launch { app.settingsRepository.setMusicTreeUri(uri.toString()) }
        }
    }

    private val pickCookiesFileLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val app = application as YTPlayerApplication
            lifecycleScope.launch {
                val ok = runCatching {
                    contentResolver.openInputStream(uri)?.use { input ->
                        val bytes = input.readBytes()
                        if (bytes.isEmpty()) error("Пустой файл")
                        File(filesDir, "cookies.txt").writeBytes(bytes)
                    } ?: error("Не удалось открыть файл")
                }.isSuccess
                if (ok) {
                    app.settingsRepository.setHasCookiesFile(true)
                }
            }
        }
    }

    @kotlin.OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        applyPreferredHighRefreshRate()
        handleIncomingIntent(intent)
        requestNotificationsIfNeeded()

        addOnPictureInPictureModeChangedListener { info ->
            isInPipState = info.isInPictureInPictureMode
        }

        val app = application as YTPlayerApplication

        setContent {
            val settings by app.settingsRepository.settingsFlow.collectAsStateWithLifecycle(
                initialValue = AppSettings()
            )
            val engineState by app.engineInitState.collectAsStateWithLifecycle()
            val previewState by app.downloadController.preview.collectAsStateWithLifecycle()
            val playlistState by app.downloadController.playlistState.collectAsStateWithLifecycle()
            val searchState by app.downloadController.searchState.collectAsStateWithLifecycle()
            val channelProfileState by app.downloadController.channelProfileState.collectAsStateWithLifecycle()
            val streamResolveState by app.downloadController.streamResolveState.collectAsStateWithLifecycle()
            val isCheckingSubscriptions by app.downloadController.isCheckingSubscriptions.collectAsStateWithLifecycle()
            val progressState by app.downloadController.progress.collectAsStateWithLifecycle()
            val queue by app.downloadController.queue.collectAsStateWithLifecycle()
            val libraryEntries by app.libraryRepository.entries.collectAsStateWithLifecycle()
            val userPlaylists by app.libraryRepository.playlists.collectAsStateWithLifecycle()
            val playerState by app.playerController.state.collectAsStateWithLifecycle()
            val playerInstance by app.playerController.playerInstance.collectAsStateWithLifecycle()
            val updateState by app.updateState.collectAsStateWithLifecycle()

            var currentTab by rememberSaveable { mutableStateOf(AppTab.DOWNLOAD) }
            var urlInput by rememberSaveable { mutableStateOf("") }
            var isFullPlayerOpen by rememberSaveable { mutableStateOf(false) }
            var pickerUrls by remember { mutableStateOf<List<String>?>(null) }

            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()

            activeVideoInFullPlayer = isFullPlayerOpen &&
                playerState.currentEntry != null &&
                !playerState.currentEntry!!.isAudioOnly &&
                playerState.isPlaying

            // Handle shared URLs coming from YouTube / YouTube Music app
            LaunchedEffect(pendingSharedUrl) {
                val shared = pendingSharedUrl ?: return@LaunchedEffect
                urlInput = shared
                currentTab = AppTab.DOWNLOAD
                isFullPlayerOpen = false
                pendingSharedUrl = null
                app.downloadController.fetchPreview(shared) { app.ensureEngineReady() }
                app.downloadController.clearPlaylistState()
                pickerUrls = listOf(shared)
            }

            // Debounced metadata preview on typing
            LaunchedEffect(urlInput) {
                val urls = UrlValidator.parseUrls(urlInput)
                if (urls.size == 1) {
                    delay(500L)
                    app.downloadController.fetchPreview(urls.first()) { app.ensureEngineReady() }
                } else {
                    app.downloadController.clearPreview()
                }
            }

            YTPlayerTheme(themeMode = settings.themeMode) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (!isInPipState) {
                        Scaffold(
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            topBar = {
                                val appLabel = stringResource(R.string.app_name)
                                val activeChannelTitle = if (currentTab == AppTab.SEARCH) {
                                    when (val cp = channelProfileState) {
                                        is ChannelProfileUiState.Loaded -> cp.profile.title
                                        is ChannelProfileUiState.Loading -> cp.preview.title
                                        is ChannelProfileUiState.Error -> cp.preview.title
                                        ChannelProfileUiState.Closed -> null
                                    }
                                } else null
                                TopAppBar(
                                    navigationIcon = {
                                        if (activeChannelTitle != null) {
                                            IconButton(onClick = { app.downloadController.closeChannelProfile() }) {
                                                Icon(
                                                    Icons.AutoMirrored.Filled.ArrowBack,
                                                    contentDescription = "Назад к поиску",
                                                )
                                            }
                                        }
                                    },
                                    title = {
                                        Text(
                                            text = activeChannelTitle ?: when (currentTab) {
                                                AppTab.DOWNLOAD -> appLabel
                                                AppTab.SEARCH -> "Поиск"
                                                AppTab.LIBRARY -> "Медиатека"
                                                AppTab.SETTINGS -> "Настройки"
                                            },
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        titleContentColor = MaterialTheme.colorScheme.primary,
                                    ),
                                )
                            },
                            bottomBar = {
                                Column {
                                    if (!isFullPlayerOpen) {
                                        MiniPlayerBar(
                                            state = playerState,
                                            positionMsFlow = app.playerController.positionMsFlow,
                                            onExpand = { isFullPlayerOpen = true },
                                            onTogglePlayPause = { app.playerController.togglePlayPause() },
                                            onNext = { app.playerController.skipNext() },
                                            onClose = {
                                                isFullPlayerOpen = false
                                                app.playerController.stopAndClear()
                                            },
                                        )
                                    }
                                    NavigationBar {
                                        AppTab.entries.forEach { tab ->
                                            NavigationBarItem(
                                                selected = currentTab == tab,
                                                onClick = { currentTab = tab },
                                                icon = { Icon(tab.icon, contentDescription = tab.title) },
                                                label = { Text(tab.title) },
                                            )
                                        }
                                    }
                                }
                            },
                        ) { innerPadding ->
                            when (currentTab) {
                                AppTab.DOWNLOAD -> {
                                    DownloadTabScreen(
                                        urlText = urlInput,
                                        onUrlChange = { urlInput = it },
                                        onPasteClick = {
                                            val clip = readClipboardText(this@MainActivity)
                                            if (clip.isNullOrBlank()) {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Буфер обмена пуст")
                                                }
                                            } else {
                                                urlInput = clip.trim()
                                            }
                                        },
                                        onDownloadClick = {
                                            val urls = UrlValidator.parseUrls(urlInput)
                                            if (urls.isEmpty()) {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Введите корректную ссылку https://...")
                                                }
                                            } else {
                                                app.downloadController.clearPlaylistState()
                                                if (urls.size == 1) {
                                                    app.downloadController.fetchPreview(urls.first()) { app.ensureEngineReady() }
                                                }
                                                pickerUrls = urls
                                            }
                                        },
                                        onCancelClick = { app.downloadController.cancelAllActive() },
                                        onRemoveQueueItem = { id -> app.downloadController.removeItem(id) },
                                        onClearQueue = { app.downloadController.clearFinished() },
                                        onOpenSettings = { currentTab = AppTab.SETTINGS },
                                        settings = settings,
                                        engineState = engineState,
                                        previewState = previewState,
                                        progressState = progressState,
                                        queue = queue,
                                        modifier = Modifier.padding(innerPadding),
                                    )
                                }

                                AppTab.SEARCH -> {
                                    SearchTabScreen(
                                        searchState = searchState,
                                        channelProfileState = channelProfileState,
                                        streamResolveState = streamResolveState,
                                        recentQueries = settings.recentSearchQueries,
                                        customPresets = settings.customSearchPresets,
                                        subscribedChannels = settings.subscribedChannels,
                                        isCheckingSubscriptions = isCheckingSubscriptions,
                                        onSearch = { q, src ->
                                            val cleaned = q.trim()
                                            if (cleaned.isNotBlank()) {
                                                scope.launch { app.settingsRepository.addRecentSearch(cleaned) }
                                            }
                                            app.downloadController.searchCatalog(cleaned, src) {
                                                app.ensureEngineReady()
                                            }
                                        },
                                        onLoadSubscriptionsFeed = {
                                            app.downloadController.loadSubscriptionsFeed()
                                        },
                                        onCheckSubscriptionsNow = {
                                            scope.launch {
                                                val res = app.downloadController.checkSubscriptionsNow()
                                                val msg = res.fold(
                                                    onSuccess = { sum ->
                                                        if (sum.newVideosCount > 0) {
                                                            "Найдено новых видео: ${sum.newVideosCount} (${sum.channelNames.joinToString()})"
                                                        } else {
                                                            "Проверено каналов: ${sum.checkedChannels}. Новых видео пока нет"
                                                        }
                                                    },
                                                    onFailure = { err ->
                                                        "Ошибка проверки подписок: ${err.message ?: "неизвестно"}"
                                                    },
                                                )
                                                snackbarHostState.showSnackbar(msg)
                                            }
                                        },
                                        onOpenChannel = { channel ->
                                            app.downloadController.openChannelProfile(channel)
                                        },
                                        onCloseChannel = {
                                            app.downloadController.closeChannelProfile()
                                        },
                                        onLoadPopularVideos = {
                                            app.downloadController.loadChannelPopular()
                                        },
                                        onToggleSubscribeChannel = { sub ->
                                            scope.launch {
                                                val added = app.settingsRepository.toggleChannelSubscription(sub)
                                                snackbarHostState.showSnackbar(
                                                    if (added) {
                                                        "Вы подписались на ${sub.title}"
                                                    } else {
                                                        "Подписка на ${sub.title} отменена"
                                                    },
                                                )
                                            }
                                        },
                                        onToggleChannelAutoDownload = { channelId, enabled ->
                                            scope.launch {
                                                app.settingsRepository.setChannelAutoDownload(channelId, enabled)
                                            }
                                        },
                                        onPlayOnline = { item ->
                                            app.downloadController.resolveAndPlayOnline(
                                                entry = item,
                                                ensureReady = { app.ensureEngineReady() },
                                            ) { remoteMedia ->
                                                app.playerController.playRemoteStream(remoteMedia)
                                                isFullPlayerOpen = true
                                            }
                                        },
                                        onDismissStreamResolve = {
                                            app.downloadController.clearStreamResolveState()
                                        },
                                        onRemoveRecentQuery = { old ->
                                            scope.launch { app.settingsRepository.removeRecentSearch(old) }
                                        },
                                        onClearRecentQueries = {
                                            scope.launch { app.settingsRepository.clearRecentSearches() }
                                        },
                                        onSaveCustomPresets = { updated ->
                                            scope.launch { app.settingsRepository.setCustomSearchPresets(updated) }
                                        },
                                        onResetCustomPresets = {
                                            scope.launch { app.settingsRepository.resetCustomSearchPresets() }
                                        },
                                        onPickToDownload = { item ->
                                            app.downloadController.clearPlaylistState()
                                            app.downloadController.fetchPreview(item.url) { app.ensureEngineReady() }
                                            pickerUrls = listOf(item.url)
                                        },
                                        onCopyToUrlField = { item ->
                                            urlInput = item.url
                                            currentTab = AppTab.DOWNLOAD
                                        },
                                        modifier = Modifier.padding(innerPadding),
                                    )
                                }

                                AppTab.LIBRARY -> {
                                    LibraryTabScreen(
                                        entries = libraryEntries,
                                        playlists = userPlaylists,
                                        activeMediaId = playerState.currentEntry?.id,
                                        onPlayFromList = { list, idx ->
                                            app.playerController.playPlaylist(list, idx)
                                            isFullPlayerOpen = true
                                        },
                                        onPlayNext = { entry ->
                                            app.playerController.playNext(entry)
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Добавлено следующим: ${entry.title}")
                                            }
                                        },
                                        onToggleFavorite = { entry ->
                                            scope.launch { app.libraryRepository.toggleFavorite(entry.id) }
                                        },
                                        onShareEntry = { entry -> shareMediaEntry(app, entry) },
                                        onDeleteEntry = { entry ->
                                            if (playerState.currentEntry?.id == entry.id) {
                                                isFullPlayerOpen = false
                                                app.playerController.stopAndClear()
                                            }
                                            scope.launch {
                                                app.libraryRepository.deleteEntry(entry.id)
                                            }
                                        },
                                        onCreatePlaylist = { name ->
                                            scope.launch { app.libraryRepository.createPlaylist(name) }
                                        },
                                        onDeletePlaylist = { plId ->
                                            scope.launch { app.libraryRepository.deletePlaylist(plId) }
                                        },
                                        onAddEntryToPlaylist = { plId, entryId ->
                                            scope.launch {
                                                app.libraryRepository.addEntryToPlaylist(plId, entryId)
                                                snackbarHostState.showSnackbar("Добавлено в плейлист")
                                            }
                                        },
                                        onRemoveEntryFromPlaylist = { plId, entryId ->
                                            scope.launch {
                                                app.libraryRepository.removeEntryFromPlaylist(plId, entryId)
                                            }
                                        },
                                        modifier = Modifier.padding(innerPadding),
                                    )
                                }

                                AppTab.SETTINGS -> {
                                    SettingsTabScreen(
                                        settings = settings,
                                        appVersion = BuildConfig.VERSION_NAME,
                                        isDemoBuild = BuildConfig.IS_DEMO,
                                        updateState = updateState,
                                        isCheckingSubscriptions = isCheckingSubscriptions,
                                        onCheckAppUpdate = { app.checkForAppUpdates() },
                                        onDownloadAppUpdate = { rel ->
                                            app.downloadAppUpdate(rel) { apkFile ->
                                                runCatching {
                                                    startActivity(app.appUpdateManager.createInstallIntent(apkFile))
                                                }
                                            }
                                        },
                                        onInstallAppUpdate = { apkFile ->
                                            runCatching {
                                                startActivity(app.appUpdateManager.createInstallIntent(apkFile))
                                            }
                                        },
                                        onVideoAudioSelected = { code ->
                                            scope.launch { app.settingsRepository.setVideoAudioCode(code) }
                                        },
                                        onMusicAudioSelected = { code ->
                                            scope.launch { app.settingsRepository.setMusicAudioCode(code) }
                                        },
                                        onConcurrencySelected = { limit ->
                                            scope.launch { app.settingsRepository.setMaxConcurrentDownloads(limit) }
                                        },
                                        onSubtitlesToggle = { enabled ->
                                            scope.launch { app.settingsRepository.setDownloadSubtitles(enabled) }
                                        },
                                        onSponsorBlockToggle = { enabled ->
                                            scope.launch { app.settingsRepository.setSponsorBlockEnabled(enabled) }
                                        },
                                        onAutoCheckSubsToggle = { enabled ->
                                            scope.launch { app.settingsRepository.setAutoCheckSubscriptions(enabled) }
                                        },
                                        onAutoCheckIntervalSelected = { hours ->
                                            scope.launch { app.settingsRepository.setAutoCheckIntervalHours(hours) }
                                        },
                                        onAutoCheckWifiToggle = { wifiOnly ->
                                            scope.launch { app.settingsRepository.setAutoCheckWifiOnly(wifiOnly) }
                                        },
                                        onAutoDownloadSubsToggle = { autoDl ->
                                            scope.launch { app.settingsRepository.setAutoDownloadSubscriptions(autoDl) }
                                        },
                                        onCheckSubscriptionsNow = {
                                            app.downloadController.checkSubscriptionsNow()
                                        },
                                        onPickVideoFolder = { pickVideoTreeLauncher.launch(null) },
                                        onResetVideoFolder = {
                                            scope.launch { app.settingsRepository.setVideoTreeUri(null) }
                                        },
                                        onPickMusicFolder = { pickMusicTreeLauncher.launch(null) },
                                        onResetMusicFolder = {
                                            scope.launch { app.settingsRepository.setMusicTreeUri(null) }
                                        },
                                        onThemeSelected = { t ->
                                            scope.launch { app.settingsRepository.setThemeMode(t) }
                                        },
                                        onExportToggle = { enabled ->
                                            scope.launch {
                                                app.settingsRepository.setExportToPublicDownloads(enabled)
                                            }
                                        },
                                        onPickCookiesFile = {
                                            pickCookiesFileLauncher.launch(arrayOf("text/*", "*/*"))
                                        },
                                        onClearCookiesFile = {
                                            File(filesDir, "cookies.txt").delete()
                                            scope.launch { app.settingsRepository.setHasCookiesFile(false) }
                                        },
                                        onUpdateYtDlp = { app.downloadController.updateYtDlp() },
                                        modifier = Modifier.padding(innerPadding),
                                    )
                                }
                            }
                        }
                    }

                    pickerUrls?.let { urlsToPick ->
                        DownloadPickerSheet(
                            urls = urlsToPick,
                            settings = settings,
                            previewState = previewState,
                            playlistState = playlistState,
                            onLoadPlaylist = { plUrl ->
                                app.downloadController.loadPlaylistEntries(plUrl) { app.ensureEngineReady() }
                            },
                            onDismiss = {
                                pickerUrls = null
                                app.downloadController.clearPlaylistState()
                            },
                            onConfirm = { specs ->
                                pickerUrls = null
                                app.downloadController.clearPlaylistState()
                                app.downloadController.enqueueSpecs(specs) { app.ensureEngineReady() }
                                urlInput = ""
                                app.downloadController.clearPreview()
                            },
                        )
                    }

                    if (isFullPlayerOpen && playerState.currentEntry != null) {
                        FullPlayerOverlay(
                            state = playerState,
                            positionMsFlow = app.playerController.positionMsFlow,
                            playerInstance = playerInstance,
                            controller = app.playerController,
                            isInPictureInPicture = isInPipState,
                            onEnterPip = { enterVideoPipMode() },
                            onCollapse = { isFullPlayerOpen = false },
                            onDownloadRemoteStream = { media ->
                                val sourceUrl = media.sourceUrl.trim()
                                if (sourceUrl.isNotBlank()) {
                                    isFullPlayerOpen = false
                                    app.downloadController.clearPlaylistState()
                                    app.downloadController.fetchPreview(sourceUrl) { app.ensureEngineReady() }
                                    pickerUrls = listOf(sourceUrl)
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            applyPreferredHighRefreshRate()
        }
    }

    @Suppress("DEPRECATION")
    private fun applyPreferredHighRefreshRate() {
        val currentDisplay: Display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            display ?: windowManager.defaultDisplay
        } else {
            windowManager.defaultDisplay
        } ?: return

        val activeMode = currentDisplay.mode ?: return
        val bestMode = currentDisplay.supportedModes
            .filter {
                it.physicalWidth == activeMode.physicalWidth &&
                    it.physicalHeight == activeMode.physicalHeight
            }
            .maxByOrNull { it.refreshRate }
            ?: activeMode

        val attrs = window.attributes
        if (attrs.preferredDisplayModeId != bestMode.modeId || attrs.preferredRefreshRate != bestMode.refreshRate) {
            attrs.preferredDisplayModeId = bestMode.modeId
            attrs.preferredRefreshRate = bestMode.refreshRate
            window.attributes = attrs
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (activeVideoInFullPlayer) {
            enterVideoPipMode()
        }
    }

    private fun enterVideoPipMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
        ) {
            runCatching {
                val params = PictureInPictureParams.Builder()
                    .setAspectRatio(Rational(16, 9))
                    .build()
                enterPictureInPictureMode(params)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND) return
        val text = intent.getStringExtra(Intent.EXTRA_TEXT) ?: return
        val extracted = UrlValidator.parseUrls(text).firstOrNull() ?: return
        pendingSharedUrl = extracted
    }

    private fun readClipboardText(context: Context): String? {
        val manager = context.getSystemService(CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
        val clip = manager.primaryClip ?: return null
        if (clip.itemCount <= 0) return null
        return clip.getItemAt(0).coerceToText(context)?.toString()
    }

    private fun shareMediaEntry(app: YTPlayerApplication, entry: MediaEntry) {
        val uri = app.libraryRepository.getShareUri(entry)
        val mime = if (entry.isAudioOnly) "audio/*" else "video/*"
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(shareIntent, entry.title))
    }

    private fun requestNotificationsIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
