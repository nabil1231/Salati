package com.salati.app.ui.screens

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salati.app.data.IslamicDataRepository
import com.salati.app.model.AyahItem
import com.salati.app.model.SurahInfo
import com.salati.app.ui.theme.GoldAccent

@Composable
fun QuranScreen(
    lastReadSurah: Int,
    onSaveBookmark: (Int) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedSurah by remember { mutableStateOf<SurahInfo?>(null) }

    if (selectedSurah != null) {
        SurahDetailView(
            surah = selectedSurah!!,
            onBack = { selectedSurah = null },
            onSaveBookmark = { onSaveBookmark(selectedSurah!!.number) }
        )
        return
    }

    val filteredSurahs = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            IslamicDataRepository.ALL_SURAHS
        } else {
            IslamicDataRepository.ALL_SURAHS.filter {
                it.nameFr.contains(searchQuery, ignoreCase = true) ||
                    it.meaningFr.contains(searchQuery, ignoreCase = true) ||
                    it.nameAr.contains(searchQuery) ||
                    it.number.toString() == searchQuery.trim()
            }
        }
    }

    val bookmarkedSurah = IslamicDataRepository.ALL_SURAHS.firstOrNull { it.number == lastReadSurah }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = "Le Saint Coran (القرآن الكريم)",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (bookmarkedSurah != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedSurah = bookmarkedSurah },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = "Marque-page",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Reprendre la lecture",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${bookmarkedSurah.number}. ${bookmarkedSurah.nameFr} (${bookmarkedSurah.nameAr})",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text("Ouvrir →", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Rechercher une sourate (ex: Al-Kahf, 36, الملك)...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(filteredSurahs) { surah ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onSaveBookmark(surah.number)
                            selectedSurah = surah
                        },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${surah.number}",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = surah.nameFr,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${surah.meaningFr} • ${surah.revelationType} (${surah.ayahCount} v.)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = surah.nameAr,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahDetailView(
    surah: SurahInfo,
    onBack: () -> Unit,
    onSaveBookmark: () -> Unit
) {
    val context = LocalContext.current
    var ayahs by remember { mutableStateOf<List<AyahItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showFrench by remember { mutableStateOf(true) }
    var arabicFontSize by remember { mutableFloatStateOf(24f) }
    var isPlayingAudio by remember { mutableStateOf(false) }

    val mediaPlayer = remember { MediaPlayer() }

    DisposableEffect(Unit) {
        onDispose {
            try {
                if (mediaPlayer.isPlaying) mediaPlayer.stop()
                mediaPlayer.release()
            } catch (_: Exception) {
            }
        }
    }

    LaunchedEffect(surah.number) {
        isLoading = true
        errorMessage = null
        val res = IslamicDataRepository.getSurahAyahs(context, surah.number)
        res.onSuccess {
            ayahs = it
            isLoading = false
        }.onFailure {
            errorMessage = "Connexion requise pour le premier chargement de cette sourate (elle sera ensuite sauvegardée hors-ligne)."
            isLoading = false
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                }
                Column {
                    Text(
                        text = "${surah.number}. ${surah.nameFr}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${surah.nameAr} • ${surah.ayahCount} versets",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Audio Recitation Button (Mishary Rashid Alafasy)
                IconButton(onClick = {
                    if (isPlayingAudio) {
                        try {
                            mediaPlayer.stop()
                            mediaPlayer.reset()
                        } catch (_: Exception) {
                        }
                        isPlayingAudio = false
                    } else {
                        try {
                            mediaPlayer.reset()
                            mediaPlayer.setAudioAttributes(
                                AudioAttributes.Builder()
                                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                    .setUsage(AudioAttributes.USAGE_MEDIA)
                                    .build()
                            )
                            val audioUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/${surah.number}.mp3"
                            mediaPlayer.setDataSource(audioUrl)
                            mediaPlayer.setOnPreparedListener {
                                it.start()
                                isPlayingAudio = true
                            }
                            mediaPlayer.setOnCompletionListener {
                                isPlayingAudio = false
                            }
                            mediaPlayer.prepareAsync()
                        } catch (_: Exception) {
                            isPlayingAudio = false
                        }
                    }
                }) {
                    Icon(
                        imageVector = if (isPlayingAudio) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = "Récitation audio",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(onClick = onSaveBookmark) {
                    Icon(
                        imageVector = Icons.Default.Bookmark,
                        contentDescription = "Sauvegarder marque-page",
                        tint = GoldAccent
                    )
                }
            }
        }

        // Reading Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = showFrench,
                onClick = { showFrench = !showFrench },
                label = { Text(if (showFrench) "Traduction FR : Oui" else "Traduction FR : Non") }
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { if (arabicFontSize > 18f) arabicFontSize -= 2f }) {
                    Text("A-", fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = { if (arabicFontSize < 38f) arabicFontSize += 2f }) {
                    Text("A+", fontWeight = FontWeight.Bold)
                }
            }
        }

        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = errorMessage!!,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (surah.number != 1 && surah.number != 9) {
                        item {
                            Text(
                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    items(ayahs) { ayah ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "${ayah.textAr} ﴿${ayah.numberInSurah}﴾",
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.End,
                                    fontSize = arabicFontSize.sp,
                                    lineHeight = (arabicFontSize * 1.6f).sp,
                                    fontWeight = FontWeight.Medium
                                )
                                if (showFrench) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "${ayah.numberInSurah}. ${ayah.textFr}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
