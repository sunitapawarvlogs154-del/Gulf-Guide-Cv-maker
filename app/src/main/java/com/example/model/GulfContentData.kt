package com.example.model

data class CountryGuide(
    val id: String,
    val flagEmoji: String,
    val name: LocalizedText,
    val currencyCode: String,
    val defaultInrRate: Double,
    val typicalSalaryRange: String,
    val officialPortal: String,
    val capitalCity: String,
    val visaHighlights: LocalizedText,
    val salaryAndLiving: LocalizedText,
    val workerRights: LocalizedText,
    val travelTips: LocalizedText
)

data class JobCategoryGuide(
    val id: String,
    val title: LocalizedText,
    val demandSummary: LocalizedText,
    val typicalExperience: LocalizedText,
    val keySkills: LocalizedText,
    val safetyNote: LocalizedText
)

data class ChecklistTemplateItem(
    val key: String,
    val title: LocalizedText,
    val description: LocalizedText,
    val mandatory: Boolean
)

data class LearningGuideArticle(
    val id: String,
    val category: LocalizedText,
    val title: LocalizedText,
    val subtitle: LocalizedText,
    val steps: List<LocalizedText>,
    val isSafetyCritical: Boolean = false
)

data class InterviewQaItem(
    val id: String,
    val tradeTag: LocalizedText,
    val englishQuestion: String,
    val localizedQuestionMeaning: LocalizedText,
    val sampleEnglishAnswer: String,
    val localizedTips: LocalizedText
)

data class ScamRedFlag(
    val id: String,
    val title: LocalizedText,
    val explanation: LocalizedText
)

object GulfContentData {

