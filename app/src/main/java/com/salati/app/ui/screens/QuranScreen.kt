package com.salati.app.ui.screens

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.salati.app.data.IslamicDataRepository
import com.salati.app.model.AyahItem
import com.salati.app.model.SurahInfo
import com.salati.app.ui.theme.EmeraldPrimary
import com.salati.app.ui.theme.GoldAccent
import com.salati.app.ui.theme.GoldSoft
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

private data class ReciterOption(
    val id: String,
    val nameFr: String,
    val nameAr: String,
    val folder: String
)

private data class TafsirSourceOption(
    val id: String,
    val nameFr: String,
    val nameAr: String
)

private val QURAN_RECITERS = listOf(
    ReciterOption("alafasy", "Mishary Rashid Alafasy", "مشاري راشد العفاسي", "Alafasy_128kbps"),
    ReciterOption("husary", "Mahmoud Khalil Al-Husary", "محمود خليل الحصري", "Husary_128kbps"),
    ReciterOption("abdulbasit", "Abdul Basit Abdus Samad", "عبد الباسط عبد الصمد", "AbdulSamad_64kbps_QuranExplorer.Com"),
    ReciterOption("dussary", "Yasser Ad-Dossari", "ياسر الدوسري", "Yasser_Ad-Dussary_128kbps"),
    ReciterOption("shuraym", "Saood Ash-Shuraym", "سعود الشريم", "Shuraym_64kbps")
)

