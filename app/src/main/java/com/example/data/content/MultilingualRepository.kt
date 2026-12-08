package com.example.data.content

import androidx.compose.runtime.compositionLocalOf
import java.util.Locale

data class IndianLanguage(
    val code: String,
    val englishName: String,
    val nativeName: String,
    val script: String,
    val isRtl: Boolean = false,
    val ttsLocaleTag: String = "en-IN",
    val packSizeKb: Int = 420,
    val preinstalled: Boolean = false
)

data class AppStrings(
    val languageCode: String,
    val appTitle: String,
    val tagline: String,
    val navHome: String,
    val navTopics: String,
    val navDiscuss: String,
    val navAi: String,
    val navMore: String,
    val secAbout: String,
    val secTopics: String,
    val secSearch: String,
    val secPrep: String,
    val secLiveGd: String,
    val secDebate: String,
    val secIdeas: String,
    val secFacts: String,
    val secInitiatives: String,
    val secQuiz: String,
    val secSpeech: String,
    val secCompetition: String,
    val secNotes: String,
    val secLanguage: String,
    val offlineReady: String,
    val onlineRequired: String,
    val searchPlaceholder: String,
    val backLabel: String,
    val saveLabel: String,
    val shareExportLabel: String,
    val disclaimerShort: String
)

val LocalAppStrings = compositionLocalOf { MultilingualRepository.stringsFor("en") }

object MultilingualRepository {
    // English + all 22 languages in the Eighth Schedule of the Constitution of India
    val allLanguages: List<IndianLanguage> = listOf(
        IndianLanguage("en", "English", "English", "Latin", false, "en-IN", 320, true),
        IndianLanguage("hi", "Hindi", "हिन्दी", "Devanagari", false, "hi-IN", 480, true),
        IndianLanguage("as", "Assamese", "অসমীয়া", "Bengali-Assamese", false, "as-IN", 450),
        IndianLanguage("bn", "Bengali", "বাংলা", "Bengali", false, "bn-IN", 470, true),
        IndianLanguage("brx", "Bodo", "बड़ो", "Devanagari", false, "hi-IN", 390),
        IndianLanguage("doi", "Dogri", "डोगरी", "Devanagari", false, "hi-IN", 390),
        IndianLanguage("gu", "Gujarati", "ગુજરાતી", "Gujarati", false, "gu-IN", 460),
        IndianLanguage("kn", "Kannada", "ಕನ್ನಡ", "Kannada", false, "kn-IN", 460),
        IndianLanguage("ks", "Kashmiri", "کٲشُر", "Perso-Arabic", true, "ur-IN", 410),
        IndianLanguage("kok", "Konkani", "कोंकणी", "Devanagari", false, "mr-IN", 400),
        IndianLanguage("mai", "Maithili", "मैथिली", "Devanagari", false, "hi-IN", 400),
        IndianLanguage("ml", "Malayalam", "മലയാളം", "Malayalam", false, "ml-IN", 470),
        IndianLanguage("mni", "Manipuri", "মৈতৈলোন্", "Bengali / Meitei", false, "bn-IN", 410),
        IndianLanguage("mr", "Marathi", "मराठी", "Devanagari", false, "mr-IN", 460),
        IndianLanguage("ne", "Nepali", "नेपाली", "Devanagari", false, "ne-NP", 420),
        IndianLanguage("or", "Odia", "ଓଡ଼ିଆ", "Odia", false, "or-IN", 450),
        IndianLanguage("pa", "Punjabi", "ਪੰਜਾਬੀ", "Gurmukhi", false, "pa-IN", 450),
        IndianLanguage("sa", "Sanskrit", "संस्कृतम्", "Devanagari", false, "sa-IN", 430),
        IndianLanguage("sat", "Santali", "ᱥᱟᱱᱛᱟᱲᱤ", "Ol Chiki", false, "en-IN", 380),
        IndianLanguage("sd", "Sindhi", "سنڌي", "Perso-Arabic", true, "ur-IN", 410),
        IndianLanguage("ta", "Tamil", "தமிழ்", "Tamil", false, "ta-IN", 470, true),
        IndianLanguage("te", "Telugu", "తెలుగు", "Telugu", false, "te-IN", 470),
        IndianLanguage("ur", "Urdu", "اردو", "Perso-Arabic", true, "ur-IN", 460)
    )

