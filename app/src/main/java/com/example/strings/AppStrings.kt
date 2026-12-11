package com.example.strings

import com.example.model.AppLanguage
import com.example.model.LocalizedText

object AppStrings {
    val brandTitle = LocalizedText(
        en = "ZERO TO GULF – JOB SUCCESS",
        hi = "ZERO TO GULF – JOB SUCCESS",
        mr = "ZERO TO GULF – JOB SUCCESS"
    )
    val tagline = LocalizedText(
        en = "Your Complete Gulf Job Guide",
        hi = "खाड़ी देशों में नौकरी की पूरी मार्गदर्शिका",
        mr = "आखाती देशांतील नोकरीसाठी संपूर्ण मार्गदर्शक"
    )

    // Bottom Navigation Tabs (5 tabs)
    val navHome = LocalizedText("Home", "होम", "होम")
    val navLearn = LocalizedText("Learn", "सीखें", "शिका")
    val navAi = LocalizedText("AI Assistant", "AI सहायक", "AI मदत")
    val navSaved = LocalizedText("Saved", "सेव्ड", "जतन")
    val navProfile = LocalizedText("Profile", "प्रोफ़ाइल", "प्रोफाइल")

    // Auth / Onboarding
    val authHeadline = LocalizedText(
        en = "Prepare Safely for Your Gulf Career",
        hi = "खाड़ी देश में सुरक्षित करियर की तैयारी करें",
        mr = "आखाती देशातील सुरक्षित करिअरची तयारी करा"
    )
    val authSubtitle = LocalizedText(
        en = "Build a Gulf-ready CV, verify visa steps, calculate savings, and spot job scams—in English, Hindi, and Marathi.",
        hi = "गल्फ़ मानक सीवी बनाएं, वीज़ा चरण जांचें, बचत जोड़ें और धोखाधड़ी पहचानें — हिंदी, मराठी और अंग्रेज़ी में।",
        mr = "गल्फ-रेडी सीव्ही बनवा, व्हिसा प्रक्रिया तपासा, बचत मोजा आणि फसवणूक ओळखा — हिंदी, मराठी आणि इंग्रजीत."
    )
    val signInWithGoogle = LocalizedText(
        en = "Continue with Google",
        hi = "Google से आगे बढ़ें",
        mr = "Google सह सुरू करा"
    )
    val authTrustNote = LocalizedText(
        en = "Syncs your CVs, checklist, and saved guides securely to your Google account. No fake job ads.",
        hi = "आपका सीवी, चेकलिस्ट और सेव किए गए गाइड सुरक्षित रूप से Google खाते से सिंक होते हैं। कोई फर्जी नौकरी विज्ञापन नहीं।",
        mr = "तुमचा सीव्ही, चेकलिस्ट आणि जतन केलेली माहिती सुरक्षितपणे Google खात्याशी सिंक होते. कोणतीही बनावट नोकरी जाहिरात नाही."
    )

