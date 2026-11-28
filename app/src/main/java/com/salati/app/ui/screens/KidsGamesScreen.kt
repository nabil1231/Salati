package com.salati.app.ui.screens

import android.speech.tts.TextToSpeech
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salati.app.ui.theme.EmeraldDark
import com.salati.app.ui.theme.EmeraldPrimary
import com.salati.app.ui.theme.GoldAccent
import com.salati.app.ui.theme.GoldSoft
import java.util.Locale

private data class KidsQuizQuestion(
    val category: String,
    val questionFr: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationFr: String
)

private data class ArabicLetterItem(
    val letter: String,
    val nameFr: String,
    val wordAr: String,
    val wordFr: String,
    val emoji: String
)

private data class WuduStepItem(
    val stepNumber: Int,
    val titleFr: String,
    val titleAr: String,
    val emoji: String
)

private data class MemoryCardModel(
    val uid: Int,
    val pairId: Int,
    val displayText: String,
    val subText: String,
    val isArabic: Boolean
)

private val KIDS_QUIZ_QUESTIONS = listOf(
    KidsQuizQuestion(
        "Les 5 Piliers",
        "Combien y a-t-il de piliers de l'Islam ?",
        listOf("3 piliers", "5 piliers", "7 piliers", "4 piliers"),
        1,
        "L'Islam repose sur 5 piliers : la Shahada, la Salat (prière), la Zakat (aumône), le Sawm (jeûne de Ramadan) et le Hajj (pèlerinage)."
    ),
    KidsQuizQuestion(
        "La Prière",
        "Combien de prières obligatoires accomplit-on chaque jour ?",
        listOf("5 prières", "3 prières", "6 prières", "4 prières"),
        0,
        "Les cinq prières quotidiennes sont : Fajr, Dhuhr, Asr, Maghrib et Isha."
    ),
    KidsQuizQuestion(
        "La Qibla",
        "Vers quelle ville les musulmans se tournent-ils pour prier ?",
        listOf("Médine", "Jérusalem", "La Mecque", "Le Caire"),
        2,
        "Tous les musulmans du monde se tournent vers la Kaaba située à La Mecque."
    ),
    KidsQuizQuestion(
        "Le Saint Coran",
        "Quelle est la première sourate du Saint Coran ?",
        listOf("Sourate Al-Ikhlas", "Sourate Al-Fatiha", "Sourate An-Nas", "Sourate Al-Falaq"),
        1,
        "Al-Fatiha (« L'Ouverture ») est la première sourate du Coran et on la récite dans chaque unité de prière."
    ),
    KidsQuizQuestion(
        "Les Prophètes",
        "Quel prophète a construit une grande arche sur ordre d'Allah ?",
        listOf("Prophète Musa (عليه السلام)", "Prophète Nuh (عليه السلام)", "Prophète Yusuf (عليه السلام)", "Prophète Dawud (عليه السلام)"),
        1,
        "Le prophète Nuh (Noé) a construit l'arche sur ordre d'Allah pour sauver les croyants du Déluge."
    ),
    KidsQuizQuestion(
        "Bonnes Manières (Adab)",
        "Que dit-on avant de commencer à manger ou boire ?",
        listOf("Al-Hamdulillah", "Bismillah", "SubhanAllah", "Allahu Akbar"),
        1,
        "Le Prophète ﷺ nous a enseigné de dire « Bismillah » (Au nom d'Allah) avant de manger et de manger de la main droite."
    ),
    KidsQuizQuestion(
        "Bonnes Manières (Adab)",
        "Que dit-on lorsque l'on a fini de manger ?",
        listOf("Al-Hamdulillah", "Bismillah", "Astaghfirullah", "In sha Allah"),
        0,
        "On remercie Allah en disant « Al-Hamdulillah » (Louange à Allah) après chaque repas."
    ),
    KidsQuizQuestion(
        "La Sira du Prophète ﷺ",
        "Comment s'appelait la mère du Prophète Muhammad ﷺ ?",
        listOf("Khadija", "Amina", "Fatima", "Hajar"),
        1,
        "La mère du Prophète Muhammad ﷺ s'appelait Amina bint Wahb, et son père s'appelait Abdullah."
    ),
    KidsQuizQuestion(
        "Le Mois Béni",
        "Pendant quel mois les musulmans jeûnent-ils du lever au coucher du soleil ?",
        listOf("Muharram", "Shawwal", "Ramadan", "Rajab"),
        2,
        "Le jeûne du mois de Ramadan est le 4ᵉ pilier de l'Islam, et c'est durant ce mois que le Coran a été révélé."
    ),
    KidsQuizQuestion(
        "Les Prophètes",
        "Quel prophète a été avalé par une grande baleine et a invoqué Allah dans les ténèbres ?",
        listOf("Prophète Yunus (عليه السلام)", "Prophète Sulayman (عليه السلام)", "Prophète Adam (عليه السلام)", "Prophète Salih (عليه السلام)"),
        0,
        "Le prophète Yunus (عليه السلام) a invoqué Allah dans le ventre de la baleine et Allah l'a sauvé."
    ),
    KidsQuizQuestion(
        "Le Saint Coran",
        "Combien y a-t-il de sourates au total dans le Saint Coran ?",
        listOf("99 sourates", "114 sourates", "100 sourates", "120 sourates"),
        1,
        "Le Saint Coran compte exactement 114 sourates, de Al-Fatiha à An-Nas."
    ),
    KidsQuizQuestion(
        "Les Prophètes",
        "Quel prophète pouvait parler aux oiseaux et aux fourmis par la grâce d'Allah ?",
        listOf("Prophète Ibrahim (عليه السلام)", "Prophète Sulayman (عليه السلام)", "Prophète Isa (عليه السلام)", "Prophète Hud (عليه السلام)"),
        1,
        "Allah a enseigné au prophète Sulayman (Salomon) le langage des oiseaux et des animaux."
    )
)