    fun findLanguage(code: String): IndianLanguage =
        allLanguages.firstOrNull { it.code == code } ?: allLanguages.first()

    fun localeFor(code: String): Locale = Locale.forLanguageTag(findLanguage(code).ttsLocaleTag)

    private val en = AppStrings(
        languageCode = "en",
        appTitle = "Viksit Bharat 2047",
        tagline = "Think Together • Discuss Together • Develop Together",
        navHome = "Home",
        navTopics = "Topics",
        navDiscuss = "Discuss",
        navAi = "AI Guide",
        navMore = "Hub",
        secAbout = "About Viksit Bharat 2047",
        secTopics = "Group Discussion Topics",
        secSearch = "Search Any Topic",
        secPrep = "Discussion Preparation",
        secLiveGd = "Live Group Discussion",
        secDebate = "Debate & Argument",
        secIdeas = "Ideas & Innovations",
        secFacts = "Facts & Statistics",
        secInitiatives = "Government Initiatives",
        secQuiz = "Quiz & Knowledge Test",
        secSpeech = "Speech Preparation",
        secCompetition = "Discussion Competition",
        secNotes = "Saved Notes & Bookmarks",
        secLanguage = "Language Selection",
        offlineReady = "Offline Ready",
        onlineRequired = "Internet Required",
        searchPlaceholder = "Search 600+ topics or enter any topic...",
        backLabel = "Back",
        saveLabel = "Save",
        shareExportLabel = "Export & Share",
        disclaimerShort = "Independent educational dialogue platform • Not affiliated with the Government of India."
    )

    private val hi = en.copy(
        languageCode = "hi",
        appTitle = "विकसित भारत 2047",
        tagline = "साथ सोचें • साथ चर्चा करें • साथ विकास करें",
        navHome = "होम",
        navTopics = "विषय",
        navDiscuss = "चर्चा",
        navAi = "एआई सहायक",
        navMore = "हब",
        secAbout = "विकसित भारत 2047 परिचय",
        secTopics = "समूह चर्चा विषय",
        secSearch = "कोई भी विषय खोजें",
        secPrep = "चर्चा की तैयारी",
        secLiveGd = "लाइव समूह चर्चा",
        secDebate = "वाद-विवाद और तर्क",
        secIdeas = "विचार और नवाचार",
        secFacts = "तथ्य और आंकड़े",
        secInitiatives = "सरकारी पहल",
        secQuiz = "क्विज़ और ज्ञान परीक्षा",
        secSpeech = "भाषण की तैयारी",
        secCompetition = "चर्चा प्रतियोगिता",
        secNotes = "सहेजे गए नोट्स और बुकमार्क",
        secLanguage = "भाषा चयन",
        offlineReady = "ऑफ़लाइन उपलब्ध",
        onlineRequired = "इंटरनेट आवश्यक",
        searchPlaceholder = "600+ विषय खोजें या कोई नया विषय लिखें...",
        backLabel = "वापस",
        saveLabel = "सहेजें",
        shareExportLabel = "निर्यात व साझा करें",
        disclaimerShort = "स्वतंत्र शैक्षणिक मंच • भारत सरकार से संबद्ध नहीं।"
    )

    private val bn = en.copy(
        languageCode = "bn",
        appTitle = "বিকশিত ভারত ২০৪৭",
        tagline = "একসাথে ভাবুন • একসাথে আলোচনা করুন • একসাথে গড়ুন",
        navHome = "হোম",
        navTopics = "বিষয়",
        navDiscuss = "আলোচনা",
        navAi = "এআই সহায়ক",
        navMore = "হাব",
        secAbout = "বিকশিত ভারত ২০৪৭ পরিচিতি",
        secTopics = "দলগত আলোচনার বিষয়",
        secSearch = "যেকোনো বিষয় খুঁজুন",
        secPrep = "আলোচনার প্রস্তুতি",
        secLiveGd = "লাইভ দলগত আলোচনা",
        secDebate = "বিতর্ক ও যুক্তি",
        secIdeas = "ভাবনা ও উদ্ভাবন",
        secFacts = "তথ্য ও পরিসংখ্যান",
        secInitiatives = "সরকারি উদ্যোগ",
        secQuiz = "কুইজ ও জ্ঞান পরীক্ষা",
        secSpeech = "বক্তৃতার প্রস্তুতি",
        secCompetition = "আলোচনা প্রতিযোগিতা",
        secNotes = "সংরক্ষিত নোট ও বুকমার্ক",
        secLanguage = "ভাষা নির্বাচন",
        offlineReady = "অফলাইন প্রস্তুত",
        onlineRequired = "ইন্টারনেট প্রয়োজন",
        searchPlaceholder = "৬০০+ বিষয় খুঁজুন বা নতুন বিষয় লিখুন...",
        disclaimerShort = "স্বাধীন শিক্ষামূলক মঞ্চ • ভারত সরকারের সাথে যুক্ত নয়।"
    )