    // Home Screen
    val welcomeMorning = LocalizedText("Namaste", "नमस्ते", "नमस्कार")
    val bannerBadge = LocalizedText("STEP-BY-STEP CAREER GUIDE", "कदम-दर-कदम गाइड", "टप्प्याटप्प्याने मार्गदर्शन")
    val bannerTitle = LocalizedText(
        en = "Start Your Safe Gulf Journey",
        hi = "सुरक्षित गल्फ़ करियर की शुरुआत करें",
        mr = "सुरक्षित आखाती करिअरची सुरुवात करा"
    )
    val bannerSubtitle = LocalizedText(
        en = "CV Builder • Visa Check • Scam Protection",
        hi = "सीवी मेकर • वीज़ा जांच • धोखाधड़ी से बचाव",
        mr = "सीव्ही मेकर • व्हिसा तपासणी • फसवणूक सुरक्षा"
    )
    val startCvCta = LocalizedText("Create Gulf CV", "सीवी बनाएं", "सीव्ही बनवा")
    val searchPlaceholder = LocalizedText(
        en = "Search visa, CV, Saudi, salary, scam...",
        hi = "वीज़ा, सीवी, सऊदी, सैलरी, फ्रॉड खोजें...",
        mr = "व्हिसा, सीव्ही, सौदी, पगार, फसवणूक शोधा..."
    )
    val sectionEssentialTools = LocalizedText("Essential Career Tools", "ज़रूरी करियर टूल्स", "महत्त्वाची करिअर साधने")
    val sectionPopularTrades = LocalizedText("Popular Job Categories", "लोकप्रिय जॉब श्रेणियाँ", "लोकप्रिय नोकरी प्रकार")
    val sectionGulfCountries = LocalizedText("6 Gulf Country Guides", "6 खाड़ी देशों के गाइड", "6 आखाती देशांचे मार्गदर्शन")
    val sectionRecentGuides = LocalizedText("Recently Added Guides", "नए जोड़े गए गाइड", "नवीनतम मार्गदर्शक")
    val sectionSafetyAlert = LocalizedText("Important Safety Alert", "महत्वपूर्ण सुरक्षा चेतावनी", "महत्त्वाचा सुरक्षा इशारा")
    val safetyAlertTitle = LocalizedText(
        en = "Never Pay Cash or Travel on a Visit Visa to Work",
        hi = "विज़िट वीज़ा पर काम के लिए न जाएं और बिना रसीद नकद न दें",
        mr = "व्हिजिट व्हिसावर कामासाठी जाऊ नका आणि पावतीशिवाय रोख पैसे देऊ नका"
    )
    val safetyAlertBody = LocalizedText(
        en = "Always verify recruiting agents on India's official eMigrate portal and check work visa status on government websites before paying any fee.",
        hi = "किसी भी एजेंट को पैसे देने से पहले भारत के आधिकारिक eMigrate पोर्टल पर लाइसेंस और सरकारी साइट पर वीज़ा ज़रूर जांचें।",
        mr = "कोणत्याही एजंटला पैसे देण्यापूर्वी अधिकृत eMigrate पोर्टलवर नोंदणी आणि सरकारी वेबसाइटवर व्हिसा नक्की तपासा."
    )
    val readScamGuide = LocalizedText("View Scam Checklist", "सुरक्षा जांच देखें", "फसवणूक तपासणी पहा")
    val searchNoResults = LocalizedText(
        en = "No matching guides or tools found. Try searching 'Visa', 'UAE', or 'Driver'.",
        hi = "कोई परिणाम नहीं मिला। 'Visa', 'UAE' या 'Driver' खोज कर देखें।",
        mr = "काहीही सापडले नाही. 'Visa', 'UAE' किंवा 'Driver' शोधून पहा."
    )

    // 8 Features
    val featCvTitle = LocalizedText("Smart CV Maker", "स्मार्ट सीवी मेकर", "स्मार्ट सीव्ही मेकर")
    val featCvSub = LocalizedText("Gulf PDF format", "गल्फ़ PDF फॉर्मेट", "गल्फ PDF फॉरमॅट")

    val featVisaTitle = LocalizedText("Visa Guide", "वीज़ा गाइड", "व्हिसा मार्गदर्शक")
    val featVisaSub = LocalizedText("eMigrate & verification", "eMigrate और जांच", "eMigrate आणि तपासणी")

    val featChecklistTitle = LocalizedText("Document Checklist", "दस्तावेज़ चेकलिस्ट", "कागदपत्रे यादी")
    val featChecklistSub = LocalizedText("Passport & medical", "पासपोर्ट और मेडिकल", "पासपोर्ट आणि मेडिकल")

    val featPrepTitle = LocalizedText("Job Preparation", "काम की तैयारी", "कामाची तयारी")
    val featPrepSub = LocalizedText("Trade skills & safety", "ट्रेड स्किल व सुरक्षा", "कौशल्ये व सुरक्षा")

    val featInterviewTitle = LocalizedText("Interview Practice", "इंटरव्यू अभ्यास", "मुलाखत सराव")
    val featInterviewSub = LocalizedText("English + translation", "अंग्रेज़ी + अनुवाद", "इंग्रजी + अर्थ")

    val featScamTitle = LocalizedText("Scam Alert", "धोखाधड़ी चेतावनी", "फसवणूक इशारा")
    val featScamSub = LocalizedText("Spot fake agents", "फर्जी एजेंट पहचानें", "बनावट एजंट ओळखा")