private val ARABIC_ALPHABET_ITEMS = listOf(
    ArabicLetterItem("أ", "Alif", "أسد", "Lion", "🦁"),
    ArabicLetterItem("ب", "Ba", "بيت", "Maison", "🏠"),
    ArabicLetterItem("ت", "Ta", "تمر", "Datte", "🌴"),
    ArabicLetterItem("ث", "Tha", "ثعلب", "Renard", "🦊"),
    ArabicLetterItem("ج", "Jim", "جمل", "Chameau", "🐪"),
    ArabicLetterItem("ح", "Ha", "حمامة", "Colombe", "🕊️"),
    ArabicLetterItem("خ", "Kha", "خروف", "Mouton", "🐑"),
    ArabicLetterItem("د", "Dal", "ديك", "Coq", "🐓"),
    ArabicLetterItem("ذ", "Dhal", "ذهب", "Or", "✨"),
    ArabicLetterItem("ر", "Ra", "رمان", "Grenade", "🍎"),
    ArabicLetterItem("ز", "Zay", "زهرة", "Fleur", "🌸"),
    ArabicLetterItem("س", "Sin", "سمكة", "Poisson", "🐟"),
    ArabicLetterItem("ش", "Shin", "شمس", "Soleil", "☀️"),
    ArabicLetterItem("ص", "Sad", "صلاة", "Prière", "🕌"),
    ArabicLetterItem("ض", "Dad", "ضوء", "Lumière", "💡"),
    ArabicLetterItem("ط", "Ta (emph.)", "طائر", "Oiseau", "🐦"),
    ArabicLetterItem("ظ", "Dha (emph.)", "ظرف", "Enveloppe", "✉️"),
    ArabicLetterItem("ع", "Ayn", "عسل", "Miel", "🍯"),
    ArabicLetterItem("غ", "Ghayn", "غيمة", "Nuage", "☁️"),
    ArabicLetterItem("ف", "Fa", "فيل", "Éléphant", "🐘"),
    ArabicLetterItem("ق", "Qaf", "قمر", "Lune", "🌙"),
    ArabicLetterItem("ك", "Kaf", "كعبة", "Kaaba", "🕋"),
    ArabicLetterItem("ل", "Lam", "ليل", "Nuit", "🌃"),
    ArabicLetterItem("م", "Mim", "مسجد", "Mosquée", "🕌"),
    ArabicLetterItem("ن", "Nun", "نجمة", "Étoile", "⭐"),
    ArabicLetterItem("هـ", "Ha (doux)", "هلال", "Croissant", "🌙"),
    ArabicLetterItem("و", "Waw", "وردة", "Rose", "🌹"),
    ArabicLetterItem("ي", "Ya", "يد", "Main", "✋")
)