    private val ta = en.copy(
        languageCode = "ta",
        appTitle = "வளர்ச்சியடைந்த பாரதம் 2047",
        tagline = "ஒன்றாக சிந்திப்போம் • ஒன்றாக விவாதிப்போம் • ஒன்றாக வளர்வோம்",
        navHome = "முகப்பு",
        navTopics = "தலைப்புகள்",
        navDiscuss = "விவாதம்",
        navAi = "AI உதவியாளர்",
        navMore = "மையம்",
        secAbout = "வளர்ச்சியடைந்த பாரதம் 2047 பற்றி",
        secTopics = "குழு விவாதத் தலைப்புகள்",
        secSearch = "எந்தத் தலைப்பையும் தேடுங்கள்",
        secPrep = "விவாதத் தயாரிப்பு",
        secLiveGd = "நேரடி குழு விவாதம்",
        secDebate = "விவாதம் மற்றும் வாதங்கள்",
        secIdeas = "யோசனைகள் மற்றும் புதுமைகள்",
        secFacts = "உண்மைகள் & புள்ளிவிவரங்கள்",
        secInitiatives = "அரசுத் திட்டங்கள்",
        secQuiz = "வினாடி வினா & அறிவுத் தேர்வு",
        secSpeech = "பேச்சுத் தயாரிப்பு",
        secCompetition = "விவாதப் போட்டி",
        secNotes = "சேமித்த குறிப்புகள்",
        secLanguage = "மொழித் தேர்வு",
        offlineReady = "ஆஃப்லைன் தயார்",
        onlineRequired = "இணையம் தேவை",
        disclaimerShort = "சுயாதீன கல்வி விவாதத் தளம் • இந்திய அரசுடன் தொடர்புடையதல்ல."
    )

    private val te = en.copy(
        languageCode = "te",
        appTitle = "వికసిత భారత్ 2047",
        tagline = "కలిసి ఆలోచిద్దాం • కలిసి చర్చిద్దాం • కలిసి అభివృద్ధి చెందుదాం",
        navHome = "హోమ్",
        navTopics = "అంశాలు",
        navDiscuss = "చర్చ",
        navAi = "AI సహాయకుడు",
        navMore = "హబ్",
        secAbout = "వికసిత భారత్ 2047 గురించి",
        secTopics = "సమూహ చర్చ అంశాలు",
        secSearch = "ఏదైనా అంశాన్ని వెతకండి",
        secPrep = "చర్చ సన్నద్ధత",
        secLiveGd = "లైవ్ గ్రూప్ డిస్కషన్",
        secDebate = "వాదప్రతివాదాలు",
        secIdeas = "ఆలోచనలు & ఆవిష్కరణలు",
        secFacts = "వాస్తవాలు & గణాంకాలు",
        secInitiatives = "ప్రభుత్వ కార్యక్రమాలు",
        secQuiz = "క్విజ్ & జ్ఞాన పరీక్ష",
        secSpeech = "ప్రసంగ సన్నద్ధత",
        secCompetition = "చర్చ పోటీ",
        secNotes = "సేవ్ చేసిన నోట్స్",
        secLanguage = "భాష ఎంపిక",
        offlineReady = "ఆఫ్‌లైన్ సిద్ధం",
        onlineRequired = "ఇంటర్నెట్ అవసరం"
    )