    val featSalaryTitle = LocalizedText("Salary Calculator", "सैलरी कैलकुलेटर", "पगार कॅल्क्युलेटर")
    val featSalarySub = LocalizedText("Gulf to INR savings", "रुपये में बचत जोड़ें", "रुपयांतील बचत")

    val featAiTitle = LocalizedText("AI Voice Assistant", "AI वॉइस सहायक", "AI व्हॉइस मदत")
    val featAiSub = LocalizedText("Speak or type in your language", "बोलकर या लिखकर पूछें", "बोलून किंवा लिहून विचारा")

    // Common Actions & States
    val back = LocalizedText("Back", "पीछे", "मागे")
    val save = LocalizedText("Save", "सेव करें", "जतन करा")
    val savedLabel = LocalizedText("Saved", "सेव किया गया", "जतन केले")
    val delete = LocalizedText("Delete", "हटाएं", "हटवा")
    val edit = LocalizedText("Edit", "बदलें", "बदला")
    val sharePdf = LocalizedText("Share PDF", "PDF शेयर करें", "PDF शेअर करा")
    val printSavePdf = LocalizedText("Save / Print PDF", "PDF सेव / प्रिंट करें", "PDF जतन / प्रिंट करा")
    val preview = LocalizedText("Preview", "प्रीव्यू", "पूर्वावलोकन")
    val form = LocalizedText("Edit Form", "फॉर्म भरें", "फॉर्म भरा")
    val loading = LocalizedText("Loading...", "लोड हो रहा है...", "लोड होत आहे...")
    val retry = LocalizedText("Retry", "पुनः प्रयास करें", "पुन्हा प्रयत्न करा")
    val close = LocalizedText("Close", "बंद करें", "बंद करा")
    val viewAll = LocalizedText("See All", "सभी देखें", "सर्व पहा")
    val officialNoteBadge = LocalizedText(
        en = "Informational Guide Only • No Fake Job Listings",
        hi = "केवल जानकारी गाइड • कोई फर्जी नौकरी सूची नहीं",
        mr = "फक्त माहिती मार्गदर्शक • कोणतीही बनावट नोकरी यादी नाही"
    )

    // CV Maker Labels
    val cvFullName = LocalizedText("Full Name (as per Passport)", "पूरा नाम (पासपोर्ट के अनुसार)", "पूर्ण नाव (पासपोर्टप्रमाणे)")
    val cvPhone = LocalizedText("Phone / WhatsApp Number", "फ़ोन / व्हाट्सएप नंबर", "फोन / व्हॉट्सॲप नंबर")
    val cvEmail = LocalizedText("Email (optional)", "ईमेल (वैकल्पिक)", "ईमेल (ऐच्छिक)")
    val cvJobRole = LocalizedText("Job Role / Trade", "काम / ट्रेड चुनें", "कामाचा प्रकार / ट्रेड")
    val cvExperience = LocalizedText("Total Experience (e.g. 4 Years)", "कुल अनुभव (जैसे 4 साल)", "एकूण अनुभव (उदा. 4 वर्षे)")
    val cvEducation = LocalizedText("Education / Certificate (e.g. 10th, ITI)", "शिक्षा / सर्टिफिकेट (जैसे 10वीं, ITI)", "शिक्षण / प्रमाणपत्र (उदा. 10वी, ITI)")
    val cvCountry = LocalizedText("Preferred Gulf Country", "पसंदीदा खाड़ी देश", "आवडता आखाती देश")
    val cvLanguages = LocalizedText("Languages Known", "आने वाली भाषाएं", "येणाऱ्या भाषा")
    val cvSkills = LocalizedText("Key Skills & Licenses", "मुख्य कौशल व लाइसेंस", "मुख्य कौशल्ये व परवाने")
    val cvSummary = LocalizedText("Short Profile Summary", "संक्षिप्त परिचय", "थोडक्यात परिचय")
    val cvPassportReady = LocalizedText("I hold a valid Passport", "मेरे पास वैध पासपोर्ट है", "माझ्याकडे वैध पासपोर्ट आहे")
    val cvAiPolish = LocalizedText("AI Write Summary", "AI से परिचय लिखें", "AI ने परिचय लिहा")
    val cvSaveSuccess = LocalizedText("CV saved to your account", "सीवी आपके खाते में सेव हो गया", "सीव्ही तुमच्या खात्यात जतन झाला")