private val WUDU_ORDERED_STEPS = listOf(
    WuduStepItem(1, "Avoir l'intention (Niyya) et dire « Bismillah »", "النية والتسمية", "💭"),
    WuduStepItem(2, "Laver les deux mains jusqu'aux poignets (3 fois)", "غسل الكفين ثلاثًا", "🤲"),
    WuduStepItem(3, "Rincer la bouche et inspirer/expirer l'eau du nez (3 fois)", "المضمضة والاستنشاق", "💧"),
    WuduStepItem(4, "Laver entièrement le visage (3 fois)", "غسل الوجه ثلاثًا", "😊"),
    WuduStepItem(5, "Laver les avant-bras jusqu'aux coudes, droit puis gauche (3 fois)", "غسل اليدين إلى المرفقين", "💪"),
    WuduStepItem(6, "Passer les mains mouillées sur la tête et les oreilles (1 fois)", "مسح الرأس والأذنين", "🧖"),
    WuduStepItem(7, "Laver les pieds jusqu'aux chevilles, droit puis gauche (3 fois)", "غسل الرجلين إلى الكعبين", "🦶")
)

@Composable
fun KidsGamesScreen(
    totalStars: Int,
    onAddStars: (Int) -> Unit
) {
    val context = LocalContext.current
    var activeGame by remember { mutableIntStateOf(0) } // 0 = Hub, 1 = Quiz, 2 = Alphabet, 3 = Wudu, 4 = Memory
    var ttsReady by remember { mutableStateOf(false) }

    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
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

    val speakArabic: (String) -> Unit = { textAr ->
        if (ttsReady) {
            val res = tts?.setLanguage(Locale("ar"))
            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(context, "Voix arabe non installée sur l'appareil.", Toast.LENGTH_SHORT).show()
            } else {
                tts?.setSpeechRate(0.85f)
                tts?.speak(textAr, TextToSpeech.QUEUE_FLUSH, null, "kids_ar_tts")
            }
        }
    }

    val speakFrench: (String) -> Unit = { textFr ->
        if (ttsReady) {
            tts?.language = Locale.FRENCH
            tts?.setSpeechRate(0.95f)
            tts?.speak(textFr, TextToSpeech.QUEUE_FLUSH, null, "kids_fr_tts")
        }
    }

    when (activeGame) {
        1 -> KidsQuizGameView(
            totalStars = totalStars,
            onAddStars = onAddStars,
            onSpeakFrench = speakFrench,
            onBack = { activeGame = 0 }
        )
        2 -> KidsAlphabetGameView(
            totalStars = totalStars,
            onAddStars = onAddStars,
            onSpeakArabic = speakArabic,
            onBack = { activeGame = 0 }
        )
        3 -> KidsWuduGameView(
            totalStars = totalStars,
            onAddStars = onAddStars,
            onSpeakFrench = speakFrench,
            onBack = { activeGame = 0 }
        )
        4 -> KidsMemoryGameView(
            totalStars = totalStars,
            onAddStars = onAddStars,
            onBack = { activeGame = 0 }
        )
        else -> KidsHubView(
            totalStars = totalStars,
            onSelectGame = { activeGame = it }
        )
    }
}