    private val mr = en.copy(
        languageCode = "mr",
        appTitle = "विकसित भारत 2047",
        tagline = "एकत्र विचार करा • एकत्र चर्चा करा • एकत्र विकास करा",
        navHome = "मुख्यपृष्ठ",
        navTopics = "विषय",
        navDiscuss = "चर्चा",
        navAi = "AI मार्गदर्शक",
        navMore = "हब",
        secAbout = "विकसित भारत 2047 विषयी",
        secTopics = "गटचर्चा विषय",
        secSearch = "कोणताही विषय शोधा",
        secPrep = "चर्चेची तयारी",
        secLiveGd = "थेट गटचर्चा",
        secDebate = "वादविवाद व युक्तिवाद",
        secIdeas = "कल्पना व नवकल्पना",
        secFacts = "तथ्ये व आकडेवारी",
        secInitiatives = "शासकीय उपक्रम",
        secQuiz = "प्रश्नमंजुषा व ज्ञान चाचणी",
        secSpeech = "भाषण तयारी",
        secCompetition = "चर्चा स्पर्धा",
        secNotes = "जतन केलेल्या नोंदी",
        secLanguage = "भाषा निवड",
        offlineReady = "ऑफलाइन उपलब्ध",
        onlineRequired = "इंटरनेट आवश्यक"
    )

    private val gu = en.copy(
        languageCode = "gu",
        appTitle = "વિકસિત ભારત 2047",
        tagline = "સાથે વિચારો • સાથે ચર્ચા કરો • સાથે વિકાસ કરો",
        navHome = "હોમ",
        navTopics = "વિષયો",
        navDiscuss = "ચર્ચા",
        navAi = "AI સહાયક",
        navMore = "હબ",
        secAbout = "વિકસિત ભારત 2047 પરિચય",
        secTopics = "જૂથ ચર્ચા વિષયો",
        secSearch = "કોઈપણ વિષય શોધો",
        secPrep = "ચર્ચાની તૈયારી",
        secLiveGd = "લાઇવ જૂથ ચર્ચા",
        secDebate = "વાદવિવાદ અને દલીલો",
        secIdeas = "વિચારો અને નવીનતા",
        secFacts = "તથ્યો અને આંકડા",
        secInitiatives = "સરકારી પહેલ",
        secQuiz = "ક્વિઝ અને જ્ઞાન કસોટી",
        secSpeech = "ભાષણ તૈયારી",
        secCompetition = "ચર્ચા સ્પર્ધા",
        secNotes = "સાચવેલી નોંધો",
        secLanguage = "ભાષા પસંદગી",
        offlineReady = "ઓફલાઇન તૈયાર",
        onlineRequired = "ઇન્ટરનેટ જરૂરી"
    )

    private val kn = en.copy(
        languageCode = "kn",
        appTitle = "ವಿಕಸಿತ ಭಾರತ 2047",
        tagline = "ಒಟ್ಟಾಗಿ ಯೋಚಿಸಿ • ಒಟ್ಟಾಗಿ ಚರ್ಚಿಸಿ • ಒಟ್ಟಾಗಿ ಅಭಿವೃದ್ಧಿ ಹೊಂದಿ",
        navHome = "ಮುಖಪುಟ",
        navTopics = "ವಿಷಯಗಳು",
        navDiscuss = "ಚರ್ಚೆ",
        navAi = "AI ಮಾರ್ಗದರ್ಶಿ",
        navMore = "ಕೇಂದ್ರ",
        secAbout = "ವಿಕಸಿತ ಭಾರತ 2047 ಬಗ್ಗೆ",
        secTopics = "ಗುಂಪು ಚರ್ಚೆ ವಿಷಯಗಳು",
        secSearch = "ಯಾವುದೇ ವಿಷಯ ಹುಡುಕಿ",
        secPrep = "ಚರ್ಚೆ ಸಿದ್ಧತೆ",
        secLiveGd = "ನೇರ ಗುಂಪು ಚರ್ಚೆ",
        secDebate = "ವಾದ-ವಿವಾದ",
        secIdeas = "ಆಲೋಚನೆಗಳು ಮತ್ತು ಆವಿಷ್ಕಾರ",
        secFacts = "ಸತ್ಯಗಳು ಮತ್ತು ಅಂಕಿಅಂಶ",
        secInitiatives = "ಸರ್ಕಾರಿ ಯೋಜನೆಗಳು",
        secQuiz = "ರಸಪ್ರಶ್ನೆ ಮತ್ತು ಪರೀಕ್ಷೆ",
        secSpeech = "ಭಾಷಣ ಸಿದ್ಧತೆ",
        secCompetition = "ಚರ್ಚಾ ಸ್ಪರ್ಧೆ",
        secNotes = "ಉಳಿಸಿದ ಟಿಪ್ಪಣಿಗಳು",
        secLanguage = "ಭಾಷೆ ಆಯ್ಕೆ"
    )