    // Salary Calculator
    val calcCountry = LocalizedText("Select Gulf Country", "खाड़ी देश चुनें", "आखाती देश निवडा")
    val calcMonthlySalary = LocalizedText("Monthly Basic + OT Salary", "मासिक सैलरी (बेसिक + OT)", "मासिक पगार (बेसिक + OT)")
    val calcExchangeRate = LocalizedText("1 Foreign Unit = INR", "1 विदेशी मुद्रा = भारतीय रुपये", "1 परदेशी चलन = रुपये")
    val calcMonthlyExpenses = LocalizedText("Monthly Food & Personal Expense", "मासिक भोजन व निजी खर्च", "मासिक जेवण व वैयक्तिक खर्च")
    val calcGrossInr = LocalizedText("Gross Monthly Income (INR)", "कुल मासिक आय (रुपये)", "एकूण मासिक उत्पन्न (रुपये)")
    val calcNetSavingsInr = LocalizedText("Estimated Net Monthly Savings", "अनुमानित शुद्ध मासिक बचत", "अंदाजे निव्वळ मासिक बचत")
    val calcYearlySavings = LocalizedText("Estimated Annual Savings (12 Months)", "सालाना अनुमानित बचत (12 महीने)", "वार्षिक अंदाजे बचत (12 महिने)")

    // Saved & Profile
    val savedEmptyTitle = LocalizedText("Nothing saved yet", "अभी कुछ सेव नहीं है", "अद्याप काहीही जतन नाही")
    val savedEmptyBody = LocalizedText(
        en = "Create a Gulf CV or bookmark any country, visa, or trade guide to view it quickly here.",
        hi = "यहाँ तुरंत देखने के लिए नया गल्फ़ सीवी बनाएं या किसी भी देश या वीज़ा गाइड को बुकमार्क करें।",
        mr = "येथे झटपट पाहण्यासाठी नवीन गल्फ सीव्ही बनवा किंवा कोणतेही देश व व्हिसा मार्गदर्शन बुकमार्क करा."
    )
    val signOutLabel = LocalizedText("Sign Out", "लॉग आउट करें", "साइन आउट करा")
    val languageSettingTitle = LocalizedText("App Language", "ऐप की भाषा", "ॲपची भाषा")
    val checklistProgressLabel = LocalizedText("Document Readiness", "दस्तावेज़ तैयारी", "कागदपत्रे तयारी")

    // AI Assistant
    val aiGreeting = LocalizedText(
        en = "Ask me anything about Gulf jobs, visa verification, interview prep, or avoiding scams.",
        hi = "खाड़ी की नौकरी, वीज़ा जांच, इंटरव्यू तैयारी या धोखाधड़ी से बचाव के बारे में कुछ भी पूछें।",
        mr = "आखाती नोकरी, व्हिसा तपासणी, मुलाखत तयारी किंवा फसवणुकीपासून बचावाबद्दल काहीही विचारा."
    )
    val aiInputHint = LocalizedText(
        en = "Ask your question in English, Hindi or Marathi...",
        hi = "अपना सवाल हिंदी, मराठी या अंग्रेज़ी में लिखें...",
        mr = "तुमचा प्रश्न मराठी, हिंदी किंवा इंग्रजीत लिहा..."
    )
    val aiVoiceListening = LocalizedText("Listening... Speak now", "सुन रहा हूँ... बोलिए", "ऐकत आहे... बोला")
    val aiVoiceTooltip = LocalizedText("Tap to speak", "बोलकर पूछें", "बोलून विचारा")
    val aiAutoVoiceOn = LocalizedText("Auto-Voice On", "ऑटो-वॉइस चालू", "ऑटो-व्हॉइस सुरू")
    val aiAutoVoiceOff = LocalizedText("Auto-Voice Off", "ऑटो-वॉइस बंद", "ऑटो-व्हॉइस बंद")
    val aiSpeakingNow = LocalizedText("Speaking answer...", "जवाब बोल रहा हूँ...", "उत्तर वाचून दाखवत आहे...")
    val aiTapToStop = LocalizedText("Stop Voice", "आवाज़ रोकें", "आवाज थांबवा")
    val aiListenAnswer = LocalizedText("Listen", "सुनें", "ऐका")
}