@Composable
private fun KidsHubView(
    totalStars: Int,
    onSelectGame: (Int) -> Unit
) {
    val levelTitle = when {
        totalStars >= 300 -> "🏆 Champion du Coran & de la Sunna"
        totalStars >= 150 -> "🌟 Étoile Brillante de l'Islam"
        totalStars >= 50 -> "🚀 Petit Explorateur"
        else -> "🌱 Débutant Curieux"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Banner with Star Counter
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(EmeraldDark, EmeraldPrimary)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "ألعاب إسلامية للأطفال",
                            color = GoldAccent,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Jeux Éducatifs Islamiques",
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White.copy(alpha = 0.16f))
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Étoiles",
                                tint = GoldAccent,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "$totalStars Étoiles gagnées",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = levelTitle,
                            color = GoldSoft,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Game 1: Quiz Islamique
        item {
            KidsGameMenuCard(
                titleFr = "1. Quiz Islamique Juniors",
                titleAr = "اختبر معلوماتك الإسلامية",
                description = "Réponds aux questions sur les 5 piliers, les prophètes et les bonnes manières (+10 ⭐ par bonne réponse).",
                rewardBadge = "+10 ⭐ / question",
                icon = Icons.Default.Quiz,
                accentColor = EmeraldPrimary,
                onClick = { onSelectGame(1) }
            )
        }

        // Game 2: Alphabet Arabe
        item {
            KidsGameMenuCard(
                titleFr = "2. Alphabet Arabe & Lettres du Coran",
                titleAr = "حروف الهجاء العربية",
                description = "Écoute la prononciation des 28 lettres arabes et retrouve la bonne lettre pour chaque mot (+10 ⭐).",
                rewardBadge = "+10 ⭐ / lettre",
                icon = Icons.Default.School,
                accentColor = Color(0xFF1565C0),
                onClick = { onSelectGame(2) }
            )
        }

        // Game 3: Défi des Ablutions (Wudu)
        item {
            KidsGameMenuCard(
                titleFr = "3. Le Défi des Ablutions (Wudu)",
                titleAr = "ترتيب خطوات الوضوء",
                description = "Remets dans le bon ordre les 7 étapes des ablutions avant la prière (+30 ⭐).",
                rewardBadge = "+30 ⭐ / défi",
                icon = Icons.Default.WaterDrop,
                accentColor = Color(0xFF00838F),
                onClick = { onSelectGame(3) }
            )
        }

        // Game 4: Memory des Piliers & Bonnes Actions
        item {
            KidsGameMenuCard(
                titleFr = "4. Memory des Bonnes Actions",
                titleAr = "لعبة الذاكرة الإسلامية",
                description = "Retourne les cartes et associe chaque mot arabe à sa signification en français (+25 ⭐).",
                rewardBadge = "+25 ⭐ / partie",
                icon = Icons.Default.Extension,
                accentColor = GoldAccent,
                onClick = { onSelectGame(4) }
            )
        }
    }
}

@Composable
private fun KidsGameMenuCard(
    titleFr: String,
    titleAr: String,
    description: String,
    rewardBadge: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleFr,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = titleAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = GoldAccent,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(GoldSoft)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = rewardBadge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF5A3E00)
                    )
                }
            }
        }
    }
}