    private val ml = en.copy(
        languageCode = "ml",
        appTitle = "വികസിത ഭാരതം 2047",
        tagline = "ഒന്നിച്ചു ചിന്തിക്കാം • ഒന്നിച്ചു ചർച്ച ചെയ്യാം • ഒന്നിച്ചു വളരാം",
        navHome = "ഹോം",
        navTopics = "വിഷയങ്ങൾ",
        navDiscuss = "ചർച്ച",
        navAi = "AI സഹായി",
        navMore = "ഹബ്",
        secAbout = "വികസിത ഭാരതം 2047 കുറിച്ച്",
        secTopics = "ഗ്രൂപ്പ് ചർച്ചാ വിഷയങ്ങൾ",
        secSearch = "ഏത് വിഷയവും തിരയുക",
        secPrep = "ചർച്ചാ തയ്യാറെടുപ്പ്",
        secLiveGd = "തത്സമയ ഗ്രൂപ്പ് ചർച്ച",
        secDebate = "സംവാദവും വാദങ്ങളും",
        secIdeas = "ആശയങ്ങളും നവീകരണവും",
        secFacts = "വസ്തുതകളും കണക്കുകളും",
        secInitiatives = "സർക്കാർ പദ്ധതികൾ",
        secQuiz = "ക്വിസും അറിവ് പരിശോധനയും",
        secSpeech = "പ്രസംഗ തയ്യാറെടുപ്പ്",
        secCompetition = "ചർച്ചാ മത്സരം",
        secNotes = "സേവ് ചെയ്ത കുറിപ്പുകൾ",
        secLanguage = "ഭാഷ തിരഞ്ഞെടുക്കുക"
    )

    private val pa = en.copy(
        languageCode = "pa",
        appTitle = "ਵਿਕਸਿਤ ਭਾਰਤ 2047",
        tagline = "ਮਿਲ ਕੇ ਸੋਚੋ • ਮਿਲ ਕੇ ਚਰਚਾ ਕਰੋ • ਮਿਲ ਕੇ ਵਿਕਾਸ ਕਰੋ",
        navHome = "ਹੋਮ",
        navTopics = "ਵਿਸ਼ੇ",
        navDiscuss = "ਚਰਚਾ",
        navAi = "AI ਸਹਾਇਕ",
        navMore = "ਹੱਬ",
        secAbout = "ਵਿਕਸਿਤ ਭਾਰਤ 2047 ਬਾਰੇ",
        secTopics = "ਸਮੂਹ ਚਰਚਾ ਵਿਸ਼ੇ",
        secSearch = "ਕੋਈ ਵੀ ਵਿਸ਼ਾ ਖੋਜੋ",
        secPrep = "ਚਰਚਾ ਦੀ ਤਿਆਰੀ",
        secLiveGd = "ਲਾਈਵ ਸਮੂਹ ਚਰਚਾ",
        secDebate = "ਬਹਿਸ ਅਤੇ ਤਰਕ",
        secIdeas = "ਵਿਚਾਰ ਅਤੇ ਨਵੀਨਤਾ",
        secFacts = "ਤੱਥ ਅਤੇ ਅੰਕੜੇ",
        secInitiatives = "ਸਰਕਾਰੀ ਪਹਿਲਕਦਮੀਆਂ",
        secQuiz = "ਕੁਇਜ਼ ਅਤੇ ਗਿਆਨ ਟੈਸਟ",
        secSpeech = "ਭਾਸ਼ਣ ਤਿਆਰੀ",
        secCompetition = "ਚਰਚਾ ਮੁਕਾਬਲਾ",
        secNotes = "ਸੰਭਾਲੇ ਨੋਟਸ",
        secLanguage = "ਭਾਸ਼ਾ ਚੋਣ"
    )