    val countries: List<CountryGuide> = listOf(
        CountryGuide(
            id = "saudi",
            flagEmoji = "🇸🇦",
            name = LocalizedText("Saudi Arabia", "सऊदी अरब", "सौदी अरेबिया"),
            currencyCode = "SAR",
            defaultInrRate = 22.8,
            typicalSalaryRange = "1,400 – 3,500 SAR",
            officialPortal = "Qiwa (qiwa.sa) & Musaned / Enjaz",
            capitalCity = "Riyadh",
            visaHighlights = LocalizedText(
                en = "Employment requires a stamped Work Visa (Wakala + Enjaz) and GAMCA/Wafid medical clearance. Never travel on an Umrah or Visit visa expecting a job.",
                hi = "काम के लिए स्टैम्प्ड वर्क वीज़ा (वकाला + एंजाज़) और Wafid/GAMCA मेडिकल ज़रूरी है। उमराह या विज़िट वीज़ा पर काम करने न जाएं।",
                mr = "कामासाठी अधिकृत वर्क व्हिसा (वकाला + एंजाझ) आणि Wafid/GAMCA मेडिकल आवश्यक आहे. उमराह किंवा व्हिजिट व्हिसावर कामासाठी जाऊ नका."
            ),
            salaryAndLiving = LocalizedText(
                en = "Companies normally provide shared accommodation and transport. Verify whether food or food allowance (typically 300 SAR) is included in your Qiwa digital contract.",
                hi = "कंपनियां आमतौर पर रहने और आने-जाने की सुविधा देती हैं। अपने Qiwa डिजिटल कॉन्ट्रैक्ट में भोजन या 300 SAR खाने का भत्ता लिखा है या नहीं, ज़रूर जांचें।",
                mr = "कंपन्या साधारणपणे राहणे व प्रवास सुविधा देतात. तुमच्या Qiwa डिजिटल करारामध्ये जेवण किंवा 300 SAR भत्ता समाविष्ट आहे का ते तपासा."
            ),
            workerRights = LocalizedText(
                en = "Your salary must be paid via WPS (Wage Protection System) bank transfer. Employers cannot legally withhold your passport permanently.",
                hi = "सैलरी WPS बैंक ट्रांसफर से मिलनी चाहिए। कोई भी कंपनी आपका पासपोर्ट हमेशा के लिए ज़बरदस्ती नहीं रख सकती।",
                mr = "पगार WPS बँक ट्रान्सफरद्वारेच मिळायला हवा. कोणतीही कंपनी तुमचा पासपोर्ट कायमस्वरूपी जबरदस्तीने ठेवू शकत नाही."
            ),
            travelTips = LocalizedText(
                en = "Carry two photocopies of your passport, visa page, offer letter, and Indian Embassy Riyadh 24x7 helpline details.",
                hi = "पासपोर्ट, वीज़ा कॉपी, ऑफर लेटर की दो फोटोकॉपी और रियाद स्थित भारतीय दूतावास का हेल्पलाइन नंबर साथ रखें।",
                mr = "पासपोर्ट, व्हिसा, ऑफर लेटरच्या दोन छायाप्रती आणि रियाधमधील भारतीय दूतावासाचा हेल्पलाइन नंबर सोबत ठेवा."
            )
        ),
        CountryGuide(
            id = "uae",
            flagEmoji = "🇦🇪",
            name = LocalizedText("United Arab Emirates", "संयुक्त अरब अमीरात (UAE)", "संयुक्त अरब अमिराती (UAE)"),
            currencyCode = "AED",
            defaultInrRate = 23.3,
            typicalSalaryRange = "1,300 – 3,800 AED",
            officialPortal = "MOHRE (mohre.gov.ae) & ICP Smart Services",
            capitalCity = "Abu Dhabi / Dubai",
            visaHighlights = LocalizedText(
                en = "Valid UAE employment requires an official MOHRE offer letter and Entry Permit (Pink Visa). You can verify entry permit authenticity on the official ICP portal.",
                hi = "UAE में काम के लिए आधिकारिक MOHRE ऑफर लेटर और एंट्री परमिट ज़रूरी है। आप सरकारी ICP पोर्टल पर अपने वीज़ा की असलियत जांच सकते हैं।",
                mr = "UAE मध्ये कामासाठी अधिकृत MOHRE ऑफर लेटर आणि एंट्री परमिट लागते. अधिकृत ICP पोर्टलवर व्हिसाची सत्यता तपासता येते."
            ),
            salaryAndLiving = LocalizedText(
                en = "Most skilled trades include company camp housing and medical insurance. Overtime above 8 hours/day is paid at 1.25x to 1.5x basic pay under UAE Labour Law.",
                hi = "अधिकतर कंपनियों में कैंप आवास और मेडिकल बीमा मिलता है। UAE श्रम कानून के अनुसार 8 घंटे से ज़्यादा काम पर 1.25x से 1.5x ओवरटाइम मिलता है।",
                mr = "बहुतेक कामांमध्ये कंपनीचे निवासस्थान व आरोग्य विमा मिळतो. UAE कामगार कायद्यानुसार 8 तासांवरील ओव्हरटाइमला 1.25x ते 1.5x मोबदला मिळतो."
            ),
            workerRights = LocalizedText(
                en = "UAE law prohibits employers from deducting visa or recruitment fees from workers' salaries. Call MOHRE 80084 for contract disputes.",
                hi = "UAE कानून के तहत कंपनी वीज़ा या भर्ती खर्च आपकी सैलरी से नहीं काट सकती। विवाद होने पर MOHRE 80084 पर संपर्क करें।",
                mr = "UAE कायद्यानुसार कंपनी व्हिसा किंवा भरती शुल्क पगारातून कापू शकत नाही. तक्रारीसाठी MOHRE 80084 वर संपर्क साधा."
            ),
            travelTips = LocalizedText(
                en = "Keep UAE emergency numbers saved (Police 999, Indian Consulate Dubai / Embassy Abu Dhabi) and confirm airport pickup contact before boarding.",
                hi = "UAE आपातकालीन नंबर (पुलिस 999) सेव करें और फ्लाइट से पहले एयरपोर्ट पिकअप करने वाले व्यक्ति का नंबर पक्का करें।",
                mr = "UAE आपत्कालीन क्रमांक (पोलीस 999) जतन करा आणि प्रवासापूर्वी विमानतळावरून नेणाऱ्या व्यक्तीचा संपर्क निश्चित करा."
            )
        ),
        CountryGuide(
            id = "qatar",
            flagEmoji = "🇶🇦",
            name = LocalizedText("Qatar", "क़तर", "कतार"),
            currencyCode = "QAR",
            defaultInrRate = 23.5,
            typicalSalaryRange = "1,300 – 3,600 QAR",
            officialPortal = "MOI Qatar (portal.moi.gov.qa) & MADLSA",
            capitalCity = "Doha",
            visaHighlights = LocalizedText(
                en = "Verify your Qatar Work Visa directly on the Ministry of Interior (MOI) website using your passport number and visa number before traveling.",
                hi = "जाने से पहले क़तर के गृह मंत्रालय (MOI) की आधिकारिक वेबसाइट पर पासपोर्ट और वीज़ा नंबर डालकर वीज़ा की पुष्टि ज़रूर करें।",
                mr = "प्रवासापूर्वी कतारच्या गृह मंत्रालयाच्या (MOI) अधिकृत वेबसाइटवर पासपोर्ट व व्हिसा क्रमांक टाकून व्हिसा नक्की तपासा."
            ),
            salaryAndLiving = LocalizedText(
                en = "Qatar enforces a statutory minimum basic wage plus mandatory food & accommodation allowances if not provided directly by the company.",
                hi = "क़तर में न्यूनतम मूल वेतन लागू है; यदि कंपनी रहना और खाना नहीं देती तो अलग से भत्ता देना अनिवार्य है।",
                mr = "कतारमध्ये किमान मूळ वेतन लागू आहे; कंपनी राहणे व जेवण देत नसल्यास स्वतंत्र भत्ता देणे बंधनकारक आहे."
            ),
            workerRights = LocalizedText(
                en = "All salaries are tracked through WPS. Qatar permits job transfers with proper notice under labor reform rules.",
                hi = "सभी सैलरी WPS द्वारा ट्रैक की जाती हैं। श्रम नियमों के तहत सही नोटिस अवधि पूरी करके नौकरी बदलने की अनुमति है।",
                mr = "सर्व पगार WPS प्रणालीद्वारे दिले जातात. कामगार नियमांनुसार योग्य नोटीस देऊन नोकरी बदलता येते."
            ),
            travelTips = LocalizedText(
                en = "Bring light cotton clothes for summer heat, personal prescription medicines with doctor notes, and unlocked smartphone.",
                hi = "गर्मी के लिए सूती कपड़े, डॉक्टर की पर्ची सहित ज़रूरी दवाइयां और अनलॉक स्मार्टफोन साथ रखें।",
                mr = "उन्हाळ्यासाठी सुती कपडे, डॉक्टरांच्या चिठ्ठीसह आवश्यक औषधे आणि अनलॉक स्मार्टफोन सोबत न्या."
            )
        ),
        CountryGuide(
            id = "oman",
            flagEmoji = "🇴🇲",
            name = LocalizedText("Oman", "ओमान", "ओमान"),
            currencyCode = "OMR",
            defaultInrRate = 221.5,
            typicalSalaryRange = "140 – 340 OMR",
            officialPortal = "Royal Oman Police (rop.gov.om) & Ministry of Labour",
            capitalCity = "Muscat",
            visaHighlights = LocalizedText(
                en = "Omani Rial (OMR) has high INR exchange value (1 OMR ≈ ₹221+). Ensure your Employment Visa (not Tourist Visa) is issued and verified via ROP.",
                hi = "ओमानी रियाल (OMR) का मूल्य भारतीय रुपये में बहुत अधिक (≈ ₹221+) होता है। टूरिस्ट वीज़ा नहीं बल्कि ROP से सत्यापित एम्प्लॉयमेंट वीज़ा ही लें।",
                mr = "ओमानी रियालचे (OMR) मूल्य रुपयांमध्ये खूप जास्त (≈ ₹221+) आहे. टूरिस्ट नव्हे तर ROP वर तपासलेला एम्प्लॉयमेंट व्हिसाच घ्या."
            ),
            salaryAndLiving = LocalizedText(
                en = "Note that 1 OMR equals 1,000 Baizas. Check contracts carefully so you understand exact monthly OMR salary and living allowances.",
                hi = "ध्यान रखें 1 OMR में 1,000 बैज़ा होते हैं। कॉन्ट्रैक्ट पर हस्ताक्षर से पहले सैलरी और भत्ते की सटीक गणना समझ लें।",
                mr = "लक्षात ठेवा 1 OMR म्हणजे 1,000 बैझा. करारावर सही करण्यापूर्वी मासिक OMR पगार आणि भत्ते नीट समजून घ्या."
            ),
            workerRights = LocalizedText(
                en = "Workers receive annual leave pay, end-of-service gratuity, and return ticket as specified in Oman Labour Law.",
                hi = "ओमान श्रम कानून के अनुसार सालाना छुट्टी वेतन, ग्रेच्युटी और वापसी टिकट का अधिकार मिलता है।",
                mr = "ओमान कामगार कायद्यानुसार वार्षिक रजा पगार, ग्रॅच्युइटी आणि परतीचे तिकीट मिळण्याचा हक्क असतो."
            ),
            travelTips = LocalizedText(
                en = "Respect local dress and public etiquette. Carry Indian Embassy Muscat contact information and SIM card ID copies.",
                hi = "स्थानीय नियमों और पहनावे का सम्मान करें। मस्कट स्थित भारतीय दूतावास का संपर्क और दस्तावेज़ों की कॉपी साथ रखें।",
                mr = "स्थानिक नियम आणि संस्कृतीचा आदर करा. मस्कतमधील भारतीय दूतावासाचा संपर्क व कागदपत्रांच्या प्रती जवळ ठेवा."
            )
        ),
        CountryGuide(
            id = "kuwait",
            flagEmoji = "🇰🇼",
            name = LocalizedText("Kuwait", "कुवैत", "कुवेत"),
            currencyCode = "KWD",
            defaultInrRate = 278.0,
            typicalSalaryRange = "120 – 290 KWD",
            officialPortal = "MOI Kuwait (moi.gov.kw) & PAM Kuwait",
            capitalCity = "Kuwait City",
            visaHighlights = LocalizedText(
                en = "Kuwaiti Dinar (KWD) is the highest-valued currency (1 KWD ≈ ₹278+). Private-sector work requires Visa 18 (Shoon Visa), verified through PAM & Kuwait Embassy.",
                hi = "कुवैती दिनार (KWD) दुनिया की सबसे मजबूत मुद्रा है (1 KWD ≈ ₹278+)। प्राइवेट नौकरी के लिए Visa 18 (शून वीज़ा) ज़रूरी है।",
                mr = "कुवेती दिनार (KWD) हे सर्वाधिक मूल्याचे चलन आहे (1 KWD ≈ ₹278+). खाजगी क्षेत्रातील नोकरीसाठी Visa 18 आवश्यक आहे."
            ),
            salaryAndLiving = LocalizedText(
                en = "Because 1 KWD is high value, a 150 KWD salary equals over ₹41,000/month. Always check whether accommodation & transport are provided free.",
                hi = "150 KWD सैलरी भी लगभग ₹41,000+ के बराबर होती है। हमेशा जांचें कि कंपनी मुफ्त आवास और ट्रांसपोर्ट दे रही है या नहीं।",
                mr = "150 KWD पगार म्हणजे सुमारे ₹41,000+ होतात. कंपनी मोफत राहणे व प्रवास देत आहे का ते नेहमी तपासा."
            ),
            workerRights = LocalizedText(
                en = "Under Kuwait Private Sector Labour Law, working hours are 48 hours/week with paid rest days and summer midday outdoor work bans.",
                hi = "कुवैत कानून में सप्ताह के 48 काम के घंटे, सवेतन छुट्टी और तेज़ गर्मी में दोपहर को खुले में काम पर रोक लागू है।",
                mr = "कुवेत कामगार कायद्यानुसार आठवड्याचे 48 तास काम, पगारी सुट्टी आणि उन्हाळ्यात दुपारी उघड्यावर कामास बंदी आहे."
            ),
            travelTips = LocalizedText(
                en = "Complete PCC (Police Clearance) and GAMCA medical before visa stamping; keep original attestation safe.",
                hi = "वीज़ा स्टैम्पिंग से पहले PCC (पुलिस क्लीयरेंस) और GAMCA मेडिकल पूरा रखें और अटेस्टेड कागज़ संभाल कर रखें।",
                mr = "व्हिसा स्टॅम्पिंगपूर्वी PCC आणि GAMCA मेडिकल पूर्ण ठेवा आणि प्रमाणित कागदपत्रे सुरक्षित ठेवा."
            )
        ),
        CountryGuide(
            id = "bahrain",
            flagEmoji = "🇧🇭",
            name = LocalizedText("Bahrain", "बहरीन", "बहरीन"),
            currencyCode = "BHD",
            defaultInrRate = 226.5,
            typicalSalaryRange = "130 – 310 BHD",
            officialPortal = "LMRA Bahrain (lmra.gov.bh) & NPRA",
            capitalCity = "Manama",
            visaHighlights = LocalizedText(
                en = "Bahrain's Labour Market Regulatory Authority (LMRA) lets you verify your work permit status online using your passport number.",
                hi = "बहरीन की LMRA वेबसाइट पर आप अपने पासपोर्ट नंबर से अपने वर्क परमिट की स्थिति खुद ऑनलाइन जांच सकते हैं।",
                mr = "बहरीनच्या LMRA वेबसाइटवर तुम्ही पासपोर्ट क्रमांकाद्वारे तुमच्या वर्क परमिटची स्थिती ऑनलाइन तपासू शकता."
            ),
            salaryAndLiving = LocalizedText(
                en = "1 BHD ≈ ₹226+. Bahrain has a large Indian community and straightforward digital banking for sending remittances home.",
                hi = "1 BHD ≈ ₹226+ है। बहरीन में बड़ा भारतीय समुदाय है और घर पैसे भेजने के लिए आसान डिजिटल बैंकिंग सुविधा उपलब्ध है।",
                mr = "1 BHD ≈ ₹226+ आहे. बहरीनमध्ये मोठा भारतीय समुदाय असून घरी पैसे पाठवण्यासाठी सुलभ डिजिटल बँकिंग उपलब्ध आहे."
            ),
            workerRights = LocalizedText(
                en = "LMRA issues a Flexi/Work registration card and provides multilingual worker helplines if an employer violates contract terms.",
                hi = "यदि कंपनी अनुबंध का उल्लंघन करती है, तो LMRA कई भाषाओं में मज़दूर सहायता हेल्पलाइन प्रदान करता है।",
                mr = "कंपनीने कराराचे उल्लंघन केल्यास LMRA कडून विविध भाषांमध्ये कामगार मदत हेल्पलाइन उपलब्ध आहे."
            ),
            travelTips = LocalizedText(
                en = "Use official licensed money exchanges or bank apps for transfers; keep copies of every salary slip.",
                hi = "पैसे भेजने के लिए हमेशा लाइसेंस प्राप्त एक्सचेंज या बैंक ऐप का ही उपयोग करें और हर सैलरी स्लिप संभालें।",
                mr = "पैसे पाठवण्यासाठी नेहमी अधिकृत एक्सचेंज किंवा बँक ॲप वापरा आणि प्रत्येक पगाराची पावती जतन करा."
            )
        )
    )

