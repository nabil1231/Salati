package com.salati.app.ui.screens

import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.MediaController
import android.widget.Toast
import android.widget.VideoView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.salati.app.data.IslamicDataRepository
import com.salati.app.model.ProphetStoryItem
import com.salati.app.model.QuranStoryItem
import com.salati.app.ui.theme.EmeraldPrimary
import com.salati.app.ui.theme.GoldAccent
import com.salati.app.ui.theme.GoldSoft
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

private data class UnifiedStoryDetail(
    val cacheKey: String,
    val id: Int,
    val titleFr: String,
    val titleAr: String,
    val subtitleFr: String,
    val quranReference: String,
    val summaryFr: String,
    val summaryAr: String,
    val lessonsFr: String,
    val videoArchiveItemId: String,
    val videoTrackIndex: Int,
    val audioArchiveItemId: String,
    val audioTrackIndex: Int,
    val seriesLabel: String
)

private fun ProphetStoryItem.toUnifiedDetail() = UnifiedStoryDetail(
    cacheKey = "prophet_$id",
    id = id,
    titleFr = nameFr,
    titleAr = nameAr,
    subtitleFr = titleFr,
    quranReference = quranReference,
    summaryFr = summaryFr,
    summaryAr = summaryAr,
    lessonsFr = lessonsFr,
    videoArchiveItemId = videoArchiveItemId,
    videoTrackIndex = videoTrackIndex,
    audioArchiveItemId = audioArchiveItemId,
    audioTrackIndex = audioTrackIndex,
    seriesLabel = "Qissas Al-Anbiya"
)

private fun QuranStoryItem.toUnifiedDetail() = UnifiedStoryDetail(
    cacheKey = "quran_story_$id",
    id = id,
    titleFr = titleFr,
    titleAr = titleAr,
    subtitleFr = subtitleFr,
    quranReference = quranReference,
    summaryFr = summaryFr,
    summaryAr = summaryAr,
    lessonsFr = lessonsFr,
    videoArchiveItemId = videoArchiveItemId,
    videoTrackIndex = videoTrackIndex,
    audioArchiveItemId = audioArchiveItemId,
    audioTrackIndex = audioTrackIndex,
    seriesLabel = "Qissas Al-Quran"
)

