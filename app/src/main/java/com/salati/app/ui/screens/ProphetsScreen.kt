package com.salati.app.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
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
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import java.util.Locale

private data class UnifiedStoryDetail(
    val id: Int,
    val titleFr: String,
    val titleAr: String,
    val subtitleFr: String,
    val quranReference: String,
    val summaryFr: String,
    val summaryAr: String,
    val lessonsFr: String,
    val youtubeVideoId: String,
    val youtubeSearchQuery: String,
    val audioArchiveUrl: String,
    val seriesLabel: String
)

private fun ProphetStoryItem.toUnifiedDetail() = UnifiedStoryDetail(
    id = id,
    titleFr = nameFr,
    titleAr = nameAr,
    subtitleFr = titleFr,
    quranReference = quranReference,
    summaryFr = summaryFr,
    summaryAr = summaryAr,
    lessonsFr = lessonsFr,
    youtubeVideoId = youtubeVideoId,
    youtubeSearchQuery = youtubeSearchQuery,
    audioArchiveUrl = audioArchiveUrl,
    seriesLabel = "Qissas Al-Anbiya"
)

private fun QuranStoryItem.toUnifiedDetail() = UnifiedStoryDetail(
    id = id,
    titleFr = titleFr,
    titleAr = titleAr,
    subtitleFr = subtitleFr,
    quranReference = quranReference,
    summaryFr = summaryFr,
    summaryAr = summaryAr,
    lessonsFr = lessonsFr,
    youtubeVideoId = youtubeVideoId,
    youtubeSearchQuery = youtubeSearchQuery,
    audioArchiveUrl = audioArchiveUrl,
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
        // Top Category Switcher: Qissas Al-Anbiya vs Qissas Al-Quran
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

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun StoryDetailView(
    story: UnifiedStoryDetail,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedModeTab by remember { mutableIntStateOf(0) } // 0 = Vidéo, 1 = Audio, 2 = Récit
    var isSpeakingAudio by remember { mutableStateOf(false) }
    var speakingLang by remember { mutableStateOf("FR") }
    var ttsReady by remember { mutableStateOf(false) }

    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
                engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        isSpeakingAudio = true
                    }

                    override fun onDone(utteranceId: String?) {
                        isSpeakingAudio = false
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        isSpeakingAudio = false
                    }
                })
            }
        }
        engine
    }

    DisposableEffect(Unit) {
        onDispose {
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
                    append("${story.summaryAr}\n\n")
                    append("Vidéo : https://www.youtube.com/watch?v=${story.youtubeVideoId}")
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
                onClick = { selectedModeTab = 0 },
                icon = { Icon(Icons.Default.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp)) },
                text = { Text("Vidéo", fontWeight = FontWeight.SemiBold) }
            )
            Tab(
                selected = selectedModeTab == 1,
                onClick = { selectedModeTab = 1 },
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
                // TAB 0: VIDEO PLAYER
                0 -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Black)
                    ) {
                        AndroidView(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f),
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.loadWithOverviewMode = true
                                    settings.useWideViewPort = true
                                    settings.mediaPlaybackRequiresUserGesture = false
                                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                    webChromeClient = WebChromeClient()
                                    webViewClient = WebViewClient()
                                    val embedUrl = "https://www.youtube-nocookie.com/embed/${story.youtubeVideoId}?rel=0"
                                    loadUrl(embedUrl)
                                }
                            }
                        )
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val ytIntent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://www.youtube.com/watch?v=${story.youtubeVideoId}")
                                )
                                context.startActivity(ytIntent)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                        ) {
                            Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Plein écran YouTube")
                        }

                        OutlinedButton(
                            onClick = {
                                val queryEncoded = Uri.encode(story.youtubeSearchQuery)
                                val searchIntent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://www.youtube.com/results?search_query=$queryEncoded")
                                )
                                context.startActivity(searchIntent)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Autres épisodes")
                        }
                    }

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

                // TAB 1: AUDIO PLAYER (Offline Voice Narration + Full Audio Series)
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
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(42.dp),
                                tint = EmeraldPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Écoute Audio — ${story.titleFr}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Narration vocale intégrée 100% hors-ligne",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = {
                                        if (!ttsReady) {
                                            Toast.makeText(context, "Initialisation de la voix...", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }
                                        tts?.language = Locale.FRENCH
                                        tts?.setSpeechRate(0.95f)
                                        speakingLang = "FR"
                                        val fullSpeech = "${story.titleFr}. ${story.subtitleFr}. ${story.summaryFr}. Enseignements : ${story.lessonsFr}"
                                        tts?.speak(fullSpeech, TextToSpeech.QUEUE_FLUSH, null, "story_fr_${story.id}")
                                        isSpeakingAudio = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Écouter (Français)")
                                }

                                Button(
                                    onClick = {
                                        if (!ttsReady) {
                                            Toast.makeText(context, "Initialisation de la voix...", Toast.LENGTH_SHORT).show()
                                            return@Button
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
                                            isSpeakingAudio = true
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldAccent)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("استماع (عربي)")
                                }
                            }

                            if (isSpeakingAudio) {
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = {
                                        tts?.stop()
                                        isSpeakingAudio = false
                                    }
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = null, tint = Color(0xFFD32F2F))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Arrêter la lecture ($speakingLang)", color = Color(0xFFD32F2F))
                                }
                            }
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Série Audio Complète (${story.seriesLabel} — MP3)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Accédez aux conférences audio complètes en streaming ou téléchargement MP3.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(story.audioArchiveUrl))
                                    context.startActivity(browserIntent)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Headphones, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Ouvrir la bibliothèque MP3 complète")
                            }
                        }
                    }
                }

                // TAB 2: FULL WRITTEN STORY & QURAN LESSONS (100% OFFLINE)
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