    val jobCategories: List<JobCategoryGuide> = listOf(
        JobCategoryGuide(
            id = "jcb_operator",
            title = LocalizedText("JCB / Heavy Equipment Operator", "JCB / हैवी मशीन ऑपरेटर", "JCB / अवजड यंत्र ऑपरेटर"),
            demandSummary = LocalizedText(
                en = "High demand in infrastructure, road, and mega construction projects across Saudi Arabia, UAE & Qatar.",
                hi = "सऊदी, UAE और क़तर के बड़े रोड व इंफ्रास्ट्रक्चर प्रोजेक्ट्स में भारी मांग।",
                mr = "सौदी, UAE आणि कतारमधील रस्ते व मोठ्या बांधकाम प्रकल्पांमध्ये मोठी मागणी."
            ),
            typicalExperience = LocalizedText("2–5+ years experience + Heavy Equipment license", "2–5+ साल अनुभव + हैवी मशीन लाइसेंस", "2–5+ वर्षे अनुभव + हेवी मशिन परवाना"),
            keySkills = LocalizedText(
                en = "Backhoe/excavator precision digging, daily hydraulic fluid checks, site signal safety, logbook reporting.",
                hi = "एक्स्कवेटर/JCB संचालन, रोज़ाना हाइड्रोलिक जांच, साइट सिग्नल सुरक्षा, लॉगबुक एंट्री।",
                mr = "अचूक खोदकाम, दररोजची हायड्रॉलिक तपासणी, साइट सिग्नल सुरक्षा, लॉगबुक नोंद."
            ),
            safetyNote = LocalizedText(
                en = "Always verify underground utility clearance and wear PPE (helmet, reflective vest, steel-toe boots).",
                hi = "खुदाई से पहले भूमिगत केबल/पाइप जांचें और हमेशा हेलमेट, जैकेट व सेफ्टी जूते पहनें।",
                mr = "खोदकामापूर्वी भूमिगत केबल/पाईप तपासा आणि नेहमी हेल्मेट, जॅकेट व सेफ्टी शूज वापरा."
            )
        ),
        JobCategoryGuide(
            id = "heavy_driver",
            title = LocalizedText("Heavy & Light Vehicle Driver", "हैवी / लाइट ड्राइवर", "हेवी / लाइट ड्रायव्हर"),
            demandSummary = LocalizedText(
                en = "Steady demand for trailer, tanker, bus, and delivery drivers. Valid GCC or Indian HMV license is key.",
                hi = "ट्रेलर, टैंकर, बस और डिलीवरी ड्राइवरों की लगातार मांग। वैध HMV या GCC लाइसेंस बड़ा लाभ देता है।",
                mr = "ट्रेलर, टँकर, बस आणि डिलिव्हरी ड्रायव्हर्सना सतत मागणी. वैध HMV किंवा GCC परवाना अत्यंत उपयुक्त ठरतो."
            ),
            typicalExperience = LocalizedText("3+ years clean driving record", "3+ साल का सुरक्षित ड्राइविंग अनुभव", "3+ वर्षांचा सुरक्षित ड्रायव्हिंग अनुभव"),
            keySkills = LocalizedText(
                en = "Right-hand traffic adaptation (Gulf drives on the right!), GPS navigation, load securing, defensive driving.",
                hi = "दाईं लेन में ड्राइविंग की समझ (गल्फ़ में दाईं तरफ गाड़ी चलती है!), GPS नेविगेशन, सुरक्षित लोडिंग।",
                mr = "उजव्या बाजूने वाहन चालवण्याचा सराव (गल्फमध्ये उजव्या बाजूने वाहन चालवतात!), GPS वापर, सुरक्षित लोडिंग."
            ),
            safetyNote = LocalizedText(
                en = "Strict speed cameras & zero-tolerance seat belt/mobile phone laws apply across all GCC countries.",
                hi = "गल्फ़ में स्पीड कैमरे बहुत सख्त हैं; सीट बेल्ट और ड्राइविंग में फोन के नियम न तोड़ें।",
                mr = "गल्फमध्ये वेग मर्यादा कॅमेरे खूप कडक आहेत; सीट बेल्ट व फोन वापरण्याचे नियम पाळा."
            )
        ),
        JobCategoryGuide(
            id = "electrician",
            title = LocalizedText("Industrial & Building Electrician", "इलेक्ट्रीशियन (इंडस्ट्रियल / बिल्डिंग)", "इलेक्ट्रिशियन (औद्योगिक / इमारत)"),
            demandSummary = LocalizedText(
                en = "Strong opportunities in commercial towers, MEP maintenance, and oil & gas facilities.",
                hi = "कॉमर्शियल बिल्डिंग, MEP मेंटेनेंस और ऑयल-गैस प्रोजेक्ट्स में शानदार अवसर।",
                mr = "व्यावसायिक इमारती, MEP देखभाल आणि ऑईल-गॅस प्रकल्पांमध्ये उत्तम संधी."
            ),
            typicalExperience = LocalizedText("ITI Electrician + 2–4 years site work", "ITI इलेक्ट्रीशियन + 2–4 साल काम", "ITI इलेक्ट्रिशियन + 2–4 वर्षे अनुभव"),
            keySkills = LocalizedText(
                en = "DB dressing, three-phase wiring, conduit bending, reading single-line diagrams, Lockout/Tagout (LOTO).",
                hi = "DB ड्रेसिंग, 3-फेज़ वायरिंग, कॉन्ड्यूट पाइप मोड़ना, इलेक्ट्रिकल ड्रॉइंग पढ़ना, LOTO सुरक्षा।",
                mr = "DB ड्रेसिंग, थ्री-फेज वायरिंग, कॉन्ड्यूट बेंडिंग, इलेक्ट्रिकल ड्रॉइंग वाचणे, LOTO सुरक्षा."
            ),
            safetyNote = LocalizedText(
                en = "Never work on live panels without Lockout/Tagout isolation and insulated gloves.",
                hi = "बिना लॉकआउट/टैगआउट (LOTO) और इंसुलेटेड दस्तानों के चालू पैनल पर काम कभी न करें।",
                mr = "लॉकआउट/टॅगआउट (LOTO) आणि इन्सुलेटेड हातमोज्यांशिवाय चालू पॅनेलवर काम करू नका."
            )
        ),
        JobCategoryGuide(
            id = "mechanic",
            title = LocalizedText("Diesel & Auto Mechanic", "डीज़ल / ऑटो मैकेनिक", "डिझेल / ऑटो मेकॅनिक"),
            demandSummary = LocalizedText(
                en = "Fleet workshops, transport companies, and plant hire firms regularly recruit skilled mechanics.",
                hi = "ट्रांसपोर्ट कंपनियों, वर्कशॉप और हैवी प्लांट कंपनियों में नियमित भर्ती।",
                mr = "ट्रान्सपोर्ट कंपन्या, वर्कशॉप आणि हेवी प्लांट कंपन्यांमध्ये नियमित मागणी."
            ),
            typicalExperience = LocalizedText("3+ years garage or fleet workshop", "3+ साल वर्कशॉप या फ्लीट अनुभव", "3+ वर्षे वर्कशॉप किंवा फ्लीट अनुभव"),
            keySkills = LocalizedText(
                en = "Engine troubleshooting, hydraulic pump servicing, brake & suspension overhaul, diagnostic scanner basics.",
                hi = "इंजन फॉल्ट जांचना, हाइड्रोलिक पंप सर्विस, ब्रेक/सस्पेंशन मरम्मत, डायग्नोस्टिक स्कैनर ज्ञान।",
                mr = "इंजिन दोष शोधणे, हायड्रॉलिक पंप सर्व्हिस, ब्रेक/सस्पेंशन दुरुस्ती, डायग्नोस्टिक स्कॅनर वापर."
            ),
            safetyNote = LocalizedText(
                en = "Always use certified jack stands under raised vehicles — never rely on hydraulic jacks alone.",
                hi = "उठी हुई गाड़ी के नीचे हमेशा मजबूत जैक स्टैंड लगाएं — केवल हाइड्रोलिक जैक पर भरोसा न करें।",
                mr = "उचललेल्या वाहनाखाली नेहमी मजबूत जॅक स्टँड वापरा — फक्त हायड्रॉलिक जॅकवर अवलंबून राहू नका."
            )
        ),
        JobCategoryGuide(
            id = "welder",
            title = LocalizedText("Welder & Pipe Fabricator", "वेल्डर व पाइप फैब्रिकेटर", "वेल्डर आणि पाईप फॅब्रिकेटर"),
            demandSummary = LocalizedText(
                en = "6G TIG/ARC/MIG welders and structural fabricators earn top tradesman wages in shipyards and refineries.",
                hi = "6G TIG/ARC/MIG वेल्डर और फैब्रिकेटर को शिपयार्ड व रिफाइनरी में सबसे अच्छी सैलरी मिलती है।",
                mr = "6G TIG/ARC/MIG वेल्डर आणि फॅब्रिकेटर्सना शिपयार्ड व रिफायनरीमध्ये सर्वाधिक पगार मिळतो."
            ),
            typicalExperience = LocalizedText("3G / 4G / 6G Trade Test pass", "3G / 4G / 6G ट्रेड टेस्ट पास", "3G / 4G / 6G ट्रेड टेस्ट उत्तीर्ण"),
            keySkills = LocalizedText(
                en = "TIG root + ARC fill/cap, pipe beveling, reading isometric drawings, slag cleaning & X-ray quality welds.",
                hi = "TIG रूट और ARC वेल्डिंग, आइसोमेट्रिक ड्रॉइंग पढ़ना, एक्स-रे क्वालिटी वेल्डिंग।",
                mr = "TIG रूट व ARC वेल्डिंग, आयसोमेट्रिक ड्रॉइंग वाचन, एक्स-रे दर्जाचे वेल्डिंग."
            ),
            safetyNote = LocalizedText(
                en = "Use auto-darkening welding hood, fire-retardant apron, and check hot-work permit before sparking.",
                hi = "वेल्डिंग हेलमेट, फायर-सेफ एप्रन पहनें और काम से पहले हॉट-वर्क परमिट ज़रूर जांचें।",
                mr = "वेल्डिंग हेलमेट, अग्निरोधक ॲप्रन वापरा आणि कामापूर्वी हॉट-वर्क परमिट तपासा."
            )
        ),
        JobCategoryGuide(
            id = "helper",
            title = LocalizedText("Warehouse & General Helper", "वेयरहाउस व जनरल हेल्पर", "वेअरहाऊस व जनरल हेल्पर"),
            demandSummary = LocalizedText(
                en = "Entry-level roles in logistics, supermarkets, packaging, and construction support with clear growth paths.",
                hi = "लॉजिस्टिक्स, पैकेजिंग, सुपरमार्केट और साइट सपोर्ट में शुरुआती काम के अच्छे अवसर।",
                mr = "लॉजिस्टिक्स, पॅकेजिंग, सुपरमार्केट आणि साइट सपोर्टमध्ये सुरुवातीच्या कामाच्या उत्तम संधी."
            ),
            typicalExperience = LocalizedText("Fresher or 1+ year physical work", "फ्रेशर या 1+ साल का अनुभव", "फ्रेशर किंवा 1+ वर्षांचा अनुभव"),
            keySkills = LocalizedText(
                en = "Safe lifting posture, barcode/inventory sorting, teamwork, basic English safety signs understanding.",
                hi = "सही तरीके से सामान उठाना, बारकोड/स्टॉक छंटाई, टीमवर्क, बुनियादी अंग्रेज़ी सुरक्षा चिह्न समझना।",
                mr = "सुरक्षित वजन उचलणे, बारकोड/स्टॉक वर्गीकरण, टीमवर्क, मूलभूत इंग्रजी सुरक्षा चिन्हे समजणे."
            ),
            safetyNote = LocalizedText(
                en = "Drink water regularly with electrolytes during Gulf summers and follow supervisor safety briefings.",
                hi = "गल्फ़ की गर्मी में लगातार पानी और इलेक्ट्रोलाइट्स पिएं और सुपरवाइज़र के सुरक्षा निर्देश मानें।",
                mr = "उन्हाळ्यात भरपूर पाणी व इलेक्ट्रोलाइट्स प्या आणि सुपरवायझरच्या सुरक्षा सूचनांचे पालन करा."
            )
        )
    )