@Composable
fun ProphetsScreen() {
    var mainCategoryTab by remember { mutableIntStateOf(0) } // 0 = Qissas Al-Anbiya, 1 = Qissas Al-Quran
    var searchQuery by remember { mutableStateOf("") }
    var filterOnlyUluAlAzm by remember { mutableStateOf(false) }
    var selectedStory by remember { mutableStateOf<UnifiedStoryDetail?>(null) }

    if (selectedStory != null) {
        StoryDetailView(
            story = selectedStory!!,
            onBack = { selectedStory = null }
        )
        return
    }

    val filteredProphets = remember(searchQuery, filterOnlyUluAlAzm) {
        IslamicDataRepository.PROPHET_STORIES.filter { item ->
            val matchesFilter = !filterOnlyUluAlAzm || item.isUluAlAzm
            val matchesSearch = searchQuery.isBlank() ||
                item.nameFr.contains(searchQuery, ignoreCase = true) ||
                item.nameAr.contains(searchQuery) ||
                item.titleFr.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesSearch
        }
    }

    val filteredQuranStories = remember(searchQuery) {
        IslamicDataRepository.QURAN_STORIES.filter { item ->
            searchQuery.isBlank() ||
                item.titleFr.contains(searchQuery, ignoreCase = true) ||
                item.titleAr.contains(searchQuery) ||
                item.subtitleFr.contains(searchQuery, ignoreCase = true) ||
                item.surahName.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TabRow(selectedTabIndex = mainCategoryTab) {
            Tab(
                selected = mainCategoryTab == 0,
                onClick = { mainCategoryTab = 0 },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Qissas Al-Anbiya", fontWeight = FontWeight.Bold)
                        Text("قصص الأنبياء", style = MaterialTheme.typography.labelSmall, color = GoldAccent)
                    }
                }
            )
            Tab(
                selected = mainCategoryTab == 1,
                onClick = { mainCategoryTab = 1 },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Qissas Al-Quran", fontWeight = FontWeight.Bold)
                        Text("قصص القرآن", style = MaterialTheme.typography.labelSmall, color = GoldAccent)
                    }
                }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        if (mainCategoryTab == 0) "Rechercher un prophète (Yusuf, Musa, إبراهيم)..."
                        else "Rechercher un récit (Al-Kahf, Dhul-Qarnayn, Luqman)..."
                    )
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (mainCategoryTab == 0) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = !filterOnlyUluAlAzm,
                            onClick = { filterOnlyUluAlAzm = false },
                            label = { Text("Tous (${IslamicDataRepository.PROPHET_STORIES.size})") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = filterOnlyUluAlAzm,
                            onClick = { filterOnlyUluAlAzm = true },
                            label = { Text("أولو العزم (Les 5 Grands Messagers)") }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(filteredProphets) { prophet ->
                        StoryCardItem(
                            number = prophet.id,
                            titleFr = prophet.nameFr,
                            titleAr = prophet.nameAr,
                            subtitle = prophet.titleFr,
                            badgeText = null,
                            onClick = { selectedStory = prophet.toUnifiedDetail() }
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(filteredQuranStories) { qStory ->
                        StoryCardItem(
                            number = qStory.id,
                            titleFr = qStory.titleFr,
                            titleAr = qStory.titleAr,
                            subtitle = qStory.subtitleFr,
                            badgeText = qStory.surahName,
                            onClick = { selectedStory = qStory.toUnifiedDetail() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StoryCardItem(
    number: Int,
    titleFr: String,
    titleAr: String,
    subtitle: String,
    badgeText: String?,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$number",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = titleFr,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = titleAr,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = GoldAccent
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.VideoLibrary,
                                contentDescription = "Vidéo",
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Vidéo",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(GoldSoft)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Headphones,
                                contentDescription = "Audio",
                                modifier = Modifier.size(14.dp),
                                tint = Color(0xFF5A3E00)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Audio",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF5A3E00)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (badgeText != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun StoryDetailView(
    story: UnifiedStoryDetail,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedModeTab by remember { mutableIntStateOf(0) } // 0 = Vidéo native, 1 = Audio natif, 2 = Récit

    // -------------------------------------------------------------------------
    // NATIVE IN-APP VIDEO PLAYER STATES (Android VideoView - Zero YouTube)
    // -------------------------------------------------------------------------
    var videoStreamUrl by remember { mutableStateOf<String?>(null) }
    var isResolvingVideo by remember { mutableStateOf(true) }
    var videoError by remember { mutableStateOf<String?>(null) }
    var isVideoPlaying by remember { mutableStateOf(false) }
    var isVideoPrepared by remember { mutableStateOf(false) }
    var videoCurrentMs by remember { mutableIntStateOf(0) }
    var videoDurationMs by remember { mutableIntStateOf(0) }
    var isVideoExpanded by remember { mutableStateOf(false) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }

    // -------------------------------------------------------------------------
    // NATIVE IN-APP MP3 AUDIO PLAYER STATES (Android MediaPlayer + Offline Cache)
    // -------------------------------------------------------------------------
    val mp3Player = remember { MediaPlayer() }
    var audioStreamUrl by remember { mutableStateOf<String?>(null) }
    var isResolvingAudio by remember { mutableStateOf(true) }
    var audioError by remember { mutableStateOf<String?>(null) }
    var isMp3Playing by remember { mutableStateOf(false) }
    var isMp3Prepared by remember { mutableStateOf(false) }
    var isMp3Buffering by remember { mutableStateOf(false) }
    var mp3CurrentMs by remember { mutableIntStateOf(0) }
    var mp3DurationMs by remember { mutableIntStateOf(0) }
    var isDownloadingMp3 by remember { mutableStateOf(false) }
    var isMp3CachedOffline by remember {
        mutableStateOf(IslamicDataRepository.getCachedStoryAudioFile(context, story.cacheKey) != null)
    }

    // -------------------------------------------------------------------------
    // BUILT-IN OFFLINE VOICE NARRATION (TTS FR / AR)
    // -------------------------------------------------------------------------
    var isSpeakingTts by remember { mutableStateOf(false) }
    var speakingLang by remember { mutableStateOf("FR") }
    var ttsReady by remember { mutableStateOf(false) }

    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
                engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        isSpeakingTts = true
                    }

                    override fun onDone(utteranceId: String?) {
                        isSpeakingTts = false
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        isSpeakingTts = false
                    }
                })
            }
        }
        engine
    }

    // Resolve direct MP4 & MP3 stream URLs on load
    LaunchedEffect(story.cacheKey) {
        isResolvingVideo = true
        videoError = null
        val vidRes = IslamicDataRepository.resolveArchiveMediaUrl(
            context = context,
            archiveItemId = story.videoArchiveItemId,
            trackIndex = story.videoTrackIndex,
            wantVideo = true
        )
        vidRes.onSuccess {
            videoStreamUrl = it
            isResolvingVideo = false
        }.onFailure {
            videoError = "Connexion requise pour charger le flux vidéo."
            isResolvingVideo = false
        }

        isResolvingAudio = true
        audioError = null
        val cachedFile = IslamicDataRepository.getCachedStoryAudioFile(context, story.cacheKey)
        if (cachedFile != null) {
            audioStreamUrl = cachedFile.absolutePath
            isMp3CachedOffline = true
            isResolvingAudio = false
        } else {
            val audRes = IslamicDataRepository.resolveArchiveMediaUrl(
                context = context,
                archiveItemId = story.audioArchiveItemId,
                trackIndex = story.audioTrackIndex,
                wantVideo = false
            )
            audRes.onSuccess {
                audioStreamUrl = it
                isResolvingAudio = false
            }.onFailure {
                audioError = "Connexion requise pour charger le flux audio MP3."
                isResolvingAudio = false
            }
        }
    }

    // Poll VideoView progress bar
    LaunchedEffect(isVideoPlaying, isVideoPrepared) {
        while (isVideoPlaying && isVideoPrepared) {
            try {
                videoViewRef?.let { vv ->
                    if (vv.isPlaying) {
                        videoCurrentMs = vv.currentPosition
                        if (vv.duration > 0) videoDurationMs = vv.duration
                    }
                }
            } catch (_: Exception) {
            }
            delay(500L)
        }
    }

    // Poll MP3 MediaPlayer progress bar
    LaunchedEffect(isMp3Playing, isMp3Prepared) {
        while (isMp3Playing && isMp3Prepared) {
            try {
                if (mp3Player.isPlaying) {
                    mp3CurrentMs = mp3Player.currentPosition
                    if (mp3Player.duration > 0) mp3DurationMs = mp3Player.duration
                }
            } catch (_: Exception) {
            }
            delay(500L)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                videoViewRef?.stopPlayback()
            } catch (_: Exception) {
            }
            try {
                if (mp3Player.isPlaying) mp3Player.stop()
                mp3Player.release()
            } catch (_: Exception) {
            }
            try {
                tts?.stop()
                tts?.shutdown()
            } catch (_: Exception) {
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(onClick = {
                    try {
                        videoViewRef?.stopPlayback()
                        if (mp3Player.isPlaying) mp3Player.stop()
                        tts?.stop()
                    } catch (_: Exception) {
                    }
                    onBack()
                }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                }
                Column {
                    Text(
                        text = story.titleFr,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = story.titleAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            IconButton(onClick = {
                val shareText = buildString {
                    append("${story.titleFr} — ${story.subtitleFr}\n")
                    append("Réf. Coran : ${story.quranReference}\n\n")
                    append("${story.summaryFr}\n\n")
                    append("${story.summaryAr}")
                }
                val intent = Intent(Intent.ACTION_SEND).apply {
                    putExtra(Intent.EXTRA_TEXT, shareText)
                    type = "text/plain"
                }
                context.startActivity(Intent.createChooser(intent, "Partager le récit"))
            }) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Partager",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Media Mode Selector Tabs
        TabRow(selectedTabIndex = selectedModeTab) {
            Tab(
                selected = selectedModeTab == 0,
                onClick = {
                    try {
                        if (mp3Player.isPlaying) {
                            mp3Player.pause()
                            isMp3Playing = false
                        }
                        tts?.stop()
                        isSpeakingTts = false
                    } catch (_: Exception) {
                    }
                    selectedModeTab = 0
                },
                icon = { Icon(Icons.Default.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp)) },
                text = { Text("Vidéo", fontWeight = FontWeight.SemiBold) }
            )
            Tab(
                selected = selectedModeTab == 1,
                onClick = {
                    try {
                        videoViewRef?.pause()
                        isVideoPlaying = false
                    } catch (_: Exception) {
                    }
                    selectedModeTab = 1
                },
                icon = { Icon(Icons.Default.Headphones, contentDescription = null, modifier = Modifier.size(18.dp)) },
                text = { Text("Audio", fontWeight = FontWeight.SemiBold) }
            )
            Tab(
                selected = selectedModeTab == 2,
                onClick = { selectedModeTab = 2 },
                icon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp)) },
                text = { Text("Récit", fontWeight = FontWeight.SemiBold) }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (selectedModeTab) {
                // =============================================================
                // TAB 0: 100% IN-APP NATIVE VIDEO PLAYER (VideoView)
                // =============================================================
                0 -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Black)
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(
                                        if (isVideoExpanded) Modifier.height(340.dp)
                                        else Modifier.aspectRatio(16f / 9f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    isResolvingVideo -> {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            CircularProgressIndicator(color = Color.White)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = "Préparation de la vidéo...",
                                                color = Color.White,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                    videoError != null -> {
                                        Text(
                                            text = videoError!!,
                                            color = Color.White,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(16.dp)
                                        )
                                    }
                                    videoStreamUrl != null -> {
                                        AndroidView(
                                            modifier = Modifier.fillMaxSize(),
                                            factory = { ctx ->
                                                VideoView(ctx).apply {
                                                    layoutParams = FrameLayout.LayoutParams(
                                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                                        ViewGroup.LayoutParams.MATCH_PARENT
                                                    )
                                                    val controller = MediaController(ctx)
                                                    controller.setAnchorView(this)
                                                    setMediaController(controller)
                                                    setVideoURI(Uri.parse(videoStreamUrl))
                                                    setOnPreparedListener { mp ->
                                                        isVideoPrepared = true
                                                        videoDurationMs = mp.duration
                                                        start()
                                                        isVideoPlaying = true
                                                    }
                                                    setOnCompletionListener {
                                                        isVideoPlaying = false
                                                    }
                                                    setOnErrorListener { _, _, _ ->
                                                        videoError = "Impossible de lire ce flux vidéo sur cet appareil."
                                                        true
                                                    }
                                                    videoViewRef = this
                                                }
                                            }
                                        )
                                    }
                                }
                            }

                            // Custom Native Compose Video Controls Bar
                            if (videoStreamUrl != null) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF101815))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    if (videoDurationMs > 0) {
                                        Slider(
                                            value = videoCurrentMs.toFloat().coerceIn(0f, videoDurationMs.toFloat()),
                                            onValueChange = { newPos ->
                                                videoCurrentMs = newPos.toInt()
                                                try {
                                                    videoViewRef?.seekTo(newPos.toInt())
                                                } catch (_: Exception) {
                                                }
                                            },
                                            valueRange = 0f..videoDurationMs.toFloat()
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${formatDurationMs(videoCurrentMs)} / ${formatDurationMs(videoDurationMs)}",
                                            color = Color.White.copy(alpha = 0.85f),
                                            style = MaterialTheme.typography.labelSmall
                                        )

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(onClick = {
                                                val target = (videoCurrentMs - 15000).coerceAtLeast(0)
                                                videoViewRef?.seekTo(target)
                                                videoCurrentMs = target
                                            }) {
                                                Icon(Icons.Default.Replay10, contentDescription = "-15s", tint = Color.White)
                                            }

                                            IconButton(onClick = {
                                                videoViewRef?.let { vv ->
                                                    if (vv.isPlaying) {
                                                        vv.pause()
                                                        isVideoPlaying = false
                                                    } else {
                                                        vv.start()
                                                        isVideoPlaying = true
                                                    }
                                                }
                                            }) {
                                                Icon(
                                                    imageVector = if (isVideoPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                    contentDescription = "Lecture / Pause",
                                                    tint = GoldAccent,
                                                    modifier = Modifier.size(30.dp)
                                                )
                                            }

                                            IconButton(onClick = {
                                                val target = (videoCurrentMs + 15000).coerceAtMost(videoDurationMs)
                                                videoViewRef?.seekTo(target)
                                                videoCurrentMs = target
                                            }) {
                                                Icon(Icons.Default.Forward10, contentDescription = "+15s", tint = Color.White)
                                            }

                                            IconButton(onClick = { isVideoExpanded = !isVideoExpanded }) {
                                                Icon(
                                                    imageVector = if (isVideoExpanded) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                                    contentDescription = "Taille vidéo",
                                                    tint = Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        text = story.subtitleFr,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Référence Coranique : ${story.quranReference}",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldAccent,
                        fontWeight = FontWeight.SemiBold
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Résumé de l'épisode",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = story.summaryFr,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                // =============================================================
                // TAB 1: 100% IN-APP NATIVE MP3 AUDIO PLAYER + OFFLINE CACHE
                // =============================================================
                1 -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Headphones,
                                contentDescription = null,
                                modifier = Modifier.size(42.dp),
                                tint = EmeraldPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Conférence Audio Complète (${story.seriesLabel})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (isMp3CachedOffline) "Disponible 100% hors-ligne sur votre téléphone"
                                else "Lecture audio directe dans l'application",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            when {
                                isResolvingAudio -> {
                                    CircularProgressIndicator()
                                }
                                audioError != null -> {
                                    Text(
                                        text = audioError!!,
                                        color = Color(0xFFD32F2F),
                                        style = MaterialTheme.typography.bodySmall,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                audioStreamUrl != null -> {
                                    if (mp3DurationMs > 0) {
                                        Slider(
                                            value = mp3CurrentMs.toFloat().coerceIn(0f, mp3DurationMs.toFloat()),
                                            onValueChange = { newPos ->
                                                mp3CurrentMs = newPos.toInt()
                                                try {
                                                    mp3Player.seekTo(newPos.toInt())
                                                } catch (_: Exception) {
                                                }
                                            },
                                            valueRange = 0f..mp3DurationMs.toFloat()
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = formatDurationMs(mp3CurrentMs),
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                            Text(
                                                text = formatDurationMs(mp3DurationMs),
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        IconButton(
                                            enabled = isMp3Prepared,
                                            onClick = {
                                                val target = (mp3CurrentMs - 15000).coerceAtLeast(0)
                                                mp3Player.seekTo(target)
                                                mp3CurrentMs = target
                                            }
                                        ) {
                                            Icon(Icons.Default.Replay10, contentDescription = "-15s")
                                        }

                                        Box(
                                            modifier = Modifier
                                                .size(58.dp)
                                                .clip(CircleShape)
                                                .background(EmeraldPrimary)
                                                .clickable {
                                                    if (isMp3Buffering) return@clickable
                                                    try {
                                                        tts?.stop()
                                                        isSpeakingTts = false
                                                    } catch (_: Exception) {
                                                    }

                                                    if (!isMp3Prepared) {
                                                        isMp3Buffering = true
                                                        try {
                                                            mp3Player.reset()
                                                            mp3Player.setAudioAttributes(
                                                                AudioAttributes.Builder()
                                                                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                                                    .setUsage(AudioAttributes.USAGE_MEDIA)
                                                                    .build()
                                                            )
                                                            mp3Player.setDataSource(audioStreamUrl)
                                                            mp3Player.setOnPreparedListener { player ->
                                                                isMp3Prepared = true
                                                                isMp3Buffering = false
                                                                mp3DurationMs = player.duration
                                                                player.start()
                                                                isMp3Playing = true
                                                            }
                                                            mp3Player.setOnCompletionListener {
                                                                isMp3Playing = false
                                                            }
                                                            mp3Player.setOnErrorListener { _, _, _ ->
                                                                isMp3Buffering = false
                                                                audioError = "Erreur de lecture du flux audio."
                                                                true
                                                            }
                                                            mp3Player.prepareAsync()
                                                        } catch (_: Exception) {
                                                            isMp3Buffering = false
                                                            audioError = "Impossible de démarrer l'audio."
                                                        }
                                                    } else if (isMp3Playing) {
                                                        mp3Player.pause()
                                                        isMp3Playing = false
                                                    } else {
                                                        mp3Player.start()
                                                        isMp3Playing = true
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isMp3Buffering) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(26.dp),
                                                    color = Color.White,
                                                    strokeWidth = 2.dp
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = if (isMp3Playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                    contentDescription = "Lecture / Pause MP3",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(32.dp)
                                                )
                                            }
                                        }

                                        IconButton(
                                            enabled = isMp3Prepared,
                                            onClick = {
                                                val target = (mp3CurrentMs + 15000).coerceAtMost(mp3DurationMs)
                                                mp3Player.seekTo(target)
                                                mp3CurrentMs = target
                                            }
                                        ) {
                                            Icon(Icons.Default.Forward10, contentDescription = "+15s")
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    if (isMp3CachedOffline) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = EmeraldPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Enregistré hors-ligne dans Salati",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = EmeraldPrimary
                                            )
                                        }
                                    } else {
                                        OutlinedButton(
                                            enabled = !isDownloadingMp3,
                                            onClick = {
                                                val urlToSave = audioStreamUrl ?: return@OutlinedButton
                                                isDownloadingMp3 = true
                                                scope.launch {
                                                    val res = IslamicDataRepository.downloadStoryAudioToCache(
                                                        context = context,
                                                        cacheKey = story.cacheKey,
                                                        remoteUrl = urlToSave
                                                    )
                                                    isDownloadingMp3 = false
                                                    res.onSuccess { localFile ->
                                                        isMp3CachedOffline = true
                                                        audioStreamUrl = localFile.absolutePath
                                                        Toast.makeText(
                                                            context,
                                                            "Audio téléchargé pour écoute hors-ligne !",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    }.onFailure {
                                                        Toast.makeText(
                                                            context,
                                                            "Échec du téléchargement. Réessayez.",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    }
                                                }
                                            }
                                        ) {
                                            if (isDownloadingMp3) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(16.dp),
                                                    strokeWidth = 2.dp
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Téléchargement en cours...")
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Default.Download,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Télécharger pour écouter hors-ligne")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Offline Instant Voice Narration (French & Arabic TTS)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Résumé Vocal Instantané (100% Hors-Ligne)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = {
                                        if (!ttsReady) return@Button
                                        if (mp3Player.isPlaying) {
                                            mp3Player.pause()
                                            isMp3Playing = false
                                        }
                                        tts?.language = Locale.FRENCH
                                        tts?.setSpeechRate(0.95f)
                                        speakingLang = "FR"
                                        val fullSpeech = "${story.titleFr}. ${story.subtitleFr}. ${story.summaryFr}. Enseignements : ${story.lessonsFr}"
                                        tts?.speak(fullSpeech, TextToSpeech.QUEUE_FLUSH, null, "story_fr_${story.id}")
                                        isSpeakingTts = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Français")
                                }

                                Button(
                                    onClick = {
                                        if (!ttsReady) return@Button
                                        if (mp3Player.isPlaying) {
                                            mp3Player.pause()
                                            isMp3Playing = false
                                        }
                                        val res = tts?.setLanguage(Locale("ar"))
                                        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                                            Toast.makeText(
                                                context,
                                                "Voix arabe non installée dans les paramètres vocaux Android.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        } else {
                                            tts?.setSpeechRate(0.92f)
                                            speakingLang = "AR"
                                            tts?.speak(story.summaryAr, TextToSpeech.QUEUE_FLUSH, null, "story_ar_${story.id}")
                                            isSpeakingTts = true
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("عربي")
                                }
                            }

                            if (isSpeakingTts) {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        tts?.stop()
                                        isSpeakingTts = false
                                    }
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = null, tint = Color(0xFFD32F2F))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Arrêter ($speakingLang)", color = Color(0xFFD32F2F))
                                }
                            }
                        }
                    }
                }

                // =============================================================
                // TAB 2: FULL WRITTEN STORY & QURAN LESSONS (100% OFFLINE)
                // =============================================================
                2 -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = story.subtitleFr,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Références Coraniques : ${story.quranReference}",
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = story.summaryAr,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.End,
                                fontSize = 20.sp,
                                lineHeight = 32.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = story.summaryFr,
                                style = MaterialTheme.typography.bodyMedium,
                                lineHeight = 22.sp
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Enseignements & Leçons (العبر والدروس)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = story.lessonsFr,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatDurationMs(millis: Int): String {
    if (millis <= 0) return "00:00"
    val totalSeconds = millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}
