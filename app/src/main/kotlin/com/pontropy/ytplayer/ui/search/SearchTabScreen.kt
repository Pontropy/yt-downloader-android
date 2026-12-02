package com.pontropy.ytplayer.ui.search

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.pontropy.ytplayer.data.ChannelProfileUiState
import com.pontropy.ytplayer.data.ChannelSearchEntry
import com.pontropy.ytplayer.data.SearchResultEntry
import com.pontropy.ytplayer.data.SearchSource
import com.pontropy.ytplayer.data.SearchUiState
import com.pontropy.ytplayer.data.StreamResolveState
import com.pontropy.ytplayer.data.SubscribedChannel
import com.pontropy.ytplayer.ui.formatDurationSeconds

@kotlin.OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchTabScreen(
    searchState: SearchUiState,
    channelProfileState: ChannelProfileUiState,
    streamResolveState: StreamResolveState,
    recentQueries: List<String>,
    customPresets: List<String>,
    subscribedChannels: List<SubscribedChannel>,
    isCheckingSubscriptions: Boolean,
    onSearch: (query: String, source: SearchSource) -> Unit,
    onLoadSubscriptionsFeed: () -> Unit,
    onCheckSubscriptionsNow: () -> Unit,
    onOpenChannel: (ChannelSearchEntry) -> Unit,
    onCloseChannel: () -> Unit,
    onLoadPopularVideos: () -> Unit,
    onToggleSubscribeChannel: (SubscribedChannel) -> Unit,
    onToggleChannelAutoDownload: (String, Boolean) -> Unit,
    onPlayOnline: (SearchResultEntry) -> Unit,
    onDismissStreamResolve: () -> Unit,
    onRemoveRecentQuery: (String) -> Unit,
    onClearRecentQueries: () -> Unit,
    onSaveCustomPresets: (List<String>) -> Unit,
    onResetCustomPresets: () -> Unit,
    onPickToDownload: (SearchResultEntry) -> Unit,
    onCopyToUrlField: (SearchResultEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    var query by rememberSaveable { mutableStateOf("") }
    var source by rememberSaveable { mutableStateOf(SearchSource.YOUTUBE) }
    val resultsListState = rememberLazyListState()
    var isHistoryOpen by remember { mutableStateOf(false) }
    var wasFieldFocused by remember { mutableStateOf(false) }
    var showPresetsEditor by remember { mutableStateOf(false) }
    val searchInteractionSource = remember { MutableInteractionSource() }
    val hasHistory by rememberUpdatedState(recentQueries.isNotEmpty())

    Column(modifier = modifier.fillMaxSize()) {
        StreamResolveBanner(
            streamResolveState = streamResolveState,
            onDismiss = onDismissStreamResolve,
        )

        if (channelProfileState !is ChannelProfileUiState.Closed) {
            ChannelProfileScreen(
                state = channelProfileState,
                subscribedChannels = subscribedChannels,
                onBack = onCloseChannel,
                onRetryOpen = onOpenChannel,
                onLoadPopular = onLoadPopularVideos,
                onToggleSubscribe = onToggleSubscribeChannel,
                onToggleAutoDownload = onToggleChannelAutoDownload,
                onPlayOnline = onPlayOnline,
                onPickToDownload = onPickToDownload,
                onCopyToUrlField = onCopyToUrlField,
                modifier = Modifier.weight(1f),
            )
            return
        }

        LaunchedEffect(searchInteractionSource) {
            searchInteractionSource.interactions.collect { interaction ->
                if (interaction is PressInteraction.Release && hasHistory) {
                    isHistoryOpen = true
                }
            }
        }

        val matchingHistory = remember(recentQueries, query) {
            val q = query.trim()
            if (q.isBlank()) recentQueries
            else {
                val filtered = recentQueries.filter { it.contains(q, ignoreCase = true) }
                filtered.ifEmpty { recentQueries }
            }
        }

        fun dismissSearchChrome() {
            isHistoryOpen = false
            focusManager.clearFocus(force = true)
            keyboard?.hide()
        }

        fun submitSearch(targetQuery: String = query, targetSource: SearchSource = source) {
            val cleaned = targetQuery.trim()
            if (cleaned.isNotBlank()) {
                query = cleaned
                dismissSearchChrome()
                onSearch(cleaned, targetSource)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Search input (magnifying glass only on the right) + sliding history tray underneath
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { next ->
                        val cleanedNewlines = next.replace("\n", "").replace("\r", "")
                        val changed = cleanedNewlines != query
                        query = cleanedNewlines
                        if (changed && !isHistoryOpen && hasHistory) {
                            isHistoryOpen = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focusState ->
                            val focused = focusState.isFocused
                            if (!focused) {
                                isHistoryOpen = false
                            } else if (!wasFieldFocused && hasHistory) {
                                isHistoryOpen = true
                            }
                            wasFieldFocused = focused
                        },
                    interactionSource = searchInteractionSource,
                    shape = MaterialTheme.shapes.small,
                    singleLine = true,
                    placeholder = { Text("Поиск видео, трека или автора...") },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Очистить")
                                }
                            }
                            IconButton(
                                onClick = { submitSearch() },
                                enabled = query.isNotBlank(),
                            ) {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = "Искать",
                                    tint = if (query.isNotBlank()) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { submitSearch() }),
                )

                AnimatedVisibility(
                    visible = isHistoryOpen && matchingHistory.isNotEmpty(),
                    enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
                    exit = shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut(),
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        tonalElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "История запросов",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                TextButton(
                                    onClick = {
                                        onClearRecentQueries()
                                        isHistoryOpen = false
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                ) {
                                    Text("Очистить", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                            HorizontalDivider()
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 220.dp),
                            ) {
                                matchingHistory.take(6).forEach { histItem ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { submitSearch(histItem, source) }
                                            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            Icons.Default.History,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            text = histItem,
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        IconButton(
                                            onClick = { onRemoveRecentQuery(histItem) },
                                            modifier = Modifier.size(32.dp),
                                        ) {
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = "Удалить из истории",
                                                modifier = Modifier.size(16.dp),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Source selector + Search button
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                SearchSource.entries.forEach { item ->
                    FilterChip(
                        selected = source == item,
                        onClick = {
                            source = item
                            if (item == SearchSource.SUBSCRIPTIONS) {
                                dismissSearchChrome()
                                onLoadSubscriptionsFeed()
                            } else if (query.isNotBlank()) {
                                submitSearch(query, item)
                            }
                        },
                        shape = MaterialTheme.shapes.small,
                        leadingIcon = {
                            Icon(
                                imageVector = when (item) {
                                    SearchSource.YOUTUBE -> Icons.Default.PlayArrow
                                    SearchSource.YOUTUBE_MUSIC -> Icons.Default.MusicNote
                                    SearchSource.AUTHORS -> Icons.Default.Person
                                    SearchSource.SUBSCRIPTIONS -> Icons.Default.Bookmarks
                                },
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                maxLines = 1,
                                softWrap = false,
                            )
                        },
                    )
                }
                Button(
                    onClick = {
                        if (source == SearchSource.SUBSCRIPTIONS) {
                            dismissSearchChrome()
                            onLoadSubscriptionsFeed()
                        } else {
                            submitSearch()
                        }
                    },
                    enabled = (source == SearchSource.SUBSCRIPTIONS || query.isNotBlank()) &&
                        searchState !is SearchUiState.Loading,
                    shape = MaterialTheme.shapes.small,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                ) {
                    Text(if (source == SearchSource.SUBSCRIPTIONS) "Обновить" else "Найти")
                }
            }

            // User-customizable quick queries row with edit icon pinned on the far right
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (customPresets.isEmpty()) {
                        item {
                            FilterChip(
                                selected = false,
                                onClick = {
                                    dismissSearchChrome()
                                    showPresetsEditor = true
                                },
                                shape = MaterialTheme.shapes.small,
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                },
                                label = { Text("Добавить свои запросы") },
                            )
                        }
                    } else {
                        items(customPresets, key = { it }) { preset ->
                            FilterChip(
                                selected = query.trim().equals(preset, ignoreCase = true),
                                onClick = { submitSearch(preset, source) },
                                shape = MaterialTheme.shapes.small,
                                label = {
                                    Text(
                                        text = preset,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                            )
                        }
                    }
                }

                FilledTonalIconButton(
                    onClick = {
                        dismissSearchChrome()
                        showPresetsEditor = true
                    },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Настроить быстрые запросы",
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        when (searchState) {
            is SearchUiState.Idle -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = null,
                            indication = null,
                        ) {
                            dismissSearchChrome()
                        }
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                        )
                        Text(
                            "Поиск по YouTube, YT Music и авторам",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            "Найдите видео или автора, нажмите на превью для просмотра онлайн или подпишитесь на канал.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (subscribedChannels.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Мои подписки",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp),
                            ) {
                                items(subscribedChannels, key = { it.channelId }) { sub ->
                                    FilterChip(
                                        selected = false,
                                        onClick = { onOpenChannel(sub.toSearchEntry()) },
                                        shape = MaterialTheme.shapes.small,
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.Person,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        },
                                        label = { Text(sub.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            is SearchUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = when (searchState.source) {
                                SearchSource.AUTHORS -> "Ищем авторов «${searchState.query}»..."
                                SearchSource.SUBSCRIPTIONS -> "Обновляем ленту подписок..."
                                else -> "Ищем «${searchState.query}» в ${searchState.source.label}..."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            is SearchUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = searchState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                        OutlinedButton(
                            onClick = { submitSearch(searchState.query, searchState.source) },
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Text("Повторить")
                        }
                    }
                }
            }

            is SearchUiState.Loaded -> {
                LaunchedEffect(resultsListState.isScrollInProgress) {
                    if (resultsListState.isScrollInProgress && (isHistoryOpen || wasFieldFocused)) {
                        dismissSearchChrome()
                    }
                }
                val subscribedIds = remember(subscribedChannels) {
                    subscribedChannels.map { it.channelId }.toSet()
                }
                if (searchState.source == SearchSource.SUBSCRIPTIONS && subscribedChannels.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(28.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                Icons.Default.Bookmarks,
                                contentDescription = null,
                                modifier = Modifier.size(44.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
                            )
                            Text(
                                "Подписок пока нет",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                "Найдите автора в вкладке «Авторы» или через YouTube и нажмите «Подписаться».",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Button(
                                onClick = { source = SearchSource.AUTHORS },
                                shape = MaterialTheme.shapes.small,
                            ) {
                                Text("Найти авторов")
                            }
                        }
                    }
                } else {
                    val visibleChannels = remember(searchState.source, searchState.channels) {
                        when (searchState.source) {
                            SearchSource.AUTHORS -> searchState.channels
                            SearchSource.SUBSCRIPTIONS -> emptyList()
                            else -> searchState.channels.take(1)
                        }
                    }
                    LazyColumn(
                        state = resultsListState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (searchState.source == SearchSource.SUBSCRIPTIONS) {
                            item(key = "subs_strip") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    LazyRow(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        items(searchState.channels, key = { "sub_${it.channelId}" }) { ch ->
                                            FilterChip(
                                                selected = false,
                                                onClick = { onOpenChannel(ch) },
                                                shape = MaterialTheme.shapes.small,
                                                leadingIcon = {
                                                    Icon(
                                                        Icons.Default.Person,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp),
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        ch.title,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                },
                                            )
                                        }
                                    }
                                    FilledTonalIconButton(
                                        onClick = onCheckSubscriptionsNow,
                                        enabled = !isCheckingSubscriptions,
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.size(36.dp),
                                    ) {
                                        if (isCheckingSubscriptions) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp,
                                            )
                                        } else {
                                            Icon(
                                                Icons.Default.Refresh,
                                                contentDescription = "Проверить новинки",
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        items(
                            items = visibleChannels,
                            key = { "channel_${it.channelId}" },
                        ) { channel ->
                            AuthorProfileHeaderCard(
                                channel = channel,
                                isSubscribed = channel.channelId in subscribedIds,
                                onToggleSubscribe = {
                                    onToggleSubscribeChannel(
                                        SubscribedChannel(
                                            channelId = channel.channelId,
                                            title = channel.title,
                                            handle = channel.handle,
                                            subscriberCountText = channel.subscriberCountText,
                                            avatarUrl = channel.avatarUrl,
                                            bannerUrl = channel.bannerUrl,
                                            isVerified = channel.isVerified,
                                        )
                                    )
                                },
                                onClick = {
                                    dismissSearchChrome()
                                    onOpenChannel(channel)
                                },
                            )
                        }
                        items(searchState.results, key = { "${it.id}_${it.url}" }) { entry ->
                            SearchResultCard(
                                entry = entry,
                                onPlayOnline = {
                                    dismissSearchChrome()
                                    onPlayOnline(entry)
                                },
                                onDownload = {
                                    dismissSearchChrome()
                                    onPickToDownload(entry)
                                },
                                onSendToUrl = {
                                    dismissSearchChrome()
                                    onCopyToUrlField(entry)
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPresetsEditor) {
        CustomSearchPresetsDialog(
            initialPresets = customPresets,
            onDismiss = { showPresetsEditor = false },
            onSave = { updated ->
                onSaveCustomPresets(updated)
                showPresetsEditor = false
            },
            onReset = {
                onResetCustomPresets()
                showPresetsEditor = false
            },
        )
    }
}

@Composable
private fun CustomSearchPresetsDialog(
    initialPresets: List<String>,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit,
    onReset: () -> Unit,
) {
    val editable = remember(initialPresets) {
        mutableStateListOf<String>().apply { addAll(initialPresets) }
    }
    var newPresetInput by remember { mutableStateOf("") }
    var editingIndex by remember { mutableStateOf<Int?>(null) }
    var editingValue by remember { mutableStateOf("") }

    fun addNew() {
        val cleaned = newPresetInput.trim()
        if (cleaned.isNotBlank() && editable.none { it.equals(cleaned, ignoreCase = true) }) {
            editable.add(cleaned)
            newPresetInput = ""
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.large,
        title = { Text("Быстрые запросы") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = newPresetInput,
                        onValueChange = { newPresetInput = it },
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.small,
                        singleLine = true,
                        placeholder = { Text("Новый запрос...") },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { addNew() }),
                    )
                    FilledTonalIconButton(
                        onClick = { addNew() },
                        enabled = newPresetInput.isNotBlank(),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Добавить")
                    }
                }

                if (editable.isEmpty()) {
                    Text(
                        text = "Список пуст. Добавьте свои теги поиска или сбросьте стандартные.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        itemsIndexed(editable) { index, item ->
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                if (editingIndex == index) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        OutlinedTextField(
                                            value = editingValue,
                                            onValueChange = { editingValue = it },
                                            modifier = Modifier.weight(1f),
                                            shape = MaterialTheme.shapes.small,
                                            singleLine = true,
                                        )
                                        IconButton(
                                            onClick = {
                                                val clean = editingValue.trim()
                                                if (clean.isNotBlank()) {
                                                    editable[index] = clean
                                                }
                                                editingIndex = null
                                            },
                                            modifier = Modifier.size(34.dp),
                                        ) {
                                            Icon(
                                                Icons.Default.Check,
                                                contentDescription = "Сохранить изменение",
                                                tint = MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = item,
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (index > 0) {
                                            IconButton(
                                                onClick = {
                                                    val tmp = editable[index - 1]
                                                    editable[index - 1] = editable[index]
                                                    editable[index] = tmp
                                                },
                                                modifier = Modifier.size(30.dp),
                                            ) {
                                                Icon(
                                                    Icons.Default.ArrowUpward,
                                                    contentDescription = "Выше",
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                        if (index < editable.lastIndex) {
                                            IconButton(
                                                onClick = {
                                                    val tmp = editable[index + 1]
                                                    editable[index + 1] = editable[index]
                                                    editable[index] = tmp
                                                },
                                                modifier = Modifier.size(30.dp),
                                            ) {
                                                Icon(
                                                    Icons.Default.ArrowDownward,
                                                    contentDescription = "Ниже",
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = {
                                                editingIndex = index
                                                editingValue = item
                                            },
                                            modifier = Modifier.size(30.dp),
                                        ) {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = "Редактировать",
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                        IconButton(
                                            onClick = { editable.removeAt(index) },
                                            modifier = Modifier.size(30.dp),
                                        ) {
                                            Icon(
                                                Icons.Default.DeleteOutline,
                                                contentDescription = "Удалить",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onReset, shape = MaterialTheme.shapes.small) {
                Text("По умолчанию")
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(editable.toList()) },
                shape = MaterialTheme.shapes.small,
            ) {
                Text("Сохранить")
            }
        },
    )
}

@Composable
internal fun SearchResultCard(
    entry: SearchResultEntry,
    onDownload: () -> Unit,
    onSendToUrl: () -> Unit,
    onPlayOnline: (() -> Unit)? = null,
    showArtist: Boolean = true,
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onDownload),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(if (entry.isMusic) 64.dp else 112.dp)
                    .height(64.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .clickable(enabled = onPlayOnline != null) { onPlayOnline?.invoke() },
                contentAlignment = Alignment.Center,
            ) {
                if (!entry.thumbnailUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = entry.thumbnailUrl,
                        contentDescription = entry.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        imageVector = if (entry.isMusic) Icons.Default.MusicNote else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }

                if (onPlayOnline != null) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.54f),
                        shape = CircleShape,
                        modifier = Modifier.size(28.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.PlayArrow,
                                contentDescription = "Смотреть / слушать онлайн",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                if (entry.durationSeconds > 0 || entry.publishedAgo == "В эфире") {
                    Surface(
                        color = if (entry.publishedAgo == "В эфире") {
                            MaterialTheme.colorScheme.error.copy(alpha = 0.88f)
                        } else {
                            Color.Black.copy(alpha = 0.74f)
                        },
                        shape = MaterialTheme.shapes.extraSmall,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp),
                    ) {
                        Text(
                            text = if (entry.publishedAgo == "В эфире") {
                                "LIVE"
                            } else {
                                formatDurationSeconds(entry.durationSeconds)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                val meta = buildList {
                    if (showArtist && entry.artist.isNotBlank()) add(entry.artist)
                    if (entry.viewCountText.isNotBlank()) add(entry.viewCountText)
                    if (entry.publishedAgo.isNotBlank()) add(entry.publishedAgo)
                }.joinToString(" • ")
                if (meta.isNotBlank()) {
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                IconButton(
                    onClick = onDownload,
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        Icons.Default.Download,
                        contentDescription = "Выбрать формат и скачать",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(
                    onClick = onSendToUrl,
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        Icons.Default.Link,
                        contentDescription = "Вставить ссылку в Загрузку",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun StreamResolveBanner(
    streamResolveState: StreamResolveState,
    onDismiss: () -> Unit,
) {
    when (streamResolveState) {
        StreamResolveState.Idle -> Unit
        is StreamResolveState.Loading -> {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Подключаем онлайн-поток: ${streamResolveState.entry.title}",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Отмена", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
        is StreamResolveState.Error -> {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = streamResolveState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onDismiss) {
                        Text("Закрыть")
                    }
                }
            }
        }
    }
}