    val checklistItems: List<ChecklistTemplateItem> = listOf(
        ChecklistTemplateItem(
            key = "passport",
            title = LocalizedText("Valid Passport (6+ Months Left)", "वैध पासपोर्ट (कम से कम 6 महीने वैध)", "वैध पासपोर्ट (किमान 6 महिने शिल्लक)"),
            description = LocalizedText(
                en = "Ensure clean pages, clear photo, and check ECR/ECNR status on the last page.",
                hi = "पन्ने साफ हों, फोटो स्पष्ट हो और अंतिम पेज पर ECR/ECNR स्थिति जांचें।",
                mr = "पाने स्वच्छ असावीत, फोटो स्पष्ट असावा आणि शेवटच्या पानावर ECR/ECNR स्थिती तपासा."
            ),
            mandatory = true
        ),
        ChecklistTemplateItem(
            key = "offer_letter",
            title = LocalizedText("Signed Offer Letter & Contract", "हस्ताक्षरित ऑफर लेटर व कॉन्ट्रैक्ट", "स्वाक्षरी केलेले ऑफर लेटर व करार"),
            description = LocalizedText(
                en = "Check basic salary, overtime rate, food/accommodation allowance, and contract duration in writing.",
                hi = "बेसिक सैलरी, ओवरटाइम, खाना/कमरा और कॉन्ट्रैक्ट अवधि लिखित में स्पष्ट देखें।",
                mr = "बेसिक पगार, ओव्हरटाइम, जेवण/राहणे आणि कराराचा कालावधी लेखी तपासा."
            ),
            mandatory = true
        ),
        ChecklistTemplateItem(
            key = "gamca_medical",
            title = LocalizedText("GAMCA / Wafid Medical Fitness", "GAMCA / Wafid मेडिकल फिटनेस", "GAMCA / Wafid मेडिकल फिटनेस"),
            description = LocalizedText(
                en = "Book only through the official Wafid portal for approved GCC medical centers.",
                hi = "केवल आधिकारिक Wafid पोर्टल से अधिकृत मेडिकल सेंटर में ही जांच कराएं।",
                mr = "फक्त अधिकृत Wafid पोर्टलद्वारेच मान्यताप्राप्त केंद्रात मेडिकल तपासणी करा."
            ),
            mandatory = true
        ),
        ChecklistTemplateItem(
            key = "pcc",
            title = LocalizedText("Police Clearance Certificate (PCC)", "पुलिस क्लीयरेंस सर्टिफिकेट (PCC)", "पोलीस क्लिअरन्स सर्टिफिकेट (PCC)"),
            description = LocalizedText(
                en = "Required for Kuwait, Saudi, Qatar, and several skilled categories via Passport Seva.",
                hi = "कुवैत, सऊदी और क़तर के कई वीज़ा के लिए पासपोर्ट सेवा से PCC अनिवार्य होता है।",
                mr = "कुवेत, सौदी आणि कतारमधील अनेक व्हिसांसाठी पासपोर्ट सेवा द्वारे PCC आवश्यक असते."
            ),
            mandatory = true
        ),
        ChecklistTemplateItem(
            key = "emigrate_check",
            title = LocalizedText("Agent & eMigrate Verification", "एजेंट व eMigrate सत्यापन", "एजंट व eMigrate पडताळणी"),
            description = LocalizedText(
                en = "Confirm the recruiting agent holds a valid RA license on emigrate.gov.in.",
                hi = "सुनिश्चित करें कि भर्ती एजेंट का लाइसेंस emigrate.gov.in पर सक्रिय है।",
                mr = "भरती करणाऱ्या एजंटकडे emigrate.gov.in वर वैध RA परवाना असल्याची खात्री करा."
            ),
            mandatory = true
        ),
        ChecklistTemplateItem(
            key = "trade_certs",
            title = LocalizedText("Trade Certificates & Driving License", "ट्रेड सर्टिफिकेट व ड्राइविंग लाइसेंस", "कौशल्य प्रमाणपत्रे व ड्रायव्हिंग परवाना"),
            description = LocalizedText(
                en = "Keep original ITI/experience letters, HMV license, and attested copies ready.",
                hi = "असली ITI/अनुभव प्रमाणपत्र, HMV लाइसेंस और अटेस्टेड कॉपियां तैयार रखें।",
                mr = "मूळ ITI/अनुभव प्रमाणपत्र, HMV परवाना आणि अटेस्टेड प्रती तयार ठेवा."
            ),
            mandatory = false
        ),
        ChecklistTemplateItem(
            key = "passport_photos",
            title = LocalizedText("White-Background Passport Photos (12x)", "सफेद बैकग्राउंड पासपोर्ट फोटो (12 कॉपी)", "पांढऱ्या बॅकग्राउंडचे पासपोर्ट फोटो (12)"),
            description = LocalizedText(
                en = "Keep 12 recent matte-finish photos for medical, visa stamping, and Gulf ID card.",
                hi = "मेडिकल, वीज़ा स्टैम्पिंग और गल्फ़ ID कार्ड के लिए 12 ताज़ा सफेद बैकग्राउंड फोटो रखें।",
                mr = "मेडिकल, व्हिसा आणि गल्फ आयडी कार्डसाठी पांढऱ्या पार्श्वभूमीचे 12 नवीन फोटो ठेवा."
            ),
            mandatory = true
        ),
        ChecklistTemplateItem(
            key = "family_backup",
            title = LocalizedText("Emergency Copies Shared with Family", "परिवार के साथ सभी कॉपी साझा करें", "सर्व प्रती कुटुंबाकडे जतन द्या"),
            description = LocalizedText(
                en = "Leave copies of passport, visa, company phone, and flight ticket at home before departure.",
                hi = "यात्रा से पहले पासपोर्ट, वीज़ा, कंपनी नंबर और टिकट की कॉपी घर पर जरूर दें।",
                mr = "प्रवासापूर्वी पासपोर्ट, व्हिसा, कंपनीचा संपर्क आणि तिकिटाची प्रत घरी नक्की द्या."
            ),
            mandatory = true
        )
    )