    private val orLang = en.copy(
        languageCode = "or",
        appTitle = "ବିକଶିତ ଭାରତ ୨୦୪୭",
        tagline = "ଏକାଠି ଭାବନ୍ତୁ • ଏକାଠି ଆଲୋଚନା କରନ୍ତୁ • ଏକାଠି ଗଢ଼ନ୍ତୁ",
        navHome = "ମୂଳପୃଷ୍ଠା",
        navTopics = "ବିଷୟ",
        navDiscuss = "ଆଲୋଚନା",
        navAi = "AI ସହାୟକ",
        navMore = "କେନ୍ଦ୍ର",
        secAbout = "ବିକଶିତ ଭାରତ ୨୦୪୭ ବିଷୟରେ",
        secTopics = "ଦଳଗତ ଆଲୋଚନା ବିଷୟ",
        secSearch = "ଯେକୌଣସି ବିଷୟ ଖୋଜନ୍ତୁ",
        secPrep = "ଆଲୋଚନା ପ୍ରସ୍ତୁତି",
        secLiveGd = "ଲାଇଭ୍ ଦଳଗତ ଆଲୋଚନା",
        secDebate = "ତର୍କ ଏବଂ ଯୁକ୍ତି",
        secIdeas = "ଚିନ୍ତାଧାରା ଏବଂ ନବସୃଜନ",
        secFacts = "ତଥ୍ୟ ଏବଂ ପରିସଂଖ୍ୟାନ",
        secInitiatives = "ସରକାରୀ ଯୋଜନା",
        secQuiz = "କୁଇଜ୍ ଏବଂ ଜ୍ଞାନ ପରୀକ୍ଷା",
        secSpeech = "ଭାଷଣ ପ୍ରସ୍ତୁତି",
        secCompetition = "ଆଲୋଚନା ପ୍ରତିଯୋଗିତା",
        secNotes = "ସଂରକ୍ଷିତ ନୋଟ୍ସ",
        secLanguage = "ଭାଷା ଚୟନ"
    )

    private val ur = en.copy(
        languageCode = "ur",
        appTitle = "وکست بھارت 2047",
        tagline = "ساتھ سوچیں • ساتھ گفتگو کریں • ساتھ ترقی کریں",
        navHome = "ہوم",
        navTopics = "موضوعات",
        navDiscuss = "گفتگو",
        navAi = "AI معاون",
        navMore = "حب",
        secAbout = "وکست بھارت 2047 کا تعارف",
        secTopics = "گروپ ڈسکشن موضوعات",
        secSearch = "کوئی بھی موضوع تلاش کریں",
        secPrep = "گفتگو کی تیاری",
        secLiveGd = "لائیو گروپ ڈسکشن",
        secDebate = "مباحثہ اور دلائل",
        secIdeas = "خیالات اور اختراعات",
        secFacts = "حقائق اور اعدادوشمار",
        secInitiatives = "حکومتی اقدامات",
        secQuiz = "کوئز اور علمی امتحان",
        secSpeech = "تقریر کی تیاری",
        secCompetition = "گفتگو مقابلہ",
        secNotes = "محفوظ نوٹس اور بُک مارکس",
        secLanguage = "زبان کا انتخاب",
        offlineReady = "آف لائن دستیاب",
        onlineRequired = "انٹرنیٹ درکار ہے",
        searchPlaceholder = "600+ موضوعات تلاش کریں یا نیا موضوع لکھیں...",
        disclaimerShort = "آزاد تعلیمی پلیٹ فارم • حکومت ہند سے منسلک نہیں۔"
    )

    private val asLang = en.copy(
        languageCode = "as",
        appTitle = "বিকশিত ভাৰত ২০৪৭",
        tagline = "একেলগে চিন্তা কৰক • একেলগে আলোচনা কৰক • একেলগে বিকাশ কৰক",
        secTopics = "দলীয় আলোচনাৰ বিষয়",
        secLiveGd = "লাইভ দলীয় আলোচনা",
        secQuiz = "কুইজ আৰু জ্ঞান পৰীক্ষা",
        secLanguage = "ভাষা নিৰ্বাচন"
    )

