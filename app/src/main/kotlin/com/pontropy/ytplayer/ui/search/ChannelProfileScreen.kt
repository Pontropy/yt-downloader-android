package com.pontropy.ytplayer.ui.search

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.pontropy.ytplayer.data.ChannelProfile
import com.pontropy.ytplayer.data.ChannelProfileUiState
import com.pontropy.ytplayer.data.ChannelSearchEntry
import com.pontropy.ytplayer.data.ChannelVideoSort
import com.pontropy.ytplayer.data.SearchResultEntry

@Composable
internal fun AuthorProfileHeaderCard(
    channel: ChannelSearchEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            ChannelBannerStrip(
                bannerUrl = channel.bannerUrl,
                height = 76.dp,
                badgeText = "Профиль автора",
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ChannelAvatar(
                    avatarUrl = channel.avatarUrl,
                    title = channel.title,
                    size = 52.dp,
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = channel.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (channel.isVerified) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Подтверждённый канал",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }

                    val stats = listOf(channel.handle, channel.subscriberCountText)
                        .filter { it.isNotBlank() }
                        .joinToString(" • ")
                    if (stats.isNotBlank()) {
                        Text(
                            text = stats,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    if (channel.description.isNotBlank()) {
                        Text(
                            text = channel.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Открыть канал",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
internal fun ChannelProfileScreen(
    state: ChannelProfileUiState,
    onBack: () -> Unit,
    onRetryOpen: (ChannelSearchEntry) -> Unit,
    onLoadPopular: () -> Unit,
    onPickToDownload: (SearchResultEntry) -> Unit,
    onCopyToUrlField: (SearchResultEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    when (state) {
        ChannelProfileUiState.Closed -> Unit
        is ChannelProfileUiState.Loading -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ChannelFullHeaderCard(
                    title = state.preview.title,
                    handle = state.preview.handle,
                    subscriberCountText = state.preview.subscriberCountText,
                    videoCountText = "",
                    description = state.preview.description,
                    avatarUrl = state.preview.avatarUrl,
                    bannerUrl = state.preview.bannerUrl,
                    isVerified = state.preview.isVerified,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator()
                        Text(
                            "Загружаем видео канала...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        is ChannelProfileUiState.Error -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ChannelFullHeaderCard(
                    title = state.preview.title,
                    handle = state.preview.handle,
                    subscriberCountText = state.preview.subscriberCountText,
                    videoCountText = "",
                    description = state.preview.description,
                    avatarUrl = state.preview.avatarUrl,
                    bannerUrl = state.preview.bannerUrl,
                    isVerified = state.preview.isVerified,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                        OutlinedButton(
                            onClick = { onRetryOpen(state.preview) },
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Text("Повторить")
                        }
                    }
                }
            }
        }

        is ChannelProfileUiState.Loaded -> {
            LoadedChannelProfileContent(
                profile = state.profile,
                onLoadPopular = onLoadPopular,
                onPickToDownload = onPickToDownload,
                onCopyToUrlField = onCopyToUrlField,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun LoadedChannelProfileContent(
    profile: ChannelProfile,
    onLoadPopular: () -> Unit,
    onPickToDownload: (SearchResultEntry) -> Unit,
    onCopyToUrlField: (SearchResultEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedSort by rememberSaveable(profile.channelId) { mutableStateOf(ChannelVideoSort.LATEST) }

    LaunchedEffect(selectedSort, profile.channelId) {
        if (selectedSort == ChannelVideoSort.POPULAR &&
            profile.popularVideos.isEmpty() &&
            !profile.isPopularLoading &&
            profile.popularError == null
        ) {
            onLoadPopular()
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "channel_header") {
            ChannelFullHeaderCard(
                title = profile.title,
                handle = profile.handle,
                subscriberCountText = profile.subscriberCountText,
                videoCountText = profile.videoCountText,
                description = profile.description,
                avatarUrl = profile.avatarUrl,
                bannerUrl = profile.bannerUrl,
                isVerified = profile.isVerified,
            )
        }

        item(key = "channel_sort_tabs") {
            ChannelSortTabsRow(
                selectedSort = selectedSort,
                onSelectSort = { sort ->
                    selectedSort = sort
                    if (sort == ChannelVideoSort.POPULAR &&
                        profile.popularVideos.isEmpty() &&
                        !profile.isPopularLoading
                    ) {
                        onLoadPopular()
                    }
                },
            )
        }

        when (selectedSort) {
            ChannelVideoSort.LATEST -> {
                if (profile.latestVideos.isEmpty()) {
                    item(key = "empty_latest") {
                        EmptyChannelVideosBox("На канале пока нет доступных видео")
                    }
                } else {
                    items(
                        items = profile.latestVideos,
                        key = { "latest_${it.id}" },
                    ) { entry ->
                        SearchResultCard(
                            entry = entry,
                            showArtist = false,
                            onDownload = { onPickToDownload(entry) },
                            onSendToUrl = { onCopyToUrlField(entry) },
                        )
                    }
                }
            }

            ChannelVideoSort.POPULAR -> {
                when {
                    profile.isPopularLoading -> {
                        item(key = "popular_loading") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    CircularProgressIndicator()
                                    Text(
                                        "Загружаем популярные видео...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    profile.popularError != null -> {
                        item(key = "popular_error") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = profile.popularError,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error,
                                )
                                OutlinedButton(
                                    onClick = onLoadPopular,
                                    shape = MaterialTheme.shapes.small,
                                ) {
                                    Text("Повторить")
                                }
                            }
                        }
                    }

                    profile.popularVideos.isEmpty() -> {
                        item(key = "empty_popular") {
                            EmptyChannelVideosBox("Популярные видео для этого канала недоступны")
                        }
                    }

                    else -> {
                        items(
                            items = profile.popularVideos,
                            key = { "popular_${it.id}" },
                        ) { entry ->
                            SearchResultCard(
                                entry = entry,
                                showArtist = false,
                                onDownload = { onPickToDownload(entry) },
                                onSendToUrl = { onCopyToUrlField(entry) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChannelFullHeaderCard(
    title: String,
    handle: String,
    subscriberCountText: String,
    videoCountText: String,
    description: String,
    avatarUrl: String?,
    bannerUrl: String?,
    isVerified: Boolean,
) {
    var expandDescription by remember { mutableStateOf(false) }

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            ChannelBannerStrip(
                bannerUrl = bannerUrl,
                height = 128.dp,
                badgeText = null,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ChannelAvatar(
                        avatarUrl = avatarUrl,
                        title = title,
                        size = 64.dp,
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            if (isVerified) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = "Подтверждённый канал",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }

                        if (handle.isNotBlank()) {
                            Text(
                                text = handle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        val metrics = listOf(subscriberCountText, videoCountText)
                            .filter { it.isNotBlank() }
                            .joinToString(" • ")
                        if (metrics.isNotBlank()) {
                            Text(
                                text = metrics,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                if (description.isNotBlank()) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = if (expandDescription) 8 else 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable { expandDescription = !expandDescription },
                    )
                }
            }
        }
    }
}

@Composable
private fun ChannelSortTabsRow(
    selectedSort: ChannelVideoSort,
    onSelectSort: (ChannelVideoSort) -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ChannelVideoSort.entries.forEach { sort ->
                val isSelected = selectedSort == sort
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        Color.Transparent
                    },
                    modifier = Modifier
                        .weight(1f)
                        .clip(MaterialTheme.shapes.small)
                        .clickable { onSelectSort(sort) },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (sort == ChannelVideoSort.LATEST) {
                                Icons.Default.Schedule
                            } else {
                                Icons.Default.Whatshot
                            },
                            contentDescription = null,
                            tint = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = sort.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChannelBannerStrip(
    bannerUrl: String?,
    height: Dp,
    badgeText: String?,
) {
    val fallbackBrush = Brush.horizontalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f),
            MaterialTheme.colorScheme.surfaceContainerHighest,
        ),
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(fallbackBrush),
    ) {
        if (!bannerUrl.isNullOrBlank()) {
            AsyncImage(
                model = bannerUrl,
                contentDescription = "Шапка канала",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.35f),
                            ),
                        )
                    ),
            )
        }

        if (!badgeText.isNullOrBlank()) {
            Surface(
                shape = MaterialTheme.shapes.extraSmall,
                color = Color.Black.copy(alpha = 0.58f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }
    }
}

@Composable
private fun ChannelAvatar(
    avatarUrl: String?,
    title: String,
    size: Dp,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (!avatarUrl.isNullOrBlank()) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                Icons.Default.Person,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(size * 0.55f),
            )
        }
    }
}

@Composable
private fun EmptyChannelVideosBox(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