    val learningGuides: List<LearningGuideArticle> = listOf(
        LearningGuideArticle(
            id = "visa_verification",
            category = LocalizedText("Visa Guide", "वीज़ा गाइड", "व्हिसा मार्गदर्शक"),
            title = LocalizedText(
                en = "How to Verify a Gulf Visa & Agent Officially",
                hi = "गल्फ़ वीज़ा और एजेंट की सरकारी जांच कैसे करें",
                mr = "गल्फ व्हिसा आणि एजंटची अधिकृत तपासणी कशी करावी"
            ),
            subtitle = LocalizedText(
                en = "Step-by-step official portals — never rely on WhatsApp PDFs alone.",
                hi = "केवल व्हाट्सएप PDF पर भरोसा न करें — आधिकारिक पोर्टल से जांचें।",
                mr = "फक्त व्हॉट्सॲप PDF वर विश्वास ठेवू नका — अधिकृत पोर्टलवर तपासा."
            ),
            steps = listOf(
                LocalizedText(
                    en = "1. Check Agent License: Visit emigrate.gov.in and search the Recruiting Agent (RA) registration number and office address.",
                    hi = "1. एजेंट लाइसेंस जांचें: emigrate.gov.in पर जाकर भर्ती एजेंट (RA) का नंबर और पता जांचें।",
                    mr = "1. एजंट परवाना तपासा: emigrate.gov.in वर जाऊन भरती एजंटचा नोंदणी क्रमांक आणि पत्ता तपासा."
                ),
                LocalizedText(
                    en = "2. Verify Work Visa Online: Use country portals (UAE ICP/MOHRE, Qatar MOI, Saudi Enjaz/Muqeem, Bahrain LMRA, Oman ROP) with your passport number.",
                    hi = "2. ऑनलाइन वीज़ा जांचें: संबंधित देश के सरकारी पोर्टल (UAE ICP, Qatar MOI, Saudi Enjaz, Bahrain LMRA) पर पासपोर्ट नंबर से वीज़ा जांचें।",
                    mr = "2. ऑनलाइन व्हिसा तपासा: संबंधित देशाच्या सरकारी पोर्टलवर (UAE ICP, Qatar MOI, Saudi Enjaz, Bahrain LMRA) पासपोर्ट क्रमांकाने व्हिसा तपासा."
                ),
                LocalizedText(
                    en = "3. Confirm ECNR vs ECR: If your passport says ECR (10th not passed), eMigrate clearance is legally mandatory before boarding.",
                    hi = "3. ECR बनाम ECNR जांचें: यदि पासपोर्ट ECR है (10वीं पास नहीं), तो एयरपोर्ट से पहले eMigrate क्लीयरेंस अनिवार्य है।",
                    mr = "3. ECR व ECNR तपासा: पासपोर्ट ECR असल्यास (10वी उत्तीर्ण नसल्यास) प्रवासापूर्वी eMigrate मंजुरी बंधनकारक आहे."
                ),
                LocalizedText(
                    en = "4. Official Payment Receipt: Always pay via bank transfer/UPI to the licensed agency account and demand a GST/official receipt.",
                    hi = "4. पक्की रसीद लें: हमेशा बैंक/UPI से लाइसेंस प्राप्त एजेंसी को ही भुगतान करें और पक्की रसीद लें।",
                    mr = "4. अधिकृत पावती घ्या: नेहमी नोंदणीकृत एजन्सीच्या खात्यातच बँक/UPI ने पैसे भरा आणि अधिकृत पावती घ्या."
                )
            )
        ),
        LearningGuideArticle(
            id = "ecr_ecnr",
            category = LocalizedText("Visa Guide", "वीज़ा गाइड", "व्हिसा मार्गदर्शक"),
            title = LocalizedText(
                en = "ECR vs ECNR Passport Rules Explained",
                hi = "ECR और ECNR पासपोर्ट के नियम आसान भाषा में",
                mr = "ECR आणि ECNR पासपोर्ट नियम सोप्या भाषेत"
            ),
            subtitle = LocalizedText(
                en = "Avoid getting stopped at the Indian immigration counter.",
                hi = "एयरपोर्ट इमिग्रेशन काउंटर पर रोके जाने से बचें।",
                mr = "विमानतळावर इमिग्रेशन काउंटरवर अडवले जाण्यापासून वाचा."
            ),
            steps = listOf(
                LocalizedText(
                    en = "1. ECNR (Emigration Check Not Required): Granted if you passed 10th standard or meet exemption rules. You can travel directly with a valid work visa.",
                    hi = "1. ECNR: यदि आपने 10वीं पास की है तो पासपोर्ट ECNR होता है और आप सीधे वैध वर्क वीज़ा पर जा सकते हैं।",
                    mr = "1. ECNR: 10वी उत्तीर्ण असल्यास पासपोर्ट ECNR असतो आणि वैध वर्क व्हिसावर थेट प्रवास करता येतो."
                ),
                LocalizedText(
                    en = "2. ECR (Emigration Check Required): Protects workers traveling to 18 notified countries including all 6 Gulf nations by requiring eMigrate employment verification.",
                    hi = "2. ECR: सभी 6 खाड़ी देशों सहित 18 देशों में काम करने जाने वाले मज़दूरों की सुरक्षा के लिए eMigrate मंजूरी आवश्यक होती है।",
                    mr = "2. ECR: सर्व 6 आखाती देशांसह 18 देशांतील कामगारांच्या सुरक्षिततेसाठी eMigrate मंजुरी आवश्यक असते."
                ),
                LocalizedText(
                    en = "3. Never let an agent bypass ECR using a fake tourist ticket — immigration officers will offload you and you may lose your money.",
                    hi = "3. किसी एजेंट के कहने पर टूरिस्ट टिकट से ECR नियम टालने की कोशिश न करें — एयरपोर्ट पर रोक दिया जाता है।",
                    mr = "3. टूरिस्ट तिकिटावर ECR नियम टाळण्याचा प्रयत्न करू नका — विमानतळावर तुम्हाला थांबवले जाऊ शकते."
                )
            )
        ),
        LearningGuideArticle(
            id = "contract_checklist",
            category = LocalizedText("Career Prep", "करियर तैयारी", "करिअर तयारी"),
            title = LocalizedText(
                en = "6 Things to Check Before Signing Your Offer Letter",
                hi = "ऑफर लेटर पर साइन करने से पहले जांचने वाली 6 बातें",
                mr = "ऑफर लेटरवर सही करण्यापूर्वी तपासण्याच्या 6 गोष्टी"
            ),
            subtitle = LocalizedText(
                en = "Protect your salary, overtime, and return ticket rights.",
                hi = "अपनी सैलरी, ओवरटाइम और वापसी टिकट का अधिकार सुरक्षित रखें।",
                mr = "तुमचा पगार, ओव्हरटाइम आणि परतीच्या तिकिटाचा हक्क सुरक्षित ठेवा."
            ),
            steps = listOf(
                LocalizedText(
                    en = "1. Exact Job Title: Ensure the trade matches your skill (not changed to 'Labour' if hired as 'Electrician').",
                    hi = "1. सही पद का नाम: जांचें कि आपका पद वही लिखा है जिसके लिए इंटरव्यू दिया है।",
                    mr = "1. कामाचे अचूक पद: मुलाखतीप्रमाणेच योग्य पद लिहिले आहे का ते तपासा."
                ),
                LocalizedText(
                    en = "2. Basic vs Allowance Split: End-of-service gratuity and overtime are calculated on BASIC salary — verify both numbers.",
                    hi = "2. बेसिक और भत्ते का अंतर: ओवरटाइम और ग्रेच्युटी 'बेसिक सैलरी' पर जोड़ती है, इसलिए इसे ध्यान से देखें।",
                    mr = "2. बेसिक व भत्ता विभागणी: ओव्हरटाइम आणि ग्रॅच्युइटी 'बेसिक पगारावर' मोजली जाते, ती रक्कम पहा."
                ),
                LocalizedText(
                    en = "3. Duty Hours & Weekly Off: Standard is 8 hours/day, 6 days/week plus 1 paid weekly day off.",
                    hi = "3. ड्यूटी घंटे और छुट्टी: सामान्य ड्यूटी 8 घंटे/दिन, सप्ताह में 6 दिन और 1 दिन सवेतन अवकाश होता है।",
                    mr = "3. कामाचे तास व सुट्टी: सामान्य काम दररोज 8 तास, आठवड्यातून 6 दिवस आणि 1 दिवस पगारी सुट्टी असते."
                ),
                LocalizedText(
                    en = "4. Food, Room & Medical: Clearly confirm whether company provides free mess/allowance, AC accommodation, and health insurance.",
                    hi = "4. खाना, कमरा और मेडिकल: कंपनी मुफ्त खाना/भत्ता, आवास और स्वास्थ्य बीमा दे रही है या नहीं, जांचें।",
                    mr = "4. जेवण, राहणे व विमा: कंपनी मोफत जेवण/भत्ता, निवास आणि आरोग्य विमा देत असल्याची खात्री करा."
                )
            )
        ),
        LearningGuideArticle(
            id = "scam_prevention_guide",
            category = LocalizedText("Scam Alert", "धोखाधड़ी सुरक्षा", "फसवणूक सुरक्षा"),
            title = LocalizedText(
                en = "How Fake Gulf Job Scams Work & How to Stay Safe",
                hi = "फर्जी गल्फ़ जॉब स्कैम कैसे होते हैं और उनसे कैसे बचें",
                mr = "बनावट गल्फ नोकरी फसवणूक कशी होते आणि कसे वाचावे"
            ),
            subtitle = LocalizedText(
                en = "Essential safety briefing for every first-time overseas applicant.",
                hi = "पहली बार विदेश जाने वाले हर कामगार के लिए बेहद ज़रूरी जानकारी।",
                mr = "पहिल्यांदा परदेशात जाणाऱ्या प्रत्येक कामगारासाठी अत्यंत महत्त्वाची माहिती."
            ),
            steps = listOf(
                LocalizedText(
                    en = "1. The 'Visit Visa to Work Visa' Trap: Scammers promise they will convert a tourist visa after arrival. You risk arrest, heavy fines, and zero salary protection.",
                    hi = "1. 'विज़िट वीज़ा से वर्क वीज़ा' का जाल: कई ठग टूरिस्ट वीज़ा पर भेजकर बाद में बदलने का झांसा देते हैं — यह गैर-कानूनी व खतरनाक है।",
                    mr = "1. 'व्हिजिट व्हिसावरून वर्क व्हिसा' सापळा: नंतर व्हिसा बदलून देतो असे सांगून फसवणूक होते — हे बेकायदेशीर व धोकादायक आहे."
                ),
                LocalizedText(
                    en = "2. Fake Direct Offer PDFs: Scammers edit real company logos (Aramco, ADNOC, Lulu) onto fake PDFs and demand urgent 'visa processing' money.",
                    hi = "2. फर्जी कंपनी ऑफर लेटर: बड़ी कंपनियों का लोगो लगाकर फर्जी PDF भेजी जाती है और तुरंत 'वीज़ा फीस' मांगी जाती है।",
                    mr = "2. बनावट कंपनी ऑफर लेटर: मोठ्या कंपन्यांचा लोगो लावून बनावट PDF पाठवून तात्काळ पैशांची मागणी केली जाते."
                ),
                LocalizedText(
                    en = "3. Official Help in India: Call Pravasi Bharatiya Sahayata Kendra (PBSK) toll-free 1800-11-3090 or use madad.gov.in to verify or report fraud.",
                    hi = "3. सरकारी मदद: किसी भी संदेह या शिकायत के लिए भारत सरकार के टोल-फ्री नंबर 1800-11-3090 (PBSK) या madad.gov.in पर संपर्क करें।",
                    mr = "3. अधिकृत मदत: कोणत्याही शंकेसाठी किंवा तक्रारीसाठी भारत सरकारचा टोल-फ्री क्रमांक 1800-11-3090 (PBSK) किंवा madad.gov.in वापरा."
                )
            ),
            isSafetyCritical = true
        )
    )