    private val sa = en.copy(
        languageCode = "sa",
        appTitle = "विकसितं भारतम् २०४७",
        tagline = "सह चिन्तयामः • सह चर्चामः • सह वर्धामहे",
        navHome = "गृहम्",
        navTopics = "विषयाः",
        navDiscuss = "चर्चा",
        navAi = "AI सहायकः",
        navMore = "केन्द्रम्",
        secAbout = "विकसितं भारतम् २०४७ परिचयः",
        secTopics = "समूहचर्चा-विषयाः",
        secSearch = "विषयान्वेषणम्",
        secQuiz = "प्रश्नोत्तरी",
        secLanguage = "भाषाचयनम्"
    )

    private val ne = hi.copy(
        languageCode = "ne",
        appTitle = "विकसित भारत २०४७",
        tagline = "सँगै सोचौं • सँगै छलफल गरौं • सँगै विकास गरौं",
        secTopics = "समूह छलफलका विषयहरू",
        secLanguage = "भाषा छनोट"
    )

    private val kok = mr.copy(
        languageCode = "kok",
        appTitle = "विकसित भारत 2047",
        tagline = "एकठांय विचार करात • एकठांय चर्चा करात • एकठांय विकास करात",
        secLanguage = "भास निवड"
    )

    private val mai = hi.copy(
        languageCode = "mai",
        appTitle = "विकसित भारत 2047",
        tagline = "संगहि सोचू • संगहि चर्चा करू • संगहि विकास करू",
        secLanguage = "भाषा चयन"
    )

    private val brx = hi.copy(
        languageCode = "brx",
        appTitle = "बिकसित भारत 2047",
        tagline = "लोगोसे सान • लोगोसे सावराय • लोगोसे जौगा",
        secLanguage = "राव सायखनाय"
    )

    private val doi = hi.copy(
        languageCode = "doi",
        appTitle = "विकसित भारत 2047",
        tagline = "कट्टे सोचो • कट्टे चर्चा करो • कट्टे विकास करो",
        secLanguage = "भाशा चोन"
    )

    private val ks = ur.copy(
        languageCode = "ks",
        appTitle = "وکست بھارت 2047",
        tagline = "سٲتھی سوچو • سٲتھی کتھ کٔریو • سٲتھی ترقی کٔریو",
        secLanguage = "زبانُک انتخاب"
    )

    private val sd = ur.copy(
        languageCode = "sd",
        appTitle = "وکست ڀارت 2047",
        tagline = "گڏجي سوچيو • گڏجي بحث ڪريو • گڏجي ترقي ڪريو",
        secLanguage = "ٻوليءَ جي چونڊ"
    )

    private val mni = bn.copy(
        languageCode = "mni",
        appTitle = "বিকশিত ভারত ২০৪৭",
        tagline = "পুননা খনমিন্নসি • পুননা খন্নমিন্নসি • পুননা চাওখৎমিন্নসি",
        secLanguage = "লোল খনবা"
    )

    private val sat = en.copy(
        languageCode = "sat",
        appTitle = "ᱵᱤᱠᱥᱤᱛ ᱵᱷᱟᱨᱚᱛ 2047",
        tagline = "ᱢᱤᱫ ᱥᱟᱶᱛᱮ ᱩᱭᱦᱟᱹᱨ • ᱢᱤᱫ ᱥᱟᱶᱛᱮ ᱜᱟᱞᱢᱟᱨᱟᱣ • ᱢᱤᱫ ᱥᱟᱶᱛᱮ ᱩᱛᱱᱟᱹᱣ",
        secLanguage = "ᱯᱟᱹᱨᱥᱤ ᱵᱟᱪᱷᱟᱣ"
    )

    private val map: Map<String, AppStrings> = mapOf(
        "en" to en, "hi" to hi, "bn" to bn, "ta" to ta, "te" to te,
        "mr" to mr, "gu" to gu, "kn" to kn, "ml" to ml, "pa" to pa,
        "or" to orLang, "ur" to ur, "as" to asLang, "sa" to sa,
        "ne" to ne, "kok" to kok, "mai" to mai, "brx" to brx,
        "doi" to doi, "ks" to ks, "sd" to sd, "mni" to mni, "sat" to sat
    )

    fun stringsFor(code: String): AppStrings = map[code] ?: en
}
