package com.salati.app.data

import android.content.Context
import com.salati.app.model.AyahItem
import com.salati.app.model.CityOption
import com.salati.app.model.DhikrItem
import com.salati.app.model.HadithItem
import com.salati.app.model.ProphetStoryItem
import com.salati.app.model.QuranStoryItem
import com.salati.app.model.SurahInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object IslamicDataRepository {

    val CITIES = listOf(
        CityOption("Casablanca", "Maroc", 33.5731, -7.5898, "HABOUS"),
        CityOption("Rabat", "Maroc", 34.0209, -6.8416, "HABOUS"),
        CityOption("Marrakech", "Maroc", 31.6295, -7.9811, "HABOUS"),
        CityOption("Fès", "Maroc", 34.0181, -5.0078, "HABOUS"),
        CityOption("Tanger", "Maroc", 35.7595, -5.8340, "HABOUS"),
        CityOption("Agadir", "Maroc", 30.4278, -9.5981, "HABOUS"),
        CityOption("Oujda", "Maroc", 34.6814, -1.9086, "HABOUS"),
        CityOption("La Mecque", "Arabie Saoudite", 21.4225, 39.8262, "UMM_AL_QURA"),
        CityOption("Médine", "Arabie Saoudite", 24.4672, 39.6024, "UMM_AL_QURA"),
        CityOption("Le Caire", "Égypte", 30.0444, 31.2357, "EGYPTIAN"),
        CityOption("Alger", "Algérie", 36.7538, 3.0588, "MWL"),
        CityOption("Tunis", "Tunisie", 36.8065, 10.1815, "MWL"),
        CityOption("Dakar", "Sénégal", 14.7167, -17.4677, "MWL"),
        CityOption("Paris", "France", 48.8566, 2.3522, "UOIF"),
        CityOption("Lyon", "France", 45.7640, 4.8357, "UOIF"),
        CityOption("Marseille", "France", 43.2965, 5.3698, "UOIF"),
        CityOption("Bruxelles", "Belgique", 50.8503, 4.3517, "MWL"),
        CityOption("Montréal", "Canada", 45.5017, -73.5673, "ISNA")
    )

    val ALL_SURAHS = listOf(
        SurahInfo(1, "الفاتحة", "Al-Fatiha", "L'Ouverture", 7, "Mecquoise"),
        SurahInfo(2, "البقرة", "Al-Baqara", "La Vache", 286, "Médinoise"),
        SurahInfo(3, "آل عمران", "Al-Imran", "La Famille d'Imran", 200, "Médinoise"),
        SurahInfo(4, "النساء", "An-Nisa", "Les Femmes", 176, "Médinoise"),
        SurahInfo(5, "المائدة", "Al-Ma'ida", "La Table Servie", 120, "Médinoise"),
        SurahInfo(6, "الأنعام", "Al-An'am", "Les Bestiaux", 165, "Mecquoise"),
        SurahInfo(7, "الأعراف", "Al-A'raf", "Les Murailles", 206, "Mecquoise"),
        SurahInfo(8, "الأنفال", "Al-Anfal", "Le Butin", 75, "Médinoise"),
        SurahInfo(9, "التوبة", "At-Tawba", "Le Repentir", 129, "Médinoise"),
        SurahInfo(10, "يونس", "Yunus", "Jonas", 109, "Mecquoise"),
        SurahInfo(11, "هود", "Hud", "Houd", 123, "Mecquoise"),
        SurahInfo(12, "يوسف", "Yusuf", "Joseph", 111, "Mecquoise"),
        SurahInfo(13, "الرعد", "Ar-Ra'd", "Le Tonnerre", 43, "Médinoise"),
        SurahInfo(14, "إبراهيم", "Ibrahim", "Abraham", 52, "Mecquoise"),
        SurahInfo(15, "الحجر", "Al-Hijr", "Al-Hijr", 99, "Mecquoise"),
        SurahInfo(16, "النحل", "An-Nahl", "Les Abeilles", 128, "Mecquoise"),
        SurahInfo(17, "الإسراء", "Al-Isra", "Le Voyage Nocturne", 111, "Mecquoise"),
        SurahInfo(18, "الكهف", "Al-Kahf", "La Caverne", 110, "Mecquoise"),
        SurahInfo(19, "مريم", "Maryam", "Marie", 98, "Mecquoise"),
        SurahInfo(20, "طه", "Ta-Ha", "Ta-Ha", 135, "Mecquoise"),
        SurahInfo(21, "الأنبياء", "Al-Anbiya", "Les Prophètes", 112, "Mecquoise"),
        SurahInfo(22, "الحج", "Al-Hajj", "Le Pèlerinage", 78, "Médinoise"),
        SurahInfo(23, "المؤمنون", "Al-Mu'minun", "Les Croyants", 118, "Mecquoise"),
        SurahInfo(24, "النور", "An-Nur", "La Lumière", 64, "Médinoise"),
        SurahInfo(25, "الفرقان", "Al-Furqan", "Le Discernement", 77, "Mecquoise"),
        SurahInfo(26, "الشعراء", "Ash-Shu'ara", "Les Poètes", 227, "Mecquoise"),
        SurahInfo(27, "النمل", "An-Naml", "Les Fourmis", 93, "Mecquoise"),
        SurahInfo(28, "القصص", "Al-Qasas", "Le Récit", 88, "Mecquoise"),
        SurahInfo(29, "العنكبوت", "Al-Ankabut", "L'Araignée", 69, "Mecquoise"),
        SurahInfo(30, "الروم", "Ar-Rum", "Les Romains", 60, "Mecquoise"),
        SurahInfo(31, "لقمان", "Luqman", "Luqman", 34, "Mecquoise"),
        SurahInfo(32, "السجدة", "As-Sajda", "La Prosternation", 30, "Mecquoise"),
        SurahInfo(33, "الأحزاب", "Al-Ahzab", "Les Coalisés", 73, "Médinoise"),
        SurahInfo(34, "سبأ", "Saba", "Saba", 54, "Mecquoise"),
        SurahInfo(35, "فاطر", "Fatir", "Le Créateur", 45, "Mecquoise"),
        SurahInfo(36, "يس", "Ya-Sin", "Ya-Sin", 83, "Mecquoise"),
        SurahInfo(37, "الصافات", "As-Saffat", "Les Rangés", 182, "Mecquoise"),
        SurahInfo(38, "ص", "Sad", "Sad", 88, "Mecquoise"),
        SurahInfo(39, "الزمر", "Az-Zumar", "Les Groupes", 75, "Mecquoise"),
        SurahInfo(40, "غافر", "Ghafir", "Le Pardonneur", 85, "Mecquoise"),
        SurahInfo(41, "فصلت", "Fussilat", "Les Versets Détaillés", 54, "Mecquoise"),
        SurahInfo(42, "الشورى", "Ash-Shura", "La Consultation", 53, "Mecquoise"),
        SurahInfo(43, "الزخرف", "Az-Zukhruf", "L'Ornement", 89, "Mecquoise"),
        SurahInfo(44, "الدخان", "Ad-Dukhan", "La Fumée", 59, "Mecquoise"),
        SurahInfo(45, "الجاثية", "Al-Jathiya", "L'Agenouillée", 37, "Mecquoise"),
        SurahInfo(46, "الأحقاف", "Al-Ahqaf", "Al-Ahqaf", 35, "Mecquoise"),
        SurahInfo(47, "محمد", "Muhammad", "Muhammad", 38, "Médinoise"),
        SurahInfo(48, "الفتح", "Al-Fath", "La Victoire Éclatante", 29, "Médinoise"),
        SurahInfo(49, "الحجرات", "Al-Hujurat", "Les Appartements", 18, "Médinoise"),
        SurahInfo(50, "ق", "Qaf", "Qaf", 45, "Mecquoise"),
        SurahInfo(51, "الذاريات", "Adh-Dhariyat", "Qui Éparpillent", 60, "Mecquoise"),
        SurahInfo(52, "الطور", "At-Tur", "Le Mont", 49, "Mecquoise"),
        SurahInfo(53, "النجم", "An-Najm", "L'Étoile", 62, "Mecquoise"),
        SurahInfo(54, "القمر", "Al-Qamar", "La Lune", 55, "Mecquoise"),
        SurahInfo(55, "الرحمن", "Ar-Rahman", "Le Tout Miséricordieux", 78, "Médinoise"),
        SurahInfo(56, "الواقعة", "Al-Waqi'a", "L'Événement", 96, "Mecquoise"),
        SurahInfo(57, "الحديد", "Al-Hadid", "Le Fer", 29, "Médinoise"),
        SurahInfo(58, "المجادلة", "Al-Mujadila", "La Discussion", 22, "Médinoise"),
        SurahInfo(59, "الحشر", "Al-Hashr", "L'Exode", 24, "Médinoise"),
        SurahInfo(60, "الممتحنة", "Al-Mumtahina", "L'Éprouvée", 13, "Médinoise"),
        SurahInfo(61, "الصف", "As-Saff", "Le Rang", 14, "Médinoise"),
        SurahInfo(62, "الجمعة", "Al-Jumu'a", "Le Vendredi", 11, "Médinoise"),
        SurahInfo(63, "المنافقون", "Al-Munafiqun", "Les Hypocrites", 11, "Médinoise"),
        SurahInfo(64, "التغابن", "At-Taghabun", "La Grande Perte", 18, "Médinoise"),
        SurahInfo(65, "الطلاق", "At-Talaq", "Le Divorce", 12, "Médinoise"),
        SurahInfo(66, "التحريم", "At-Tahrim", "L'Interdiction", 12, "Médinoise"),
        SurahInfo(67, "الملك", "Al-Mulk", "La Royauté", 30, "Mecquoise"),
        SurahInfo(68, "القلم", "Al-Qalam", "La Plume", 52, "Mecquoise"),
        SurahInfo(69, "الحاقة", "Al-Haqqa", "Celle Qui Montre la Vérité", 52, "Mecquoise"),
        SurahInfo(70, "المعارج", "Al-Ma'arij", "Les Voies d'Ascension", 44, "Mecquoise"),
        SurahInfo(71, "نوح", "Nuh", "Noé", 28, "Mecquoise"),
        SurahInfo(72, "الجن", "Al-Jinn", "Les Djinns", 28, "Mecquoise"),
        SurahInfo(73, "المزمل", "Al-Muzzammil", "L'Enveloppé", 20, "Mecquoise"),
        SurahInfo(74, "المدثر", "Al-Muddaththir", "Le Revêtu d'un Manteau", 56, "Mecquoise"),
        SurahInfo(75, "القيامة", "Al-Qiyama", "La Résurrection", 40, "Mecquoise"),
        SurahInfo(76, "الإنسان", "Al-Insan", "L'Homme", 31, "Médinoise"),
        SurahInfo(77, "المرسلات", "Al-Mursalat", "Les Envoyés", 50, "Mecquoise"),
        SurahInfo(78, "النبأ", "An-Naba", "La Nouvelle", 40, "Mecquoise"),
        SurahInfo(79, "النازعات", "An-Nazi'at", "Les Anges Qui Arrachent", 46, "Mecquoise"),
        SurahInfo(80, "عبس", "Abasa", "Il S'est Renfrogné", 42, "Mecquoise"),
        SurahInfo(81, "التكوير", "At-Takwir", "L'Obscurcissement", 29, "Mecquoise"),
        SurahInfo(82, "الانفطار", "Al-Infitar", "La Rupture", 19, "Mecquoise"),
        SurahInfo(83, "المطففين", "Al-Mutaffifin", "Les Fraudeurs", 36, "Mecquoise"),
        SurahInfo(84, "الانشقاق", "Al-Inshiqaq", "La Déchirure", 25, "Mecquoise"),
        SurahInfo(85, "البروج", "Al-Buruj", "Les Constellations", 22, "Mecquoise"),
        SurahInfo(86, "الطارق", "At-Tariq", "L'Astre Nocturne", 17, "Mecquoise"),
        SurahInfo(87, "الأعلى", "Al-A'la", "Le Très-Haut", 19, "Mecquoise"),
        SurahInfo(88, "الغاشية", "Al-Ghashiya", "L'Enveloppante", 26, "Mecquoise"),
        SurahInfo(89, "الفجر", "Al-Fajr", "L'Aube", 30, "Mecquoise"),
        SurahInfo(90, "البلد", "Al-Balad", "La Cité", 20, "Mecquoise"),
        SurahInfo(91, "الشمس", "Ash-Shams", "Le Soleil", 15, "Mecquoise"),
        SurahInfo(92, "الليل", "Al-Layl", "La Nuit", 21, "Mecquoise"),
        SurahInfo(93, "الضحى", "Ad-Duha", "Le Jour Montant", 11, "Mecquoise"),
        SurahInfo(94, "الشرح", "Ash-Sharh", "L'Ouverture", 8, "Mecquoise"),
        SurahInfo(95, "التين", "At-Tin", "Le Figuier", 8, "Mecquoise"),
        SurahInfo(96, "العلق", "Al-Alaq", "L'Adhérence", 19, "Mecquoise"),
        SurahInfo(97, "القدر", "Al-Qadr", "La Destinée", 5, "Mecquoise"),
        SurahInfo(98, "البينة", "Al-Bayyina", "La Preuve", 8, "Médinoise"),
        SurahInfo(99, "الزلزلة", "Az-Zalzala", "La Secousse", 8, "Médinoise"),
        SurahInfo(100, "العاديات", "Al-Adiyat", "Les Coursiers", 11, "Mecquoise"),
        SurahInfo(101, "القارعة", "Al-Qari'a", "Le Fracas", 11, "Mecquoise"),
        SurahInfo(102, "التكاثر", "At-Takathur", "La Course aux Richesses", 8, "Mecquoise"),
        SurahInfo(103, "العصر", "Al-Asr", "Le Temps", 3, "Mecquoise"),
        SurahInfo(104, "الهمزة", "Al-Humaza", "Les Calomniateurs", 9, "Mecquoise"),
        SurahInfo(105, "الفيل", "Al-Fil", "L'Éléphant", 5, "Mecquoise"),
        SurahInfo(106, "قريش", "Quraysh", "Quraych", 4, "Mecquoise"),
        SurahInfo(107, "الماعون", "Al-Ma'un", "L'Ustensile", 7, "Mecquoise"),
        SurahInfo(108, "الكوثر", "Al-Kawthar", "L'Abondance", 3, "Mecquoise"),
        SurahInfo(109, "الكافرون", "Al-Kafirun", "Les Infidèles", 6, "Mecquoise"),
        SurahInfo(110, "النصر", "An-Nasr", "Les Secours", 3, "Médinoise"),
        SurahInfo(111, "المسد", "Al-Masad", "Les Fibres", 5, "Mecquoise"),
        SurahInfo(112, "الإخلاص", "Al-Ikhlas", "Le Monothéisme Pur", 4, "Mecquoise"),
        SurahInfo(113, "الفلق", "Al-Falaq", "L'Aube Naissante", 5, "Mecquoise"),
        SurahInfo(114, "الناس", "An-Nas", "Les Hommes", 6, "Mecquoise")
    )

    private val EMBEDDED_SURAHS: Map<Int, List<AyahItem>> = mapOf(
        1 to listOf(
            AyahItem(
                1,
                "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                "Au nom d'Allah, le Tout Miséricordieux, le Très Miséricordieux.",
                "أبتدئ قراءة القرآن باسم الله مستعينًا به، (اللهِ) علم على الرب -تبارك وتعالى- المعبود بحق دون سواه، (الرَّحْمَنِ) ذي الرحمة العامة الذي وسعت رحمته جميع الخلق، (الرَّحِيمِ) بالمؤمنين.",
                "Je commence la récitation du Coran par le Nom d'Allah en implorant Son aide. « Ar-Rahman » désigne Sa miséricorde universelle qui englobe toute la création, tandis que « Ar-Rahim » désigne Sa miséricorde particulière accordée aux croyants."
            ),
            AyahItem(
                2,
                "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                "Louange à Allah, Seigneur de l'univers.",
                "الثناء على الله بصفاته التي كلُّها أوصاف كمال، وبنعمه الظاهرة والباطنة، الدينية والدنيوية، وهو سبحانه المربي جميع الخلق بتدبيره ونعمه.",
                "Toutes les louanges parfaites appartiennent exclusivement à Allah pour Ses attributs sublimes et Ses bienfaits apparents et cachés. Il est le Seigneur (Rabb) qui crée, pourvoit et gouverne l'ensemble des mondes."
            ),
            AyahItem(
                3,
                "الرَّحْمَٰنِ الرَّحِيمِ",
                "Le Tout Miséricordieux, le Très Miséricordieux,",
                "الرحمن الذي وسعت رحمته جميع الخلق، الرحيم بالمؤمنين، وهما اسمان من أسماء الله تعالى.",
                "Rappel de l'immensité de la miséricorde divine après la mention de Sa seigneurie, afin d'équilibrer dans le cœur du croyant la crainte révérencielle et l'espérance."
            ),
            AyahItem(
                4,
                "مَالِكِ يَوْمِ الدِّينِ",
                "Maître du Jour de la rétribution.",
                "وهو سبحانه وحده مالك يوم القيامة، وهو يوم الجزاء على الأعمال. وفي قراءة المسلم لهذه الآية في كل ركعة تذكير له باليوم الآخر، وحثٌّ له على الاستعداد بالعمل الصالح.",
                "Allah est l'Unique Souverain absolu du Jour du Jugement dernier où chacun sera rétribué selon ses œuvres. Réciter ce verset à chaque unité de prière rappelle au croyant l'Au-delà et l'incite à préparer de bonnes actions."
            ),
            AyahItem(
                5,
                "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
                "C'est Toi [Seul] que nous adorons, et c'est Toi [Seul] dont nous implorons secours.",
                "إنا نخصك وحدك بالعبادة، ونستعين بك وحدك في جميع أمورنا، فالأمر كله بيدك، لا يملك منه أحد مثقال ذرة.",
                "Nous Te vouons un culte exclusif sans rien T'associer, et nous n'implorons le secours que de Toi Seul dans l'accomplissement de l'obéissance et dans toutes nos affaires."
            ),
            AyahItem(
                6,
                "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
                "Guide-nous dans le droit chemin,",
                "دُلَّنا وأرشدنا ووفقنا إلى الطريق المستقيم، وثبتنا عليه حتى نلقاك، وهو الإسلام الذي الذي بيَّنه رسول الله ﷺ.",
                "Montre-nous, facilite-nous et maintiens-nous fermes sur la voie droite de l'Islam authentique jusqu'à notre rencontre avec Toi."
            ),
            AyahItem(
                7,
                "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
                "le chemin de ceux que Tu as comblés de faveurs, non pas de ceux qui ont encouru Ta colère, ni des égarés.",
                "طريق الذين أنعمت عليهم من النبيين والصديقين والشهداء والصالحين، غير طريق المغضوب عليهم الذين عرفوا الحق ولم يعملوا به، وغير طريق الضالين الذين تاهوا عن الحق لجهلهم.",
                "La voie des prophètes, des véridiques, des martyrs et des vertueux ; préservée de la voie de ceux qui ont connu la vérité mais l'ont rejetée par orgueil, et de ceux qui se sont égarés par ignorance."
            )
        ),
        112 to listOf(
            AyahItem(
                1,
                "قُلْ هُوَ اللَّهُ أَحَدٌ",
                "Dis : « Il est Allah, Unique.",
                "قل -أيها الرسول-: هو الله الواحد الأحد، المتفرد بالألوهية والربوبية والأسماء والصفات، لا يشاركه أحد فيها.",
                "Proclame avec certitude : Il est Allah, l'Unique (Al-Ahad), sans égal ni associé dans Sa divinité, Sa seigneurie et Ses noms parfaits."
            ),
            AyahItem(
                2,
                "اللَّهُ الصَّمَدُ",
                "Allah, Le Seul à être imploré pour ce que nous désirons.",
                "الله وحده المقصود في قضاء الحوائج والرغائب، الكامل في صفاته، الذي يفتقر إليه جميع خلقه وهو غني عنهم.",
                "« As-Samad » signifie le Maître absolu vers Qui toutes les créatures se tournent pour leurs besoins, tandis que Lui Seul se suffit à Lui-même et n'a besoin de personne."
            ),
            AyahItem(
                3,
                "لَمْ يَلِدْ وَلَمْ يُولَدْ",
                "Il n'a jamais engendré, n'a pas été engendré non plus.",
                "ليس له ولد ولا والد ولا صاحبة؛ لتنزهه عن الحاجة والمشابهة لخلقه.",
                "Allah n'a ni enfant, ni père, ni compagne : Il est totalement transcendant et exempt de toute ressemblance avec les créatures."
            ),
            AyahItem(
                4,
                "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ",
                "Et nul n'est égal à Lui ».",
                "ولم يكن له مكافئًا ولا مماثلًا أحد من خلقه، لا في أسمائه ولا في صفاته ولا في أفعاله، تبارك وتعالى.",
                "Personne parmi les créatures n'est semblable, comparable ou équivalent à Allah dans Son essence, Ses attributs ou Ses actes."
            )
        ),
        113 to listOf(
            AyahItem(
                1,
                "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ",
                "Dis : « Je cherche protection auprès du Seigneur de l'aube naissante,",
                "قل -أيها الرسول-: أعوذ وأعتصم برب الفلق، وهو الصبح الذي ينفلق عنه ظلام الليل.",
                "Dis : Je cherche refuge et protection auprès du Seigneur de l'aube qui fend l'obscurité de la nuit par Sa lumière."
            ),
            AyahItem(
                2,
                "مِن شَرِّ مَا خَلَقَ",
                "contre le mal des êtres qu'Il a créés,",
                "من شر جميع المخلوقات وأذاها.",
                "Contre le mal et la nuisance de toute créature susceptible de nuire."
            ),
            AyahItem(
                3,
                "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ",
                "contre le mal de l'obscurité quand elle s'approfondit,",
                "ومن شر ليل شديد الظلمة إذا دخل وتغلغل، وما فيه من الشرور والمؤذيات.",
                "Contre les dangers qui se répandent lorsque la nuit tombe et que son obscurité devient profonde."
            ),
            AyahItem(
                4,
                "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ",
                "contre le mal de celles qui soufflent sur les nœuds,",
                "ومن شر السواحر اللاتي ينفخن فيما يعقدن من عقد بقصد السحر والأذى.",
                "Contre le mal de la sorcellerie et de ceux qui pratiquent des incantations maléfiques."
            ),
            AyahItem(
                5,
                "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ",
                "et contre le mal de l'envieux quand il envie ».",
                "ومن شر حاسد مبغض للناس إذا أظهر حسده وعمل بمقتضاه من إيقاع الضرر بالمحسود.",
                "Contre la nuisance de l'envieux lorsqu'il laisse agir sa jalousie et souhaite la disparition des bienfaits d'autrui."
            )
        ),
        114 to listOf(
            AyahItem(
                1,
                "قُلْ أَعُوذُ بِرَبِّ النَّاسِ",
                "Dis : « Je cherche protection auprès du Seigneur des hommes,",
                "قل -أيها الرسول-: أعوذ وأعتصم برب الناس، القادر وحده على رد شر الوسواس.",
                "Dis : Je cherche refuge auprès du Seigneur et Éducateur de tous les hommes, Seul capable de repousser le mal des suggestions démoniaques."
            ),
            AyahItem(
                2,
                "مَلِكِ النَّاسِ",
                "Le Souverain des hommes,",
                "ملك الناس المتصرف في كل شؤونهم، الغني عنهم.",
                "Le Roi véritable des hommes, Qui dispose souverainement de toutes leurs affaires."
            ),
            AyahItem(
                3,
                "إِلَٰهِ النَّاسِ",
                "Dieu des hommes,",
                "إله الناس الذي لا معبود بحق سواه.",
                "La Divinité unique des hommes, le Seul digne d'être adoré."
            ),
            AyahItem(
                4,
                "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ",
                "contre le mal du mauvais conseiller, furtif,",
                "من أذى الشيطان الذي يوسوس عند الغفلة، ويختفي ويتأخر عند ذكر الله.",
                "Contre le mal du tentateur (Satan) qui insuffle le mal lorsque le cœur est distrait, et qui se retire dès que le serviteur invoque Allah."
            ),
            AyahItem(
                5,
                "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ",
                "qui souffle le mal dans les poitrines des hommes,",
                "الذي يبث الشر والشكوك في صدور الناس.",
                "Celui qui sème le doute et la tentation dans les cœurs des êtres humains."
            ),
            AyahItem(
                6,
                "مِنَ الْجِنَّةِ وَالنَّاسِ",
                "qu'il (le conseiller) soit un djinn, ou un être humain ».",
                "من شياطين الجن وشياطين الإنس الذين يزينون الشر ويصدون عن الخير.",
                "Qu'il s'agisse des démons parmi les djinns ou des mauvais conseillers parmi les hommes qui incitent au mal."
            )
        )
    )

    suspend fun getSurahAyahs(
        context: Context,
        surahNumber: Int,
        tafsirEdition: String = "ar.muyassar"
    ): Result<List<AyahItem>> =
        withContext(Dispatchers.IO) {
            if (tafsirEdition == "ar.muyassar") {
                EMBEDDED_SURAHS[surahNumber]?.let {
                    return@withContext Result.success(it)
                }
            }

            val cacheFile = File(context.filesDir, "surah_tafsir_${tafsirEdition}_$surahNumber.json")
            if (cacheFile.exists()) {
                try {
                    val parsed = parseCachedJson(cacheFile.readText())
                    if (parsed.isNotEmpty()) {
                        return@withContext Result.success(parsed)
                    }
                } catch (_: Exception) {
                    cacheFile.delete()
                }
            }

            try {
                val url = URL("https://api.alquran.cloud/v1/surah/$surahNumber/editions/quran-uthmani,fr.hamidullah,$tafsirEdition")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10000
                    readTimeout = 15000
                    requestMethod = "GET"
                }

                if (conn.responseCode == 200) {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    val root = JSONObject(body)
                    val dataArray = root.getJSONArray("data")
                    val arabicAyahs = dataArray.getJSONObject(0).getJSONArray("ayahs")
                    val frenchAyahs = dataArray.getJSONObject(1).getJSONArray("ayahs")
                    val tafsirAyahs = if (dataArray.length() > 2) {
                        dataArray.getJSONObject(2).getJSONArray("ayahs")
                    } else null

                    val embeddedFallback = EMBEDDED_SURAHS[surahNumber]
                    val resultList = mutableListOf<AyahItem>()
                    val cacheArray = JSONArray()

                    for (i in 0 until arabicAyahs.length()) {
                        val arObj = arabicAyahs.getJSONObject(i)
                        val frObj = frenchAyahs.getJSONObject(i)
                        val num = arObj.getInt("numberInSurah")
                        val arText = arObj.getString("text")
                        val frText = frObj.getString("text")
                        val tafsirArText = tafsirAyahs?.getJSONObject(i)?.optString("text", "") ?: ""
                        val tafsirFrText = embeddedFallback?.getOrNull(i)?.tafsirFr ?: ""

                        resultList.add(AyahItem(num, arText, frText, tafsirArText, tafsirFrText))

                        cacheArray.put(JSONObject().apply {
                            put("n", num)
                            put("ar", arText)
                            put("fr", frText)
                            put("tar", tafsirArText)
                            put("tfr", tafsirFrText)
                        })
                    }

                    cacheFile.writeText(cacheArray.toString())
                    Result.success(resultList)
                } else {
                    EMBEDDED_SURAHS[surahNumber]?.let { return@withContext Result.success(it) }
                    Result.failure(Exception("Erreur serveur (${conn.responseCode})"))
                }
            } catch (e: Exception) {
                EMBEDDED_SURAHS[surahNumber]?.let { return@withContext Result.success(it) }
                Result.failure(e)
            }
        }

    private fun parseCachedJson(jsonStr: String): List<AyahItem> {
        val arr = JSONArray(jsonStr)
        val list = mutableListOf<AyahItem>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            list.add(
                AyahItem(
                    numberInSurah = obj.getInt("n"),
                    textAr = obj.getString("ar"),
                    textFr = obj.getString("fr"),
                    tafsirAr = obj.optString("tar", ""),
                    tafsirFr = obj.optString("tfr", "")
                )
            )
        }
        return list
    }

    val HADITHS = listOf(
        HadithItem(
            1,
            "Les actes ne valent que par les intentions",
            "Foi & Intention",
            "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى، فَمَنْ كَانَتْ هِجْرَتُهُ إِلَى اللَّهِ وَرَسُولِهِ فَهِجْرَتُهُ إِلَى اللَّهِ وَرَسُولِهِ، وَمَنْ كَانَتْ هِجْرَتُهُ لِدُنْيَا يُصِيبُهَا أَوْ امْرَأَةٍ يَنْكِحُهَا فَهِجْرَتُهُ إِلَى مَا هَاجَرَ إِلَيْهِ.",
            "Les actes ne valent que par leurs intentions, et chacun n'a pour lui que ce qu'il a eu réellement l'intention de faire. Celui qui émigre pour Allah et Son Messager, son émigration lui sera comptée comme étant pour Allah et Son Messager ; et celui qui émigre pour acquérir un bien de ce bas monde ou pour épouser une femme, son émigration ne lui sera comptée que pour ce vers quoi il a émigré.",
            "Sahih Al-Bukhari & Sahih Muslim (Hadith 1 d'An-Nawawi)"
        ),
        HadithItem(
            2,
            "Les cinq piliers de l'Islam",
            "Piliers & Prière",
            "بُنِيَ الإِسْلاَمُ عَلَى خَمْسٍ: شَهَادَةِ أَنْ لاَ إِلَهَ إِلاَّ اللَّهُ وَأَنَّ مُحَمَّدًا رَسُولُ اللَّهِ، وَإِقَامِ الصَّلاَةِ، وَإِيتَاءِ الزَّكَاةِ، وَالْحَجِّ، وَصَوْمِ رَمَضَانَ.",
            "L'Islam est bâti sur cinq piliers : l'attestation qu'il n'y a de divinité digne d'adoration qu'Allah et que Muhammad est le Messager d'Allah, l'accomplissement de la prière (Salat), l'acquittement de l'aumône légale (Zakat), le pèlerinage à la Maison Sacrée (Hajj) et le jeûne du mois de Ramadan.",
            "Sahih Al-Bukhari & Sahih Muslim (Hadith 3 d'An-Nawawi)"
        ),
        HadithItem(
            3,
            "La religion est le bon conseil",
            "Comportement",
            "الدِّينُ النَّصِيحَةُ. قُلْنَا: لِمَنْ؟ قَالَ: لِلَّهِ وَلِكِتَابِهِ وَلِرَسُولِهِ وَلِأَئِمَّةِ الْمُسْلِمِينَ وَعَامَّتِهِمْ.",
            "« La religion, c'est le conseil sincère (An-Nasiha). » Nous demandâmes : « Envers qui ? » Il répondit : « Envers Allah, envers Son Livre, envers Son Messager, envers les dirigeants des musulmans et envers l'ensemble de la communauté. »",
            "Sahih Muslim (Hadith 7 d'An-Nawawi)"
        ),
        HadithItem(
            4,
            "Délaisser ce qui ne nous concerne pas",
            "Comportement",
            "مِنْ حُسْنِ إِسْلاَمِ الْمَرْءِ تَرْكُهُ مَا لاَ يَعْنِيهِ.",
            "Fait partie de la perfection de l'Islam d'une personne le fait qu'elle délaisse ce qui ne la concerne pas.",
            "At-Tirmidhi (Hadith 12 d'An-Nawawi)"
        ),
        HadithItem(
            5,
            "Aimer pour son frère ce que l'on aime pour soi",
            "Fraternité",
            "لاَ يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ.",
            "Nul d'entre vous ne sera véritablement croyant tant qu'il n'aimera pas pour son frère ce qu'il aime pour lui-même.",
            "Sahih Al-Bukhari & Sahih Muslim (Hadith 13 d'An-Nawawi)"
        ),
        HadithItem(
            6,
            "La bonne parole et l'hospitalité",
            "Comportement",
            "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ، وَمَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيُكْرِمْ جَارَهُ، وَمَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيُكْرِمْ ضَيْفَهُ.",
            "Que celui qui croit en Allah et au Jour dernier dise du bien ou qu'il se taise ; que celui qui croit en Allah et au Jour dernier honore son voisin ; et que celui qui croit en Allah et au Jour dernier honore son hôte.",
            "Sahih Al-Bukhari & Sahih Muslim (Hadith 15 d'An-Nawawi)"
        ),
        HadithItem(
            7,
            "La maîtrise de la colère",
            "Comportement",
            "أَنَّ رَجُلًا قَالَ لِلنَّبِيِّ ﷺ: أَوْصِنِي. قَالَ: لاَ تَغْضَبْ. فَرَدَّدَ مِرَارًا، قَالَ: لاَ تَغْضَبْ.",
            "Un homme dit au Prophète ﷺ : « Fais-moi une recommandation. » Il lui dit : « Ne te mets pas en colère. » L'homme répéta sa demande plusieurs fois, et à chaque fois le Prophète répondit : « Ne te mets pas en colère. »",
            "Sahih Al-Bukhari (Hadith 16 d'An-Nawawi)"
        ),
        HadithItem(
            8,
            "La piété et le bon caractère",
            "Comportement",
            "اتَّقِ اللَّهَ حَيْثُمَا كُنْتَ، وَأَتْبِعِ السَّيِّئَةَ الْحَسَنَةَ تَمْحُهَا، وَخَالِقِ النَّاسَ بِخُلُقٍ حَسَنٍ.",
            "Crains Allah où que tu sois ; fais suivre la mauvaise action d'une bonne action qui l'effacera ; et comporte-toi avec les gens avec un noble caractère.",
            "At-Tirmidhi (Hadith 18 d'An-Nawawi)"
        ),
        HadithItem(
            9,
            "Préserve les commandements d'Allah",
            "Foi & Confiance",
            "يَا غُلاَمُ إِنِّي أُعَلِّمُكَ كَلِمَاتٍ: احْفَظِ اللَّهَ يَحْفَظْكَ، احْفَظِ اللَّهَ تَجِدْهُ تُجَاهَكَ، إِذَا سَأَلْتَ فَاسْأَلِ اللَّهَ، وَإِذَا اسْتَعَنْتَ فَاسْتَعِنْ بِاللَّهِ.",
            "Ô jeune homme, je vais t'enseigner quelques paroles : Préserve les commandements d'Allah, Il te préservera. Préserve les commandements d'Allah, tu Le trouveras devant toi. Lorsque tu demandes, demande à Allah ; et lorsque tu implores secours, implore le secours d'Allah.",
            "At-Tirmidhi (Hadith 19 d'An-Nawawi)"
        ),
        HadithItem(
            10,
            "La pureté et le rappel d'Allah",
            "Piliers & Prière",
            "الطُّهُورُ شَطْرُ الإِيمَانِ، وَالْحَمْدُ لِلَّهِ تَمْلأُ الْمِيزَانَ، وَسُبْحَانَ اللَّهِ وَالْحَمْدُ لِلَّهِ تَمْلآنِ مَا بَيْنَ السَّمَاوَاتِ وَالأَرْضِ، وَالصَّلاَةُ نُورٌ.",
            "La purification (rituelle) est la moitié de la foi. Dire « Al-Hamdulillah » remplit la balance. Dire « SubhanAllah wal-Hamdulillah » remplit l'espace entre les cieux et la terre. La prière est une lumière.",
            "Sahih Muslim (Hadith 23 d'An-Nawawi)"
        ),
        HadithItem(
            11,
            "L'aumône quotidienne",
            "Fraternité",
            "كُلُّ سُلاَمَى مِنَ النَّاسِ عَلَيْهِ صَدَقَةٌ كُلَّ يَوْمٍ تَطْلُعُ فِيهِ الشَّمْسُ: تَعْدِلُ بَيْنَ الاِثْنَيْنِ صَدَقَةٌ، وَتُعِينُ الرَّجُلَ فِي دَابَّتِهِ فَتَحْمِلُهُ عَلَيْهَا أَوْ تَرْفَعُ لَهُ عَلَيْهَا مَتَاعَهُ صَدَقَةٌ، وَالْكَلِمَةُ الطَّيِّبَةُ صَدَقَةٌ، وَبِكُلِّ خُطْوَةٍ تَمْشِيهَا إِلَى الصَّلاَةِ صَدَقَةٌ.",
            "Chaque articulation du corps humain est redevable d'une aumône chaque jour où le soleil se lève : réconcilier deux personnes avec justice est une aumône ; aider un homme à monter sur sa monture ou y charger ses bagages est une aumône ; la bonne parole est une aumône ; et chaque pas effectué vers la prière est une aumône.",
            "Sahih Al-Bukhari & Sahih Muslim (Hadith 26 d'An-Nawawi)"
        ),
        HadithItem(
            12,
            "L'excellence (Al-Ihsan)",
            "Foi & Intention",
            "الإِحْسَانُ أَنْ تَعْبُدَ اللَّهَ كَأَنَّكَ تَرَاهُ، فَإِنْ لَمْ تَكُنْ تَرَاهُ فَإِنَّهُ يَرَاكَ.",
            "L'excellence (Al-Ihsan) consiste à adorer Allah comme si tu Le voyais, car si tu ne Le vois pas, Lui certes te voit.",
            "Sahih Muslim (Hadith 2 d'An-Nawawi)"
        ),
        HadithItem(
            13,
            "Le mérite de la prière en groupe",
            "Piliers & Prière",
            "صَلاَةُ الْجَمَاعَةِ تَفْضُلُ صَلاَةَ الْفَذِّ بِسَبْعٍ وَعِشْرِينَ دَرَجَةً.",
            "La prière accomplie en groupe est supérieure de vingt-sept degrés à la prière accomplie seul.",
            "Sahih Al-Bukhari & Sahih Muslim"
        ),
        HadithItem(
            14,
            "Deux paroles légères sur la langue, lourdes dans la balance",
            "Rappel & Doua",
            "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي الْمِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ.",
            "Deux paroles sont légères sur la langue, lourdes dans la balance et aimées du Tout Miséricordieux : « SubhanAllahi wa bihamdihi, SubhanAllahil-Azim » (Gloire et louange à Allah, Gloire à Allah l'Immense).",
            "Sahih Al-Bukhari & Sahih Muslim"
        ),
        HadithItem(
            15,
            "La miséricorde envers les créatures",
            "Fraternité",
            "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَنُ، ارْحَمُوا مَنْ فِي الأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ.",
            "Les miséricordieux, le Tout Miséricordieux leur fait miséricorde. Soyez miséricordieux envers ceux qui sont sur terre, Celui qui est au ciel vous fera miséricorde.",
            "At-Tirmidhi & Abu Dawud"
        )
    )

    val ADHKAR = listOf(
        DhikrItem(
            1,
            "Matin & Soir",
            "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.",
            "Asbahna wa asbahal-mulku lillah, wal-hamdulillahi la ilaha illallahu wahdahu la sharika lah, lahul-mulku wa lahul-hamdu wa huwa 'ala kulli shay'in qadir.",
            "Nous voici au matin et la royauté appartient à Allah. Louange à Allah, il n'y a de divinité digne d'adoration qu'Allah Seul, sans associé. À Lui la royauté, à Lui la louange et Il est Capable de toute chose.",
            1
        ),
        DhikrItem(
            2,
            "Matin & Soir",
            "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            "SubhanAllahi wa bihamdihi",
            "Gloire et louange à Allah (celui qui le dit 100 fois matin et soir verra ses péchés pardonnés).",
            100
        ),
        DhikrItem(
            3,
            "Après la prière",
            "أَسْتَغْفِرُ اللَّهَ (ثَلَاثًا) اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ.",
            "Astaghfirullah (3 fois). Allahumma Antas-Salam wa minkas-salam, tabarakta ya Dhal-Jalali wal-Ikram.",
            "J'implore le pardon d'Allah (3 fois). Ô Allah, Tu es la Paix et la paix vient de Toi. Béni sois-Tu, ô Détenteur de la Majesté et de la Générosité.",
            1
        ),
        DhikrItem(
            4,
            "Après la prière",
            "سُبْحَانَ اللَّهِ (33) • الْحَمْدُ لِلَّهِ (33) • اللَّهُ أَكْبَرُ (33)",
            "SubhanAllah (33) • Al-Hamdulillah (33) • Allahu Akbar (33)",
            "Gloire à Allah (33 fois), Louange à Allah (33 fois), Allah est le Plus Grand (33 fois).",
            33
        ),
        DhikrItem(
            5,
            "Avant de dormir",
            "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا.",
            "Bismika Allahumma amutu wa ahya.",
            "C'est en Ton nom, ô Allah, que je meurs et que je vis.",
            1
        ),
        DhikrItem(
            6,
            "Sortie & Voyage",
            "بِسْمِ اللَّهِ، تَوَكَّلْتُ عَلَى اللَّهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ.",
            "Bismillah, tawakkaltu 'alallah, wa la hawla wa la quwwata illa billah.",
            "Au nom d'Allah, je place ma confiance en Allah, et il n'y a de force ni de puissance qu'en Allah.",
            1
        )
    )


    suspend fun resolveArchiveMediaUrl(
        context: Context,
        archiveItemId: String,
        trackIndex: Int,
        wantVideo: Boolean
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val cacheFile = File(context.filesDir, "archive_meta_${archiveItemId}.json")
            val jsonBody = if (cacheFile.exists() && cacheFile.length() > 100L) {
                cacheFile.readText()
            } else {
                val metaUrl = URL("https://archive.org/metadata/$archiveItemId")
                val conn = (metaUrl.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10000
                    readTimeout = 15000
                    requestMethod = "GET"
                }
                if (conn.responseCode == 200) {
                    val text = conn.inputStream.bufferedReader().use { it.readText() }
                    cacheFile.writeText(text)
                    text
                } else {
                    return@withContext Result.failure(Exception("Serveur indisponible (${conn.responseCode})"))
                }
            }

            val root = JSONObject(jsonBody)
            val filesArray = root.getJSONArray("files")
            val extension = if (wantVideo) ".mp4" else ".mp3"
            val matchedNames = mutableListOf<String>()

            for (i in 0 until filesArray.length()) {
                val fileObj = filesArray.getJSONObject(i)
                val name = fileObj.optString("name", "")
                if (name.lowercase().endsWith(extension) && !name.contains("_512kb")) {
                    matchedNames.add(name)
                }
            }

            if (matchedNames.isEmpty()) {
                return@withContext Result.failure(Exception("Aucun flux $extension trouvé"))
            }

            matchedNames.sort()
            val selectedFile = matchedNames[trackIndex.coerceIn(0, matchedNames.lastIndex)]
            val encodedPath = selectedFile.split("/").joinToString("/") { segment ->
                URLEncoder.encode(segment, "UTF-8").replace("+", "%20")
            }
            Result.success("https://archive.org/download/$archiveItemId/$encodedPath")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadStoryAudioToCache(
        context: Context,
        cacheKey: String,
        remoteUrl: String
    ): Result<File> = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "qissas_audio")
        if (!dir.exists()) dir.mkdirs()
        val targetFile = File(dir, "$cacheKey.mp3")
        if (targetFile.exists() && targetFile.length() > 10000L) {
            return@withContext Result.success(targetFile)
        }
        try {
            val url = URL(remoteUrl)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 15000
                readTimeout = 60000
                instanceFollowRedirects = true
                requestMethod = "GET"
            }
            if (conn.responseCode == 200) {
                val tempFile = File(dir, "$cacheKey.tmp")
                conn.inputStream.use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                if (tempFile.length() > 10000L) {
                    tempFile.renameTo(targetFile)
                    Result.success(targetFile)
                } else {
                    tempFile.delete()
                    Result.failure(Exception("Fichier audio incomplet"))
                }
            } else {
                Result.failure(Exception("Erreur HTTP ${conn.responseCode}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getCachedStoryAudioFile(context: Context, cacheKey: String): File? {
        val f = File(context.filesDir, "qissas_audio/$cacheKey.mp3")
        return if (f.exists() && f.length() > 10000L) f else null
    }

    val PROPHET_STORIES = listOf(
        ProphetStoryItem(
            id = 1,
            nameFr = "Adam (عليه السلام)",
            nameAr = "آدم عليه السلام",
            titleFr = "Le Père de l'Humanité & Le Début de la Création",
            isUluAlAzm = false,
            quranReference = "Sourate Al-Baqara (2:30-39) • Sourate Al-A'raf (7:11-25)",
            summaryFr = "Allah créa Adam de terre et lui insuffla de Son Esprit. Il lui enseigna les noms de toutes choses et ordonna aux anges de se prosterner devant lui par respect. Seul Iblis (Satan) refusa par orgueil. Adam et Hawwa (Ève) vécurent au Paradis jusqu'à ce qu'Iblis les pousse à goûter à l'arbre interdit. Ils se repentirent sincèrement auprès d'Allah, Qui accueillit leur repentir et fit d'eux les premiers habitants de la Terre.",
            summaryAr = "خلق الله آدم عليه السلام بيديه من تراب، ونفخ فيه من روحه، وعلّمه الأسماء كلها، وأمر الملائكة بالسجود له فسجدوا إلا إبليس أبى واستكبر. أسكن الله آدم وزوجه حواء الجنة، فلما وسوس لهما الشيطان وأكلا من الشجرة، تابا إلى الله واستغفراه، فتاب الله عليهما وأهبطهما إلى الأرض لعمارتها.",
            lessonsFr = "La grandeur de l'être humain réside dans la science et l'humilité. Contrairement à l'orgueil d'Iblis, le repentir sincère efface la faute et rapproche le serviteur de son Seigneur.",
            videoArchiveItemId = "Nabil_Al_Awadi_Stories_Of_The_Prophets",
            videoTrackIndex = 0,
            audioArchiveItemId = "qasas-anbiya",
            audioTrackIndex = 0
        ),
        ProphetStoryItem(
            id = 2,
            nameFr = "Nuh / Noé (عليه السلام)",
            nameAr = "نوح عليه السلام",
            titleFr = "950 Ans d'Appel & L'Arche du Salut",
            isUluAlAzm = true,
            quranReference = "Sourate Nuh (71:1-28) • Sourate Hud (11:25-49)",
            summaryFr = "Envoyé à un peuple qui adorait des idoles, le prophète Nuh (عليه السلام) appela les siens au monothéisme pur nuit et jour pendant 950 ans avec une patience exemplaire. Seule une poignée de croyants répondit à son appel. Sur ordre d'Allah, Nuh construisit une immense arche sous les moqueries des incrédules. Lorsque le Déluge submergea la terre, Allah sauva Nuh et les croyants à bord de l'arche.",
            summaryAr = "دعا نبي الله نوح عليه السلام قومه إلى توحيد الله وترك عبادة الأصنام تسعمائة وخمسين عامًا ليلاً ونهارًا، فلم يؤمن معه إلا قليل. فأمره الله بصنع الفلك، ولما جاء أمر الله وفار التنور، حمل فيها من كل زوجين اثنين وأهله إلا من سبق عليه القول، وأغرق الله المكذبين.",
            lessonsFr = "La persévérance dans le bien ne se mesure pas au nombre de partisans, mais à la fidélité envers Allah. Le salut appartient toujours à ceux qui obéissent aux commandements divins.",
            videoArchiveItemId = "Nabil_Al_Awadi_Stories_Of_The_Prophets",
            videoTrackIndex = 1,
            audioArchiveItemId = "qasas-anbiya",
            audioTrackIndex = 1
        ),
        ProphetStoryItem(
            id = 3,
            nameFr = "Hud & Salih (عليهما السلام)",
            nameAr = "هود وصالح عليهما السلام",
            titleFr = "Les Peuples de 'Ad et Thamud",
            isUluAlAzm = false,
            quranReference = "Sourate Hud (11:50-68) • Sourate Ash-Shu'ara (26:123-159)",
            summaryFr = "Allah envoya Hud au puissant peuple de 'Ad, fier de sa force physique et de ses monuments, puis Salih au peuple de Thamud qui taillait des demeures dans les montagnes. Salih leur apporta le miracle de la chamelle d'Allah, mais les notables la tuèrent par rébellion. Les deux peuples furent anéantis pour avoir rejeté les messagers et semé l'injustice.",
            summaryAr = "أرسل الله هودًا عليه السلام إلى قوم عاد الذين اغتروا بقوتهم، وأرسل صالحًا عليه السلام إلى قوم ثمود الذين ينحتون من الجبال بيوتًا، وآتاهم آية الناقة فعقروها، فأهلك الله الظالمين ونجى هودًا وصالحًا والذين آمنوا معهما برحمة منه.",
            lessonsFr = "La puissance matérielle et la richesse ne protègent jamais d'un châtiment divin lorsque la gratitude envers Allah laisse place à l'arrogance.",
            videoArchiveItemId = "Nabil_Al_Awadi_Stories_Of_The_Prophets",
            videoTrackIndex = 2,
            audioArchiveItemId = "qasas-anbiya",
            audioTrackIndex = 2
        ),
        ProphetStoryItem(
            id = 4,
            nameFr = "Ibrahim / Abraham (عليه السلام)",
            nameAr = "إبراهيم عليه السلام",
            titleFr = "L'Ami Intime d'Allah (Khalilullah) & La Construction de la Kaaba",
            isUluAlAzm = true,
            quranReference = "Sourate Al-Anbiya (21:51-73) • Sourate As-Saffat (37:83-113)",
            summaryFr = "Ibrahim (عليه السلام) brisa les idoles de son peuple pour leur démontrer leur impuissance. Jeté dans un immense bûcher par le roi tyran, Allah ordonna au feu : « Ô feu, sois pour Ibrahim une fraîcheur salutaire ». Il émigra ensuite avec Hajar et leur fils Ismaïl à La Mecque où jaillit la source de Zamzam, puis ils élevèrent ensemble les fondations de la Kaaba.",
            summaryAr = "حاجّ إبراهيم عليه السلام قومه في عبادة الأصنام وحطّمها، فألقوه في النار فجعلها الله بردًا وسلامًا عليه. ثم هاجر بأهله إلى مكة المكرمة حيث فجّر الله زمزم لإسماعيل وأمه هاجر، ورفع إبراهيم وإسماعيل قواعد البيت الحرام.",
            lessonsFr = "La confiance absolue en Allah (Tawakkul) transforme les plus grandes épreuves en miracles et en miséricorde.",
            videoArchiveItemId = "Nabil_Al_Awadi_Stories_Of_The_Prophets",
            videoTrackIndex = 3,
            audioArchiveItemId = "qasas-anbiya",
            audioTrackIndex = 3
        ),
        ProphetStoryItem(
            id = 5,
            nameFr = "Yusuf / Joseph (عليه السلام)",
            nameAr = "يوسف عليه السلام",
            titleFr = "Le Plus Beau des Récits : De la Citerne au Trône d'Égypte",
            isUluAlAzm = false,
            quranReference = "Sourate Yusuf (12:1-111)",
            summaryFr = "Doté d'une beauté et d'une sagesse exceptionnelles, Yusuf fut jeté au fond d'un puits par jalousie de ses frères, vendu comme esclave en Égypte, puis emprisonné injustement malgré son innocence. Grâce à la science de l'interprétation des rêves qu'Allah lui accorda, il sauva l'Égypte de sept années de famine, devint ministre des trésors et pardonna noblement à ses frères.",
            summaryAr = "ابتُلي يوسف عليه السلام بحسد إخوته فألقوه في الجب، ثم بيع في مصر، وصبر على البلاء والسجن فآتاه الله العلم وتأويل الرؤى، ومكّن له في الأرض فصار على خزائن مصر، واجتمع شمله بأبيه يعقوب وإخوته وعفا عنهم.",
            lessonsFr = "La patience face à l'injustice et la chasteté face à la tentation mènent toujours à l'élévation. Le pardon au moment où l'on détient le pouvoir est le sommet de la noblesse.",
            videoArchiveItemId = "Nabil_Al_Awadi_Stories_Of_The_Prophets",
            videoTrackIndex = 5,
            audioArchiveItemId = "qasas-anbiya",
            audioTrackIndex = 5
        ),
        ProphetStoryItem(
            id = 6,
            nameFr = "Ayyub & Yunus (عليهما السلام)",
            nameAr = "أيوب ويونس عليهما السلام",
            titleFr = "La Patience d'Ayyub & L'Invocation de Yunus dans les Ténèbres",
            isUluAlAzm = false,
            quranReference = "Sourate Al-Anbiya (21:83-88) • Sourate As-Saffat (37:139-148)",
            summaryFr = "Éprouvé dans sa santé, ses biens et sa famille durant de longues années, Ayyub resta reconnaissant envers Allah qui lui rendit la santé et multiplia ses bienfaits. Quant à Yunus, avalé par une immense baleine, il invoqua Allah dans les ténèbres : « Nulle divinité sauf Toi, Gloire à Toi, j'étais parmi les injustes », et Allah le délivra.",
            summaryAr = "صبر أيوب عليه السلام على المرض وفقد الأهل والمال حتى كشف الله ضره وآتاه أهله ومثلهم معهم. ونادى يونس عليه السلام في ظلمات بطن الحوت: لا إله إلا أنت سبحانك إني كنت من الظالمين، فاستجاب الله له ونجّاه.",
            lessonsFr = "L'invocation sincère dans l'adversité (« La ilaha illa Anta Subhanaka inni kuntu minadh-dhalimin ») ouvre les portes de la délivrance.",
            videoArchiveItemId = "Nabil_Al_Awadi_Stories_Of_The_Prophets",
            videoTrackIndex = 6,
            audioArchiveItemId = "qasas-anbiya",
            audioTrackIndex = 6
        ),
        ProphetStoryItem(
            id = 7,
            nameFr = "Musa / Moïse (عليه السلام)",
            nameAr = "موسى عليه السلام",
            titleFr = "L'Interlocuteur d'Allah (Kalimullah) face à Pharaon",
            isUluAlAzm = true,
            quranReference = "Sourate Al-Qasas (28:1-43) • Sourate Ta-Ha (20:9-98)",
            summaryFr = "Sauvé des eaux du Nil bébé et élevé dans le palais même de Pharaon, Musa reçut la prophétie au mont Tur où Allah lui parla directement. Armé des miracles du bâton et de la main blanche, il affronta la tyrannie de Pharaon. Lorsque Pharaon et son armée poursuivirent les croyants, Allah fendit la mer en deux pour sauver Musa et engloutir les oppresseurs.",
            summaryAr = "نجّى الله موسى عليه السلام وهو رضيع في اليم، ثم اصطفاه بالنبوة وكلمه تكليمًا، وأرسله إلى فرعون بالآيات البينات، وفلق له البحر فنجّى بني إسرائيل وأغرق فرعون وجنوده.",
            lessonsFr = "Face à la tyrannie la plus puissante, la certitude du croyant (« Non, mon Seigneur est avec moi, Il va me guider ») suffit à ouvrir un chemin là où il n'y en avait pas.",
            videoArchiveItemId = "Nabil_Al_Awadi_Stories_Of_The_Prophets",
            videoTrackIndex = 7,
            audioArchiveItemId = "qasas-anbiya",
            audioTrackIndex = 7
        ),
        ProphetStoryItem(
            id = 8,
            nameFr = "Dawud & Sulayman (عليهما السلام)",
            nameAr = "داود وسليمان عليهما السلام",
            titleFr = "La Sagesse, Les Psaumes & Le Royaume Béni",
            isUluAlAzm = false,
            quranReference = "Sourate An-Naml (27:15-44) • Sourate Saba (34:10-14)",
            summaryFr = "Allah accorda à Dawud la royauté, la sagesse, une voix mélodieuse avec laquelle les montagnes et les oiseaux glorifiaient Allah, ainsi que l'assouplissement du fer. Son fils Sulayman hérita de la prophétie et reçut un royaume unique : il comprenait le langage des oiseaux et des fourmis, et commandait aux vents et aux djinns tout en restant un serviteur profondément reconnaissant.",
            summaryAr = "آتى الله داود عليه السلام الملك والحكمة والزبور وألان له الحديد، وورثه ابنه سليمان عليه السلام فعلّمه الله منطق الطير وسخّر له الريح والجن، فكان ملكًا نبيًا شاكرًا لأنعم الله.",
            lessonsFr = "La véritable réussite consiste à utiliser le pouvoir, le savoir et les richesses comme des moyens d'être reconnaissant envers Allah et de servir la justice.",
            videoArchiveItemId = "Nabil_Al_Awadi_Stories_Of_The_Prophets",
            videoTrackIndex = 8,
            audioArchiveItemId = "qasas-anbiya",
            audioTrackIndex = 8
        ),
        ProphetStoryItem(
            id = 9,
            nameFr = "Isa / Jésus (عليه السلام)",
            nameAr = "عيسى عليه السلام",
            titleFr = "La Parole d'Allah & Les Miracles par Permission Divine",
            isUluAlAzm = true,
            quranReference = "Sourate Maryam (19:16-36) • Sourate Al-Imran (3:45-55)",
            summaryFr = "Né miraculeusement de la vierge pure Maryam sans père par le décret d'Allah (« Sois ! »), Isa parla dès le berceau pour innocenter sa mère. Par la permission d'Allah, il guérissait l'aveugle-né et le lépreux, et ressuscitait les morts. Il appela les fils d'Israël à adorer Allah Seul et annonça la venue du dernier Prophète, Ahmad (Muhammad ﷺ).",
            summaryAr = "وُلد عيسى ابن مريم عليه السلام بمعجزة إلهية من غير أب، وتكلم في المهد، وأيّده الله بالمعجزات الباهرة بإذنه، ودعا إلى عبادة الله وحده، وبشّر برسول يأتي من بعده اسمه أحمد ﷺ، ورفعه الله إليه.",
            lessonsFr = "L'amour et le respect envers Isa (عليه السلام) et sa mère Maryam font partie intégrante de la foi du musulman, dans le cadre du monothéisme pur.",
            videoArchiveItemId = "Nabil_Al_Awadi_Stories_Of_The_Prophets",
            videoTrackIndex = 9,
            audioArchiveItemId = "qasas-anbiya",
            audioTrackIndex = 9
        ),
        ProphetStoryItem(
            id = 10,
            nameFr = "Muhammad (ﷺ)",
            nameAr = "محمد صلى الله عليه وسلم",
            titleFr = "Le Sceau des Prophètes & La Miséricorde pour l'Univers",
            isUluAlAzm = true,
            quranReference = "Sourate Al-Anbiya (21:107) • Sourate Al-Ahzab (33:40)",
            summaryFr = "Né à La Mecque en l'an 570, connu pour sa véracité et son honnêteté (As-Sadiq Al-Amin), Muhammad ﷺ reçut la révélation du Saint Coran dans la grotte de Hira à l'âge de 40 ans. Pendant 23 ans, à La Mecque puis à Médine, il transmit le message final de l'Islam, réforma les cœurs et établit une communauté fondée sur la foi, la justice et la fraternité.",
            summaryAr = "خاتم الأنبياء والمرسلين، وُلد بمكة المكرمة وعُرف بالصادق الأمين، نزل عليه الوحي بالقرآن الكريم في غار حراء، فبلّغ الرسالة وأدّى الأمانة وجاهد في الله حق جهاده حتى أتمّ الله به الدين وجعله رحمة للعالمين.",
            lessonsFr = "Suivre la Sunna du Prophète Muhammad ﷺ dans l'adoration, la miséricorde familiale et la droiture morale est le chemin vers l'amour d'Allah.",
            videoArchiveItemId = "Nabil_Al_Awadi_Stories_Of_The_Prophets",
            videoTrackIndex = 10,
            audioArchiveItemId = "qasas-anbiya",
            audioTrackIndex = 10
        )
    )

    val QURAN_STORIES = listOf(
        QuranStoryItem(
            id = 1,
            titleFr = "Les Gens de la Caverne (Ashab Al-Kahf)",
            titleAr = "أصحاب الكهف",
            subtitleFr = "Les jeunes croyants endormis 309 ans par miracle divin",
            surahName = "Sourate Al-Kahf (18)",
            quranReference = "Sourate Al-Kahf (18:9-26)",
            summaryFr = "Un groupe de jeunes gens croyants refusa d'adorer les idoles d'un roi tyrannique et se réfugia dans une caverne avec leur chien en invoquant la miséricorde d'Allah. Allah les plongea dans un profond sommeil durant 309 années lunaires, préservant leurs corps et retournant leurs flancs, avant de les réveiller comme un signe éclatant de Sa puissance et de la vérité de la Résurrection.",
            summaryAr = "فتية آمنوا بربهم ورفضوا عبادة الأصنام في زمن ملك ظالم، فلجأوا إلى الكهف ومعهم كلبهم داعين الله أن يهيئ لهم من أمرهم رشدًا. فضرب الله على آذانهم في الكهف ثلاثمائة سنين وازدادوا تسعًا، ثم بعثهم ليعلم الناس أن وعد الله حق.",
            lessonsFr = "Lorsque le croyant quitte le mal pour préserver sa foi, Allah lui accorde un refuge inattendu et protège sa religion.",
            videoArchiveItemId = "aa_22_20160828",
            videoTrackIndex = 0,
            audioArchiveItemId = "qasas-quran_up-by-ayoub-islam",
            audioTrackIndex = 3
        ),
        QuranStoryItem(
            id = 2,
            titleFr = "Dhul-Qarnayn & Gog et Magog",
            titleAr = "ذو القرنين ويأجوج ومأجوج",
            subtitleFr = "Le roi juste qui bâtit la muraille de fer et de cuivre",
            surahName = "Sourate Al-Kahf (18)",
            quranReference = "Sourate Al-Kahf (18:83-98)",
            summaryFr = "Allah établit Dhul-Qarnayn sur terre et lui donna les moyens d'accomplir de grandes œuvres. Il voyagea vers le couchant puis vers le levant en établissant la justice. Arrivé entre deux montagnes où un peuple souffrait des ravages de Gog et Magog (Ya'juj et Ma'juj), il refusa leur tribut et construisit avec eux une immense muraille de blocs de fer recouverts de cuivre fondu, tout en attribuant ce succès uniquement à la miséricorde d'Allah.",
            summaryAr = "مكّن الله لذي القرنين في الأرض وآتاه من كل شيء سببًا، فطاف في الأرض ناشرًا العدل، حتى بلغ بين السدين حيث اشتكى إليه قوم من إفساد يأجوج ومأجوج، فبنى لهم ردمًا عظيمًا من زبر الحديد والنحاس المذاب، وردّ الفضل لله وحده.",
            lessonsFr = "Le pouvoir et la science sont une responsabilité au service de la justice, et le croyant reste humble face à ses réalisations.",
            videoArchiveItemId = "aa_22_20160828",
            videoTrackIndex = 1,
            audioArchiveItemId = "qasas-quran_up-by-ayoub-islam",
            audioTrackIndex = 4
        ),
        QuranStoryItem(
            id = 3,
            titleFr = "Musa et Al-Khidr",
            titleAr = "قصة موسى والخضر",
            subtitleFr = "La quête de la science cachée au confluent des deux mers",
            surahName = "Sourate Al-Kahf (18)",
            quranReference = "Sourate Al-Kahf (18:60-82)",
            summaryFr = "Le prophète Musa (عليه السلام) entreprit un long voyage pour rencontrer Al-Khidr, un serviteur à qui Allah avait accordé une science particulière. Au cours de leur cheminement, Al-Khidr accomplit trois actes apparemment incompréhensibles : il endommagea un bateau appartenant à de pauvres pêcheurs, ôta la vie à un jeune garçon rebelle et redressa gratuitement un mur dans un village inhospitalier. Il révéla ensuite la sagesse divine derrière chaque acte.",
            summaryAr = "رحل نبي الله موسى عليه السلام لطلب العلم عند العبد الصالح الخضر، فصاحبه في ثلاث وقائع: خرق السفينة، وقتل الغلام، وإقامة الجدار، ثم بيّن له الخضر الحكمة الإلهية الخفية وراء كل أمر وما فيه من رحمة وعدل.",
            lessonsFr = "La sagesse d'Allah dépasse la perception humaine immédiate : ce qui semble être une épreuve apparente cache souvent une protection immense.",
            videoArchiveItemId = "aa_22_20160828",
            videoTrackIndex = 18,
            audioArchiveItemId = "qasas-quran_up-by-ayoub-islam",
            audioTrackIndex = 4
        ),
        QuranStoryItem(
            id = 4,
            titleFr = "Luqman Al-Hakim",
            titleAr = "وصايا لقمان الحكيم لابنه",
            subtitleFr = "Les conseils d'or d'un père sage à son fils",
            surahName = "Sourate Luqman (31)",
            quranReference = "Sourate Luqman (31:12-19)",
            summaryFr = "Allah accorda la sagesse à Luqman et immortalisa dans le Coran les exhortations pleines de tendresse qu'il adressa à son fils : ne rien associer à Allah car le polythéisme est une immense injustice, être bienfaisant envers ses parents, accomplir la prière (Salat), ordonner le bien, patienter face aux épreuves, ne pas détourner le visage par orgueil et marcher avec modestie.",
            summaryAr = "آتى الله لقمان الحكمة وخلّد في القرآن وصاياه العظيمة لابنه: توحيد الله وعدم الشرك به، وبر الوالدين، وإقامة الصلاة، والأمر بالمعروف والنهي عن المنكر، والصبر، والتواضع في المشي وخفض الصوت.",
            lessonsFr = "L'éducation des enfants repose sur la douceur, le monothéisme pur, la piété filiale et l'humilité dans le comportement quotidien.",
            videoArchiveItemId = "aa_22_20160828",
            videoTrackIndex = 6,
            audioArchiveItemId = "qasas-quran_up-by-ayoub-islam",
            audioTrackIndex = 6
        ),
        QuranStoryItem(
            id = 5,
            titleFr = "Qarun (Coré)",
            titleAr = "قصة قارون",
            subtitleFr = "L'orgueil des trésors engloutis par la terre",
            surahName = "Sourate Al-Qasas (28)",
            quranReference = "Sourate Al-Qasas (28:76-82)",
            summaryFr = "Qarun faisait partie du peuple de Musa et possédait des trésors si immenses que leurs clés pesaient lourdement à un groupe d'hommes robustes. Les sages de son peuple lui conseillèrent de rechercher l'Au-delà avec ses biens et de ne pas semer la corruption, mais il répondit avec arrogance qu'il ne devait sa fortune qu'à sa propre science. Allah fit alors engloutir Qarun et sa demeure sous la terre.",
            summaryAr = "آتى الله قارون من الكنوز ما إن مفاتحه لتنوء بالعصبة أولي القوة، فنصحه قومه ألا يفرح ولا يبغي في الأرض، فاستكبر وقال إنما أوتيته على علم عندي، فخسف الله به وبداره الأرض فما كان له من فئة ينصرونه من دون الله.",
            lessonsFr = "La richesse est un dépôt d'Allah : la gratitude et la générosité la bénissent, tandis que l'ingratitude et l'arrogance causent sa perte.",
            videoArchiveItemId = "aa_22_20160828",
            videoTrackIndex = 17,
            audioArchiveItemId = "qasas-quran_up-by-ayoub-islam",
            audioTrackIndex = 5
        ),
        QuranStoryItem(
            id = 6,
            titleFr = "Les Gens du Fossé (Ashab Al-Ukhdud)",
            titleAr = "أصحاب الأخدود",
            subtitleFr = "Le jeune garçon croyant et la constance face à l'épreuve",
            surahName = "Sourate Al-Buruj (85)",
            quranReference = "Sourate Al-Buruj (85:1-10)",
            summaryFr = "Un jeune garçon découvrit la foi en Allah auprès d'un moine pieux et reçut par permission divine le don de guérir les aveugles et les malades. Le roi tyran tenta en vain de le faire périr, jusqu'à ce que le jeune homme lui dise qu'il ne pourrait le tuer qu'en prononçant : « Au nom d'Allah, le Seigneur de ce garçon ». À cet instant, toute la foule crut en Allah, et le roi fit creuser des fossés remplis de feu pour les croyants qui restèrent fermes jusqu'au bout.",
            summaryAr = "آمن غلام بربه وثبت على التوحيد حتى آمن الناس جميعًا برب الغلام، فشق الملك الظالم أخاديد من نار وألقى فيها المؤمنين الذين ثبتوا على إيمانهم ولم يفتنوا، فبشّرهم الله بجنات تجري من تحتها الأنهار وذلك الفوز الكبير.",
            lessonsFr = "La foi véritable donne au cœur une sérénité et un courage que nulle menace matérielle ne peut ébranler.",
            videoArchiveItemId = "aa_22_20160828",
            videoTrackIndex = 9,
            audioArchiveItemId = "qasas-quran_up-by-ayoub-islam",
            audioTrackIndex = 7
        ),
        QuranStoryItem(
            id = 7,
            titleFr = "Les Gens de l'Éléphant (Ashab Al-Fil)",
            titleAr = "أصحاب الفيل",
            subtitleFr = "Comment Allah protégea la Kaaba avant la naissance du Prophète ﷺ",
            surahName = "Sourate Al-Fil (105)",
            quranReference = "Sourate Al-Fil (105:1-5)",
            summaryFr = "L'année même de la naissance du Prophète Muhammad ﷺ, le gouverneur Abraha marcha sur La Mecque avec une immense armée précédée d'un éléphant afin de détruire la Kaaba. Lorsque l'éléphant refusa d'avancer vers la Maison Sacrée, Allah envoya des nuées d'oiseaux (Ababil) portant des pierres d'argile durcie qui anéantirent l'armée envahissante.",
            summaryAr = "زحف أبرهة بجيش عظيم يتقدمه الفيل لهدم الكعبة المشرفة، فبرك الفيل وامتنع عن التقدم نحو البيت الحرام، وأرسل الله عليهم طيرًا أبابيل ترميهم بحجارة من سجيل فجعلهم كعصف مأكول، وحفظ الله بيته الحرام.",
            lessonsFr = "Allah veille sur Ses sanctuaires et déjoue les plans des orgueilleux par les créatures les plus humbles.",
            videoArchiveItemId = "aa_22_20160828",
            videoTrackIndex = 8,
            audioArchiveItemId = "qasas-quran_up-by-ayoub-islam",
            audioTrackIndex = 7
        ),
        QuranStoryItem(
            id = 8,
            titleFr = "Talut et Jalut (Saül et Goliath)",
            titleAr = "قصة طالوت وجالوت",
            subtitleFr = "La victoire d'une petite troupe endurante par la permission d'Allah",
            surahName = "Sourate Al-Baqara (2)",
            quranReference = "Sourate Al-Baqara (2:246-251)",
            summaryFr = "Allah désigna Talut comme roi pour guider les Fils d'Israël face à l'armée redoutable de Jalut (Goliath). Après l'épreuve de la rivière qui distingua les croyants sincères des hésitants, la petite troupe des croyants invoqua Allah avec constance : « Seigneur, déverse sur nous l'endurance, affermis nos pas et donne-nous la victoire ». Le jeune Dawud tua Jalut par la permission d'Allah.",
            summaryAr = "اصطفى الله طالوت ملكًا على بني إسرائيل وزاده بسطة في العلم والجسم، فخرج بجيشه وابتلاهم الله بالنهر، فثبتت الفئة المؤمنة القليلة ودعوا الله بالصبر والثبات، فهزموهم بإذن الله وقتل داود جالوت.",
            lessonsFr = "« Combien de fois une troupe peu nombreuse a-t-elle, par la grâce d'Allah, vaincu une troupe très nombreuse ! Et Allah est avec les endurants. »",
            videoArchiveItemId = "aa_22_20160828",
            videoTrackIndex = 13,
            audioArchiveItemId = "qasas-quran_up-by-ayoub-islam",
            audioTrackIndex = 1
        ),
        QuranStoryItem(
            id = 9,
            titleFr = "Les Propriétaires du Verger (Ashab Al-Janna)",
            titleAr = "أصحاب الجنة",
            subtitleFr = "La leçon de l'aumône et du partage avec les nécessiteux",
            surahName = "Sourate Al-Qalam (68)",
            quranReference = "Sourate Al-Qalam (68:17-33)",
            summaryFr = "Un homme pieux possédait un verger fertile dont il partageait toujours une part des récoltes avec les pauvres. Après sa mort, ses fils décidèrent de récolter les fruits dès l'aube en cachette afin de ne rien donner aux nécessiteux, sans dire « In sha Allah ». Durant la nuit, un fléau envoyé par Allah ravagea le jardin. Au matin, reconnaissant leur faute, ils se repentirent sincèrement.",
            summaryAr = "ورث إخوة بستانًا مثمرًا عن أبيهم الصالح الذي كان يتصدق منه على الفقراء، فعزموا على قطف ثماره مبكرين لمنع المساكين منه ولم يستثنوا بمشيئة الله، فأصاب البستان طائف من ربك فأصبح كالصريم، فتابوا واستغفروا ربهم.",
            lessonsFr = "L'aumône ne diminue jamais la richesse ; au contraire, priver les pauvres de leur droit attire la perte de la bénédiction.",
            videoArchiveItemId = "aa_22_20160828",
            videoTrackIndex = 20,
            audioArchiveItemId = "qasas-quran_up-by-ayoub-islam",
            audioTrackIndex = 7
        ),
        QuranStoryItem(
            id = 10,
            titleFr = "La Vache des Fils d'Israël",
            titleAr = "قصة بقرة بني إسرائيل",
            subtitleFr = "La soumission prompte aux commandements d'Allah",
            surahName = "Sourate Al-Baqara (2)",
            quranReference = "Sourate Al-Baqara (2:67-73)",
            summaryFr = "Lorsqu'un meurtre mystérieux eut lieu parmi les Fils d'Israël, Allah leur ordonna par l'intermédiaire de Musa d'immoler une vache. Au lieu d'obéir simplement, ils multiplièrent les questions sur son âge, sa couleur et ses caractéristiques, rendant la tâche toujours plus difficile. Lorsqu'ils l'immolèrent enfin et frappèrent le défunt d'un morceau de celle-ci, Allah lui redonna vie pour désigner le coupable.",
            summaryAr = "أمر الله بني إسرائيل على لسان موسى عليه السلام بذبح بقرة ليكشف لهم قاتل القتيل، فكثر سؤالهم وتعنتهم في أوصافها فشدد الله عليهم، فلما ذبحوها وضربوا القتيل ببعضها أحياه الله فأخبر عن قاتله.",
            lessonsFr = "L'obéissance spontanée et confiante aux ordres d'Allah apporte la facilité et la bénédiction.",
            videoArchiveItemId = "aa_22_20160828",
            videoTrackIndex = 17,
            audioArchiveItemId = "qasas-quran_up-by-ayoub-islam",
            audioTrackIndex = 0
        )
    )

}