    val interviewQuestions: List<InterviewQaItem> = listOf(
        InterviewQaItem(
            id = "q_intro",
            tradeTag = LocalizedText("All Trades", "सभी काम", "सर्व कामांसाठी"),
            englishQuestion = "Tell me about yourself and your work experience.",
            localizedQuestionMeaning = LocalizedText(
                en = "Introduce your name, total years of experience, and core trade skill clearly.",
                hi = "अपना नाम, कुल अनुभव और मुख्य काम के बारे में सरल अंग्रेज़ी में बताएं।",
                mr = "तुमचे नाव, एकूण अनुभव आणि मुख्य कामाची माहिती सोप्या इंग्रजीत सांगा."
            ),
            sampleEnglishAnswer = "Sir, my name is Ramesh. I have 4 years of experience as an Electrician in industrial and building wiring. I know safety rules and panel work well.",
            localizedTips = LocalizedText(
                en = "Speak slowly, mention exact years of experience, and smile confidently.",
                hi = "धीरे और साफ बोलें, अपने अनुभव के साल ज़रूर बताएं और आत्मविश्वास रखें।",
                mr = "हळू आणि स्पष्ट बोला, अनुभवाची वर्षे नक्की सांगा आणि आत्मविश्वास ठेवा."
            )
        ),
        InterviewQaItem(
            id = "q_safety",
            tradeTag = LocalizedText("Safety", "सुरक्षा", "सुरक्षा"),
            englishQuestion = "What safety equipment do you use on the job site?",
            localizedQuestionMeaning = LocalizedText(
                en = "Gulf clients prioritize PPE and safety discipline above speed.",
                hi = "गल्फ़ क्लाइंट काम की तेज़ी से ज़्यादा सुरक्षा नियमों (PPE) को महत्व देते हैं।",
                mr = "गल्फ कंपन्या कामाच्या वेगापेक्षा सुरक्षा नियमांना (PPE) सर्वाधिक महत्त्व देतात."
            ),
            sampleEnglishAnswer = "Before starting work, I always wear my safety helmet, reflective jacket, safety goggles, gloves, and steel-toe safety shoes.",
            localizedTips = LocalizedText(
                en = "Remember the word 'PPE' (Personal Protective Equipment) — mentioning it leaves a great impression.",
                hi = "'PPE' शब्द ज़रूर बोलें — इससे इंटरव्यू लेने वाले पर बहुत अच्छा प्रभाव पड़ता है।",
                mr = "'PPE' हा शब्द नक्की वापरा — यामुळे मुलाखत घेणाऱ्यावर उत्तम प्रभाव पडतो."
            )
        ),
        InterviewQaItem(
            id = "q_why_gulf",
            tradeTag = LocalizedText("Motivation", "उद्देश्य", "उद्देश"),
            englishQuestion = "Why do you want to work in the Gulf?",
            localizedQuestionMeaning = LocalizedText(
                en = "Explain your commitment to hard work, discipline, and supporting your family.",
                hi = "बताएं कि आप मेहनत से काम करना चाहते हैं, नियम मानते हैं और परिवार के बेहतर भविष्य के लिए जाना चाहते हैं।",
                mr = "तुम्ही मेहनतीने काम करण्यास, नियम पाळण्यास आणि कुटुंबाच्या प्रगतीसाठी उत्सुक आहात हे सांगा."
            ),
            sampleEnglishAnswer = "I want to grow my career in an international company, learn modern Gulf standards, and support my family with honest hard work.",
            localizedTips = LocalizedText(
                en = "Keep your answer positive and focus on learning, teamwork, and long-term commitment.",
                hi = "उत्तर सकारात्मक रखें और सीखने, टीमवर्क व लंबी अवधि तक काम करने की इच्छा बताएं।",
                mr = "उत्तर सकारात्मक ठेवा आणि शिकण्याची व दीर्घकाळ काम करण्याची तयारी दर्शवा."
            )
        ),
        InterviewQaItem(
            id = "q_tools",
            tradeTag = LocalizedText("Technical", "तकनीकी", "तांत्रिक"),
            englishQuestion = "What do you do if a machine or tool shows a fault?",
            localizedQuestionMeaning = LocalizedText(
                en = "Employers test whether you report problems safely instead of taking risky shortcuts.",
                hi = "कंपनी देखती है कि आप खराबी आने पर जोखिम लेने के बजाय सुरक्षा से रिपोर्ट करते हैं या नहीं।",
                mr = "बिघाड झाल्यास तुम्ही धोका न पत्करता सुरक्षितपणे वरिष्ठांना कळवता का, हे कंपनी तपासते."
            ),
            sampleEnglishAnswer = "I immediately stop the machine safely, put a warning tag if needed, and report the fault to my supervisor before restarting.",
            localizedTips = LocalizedText(
                en = "Never say 'I repair everything myself without telling anyone'. Always say 'Stop safely and inform supervisor'.",
                hi = "यह कभी न कहें कि 'मैं बिना बताए खुद ठीक करता हूँ'। हमेशा कहें कि 'सुरक्षित बंद कर सुपरवाइज़र को बताता हूँ'।",
                mr = "कधीही 'मी कोणाला न सांगता स्वतः दुरुस्त करतो' असे म्हणू नका. 'सुरक्षित थांबवून सुपरवायझरला सांगतो' असे बोला."
            )
        ),
        InterviewQaItem(
            id = "q_salary",
            tradeTag = LocalizedText("Contract", "कॉन्ट्रैक्ट", "करार"),
            englishQuestion = "Are you comfortable with 8 hours duty plus overtime when needed?",
            localizedQuestionMeaning = LocalizedText(
                en = "Confirm readiness for shift schedules and teamwork.",
                hi = "शिफ्ट ड्यूटी और ज़रूरत पड़ने पर नियम से ओवरटाइम के लिए अपनी सहमति बताएं।",
                mr = "शिफ्ट ड्यूटी आणि आवश्यकतेनुसार नियमानुसार ओव्हरटाइम करण्याची तयारी दर्शवा."
            ),
            sampleEnglishAnswer = "Yes sir, I am physically fit and ready for regular duty and overtime as per company rules.",
            localizedTips = LocalizedText(
                en = "Stay polite and verify final overtime rates clearly on your written offer letter later.",
                hi = "विनम्र रहें और बाद में ऑफर लेटर पर ओवरटाइम की दर लिखित में ज़रूर जांचें।",
                mr = "नम्र रहा आणि नंतर ऑफर लेटरवर ओव्हरटाइमचा दर लेखी नक्की तपासा."
            )
        )
    )