private val TAFSIR_SOURCES = listOf(
    TafsirSourceOption("ar.muyassar", "Al-Tafsir Al-Muyassar", "التفسير الميسر"),
    TafsirSourceOption("ar.jalalayn", "Tafsir Al-Jalalayn", "تفسير الجلالين")
)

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
    val prefs = remember { context.getSharedPreferences("salati_prefs", Context.MODE_PRIVATE) }
    val listState = rememberLazyListState()

    var ayahs by remember { mutableStateOf<List<AyahItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showFrench by remember { mutableStateOf(true) }
    var showInlineTafsir by remember { mutableStateOf(true) }
    var arabicFontSize by remember { mutableFloatStateOf(24f) }

    // Tafsir States
    var selectedTafsirSource by remember {
        val savedTafsir = prefs.getString("quran_tafsir_id", "ar.muyassar")
        mutableStateOf(TAFSIR_SOURCES.firstOrNull { it.id == savedTafsir } ?: TAFSIR_SOURCES[0])
    }
    var showTafsirSourceDialog by remember { mutableStateOf(false) }
    var selectedAyahForTafsirDialog by remember { mutableStateOf<AyahItem?>(null) }

    // Voice / Audio Recitation States
    var selectedReciter by remember {
        val savedId = prefs.getString("quran_reciter_id", "alafasy")
        mutableStateOf(QURAN_RECITERS.firstOrNull { it.id == savedId } ?: QURAN_RECITERS[0])
    }
    var showReciterDialog by remember { mutableStateOf(false) }
    var currentPlayingAyah by remember { mutableStateOf<Int?>(null) }
    var isPaused by remember { mutableStateOf(false) }
    var isBufferingAudio by remember { mutableStateOf(false) }
    var repeatAyah by remember { mutableStateOf(false) }
    var playbackTrigger by remember { mutableIntStateOf(0) }

    val mediaPlayer = remember { MediaPlayer() }
    val hasBismillahHeader = surah.number != 1 && surah.number != 9

    DisposableEffect(Unit) {
        onDispose {
            try {
                if (mediaPlayer.isPlaying) mediaPlayer.stop()
                mediaPlayer.release()
            } catch (_: Exception) {
            }
        }
    }

    LaunchedEffect(surah.number, selectedTafsirSource) {
        isLoading = true
        errorMessage = null
        val res = IslamicDataRepository.getSurahAyahs(context, surah.number, selectedTafsirSource.id)
        res.onSuccess {
            ayahs = it
            isLoading = false
        }.onFailure {
            errorMessage = "Connexion requise pour le premier chargement de cette sourate et de son Tafsir (sauvegardés ensuite hors-ligne)."
            isLoading = false
        }
    }

    // Play & auto-advance Ayah by Ayah
    LaunchedEffect(currentPlayingAyah, selectedReciter, playbackTrigger) {
        val targetAyah = currentPlayingAyah
        if (targetAyah == null) {
            try {
                if (mediaPlayer.isPlaying) mediaPlayer.stop()
                mediaPlayer.reset()
            } catch (_: Exception) {
            }
            isPaused = false
            isBufferingAudio = false
            return@LaunchedEffect
        }

        isBufferingAudio = true
        isPaused = false

        if (ayahs.isNotEmpty()) {
            val scrollIndex = if (targetAyah == 0) {
                0
            } else {
                val offset = if (hasBismillahHeader) 1 else 0
                (targetAyah - 1 + offset).coerceIn(0, ayahs.size - 1 + offset)
            }
            try {
                listState.animateScrollToItem(scrollIndex)
            } catch (_: Exception) {
            }
        }

        val audioFileResult = getOrDownloadAyahAudio(
            context = context,
            reciter = selectedReciter,
            surahNumber = if (targetAyah == 0) 1 else surah.number,
            ayahNumber = if (targetAyah == 0) 1 else targetAyah
        )

        audioFileResult.onSuccess { file ->
            try {
                mediaPlayer.reset()
                mediaPlayer.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                mediaPlayer.setDataSource(file.absolutePath)
                mediaPlayer.prepare()
                mediaPlayer.setOnCompletionListener {
                    if (repeatAyah) {
                        playbackTrigger += 1
                    } else if (targetAyah == 0) {
                        currentPlayingAyah = 1
                    } else if (targetAyah < surah.ayahCount) {
                        currentPlayingAyah = targetAyah + 1
                    } else {
                        currentPlayingAyah = null
                    }
                }
                mediaPlayer.start()
                isBufferingAudio = false
            } catch (_: Exception) {
                isBufferingAudio = false
                currentPlayingAyah = null
                Toast.makeText(context, "Erreur de lecture audio.", Toast.LENGTH_SHORT).show()
            }
        }.onFailure {
            isBufferingAudio = false
            currentPlayingAyah = null
            Toast.makeText(
                context,
                "Impossible de charger la voix. Vérifiez votre connexion internet.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Header Bar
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
                    currentPlayingAyah = null
                    onBack()
                }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                }
                Column {
                    Text(
                        text = "${surah.number}. ${surah.nameFr}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${surah.nameAr} • ${surah.ayahCount} versets",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { showReciterDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Récitateur",
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = selectedReciter.nameFr.substringAfterLast(" "),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(onClick = {
                    onSaveBookmark()
                    Toast.makeText(context, "Marque-page enregistré", Toast.LENGTH_SHORT).show()
                }) {
                    Icon(
                        imageVector = Icons.Default.Bookmark,
                        contentDescription = "Sauvegarder marque-page",
                        tint = GoldAccent
                    )
                }
            }
        }

        // Reading & Tafsir Controls Bar
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                FilterChip(
                    selected = showInlineTafsir,
                    onClick = { showInlineTafsir = !showInlineTafsir },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(if (showInlineTafsir) "Tafsir : Affiché" else "Tafsir : Masqué") }
                )
            }
            item {
                FilterChip(
                    selected = false,
                    onClick = { showTafsirSourceDialog = true },
                    label = { Text(selectedTafsirSource.nameAr) }
                )
            }
            item {
                FilterChip(
                    selected = showFrench,
                    onClick = { showFrench = !showFrench },
                    label = { Text(if (showFrench) "FR" else "Arabe seul") }
                )
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { if (arabicFontSize > 18f) arabicFontSize -= 2f }) {
                        Text("A-", fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { if (arabicFontSize < 38f) arabicFontSize += 2f }) {
                        Text("A+", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Main Quran Content
        Box(modifier = Modifier.weight(1f)) {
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
                        state = listState,
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (hasBismillahHeader) {
                            item {
                                val isBismillahPlaying = currentPlayingAyah == 0
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            currentPlayingAyah = 0
                                            playbackTrigger += 1
                                        },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isBismillahPlaying)
                                            MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surface
                                    )
                                ) {
                                    Text(
                                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp),
                                        textAlign = TextAlign.Center,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        items(ayahs) { ayah ->
                            val isCurrent = currentPlayingAyah == ayah.numberInSurah
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        currentPlayingAyah = ayah.numberInSurah
                                        playbackTrigger += 1
                                    },
                                shape = RoundedCornerShape(14.dp),
                                border = if (isCurrent) BorderStroke(2.dp, EmeraldPrimary) else null,
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isCurrent)
                                        MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    // Top Row: Verse Badge + Tafsir Button + Audio Icon
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    if (isCurrent) EmeraldPrimary
                                                    else MaterialTheme.colorScheme.surfaceVariant
                                                )
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "${surah.number}:${ayah.numberInSurah}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isCurrent) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(GoldSoft)
                                                    .clickable { selectedAyahForTafsirDialog = ayah }
                                                    .padding(horizontal = 10.dp, vertical = 3.dp)
                                            ) {
                                                Text(
                                                    text = "التفسير • Tafsir",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF5A3E00)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = "Écouter ce verset",
                                                modifier = Modifier.size(18.dp),
                                                tint = if (isCurrent) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Arabic Verse
                                    Text(
                                        text = "${ayah.textAr} ﴿${ayah.numberInSurah}﴾",
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.End,
                                        fontSize = arabicFontSize.sp,
                                        lineHeight = (arabicFontSize * 1.65f).sp,
                                        fontWeight = FontWeight.Medium
                                    )

                                    // French Translation
                                    if (showFrench) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "${ayah.numberInSurah}. ${ayah.textFr}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    // Inline Tafsir Block
                                    if (showInlineTafsir && (ayah.tafsirAr.isNotEmpty() || ayah.tafsirFr.isNotEmpty())) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                                .padding(10.dp)
                                        ) {
                                            Column {
                                                Text(
                                                    text = "التفسير (${selectedTafsirSource.nameAr})",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = GoldAccent
                                                )
                                                if (ayah.tafsirAr.isNotEmpty()) {
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(
                                                        text = ayah.tafsirAr,
                                                        modifier = Modifier.fillMaxWidth(),
                                                        textAlign = TextAlign.End,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        lineHeight = 24.sp
                                                    )
                                                }
                                                if (ayah.tafsirFr.isNotEmpty()) {
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Text(
                                                        text = ayah.tafsirFr,
                                                        style = MaterialTheme.typography.bodySmall,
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
            }
        }

        // Bottom Voice Player Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shadowElevation = 8.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedReciter.nameFr,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = when {
                            isBufferingAudio -> "Chargement de la voix..."
                            currentPlayingAyah == 0 -> "Bismillah"
                            currentPlayingAyah != null -> "Verset $currentPlayingAyah / ${surah.ayahCount}"
                            else -> "Appuyez sur ▶ ou sur un verset"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { repeatAyah = !repeatAyah }) {
                        Icon(
                            imageVector = Icons.Default.Repeat,
                            contentDescription = "Répéter le verset",
                            tint = if (repeatAyah) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }

                    IconButton(
                        enabled = (currentPlayingAyah ?: 1) > 1,
                        onClick = {
                            val cur = currentPlayingAyah ?: 1
                            if (cur > 1) {
                                currentPlayingAyah = cur - 1
                                playbackTrigger += 1
                            }
                        }
                    ) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = "Verset précédent")
                    }

                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(EmeraldPrimary)
                            .clickable {
                                if (isBufferingAudio) return@clickable
                                if (currentPlayingAyah == null) {
                                    currentPlayingAyah = if (hasBismillahHeader) 0 else 1
                                    playbackTrigger += 1
                                } else if (isPaused) {
                                    try {
                                        mediaPlayer.start()
                                        isPaused = false
                                    } catch (_: Exception) {
                                        playbackTrigger += 1
                                    }
                                } else {
                                    try {
                                        if (mediaPlayer.isPlaying) {
                                            mediaPlayer.pause()
                                            isPaused = true
                                        }
                                    } catch (_: Exception) {
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isBufferingAudio) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = if (currentPlayingAyah != null && !isPaused) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Lecture / Pause",
                                tint = Color.White
                            )
                        }
                    }

                    IconButton(
                        enabled = (currentPlayingAyah ?: 0) < surah.ayahCount,
                        onClick = {
                            val cur = currentPlayingAyah ?: 0
                            if (cur < surah.ayahCount) {
                                currentPlayingAyah = cur + 1
                                playbackTrigger += 1
                            }
                        }
                    ) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Verset suivant")
                    }

                    if (currentPlayingAyah != null) {
                        IconButton(onClick = { currentPlayingAyah = null }) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = "Arrêter",
                                tint = Color(0xFFD32F2F)
                            )
                        }
                    }
                }
            }
        }
    }

    // Detailed Tafsir Modal Dialog for a specific Ayah
    selectedAyahForTafsirDialog?.let { ayah ->
        AlertDialog(
            onDismissRequest = { selectedAyahForTafsirDialog = null },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tafsir • ${surah.nameFr} (${surah.number}:${ayah.numberInSurah})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = {
                      val shareBody = buildString {
                            append("${surah.nameFr} (${surah.number}:${ayah.numberInSurah})\n\n")
                            append("${ayah.textAr}\n\n")
                            append("${ayah.textFr}\n\n")
                            if (ayah.tafsirAr.isNotEmpty()) {
                                append("التفسير (${selectedTafsirSource.nameAr}) :\n${ayah.tafsirAr}\n\n")
                            }
                            if (ayah.tafsirFr.isNotEmpty()) {
                                append("Explication :\n${ayah.tafsirFr}")
                            }
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            putExtra(Intent.EXTRA_TEXT, shareBody)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(intent, "Partager le Tafsir"))
                    }) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Partager le Tafsir",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .height(380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = ayah.textAr,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End,
                        fontSize = 22.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = ayah.textFr,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider()
                    Text(
                        text = "التفسير — ${selectedTafsirSource.nameAr}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )
                    if (ayah.tafsirAr.isNotEmpty()) {
                        Text(
                            text = ayah.tafsirAr,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.End,
                            fontSize = 18.sp,
                            lineHeight = 30.sp
                        )
                    } else {
                        Text(
                            text = "Connectez-vous à internet une première fois pour télécharger le Tafsir complet de cette sourate.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (ayah.tafsirFr.isNotEmpty()) {
                        HorizontalDivider()
                        Text(
                            text = "Explication en français :",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = ayah.tafsirFr,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedAyahForTafsirDialog = null }) {
                    Text("Fermer")
                }
            }
        )
    }

    // Tafsir Source Selection Dialog
    if (showTafsirSourceDialog) {
        AlertDialog(
            onDismissRequest = { showTafsirSourceDialog = false },
            title = { Text("Choisir le livre de Tafsir") },
            text = {
                Column {
                    TAFSIR_SOURCES.forEach { source ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedTafsirSource = source
                                    prefs.edit().putString("quran_tafsir_id", source.id).apply()
                                    showTafsirSourceDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = source.id == selectedTafsirSource.id,
                                onClick = {
                                    selectedTafsirSource = source
                                    prefs.edit().putString("quran_tafsir_id", source.id).apply()
                                    showTafsirSourceDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(source.nameFr, fontWeight = FontWeight.SemiBold)
                                Text(
                                    source.nameAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTafsirSourceDialog = false }) {
                    Text("Fermer")
                }
            }
        )
    }

    // Reciter Selection Dialog
    if (showReciterDialog) {
        AlertDialog(
            onDismissRequest = { showReciterDialog = false },
            title = { Text("Choisir un récitateur (القارئ)") },
            text = {
                Column {
                    QURAN_RECITERS.forEach { reciter ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedReciter = reciter
                                    prefs.edit().putString("quran_reciter_id", reciter.id).apply()
                                    showReciterDialog = false
                                    if (currentPlayingAyah != null) {
                                        playbackTrigger += 1
                                    }
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = reciter.id == selectedReciter.id,
                                onClick = {
                                    selectedReciter = reciter
                                    prefs.edit().putString("quran_reciter_id", reciter.id).apply()
                                    showReciterDialog = false
                                    if (currentPlayingAyah != null) {
                                        playbackTrigger += 1
                                    }
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(reciter.nameFr, fontWeight = FontWeight.SemiBold)
                                Text(
                                    reciter.nameAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showReciterDialog = false }) {
                    Text("Fermer")
                }
            }
        )
    }
}

private suspend fun getOrDownloadAyahAudio(
    context: Context,
    reciter: ReciterOption,
    surahNumber: Int,
    ayahNumber: Int
): Result<File> = withContext(Dispatchers.IO) {
    val surahCode = String.format(Locale.US, "%03d", surahNumber)
    val ayahCode = String.format(Locale.US, "%03d", ayahNumber)
    val audioDir = File(context.filesDir, "quran_audio/${reciter.id}")
    if (!audioDir.exists()) audioDir.mkdirs()

    val targetFile = File(audioDir, "${surahCode}${ayahCode}.mp3")
    if (targetFile.exists() && targetFile.length() > 1000L) {
        return@withContext Result.success(targetFile)
    }

    try {
        val url = URL("https://everyayah.com/data/${reciter.folder}/${surahCode}${ayahCode}.mp3")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 10000
            readTimeout = 15000
            requestMethod = "GET"
        }
        if (conn.responseCode == 200) {
            val tempFile = File(audioDir, "${surahCode}${ayahCode}.tmp")
            conn.inputStream.use { input ->
                tempFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            if (tempFile.length() > 1000L) {
                tempFile.renameTo(targetFile)
                Result.success(targetFile)
            } else {
                tempFile.delete()
                Result.failure(Exception("Fichier audio vide"))
            }
        } else {
            Result.failure(Exception("Erreur HTTP ${conn.responseCode}"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
}
