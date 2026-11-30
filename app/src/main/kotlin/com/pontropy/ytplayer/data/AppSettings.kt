package com.pontropy.ytplayer.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

val DEFAULT_CUSTOM_SEARCH_PRESETS: List<String> = listOf(
    "Музыка",
    "Подкасты",
    "Lo-Fi",
    "Игры",
    "Новинки",
)

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "yt_player_settings"
)

data class AppSettings(
    val videoAudioCode: String = AudioLanguages.ORIGINAL,
    val musicAudioCode: String = AudioLanguages.ORIGINAL,
    val maxConcurrentDownloads: Int = 2,
    val downloadSubtitles: Boolean = false,
    val videoTreeUri: String? = null,
    val musicTreeUri: String? = null,
    val themeMode: AppThemeMode = AppThemeMode.NOTHING_OS,
    val exportToPublicDownloads: Boolean = true,
    val hasCookiesFile: Boolean = false,
    val recentSearchQueries: List<String> = emptyList(),
    val customSearchPresets: List<String> = DEFAULT_CUSTOM_SEARCH_PRESETS,
) {
    fun audioCodeFor(preset: QualityPreset): String =
        if (preset.isAudioOnly) musicAudioCode else videoAudioCode
}

class AppSettingsRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val LEGACY_AUDIO = stringPreferencesKey("audio_track")
        val VIDEO_AUDIO = stringPreferencesKey("video_audio_code")
        val MUSIC_AUDIO = stringPreferencesKey("music_audio_code")
        val MAX_CONCURRENT = intPreferencesKey("max_concurrent_downloads")
        val DOWNLOAD_SUBS = booleanPreferencesKey("download_subtitles")
        val VIDEO_TREE_URI = stringPreferencesKey("video_tree_uri")
        val MUSIC_TREE_URI = stringPreferencesKey("music_tree_uri")
        val THEME = stringPreferencesKey("theme_mode")
        val EXPORT_PUBLIC = booleanPreferencesKey("export_to_public_downloads")
        val HAS_COOKIES_FILE = booleanPreferencesKey("has_cookies_file")
        val RECENT_SEARCHES = stringPreferencesKey("recent_search_queries")
        val CUSTOM_SEARCH_PRESETS = stringPreferencesKey("custom_search_presets")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        val legacyAudio = AudioLanguages.normalizeCode(prefs[Keys.LEGACY_AUDIO])
        val videoAudio = AudioLanguages.normalizeCode(prefs[Keys.VIDEO_AUDIO] ?: legacyAudio)
        val musicAudio = AudioLanguages.normalizeCode(prefs[Keys.MUSIC_AUDIO] ?: legacyAudio)
        val conc = (prefs[Keys.MAX_CONCURRENT] ?: 2).coerceIn(1, 3)

        val recentList = prefs[Keys.RECENT_SEARCHES]?.let { raw ->
            runCatching { json.decodeFromString<List<String>>(raw) }.getOrNull()
        } ?: emptyList()

        val customList = if (prefs.contains(Keys.CUSTOM_SEARCH_PRESETS)) {
            prefs[Keys.CUSTOM_SEARCH_PRESETS]?.let { raw ->
                runCatching { json.decodeFromString<List<String>>(raw) }.getOrNull()
            } ?: emptyList()
        } else {
            DEFAULT_CUSTOM_SEARCH_PRESETS
        }

        AppSettings(
            videoAudioCode = videoAudio,
            musicAudioCode = musicAudio,
            maxConcurrentDownloads = conc,
            downloadSubtitles = prefs[Keys.DOWNLOAD_SUBS] ?: false,
            videoTreeUri = prefs[Keys.VIDEO_TREE_URI]?.takeIf { it.isNotBlank() },
            musicTreeUri = prefs[Keys.MUSIC_TREE_URI]?.takeIf { it.isNotBlank() },
            themeMode = AppThemeMode.fromId(prefs[Keys.THEME]),
            exportToPublicDownloads = prefs[Keys.EXPORT_PUBLIC] ?: true,
            hasCookiesFile = prefs[Keys.HAS_COOKIES_FILE] ?: false,
            recentSearchQueries = recentList,
            customSearchPresets = customList,
        )
    }

    suspend fun setVideoAudioCode(code: String) {
        context.settingsDataStore.edit { it[Keys.VIDEO_AUDIO] = AudioLanguages.normalizeCode(code) }
    }

    suspend fun setMusicAudioCode(code: String) {
        context.settingsDataStore.edit { it[Keys.MUSIC_AUDIO] = AudioLanguages.normalizeCode(code) }
    }

    suspend fun setMaxConcurrentDownloads(limit: Int) {
        context.settingsDataStore.edit { it[Keys.MAX_CONCURRENT] = limit.coerceIn(1, 3) }
    }

    suspend fun setDownloadSubtitles(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.DOWNLOAD_SUBS] = enabled }
    }

    suspend fun setVideoTreeUri(uri: String?) {
        context.settingsDataStore.edit {
            if (uri.isNullOrBlank()) it.remove(Keys.VIDEO_TREE_URI) else it[Keys.VIDEO_TREE_URI] = uri
        }
    }

    suspend fun setMusicTreeUri(uri: String?) {
        context.settingsDataStore.edit {
            if (uri.isNullOrBlank()) it.remove(Keys.MUSIC_TREE_URI) else it[Keys.MUSIC_TREE_URI] = uri
        }
    }

    suspend fun setThemeMode(theme: AppThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME] = theme.id }
    }

    suspend fun setExportToPublicDownloads(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.EXPORT_PUBLIC] = enabled }
    }

    suspend fun setHasCookiesFile(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.HAS_COOKIES_FILE] = enabled }
    }

    suspend fun addRecentSearch(query: String) {
        val cleaned = query.trim()
        if (cleaned.isBlank()) return
        context.settingsDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_SEARCHES]?.let { raw ->
                runCatching { json.decodeFromString<List<String>>(raw) }.getOrNull()
            } ?: emptyList()
            val updated = (listOf(cleaned) + current.filterNot {
                it.equals(cleaned, ignoreCase = true)
            }).take(10)
            prefs[Keys.RECENT_SEARCHES] = json.encodeToString(updated)
        }
    }

    suspend fun removeRecentSearch(query: String) {
        context.settingsDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_SEARCHES]?.let { raw ->
                runCatching { json.decodeFromString<List<String>>(raw) }.getOrNull()
            } ?: emptyList()
            val updated = current.filterNot { it == query }
            prefs[Keys.RECENT_SEARCHES] = json.encodeToString(updated)
        }
    }

    suspend fun clearRecentSearches() {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.RECENT_SEARCHES] = json.encodeToString(emptyList<String>())
        }
    }

    suspend fun setCustomSearchPresets(presets: List<String>) {
        val cleaned = presets.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_SEARCH_PRESETS] = json.encodeToString(cleaned)
        }
    }

    suspend fun resetCustomSearchPresets() {
        context.settingsDataStore.edit { prefs ->
            prefs.remove(Keys.CUSTOM_SEARCH_PRESETS)
        }
    }
}
