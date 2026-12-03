package com.euthopiar.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.euthopiar.core.model.CastMember
import com.euthopiar.core.model.EpisodeItem
import com.euthopiar.ui.theme.AppFontFamily
import com.euthopiar.ui.theme.EuthopiarColors

/**
 * Portrait-mode player UI: compact HUD that lives inside the 16:9 video frame,
 * plus the info / episodes panel shown underneath it.
 */

@Composable
private fun PortraitPill(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    icon: ImageVector? = null
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .widthIn(min = 40.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.55f))
            .playerPressable(onClick = onClick)
            .padding(horizontal = if (label != null) 14.dp else 0.dp),
        contentAlignment = Alignment.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        if (label != null) {
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = AppFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
fun PlayerPortraitTopBar(
    visible: Boolean,
    speedLabel: String,
    qualityLabel: String,
    isPipSupported: Boolean,
    onBack: () -> Unit,
    onSpeed: () -> Unit,
    onQuality: () -> Unit,
    onEnterPip: () -> Unit,
    onCast: () -> Unit,
    onOverflow: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(200)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PortraitPill(
                contentDescription = "Back",
                icon = Icons.Filled.KeyboardArrowDown,
                onClick = onBack
            )
            Spacer(modifier = Modifier.width(2.dp))
            PortraitPill(contentDescription = "Playback speed", label = speedLabel, onClick = onSpeed)
            PortraitPill(contentDescription = "Video quality", label = qualityLabel, onClick = onQuality)
            if (isPipSupported) {
                PortraitPill(
                    contentDescription = "Picture in picture",
                    icon = Icons.Filled.PictureInPictureAlt,
                    onClick = onEnterPip
                )
            }
            PortraitPill(contentDescription = "Cast", icon = Icons.Filled.Cast, onClick = onCast)
            PortraitPill(contentDescription = "More", icon = Icons.Filled.MoreVert, onClick = onOverflow)
        }
    }
}

@Composable
fun PlayerPortraitBottomBar(
    visible: Boolean,
    isLiveStream: Boolean,
    currentPositionMs: Long,
    durationMs: Long,
    bufferedPositionMs: Long,
    isScrubbing: Boolean,
    scrubPositionMs: Long,
    onScrubStart: (Long) -> Unit,
    onScrubProgress: (Long) -> Unit,
    onScrubEnd: (Long) -> Unit,
    onGoLandscape: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(200)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
        ) {
            if (!isLiveStream) {
                PlayerScrubber(
                    currentPositionMs = currentPositionMs,
                    durationMs = durationMs,
                    bufferedPositionMs = bufferedPositionMs,
                    isScrubbing = isScrubbing,
                    scrubPositionMs = scrubPositionMs,
                    onScrubStart = onScrubStart,
                    onScrubProgress = onScrubProgress,
                    onScrubEnd = onScrubEnd
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val hasHours = durationMs >= 3_600_000L
                val shown = if (isScrubbing) scrubPositionMs else currentPositionMs
                Text(
                    text = if (isLiveStream) {
                        "LIVE"
                    } else {
                        "${formatTimecode(shown, hasHours)} / ${formatTimecode(durationMs, hasHours)}"
                    },
                    style = TextStyle(
                        fontFamily = AppFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                        color = Color.White
                    ),
                    maxLines = 1
                )
                PortraitPill(
                    contentDescription = "Landscape fullscreen",
                    icon = Icons.Filled.Fullscreen,
                    onClick = onGoLandscape
                )
            }
        }
    }
}

/** Small button shown in landscape so the user can return to the default portrait layout. */
@Composable
fun PlayerLandscapeExitButton(
    visible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(200)),
        modifier = modifier
    ) {
        PortraitPill(
            contentDescription = "Exit fullscreen",
            icon = Icons.Filled.FullscreenExit,
            onClick = onClick
        )
    }
}