// =========================================================================
// GAME 1: KIDS ISLAMIC QUIZ
// =========================================================================
@Composable
private fun KidsQuizGameView(
    totalStars: Int,
    onAddStars: (Int) -> Unit,
    onSpeakFrench: (String) -> Unit,
    onBack: () -> Unit
) {
    val questions = remember { KIDS_QUIZ_QUESTIONS.shuffled() }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var sessionScore by remember { mutableIntStateOf(0) }

    val currentQ = questions[currentIndex]
    val isFinished = currentIndex >= questions.size - 1 && selectedOption != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        GameTopBar(title = "Quiz Islamique Juniors", stars = totalStars, onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Question ${currentIndex + 1} / ${questions.size}",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Score partie : $sessionScore ⭐",
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent
                )
            }

            LinearProgressIndicator(
                progress = { (currentIndex + 1).toFloat() / questions.size.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = currentQ.category,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { onSpeakFrench(currentQ.questionFr) }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Lire la question",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = currentQ.questionFr,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            currentQ.options.forEachIndexed { idx, optionText ->
                val isAnswered = selectedOption != null
                val isCorrect = idx == currentQ.correctIndex
                val isSelected = idx == selectedOption

                val bgColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.surface
                    isCorrect -> Color(0xFFD5F5E3)
                    isSelected -> Color(0xFFFADBD8)
                    else -> MaterialTheme.colorScheme.surface
                }
                val borderColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    isCorrect -> EmeraldPrimary
                    isSelected -> Color(0xFFD32F2F)
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isAnswered) {
                            selectedOption = idx
                            if (idx == currentQ.correctIndex) {
                                sessionScore += 10
                                onAddStars(10)
                            }
                        },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(2.dp, borderColor),
                    colors = CardDefaults.cardColors(containerColor = bgColor)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isAnswered && (isCorrect || isSelected)) Color(0xFF14211D)
                            else MaterialTheme.colorScheme.onSurface
                        )
                        if (isAnswered && isCorrect) {
                            Text("✅ +10 ⭐", fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                        } else if (isAnswered && isSelected) {
                            Text("❌", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (selectedOption != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (selectedOption == currentQ.correctIndex) "Masha'Allah ! Bonne réponse !" else "À retenir :",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currentQ.explanationFr,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Button(
                    onClick = {
                        if (!isFinished) {
                            currentIndex += 1
                            selectedOption = null
                        } else {
                            onBack()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text(
                        text = if (!isFinished) "Question suivante →" else "Terminer et voir mes étoiles ⭐",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// =========================================================================
// GAME 2: ARABIC ALPHABET EXPLORER & LETTER RECOGNITION GAME
// =========================================================================
@Composable
private fun KidsAlphabetGameView(
    totalStars: Int,
    onAddStars: (Int) -> Unit,
    onSpeakArabic: (String) -> Unit,
    onBack: () -> Unit
) {
    var targetItem by remember { mutableStateOf(ARABIC_ALPHABET_ITEMS.random()) }
    var choices by remember(targetItem) {
        val distractors = ARABIC_ALPHABET_ITEMS.filter { it.letter != targetItem.letter }.shuffled().take(3)
        mutableStateOf((distractors + targetItem).shuffled())
    }
    var answeredCorrectly by remember(targetItem) { mutableStateOf(false) }
    var wrongSelection by remember(targetItem) { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        GameTopBar(title = "Alphabet Arabe (حروف الهجاء)", stars = totalStars, onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Interactive Alphabet Soundboard Strip
            Text(
                text = "Appuie sur une lettre pour l'écouter :",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ARABIC_ALPHABET_ITEMS) { item ->
                    Card(
                        modifier = Modifier
                            .size(58.dp)
                            .clickable { onSpeakArabic("${item.letter} ... ${item.wordAr}") },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = item.letter,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = item.nameFr,
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Challenge Card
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
                    Text(
                        text = "Par quelle lettre commence ce mot ?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = targetItem.emoji, fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = targetItem.wordAr,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${targetItem.wordFr} (Lettre : ${targetItem.nameFr})",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = { onSpeakArabic(targetItem.wordAr) }) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Écouter le mot")
                    }
                }
            }

            // 2x2 Grid of Letter Options
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                choices.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { option ->
                            val isCorrect = option.letter == targetItem.letter
                            val isWrong = wrongSelection == option.letter

                            val cardBg = when {
                                answeredCorrectly && isCorrect -> Color(0xFFD5F5E3)
                                isWrong -> Color(0xFFFADBD8)
                                else -> MaterialTheme.colorScheme.surface
                            }

                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(92.dp)
                                    .clickable(enabled = !answeredCorrectly) {
                                        onSpeakArabic(option.letter)
                                        if (isCorrect) {
                                            answeredCorrectly = true
                                            wrongSelection = null
                                            onAddStars(10)
                                        } else {
                                            wrongSelection = option.letter
                                        }
                                    },
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    2.dp,
                                    if (answeredCorrectly && isCorrect) EmeraldPrimary
                                    else if (isWrong) Color(0xFFD32F2F)
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                ),
                                colors = CardDefaults.cardColors(containerColor = cardBg)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = option.letter,
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (answeredCorrectly && isCorrect) EmeraldDark else MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = option.nameFr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (answeredCorrectly) {
                Button(
                    onClick = {
                        targetItem = ARABIC_ALPHABET_ITEMS.filter { it.letter != targetItem.letter }.random()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Bravo +10 ⭐ ! Lettre suivante →", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// =========================================================================
// GAME 3: WUDU STEPS ORDERING PUZZLE
// =========================================================================
@Composable
private fun KidsWuduGameView(
    totalStars: Int,
    onAddStars: (Int) -> Unit,
    onSpeakFrench: (String) -> Unit,
    onBack: () -> Unit
) {
    var shuffledSteps by remember { mutableStateOf(WUDU_ORDERED_STEPS.shuffled()) }
    var completedCount by remember { mutableIntStateOf(0) }
    var feedbackMsg by remember { mutableStateOf("Appuie sur la 1ʳᵉ étape des ablutions !") }
    var isErrorFeedback by remember { mutableStateOf(false) }

    val isCompleted = completedCount == WUDU_ORDERED_STEPS.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        GameTopBar(title = "Les Étapes du Wudu (الوضوء)", stars = totalStars, onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isErrorFeedback) Color(0xFFFADBD8)
                    else MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = feedbackMsg,
                        fontWeight = FontWeight.Bold,
                        color = if (isErrorFeedback) Color(0xFF922B21) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "$completedCount / ${WUDU_ORDERED_STEPS.size}",
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )
                }
            }

            // Completed steps in order
            WUDU_ORDERED_STEPS.take(completedCount).forEach { doneStep ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFD5F5E3))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${doneStep.stepNumber}. ${doneStep.emoji} ${doneStep.titleFr}",
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF14211D)
                        )
                    }
                }
            }

            if (!isCompleted) {
                Text(
                    text = "Choisis l'étape suivante :",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )

                val remaining = shuffledSteps.filter { it.stepNumber > completedCount }
                remaining.forEach { candidate ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (candidate.stepNumber == completedCount + 1) {
                                    completedCount += 1
                                    isErrorFeedback = false
                                    onSpeakFrench(candidate.titleFr)
                                    if (completedCount == WUDU_ORDERED_STEPS.size) {
                                        feedbackMsg = "Masha'Allah ! Tu connais toutes les étapes du Wudu (+30 ⭐) !"
                                        onAddStars(30)
                                    } else {
                                        feedbackMsg = "Excellent ! Quelle est l'étape n°${completedCount + 1} ?"
                                    }
                                } else {
                                    isErrorFeedback = true
                                    feedbackMsg = "Pas encore ! Réfléchis à l'étape n°${completedCount + 1}."
                                }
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(text = candidate.emoji, fontSize = 24.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = candidate.titleFr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Text(
                                text = candidate.titleAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                Button(
                    onClick = {
                        completedCount = 0
                        shuffledSteps = WUDU_ORDERED_STEPS.shuffled()
                        isErrorFeedback = false
                        feedbackMsg = "Appuie sur la 1ʳᵉ étape des ablutions !"
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Rejouer le défi Wudu", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// =========================================================================
// GAME 4: ISLAMIC MEMORY MATCHING GAME
// =========================================================================
@Composable
private fun KidsMemoryGameView(
    totalStars: Int,
    onAddStars: (Int) -> Unit,
    onBack: () -> Unit
) {
    fun buildDeck(): List<MemoryCardModel> {
        val pairs = listOf(
            Triple(1, "🕌 الصلاة", "La Prière"),
            Triple(2, "🕋 الكعبة", "La Kaaba"),
            Triple(3, "🌙 رمضان", "Le Ramadan"),
            Triple(4, "📖 القرآن", "Le Coran"),
            Triple(5, "🤝 الزكاة", "L'Aumône"),
            Triple(6, "❤️ بر الوالدين", "Parents")
        )
        val raw = mutableListOf<MemoryCardModel>()
        var uidCounter = 1
        for ((pid, ar, fr) in pairs) {
            raw.add(MemoryCardModel(uidCounter++, pid, ar, "Arabe", true))
            raw.add(MemoryCardModel(uidCounter++, pid, fr, "Français", false))
        }
        return raw.shuffled()
    }

    var deck by remember { mutableStateOf(buildDeck()) }
    var flippedUids by remember { mutableStateOf<List<Int>>(emptyList()) }
    var matchedPairIds by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var movesCount by remember { mutableIntStateOf(0) }
    var rewardClaimed by remember { mutableStateOf(false) }

    val allMatched = matchedPairIds.size == 6

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        GameTopBar(title = "Memory des Bonnes Actions", stars = totalStars, onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Paires trouvées : ${matchedPairIds.size} / 6",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Coups : $movesCount",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 3 columns x 4 rows grid
            deck.chunked(3).forEach { rowCards ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowCards.forEach { card ->
                        val isMatched = matchedPairIds.contains(card.pairId)
                        val isFlipped = flippedUids.contains(card.uid) || isMatched

                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.95f)
                                .clickable(enabled = !isFlipped && flippedUids.size < 2) {
                                    val nextFlipped = flippedUids + card.uid
                                    flippedUids = nextFlipped
                                    if (nextFlipped.size == 2) {
                                        movesCount += 1
                                        val first = deck.first { it.uid == nextFlipped[0] }
                                        val second = deck.first { it.uid == nextFlipped[1] }
                                        if (first.pairId == second.pairId) {
                                            val updatedMatches = matchedPairIds + first.pairId
                                            matchedPairIds = updatedMatches
                                            flippedUids = emptyList()
                                            if (updatedMatches.size == 6 && !rewardClaimed) {
                                                rewardClaimed = true
                                                onAddStars(25)
                                            }
                                        }
                                    }
                                },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = when {
                                    isMatched -> Color(0xFFD5F5E3)
                                    isFlipped -> MaterialTheme.colorScheme.surface
                                    else -> EmeraldPrimary
                                }
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isFlipped) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = card.displayText,
                                            fontSize = if (card.isArabic) 16.sp else 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            color = if (isMatched) EmeraldDark else MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = card.subText,
                                            fontSize = 10.sp,
                                            color = GoldAccent
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "☪️",
                                        fontSize = 28.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (flippedUids.size == 2) {
                OutlinedButton(
                    onClick = { flippedUids = emptyList() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Retourner les 2 cartes différentes")
                }
            }

            if (allMatched) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🎉 Masha'Allah ! Toutes les paires trouvées (+25 ⭐) !",
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                deck = buildDeck()
                                flippedUids = emptyList()
                                matchedPairIds = emptySet()
                                movesCount = 0
                                rewardClaimed = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                        ) {
                            Text("Rejouer une partie")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameTopBar(
    title: String,
    stars: Int,
    onBack: () -> Unit
) {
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
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(GoldSoft)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = "$stars ⭐",
                fontWeight = FontWeight.Bold,
                color = Color(0xFF5A3E00)
            )
        }
    }
}