    val scamRedFlags: List<ScamRedFlag> = listOf(
        ScamRedFlag(
            id = "flag_visit_visa",
            title = LocalizedText(
                en = "Promise of Work on Visit / Tourist Visa",
                hi = "विज़िट या टूरिस्ट वीज़ा पर नौकरी का वादा",
                mr = "व्हिजिट किंवा टूरिस्ट व्हिसावर नोकरीचे आमिष"
            ),
            explanation = LocalizedText(
                en = "Working on a tourist or visit visa is illegal across all 6 Gulf nations and leads to deportation or bans.",
                hi = "सभी 6 खाड़ी देशों में टूरिस्ट वीज़ा पर काम करना गैर-कानूनी है और इससे डिपोर्ट व बैन लग सकता है।",
                mr = "सर्व 6 आखाती देशांमध्ये टूरिस्ट व्हिसावर काम करणे बेकायदेशीर आहे; यामुळे हकालपट्टी व बंदी येऊ शकते."
            )
        ),
        ScamRedFlag(
            id = "flag_cash_only",
            title = LocalizedText(
                en = "Unlicensed Sub-Agent Demanding Cash Without Receipt",
                hi = "बिना लाइसेंस दलाल द्वारा बिना रसीद नकद मांगना",
                mr = "परवाना नसलेल्या दलालाकडून पावतीशिवाय रोख पैशांची मागणी"
            ),
            explanation = LocalizedText(
                en = "Always verify the Recruiting Agent (RA) registration on emigrate.gov.in and avoid paying cash in personal hands.",
                hi = "emigrate.gov.in पर एजेंट लाइसेंस जांचें और किसी व्यक्ति को हाथ में बिना रसीद नकद न दें।",
                mr = "emigrate.gov.in वर एजंटची नोंदणी तपासा आणि पावतीशिवाय हातात रोख पैसे देऊ नका."
            )
        ),
        ScamRedFlag(
            id = "flag_no_interview",
            title = LocalizedText(
                en = "Instant Selection Without Interview or Trade Test",
                hi = "बिना इंटरव्यू या ट्रेड टेस्ट के तुरंत सेलेक्शन",
                mr = "मुलाखत किंवा ट्रेड टेस्टशिवाय झटपट निवड"
            ),
            explanation = LocalizedText(
                en = "Real Gulf employers conduct phone/video interviews or trade tests before issuing an offer letter.",
                hi = "असली कंपनियां ऑफर लेटर देने से पहले इंटरव्यू या ट्रेड टेस्ट ज़रूर लेती हैं।",
                mr = "खऱ्या गल्फ कंपन्या ऑफर लेटर देण्यापूर्वी मुलाखत किंवा ट्रेड टेस्ट नक्की घेतात."
            )
        ),
        ScamRedFlag(
            id = "flag_personal_gmail",
            title = LocalizedText(
                en = "Offer Letters from Gmail / Yahoo / WhatsApp-Only Accounts",
                hi = "Gmail / Yahoo या केवल व्हाट्सएप से आए ऑफर लेटर",
                mr = "Gmail / Yahoo किंवा फक्त व्हॉट्सॲपवरून आलेले ऑफर लेटर"
            ),
            explanation = LocalizedText(
                en = "Scammers use free email IDs pretending to be major oil, gas, or supermarket brands.",
                hi = "ठग बड़ी कंपनियों के नाम का इस्तेमाल करके मुफ्त Gmail पतों से नकली ऑफर लेटर भेजते हैं।",
                mr = "फसवणूक करणारे मोठ्या कंपन्यांच्या नावाने मोफत Gmail खात्यावरून बनावट ऑफर लेटर पाठवतात."
            )
        ),
        ScamRedFlag(
            id = "flag_medical_bypass",
            title = LocalizedText(
                en = "Asking Money to 'Pass' Medical Without Real Checkup",
                hi = "बिना असली जांच के मेडिकल 'पास' कराने के नाम पर पैसे",
                mr = "खऱ्या तपासणीशिवाय मेडिकल 'पास' करण्यासाठी पैसे मागणे"
            ),
            explanation = LocalizedText(
                en = "GCC medicals are strictly biometric and digitally uploaded via Wafid/GAMCA — no agent can fake them.",
                hi = "GCC मेडिकल पूरी तरह बायोमेट्रिक और डिजिटल (Wafid/GAMCA) होता है — कोई इसे नकली नहीं करा सकता।",
                mr = "GCC मेडिकल पूर्णपणे बायोमेट्रिक व डिजिटल (Wafid/GAMCA) असते — कोणीही त्यात फेरफार करू शकत नाही."
            )
        )
    )
}
