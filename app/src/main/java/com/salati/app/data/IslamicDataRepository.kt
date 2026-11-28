package com.salati.app.data

import android.content.Context
import com.salati.app.model.AyahItem
import com.salati.app.model.CityOption
import com.salati.app.model.DhikrItem
import com.salati.app.model.HadithItem
import com.salati.app.model.SurahInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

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
}