@Composable
private fun InfoChip(text: String) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
            .background(Color.White.copy(alpha = 0.06f))
            .padding(horizontal = 16.dp, vertical = 9.dp)
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = AppFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun ActionPill(label: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .height(38.dp)
            .clip(CircleShape)
            .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
            .background(Color.White.copy(alpha = 0.06f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(17.dp)
        )
        Text(
            text = label,
            style = TextStyle(
                fontFamily = AppFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun CastCard(member: CastMember) {
    Column(
        modifier = Modifier.width(88.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center
        ) {
            val photo = member.profileUrl
            if (!photo.isNullOrBlank()) {
                AsyncImage(
                    model = photo,
                    contentDescription = member.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            } else {
                Text(
                    text = member.name.take(1).uppercase(),
                    style = TextStyle(
                        fontFamily = AppFontFamily,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = member.name,
            style = TextStyle(
                fontFamily = AppFontFamily,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        val character = member.character
        if (!character.isNullOrBlank()) {
            Text(
                text = character,
                style = TextStyle(
                    fontFamily = AppFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 15.sp,
                    color = EuthopiarColors.TextWhite72,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PortraitEpisodeRow(
    episode: EpisodeItem,
    isCurrent: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(150.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .then(
                    if (isCurrent) {
                        Modifier.border(2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(12.dp))
                    } else {
                        Modifier
                    }
                )
        ) {
            if (!episode.thumbnail.isNullOrBlank()) {
                AsyncImage(
                    model = episode.thumbnail,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            }
            val durationLabel = episode.duration
            if (!durationLabel.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.65f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = durationLabel,
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        ),
                        maxLines = 1
                    )
                }
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${episode.episodeNumber}. ${episode.title}",
                style = TextStyle(
                    fontFamily = AppFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isCurrent) {
                    "Now playing" + (episode.description?.takeIf { it.isNotBlank() }?.let { " · $it" } ?: "")
                } else {
                    "Season ${episode.seasonNumber}" +
                        (episode.description?.takeIf { it.isNotBlank() }?.let { " · $it" } ?: "")
                },
                style = TextStyle(
                    fontFamily = AppFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    color = EuthopiarColors.TextWhite72
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PlayerPortraitInfoPanel(
    title: String,
    episodeTitle: String?,
    seasonNumber: Int?,
    episodeNumber: Int?,
    isMultiEpisode: Boolean,
    genres: List<String>,
    rating: String?,
    contentRating: String?,
    description: String?,
    cast: List<CastMember>,
    directors: List<String>,
    episodes: List<EpisodeItem>,
    seasons: List<Int>,
    selectedSeason: Int,
    isEpisodesLoading: Boolean,
    onSelectSeason: (Int) -> Unit,
    onSelectEpisode: (EpisodeItem) -> Unit,
    onCast: () -> Unit,
    onAudioSubtitles: () -> Unit,
    onSources: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleEpisodes = remember(episodes, selectedSeason) {
        episodes.filter { it.seasonNumber == selectedSeason }.ifEmpty { episodes }
    }

    LazyColumn(
        modifier = modifier
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(EuthopiarColors.Background)
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp)) {
                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = AppFontFamily,
                        fontSize = 26.sp,
                        lineHeight = 31.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isMultiEpisode && seasonNumber != null) {
                        InfoChip("Season $seasonNumber")
                    }
                    if (isMultiEpisode && episodeNumber != null) {
                        InfoChip("Episode $episodeNumber")
                    }
                    if (!contentRating.isNullOrBlank()) InfoChip(contentRating)
                    if (!rating.isNullOrBlank()) InfoChip("★ $rating")
                    genres.filter { it.isNotBlank() }.take(3).forEach { InfoChip(it) }
                }
                if (!episodeTitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = episodeTitle,
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!description.isNullOrBlank()) {
                    var expanded by remember(description) { mutableStateOf(false) }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = description,
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontSize = 16.sp,
                            lineHeight = 22.sp,
                            color = EuthopiarColors.TextWhite72
                        ),
                        maxLines = if (expanded) Int.MAX_VALUE else 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable { expanded = !expanded }
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ActionPill(label = "Cast", icon = Icons.Filled.Cast, onClick = onCast)
                ActionPill(label = "Audio & Subs", icon = Icons.Filled.ClosedCaption, onClick = onAudioSubtitles)
                ActionPill(label = "Sources", icon = Icons.Filled.Storage, onClick = onSources)
                ActionPill(label = "Share", icon = Icons.Filled.Share, onClick = onShare)
            }
        }

        if (isMultiEpisode) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Episodes",
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    if (visibleEpisodes.isNotEmpty()) {
                        Text(
                            text = "${visibleEpisodes.size} episodes",
                            style = TextStyle(
                                fontFamily = AppFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = EuthopiarColors.TextWhite72
                            )
                        )
                    }
                }
            }

            if (seasons.size > 1) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        seasons.forEach { season ->
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (season == selectedSeason) Color.White
                                        else Color.White.copy(alpha = 0.08f)
                                    )
                                    .clickable { onSelectSeason(season) }
                                    .padding(horizontal = 16.dp, vertical = 9.dp)
                            ) {
                                Text(
                                    text = "Season $season",
                                    style = TextStyle(
                                        fontFamily = AppFontFamily,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (season == selectedSeason) Color.Black else Color.White
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            if (isEpisodesLoading && visibleEpisodes.isEmpty()) {
                item {
                    Text(
                        text = "Loading episodes…",
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontSize = 15.sp,
                            color = EuthopiarColors.TextWhite72
                        ),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            items(visibleEpisodes, key = { "${it.seasonNumber}-${it.episodeNumber}-${it.id}" }) { ep ->
                PortraitEpisodeRow(
                    episode = ep,
                    isCurrent = ep.seasonNumber == seasonNumber && ep.episodeNumber == episodeNumber,
                    onClick = { onSelectEpisode(ep) }
                )
            }
        }

        if (cast.isNotEmpty()) {
            item {
                Text(
                    text = "Cast",
                    style = TextStyle(
                        fontFamily = AppFontFamily,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    ),
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(cast.take(20), key = { "${it.id}-${it.name}-${it.character}" }) { member ->
                        CastCard(member)
                    }
                }
            }
        }

        val directorNames = directors.filter { it.isNotBlank() }
        if (directorNames.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 22.dp)) {
                    Text(
                        text = if (directorNames.size > 1) "Directors" else "Director",
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = EuthopiarColors.TextWhite72
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = directorNames.joinToString(", "),
                        style = TextStyle(
                            fontFamily = AppFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    )
                }
            }
        }
    }
}
