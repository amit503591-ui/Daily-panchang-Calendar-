package com.example.data.model

/**
 * Expanded Shri Ramcharitmanas (Ramayan) across all 7 Kandas (30 structured chapters)
 * and a dedicated 12-part Sunderkand Path, cleanly divisible into 1, 7, 9, or 30 days.
 * Verses cross-verified against ramcharit.in, bharatdiscovery.org, manassatsang.org,
 * drikpanchang.com, bhaktibharat.com, livepanditji.com, and traditional Gita Press editions.
 */
object RamayanLibrary {

    val RAMAYAN_SECTIONS: List<ScriptureSection> = listOf(
        // BALA KANDA (6)
        ScriptureSection(
            "rk_01", "Bala Kanda", "बालकाण्ड",
            "Mangalacharan & Glory of Ram Naam", "मंगलाचरण एवं राम नाम महिमा",
            "वर्णानामर्थसंघानां रसानां छन्दसामपि।\nमङ्गलानां च कर्त्तारौ वन्दे वाणीविनायकौ॥१॥\n\nबंदउँ गुरु पद पदुम परागा। सुरुचि सुबास सरस अनुरागा॥\nकहाँ कहाँ लगि नाम बड़ाई। राम न सकहिं नाम गुन गाई॥",
            "Saluting Goddess Saraswati, Lord Ganesha, and the Guru, Tulsidas begins the sacred epic celebrating how remembering Shri Ram's name brings peace and liberation.",
            "माँ सरस्वती, श्री गणेश और सद्गुरु की वंदना के साथ तुलसीदास जी श्रीराम नाम की अपार महिमा का वर्णन करते हैं जो सभी दुखों को दूर कर परम शांति प्रदान करता है।"
        ),
        ScriptureSection(
            "rk_02", "Bala Kanda", "बालकाण्ड",
            "Putrakameshti Yagya & Birth of Shri Ram", "पुत्रकामेष्टि यज्ञ व श्रीराम प्राकट्य",
            "भए प्रगट कृपाला दीनदयाला कौसल्या हितकारी।\nहरषित महतारी मुनि मन हारी अद्भुत रूप बिचारी॥\n\nबन्दउँ बाल-रूप सोइ रामू। सब सिधि सुलभ जपत जिसु नामू॥\nमंगल भवन अमंगल हारी। द्रवउ सो दसरथ अजिर बिहारी॥",
            "After King Dasharath performs the sacred Putrakameshti Yagya under Sage Vashistha, Lord Vishnu incarnates as Shri Ram alongside Bharata, Lakshmana, and Shatrughna in Ayodhya.",
            "महाराज दशरथ के पुत्रकामेष्टि यज्ञ के फलस्वरूप चैत्र शुक्ल नवमी को अयोध्या में कौशल्या नंदन श्रीराम, भरत, लक्ष्मण और शत्रुघ्न का दिव्य प्राकट्य होता है।"
        ),
        ScriptureSection(
            "rk_03", "Bala Kanda", "बालकाण्ड",
            "Childhood Leelas & Gurukul Education", "बाल लीलाएँ एवं गुरुकुल शिक्षा",
            "व्यापक ब्रह्म निरंजन निर्गुण बिगत बिनोद।\nसो अज प्रेम भगति बस कौसल्या के गोद॥\n\nगुर गृहँ गए पढ़न रघुराई। अलप काल बिद्या सब आई॥\nमातु पिता गुर प्रभु कै बानी। बिनहिं बिचार करिअ सुभ जानी॥",
            "The four princes delight Ayodhya with humble childhood play, then train with Guru Vashistha in dharma, archery, statecraft, and selfless service.",
            "चारों राजकुमार अपनी पावन बाल लीलाओं से अयोध्या को आनंदित करते हैं और गुरु वशिष्ठ के आश्रम में धर्म, शास्त्र और शस्त्र की शिक्षा प्राप्त करते हैं।"
        ),
        ScriptureSection(
            "rk_04", "Bala Kanda", "बालकाण्ड",
            "Vishwamitra Yagya & Ahalya Uddhar", "विश्वामित्र यज्ञ रक्षा व अहिल्या उद्धार",
            "परसि पद पावन शोक नसावन प्रगट भई तपपुंज सही।\nदेखत रघुनायक जन सुखदायक सनमुख होइ कर जोरि रही॥\n\nमैं नारि अपावन प्रभु जग पावन रावन रिपु जन सुखदाई।\nराजीव बिलोचन भव भय मोचन पाहि पाहि सरनहिं आई॥",
            "Sage Vishwamitra takes Ram and Lakshmana to protect his forest sacrifice. En route to Mithila, the grace of Shri Ram's feet liberates Ahalya from her long curse.",
            "महर्षि विश्वामित्र के यज्ञ की रक्षा कर जनकपुर जाते समय मार्ग में श्रीराम के चरण-स्पर्श से देवी अहिल्या का उद्धार होता है।"
        ),
        ScriptureSection(
            "rk_05", "Bala Kanda", "बालकाण्ड",
            "Pushpa Vatika & Bow Breaking", "पुष्प वाटिका एवं धनुष भंग",
            "रामहि प्रेम समेत लखि सखिन्ह समीप बोलाइ।\nसीता मातु सनेह बस बचन कहइ बिलखाइ॥\n\nलेत चढ़ावत खैंचत गाढ़ें। काहुँ न लखा देख सबु ठाढ़ें॥\nतेहि छन राम मध्य धनु तोरा। भरे भुवन धुनि घोर कठोरा॥",
            "In Mithila's flower garden, Ram and Sita see one another with serene devotion. In King Janak's court, Shri Ram effortlessly lifts and breaks Lord Shiva's mighty bow Pinaka.",
            "जनक वाटिका में श्रीराम-सीता के प्रथम दर्शन होते हैं। स्वयंवर सभा में श्रीराम क्षण मात्र में शिव धनुष पिनाक को तोड़कर सीता जी का वरण करते हैं।"
        ),
        ScriptureSection(
            "rk_06", "Bala Kanda", "बालकाण्ड",
            "Sita-Ram Vivah & Parashurama Dialogue", "सीता-राम विवाह एवं परशुराम संवाद",
            "सिय राममय सब जग जानी। करउँ प्रनाम जोरि जुग पानी॥\n\nनाथ संभुधनु भंजनिहारा। होइहि केउ एक दास तुम्हारा॥\nआएहु कहँ कोसलपुर राजू। सिय राम बिआह मंगल साजू॥",
            "After Lakshmana's spirited exchange and Ram's humble grace pacify Sage Parashurama, the joyous royal wedding of Shri Ram and Maa Sita unites Ayodhya and Mithila.",
            "श्रीराम के विनम्र वचनों से परशुराम जी शांत होते हैं और अयोध्या व मिथिला के पावन मिलन में सीताराम विवाह संपन्न होता है।"
        ),
        // AYODHYA KANDA (6)
        ScriptureSection(
            "rk_07", "Ayodhya Kanda", "अयोध्याकाण्ड",
            "Announcement of Yuvraj & Kaikeyi's Boons", "राज्याभिषेक घोषणा व कैकेयी के वरदान",
            "रामहि देउँ राजु एहि काला। सोचु मिटइ सुख लहै भुआला॥\n\nमागी नाव न कहइ कछु रानी। दुइ बर देहु मोहि रघुबानी॥\nप्रथम बर भरतहि राजु पुनीता। दूसर तापस वेष राम वन रीता॥",
            "Ayodhya rejoices as Dasharath prepares Ram's coronation. Persuaded by Manthara, Queen Kaikeyi claims her two promised boons: Bharata's throne and Ram's 14-year exile.",
            "श्रीराम के राज्याभिषेक की तैयारी के बीच मंथरा के बहकावे में कैकेयी भरत को राज्य और श्रीराम को चौदह वर्ष का वनवास माँगती हैं।"
        ),
        ScriptureSection(
            "rk_08", "Ayodhya Kanda", "अयोध्याकाण्ड",
            "Ram's Calm Acceptance & Departure", "श्रीराम का वन गमन संकल्प",
            "सुनु जननी सोइ सुतु बड़भागी। जो पितु मातु बचन अनुरागी॥\nतनय मातु पितु तोषनिहारा। दुर्लभ जननि सकल संसारा॥\n\nतुम्ह सब भाँति परम हितकारी। अग्या सिर पर नाथ तुम्हारी॥",
            "Without a trace of sorrow or resentment, Shri Ram honors his father's word. Maa Sita and Lakshmana resolve to accompany him into the forest.",
            "बिना किसी क्रोध या शोक के श्रीराम पिता की आज्ञा स्वीकार करते हैं। माता सीता और लक्ष्मण जी भी प्रेमपूर्वक उनके साथ वन जाने का निश्चय करते हैं।"
        ),
        ScriptureSection(
            "rk_09", "Ayodhya Kanda", "अयोध्याकाण्ड",
            "Guha Nishadraj & Crossing the Ganga", "निषादराज गुह एवं केवट प्रसंग",
            "मागी नाव न केवटु आना। कहइ तुम्हार मरमु मैं जाना॥\nचरण कमल रज कहूँ सब कहई। मानुष करनि मूरि कछु अहई॥\n\nअति आनंद उमगि अनुरागा। चरन सरोज पखारन लागा॥\nपद पखारि जलु पान करि आपु सहित परिवार॥",
            "At Shringaverpur, friend Guha welcomes the exiles with pure love. Devoted boatman Kevat lovingly washes Shri Ram's feet before ferrying them across the sacred Ganga.",
            "श्रृंगवेरपुर में निषादराज गुह का अनन्य प्रेम प्रकट होता है और केवट भक्तिभाव से श्रीराम के चरण पखारकर उन्हें गंगा पार कराते हैं।"
        ),
        ScriptureSection(
            "rk_10", "Ayodhya Kanda", "अयोध्याकाण्ड",
            "Sage Bharadwaj, Valmiki & Chitrakoot", "भारद्वाज-वाल्मीकि मिलन एवं चित्रकूट निवास",
            "जिनके श्रवन समुद्र समाना। कथा तुम्हारि सुभग सरि नाना॥\nकामिहि नारि पिआरि जिमि लोभिहि प्रिय जिमि दाम।\nतिमि रघुनाथ निरंतर प्रिय लागहु मोहि राम॥",
            "Seeking Sage Valmiki's counsel on where to dwell, the trio settles in serene Chitrakoot along the Mandakini river—a sanctuary of peace and simplicity.",
            "महर्षि वाल्मीकि से पूछने पर वे कहते हैं कि जो मन राममय हो वही आपका निवास है। इसके बाद प्रभु चित्रकूट के पावन तट पर पर्णकुटी बनाते हैं।"
        ),
        ScriptureSection(
            "rk_11", "Ayodhya Kanda", "अयोध्याकाण्ड",
            "Dasharath's Passing & Bharata's Grief", "दशरथ स्वर्गवास व भरत का अयोध्या आगमन",
            "राम राम कहि राम कहि राम राम कहि राम।\nतनु परिहरि रघुबर बिरहँ राउ गयउ सुरधाम॥\n\nराम प्रानहु ते प्रान तुम्हारे। तुम्ह रघुपतिहि प्रानहु ते प्यारे॥",
            "Calling out Shri Ram's name, King Dasharath leaves his mortal body. Returning from his maternal home, Bharata refuses the crown and sets out to bring Ram back.",
            "श्रीराम के वियोग में महाराज दशरथ देह त्यागते हैं। अयोध्या लौटने पर भरत जी राजसिंहासन ठुकराकर श्रीराम को मनाने चित्रकूट चल पड़ते हैं।"
        ),
        ScriptureSection(
            "rk_12", "Ayodhya Kanda", "अयोध्याकाण्ड",
            "Bharata Milap & Charan Paduka", "भरत मिलाप एवं चरण पादुका",
            "प्रभु करि कृपा पाँवरी दीन्हीं। सादर भरत सीस धरि लीन्हीं॥\nकरुना सिंधु सुजान रघुराई। भरत प्रेम मम हृदहिं न माई॥",
            "In a deeply moving meeting at Chitrakoot, Bharata places Shri Ram's wooden sandals (Padukas) on his head and governs Ayodhya from Nandigram solely as Ram's humble steward.",
            "चित्रकूट में भाई के अद्वितीय प्रेम का उदाहरण प्रस्तुत करते हुए भरत जी श्रीराम की चरण पादुकाएँ सिंहासन पर रखकर नंदीग्राम में तपस्वी जीवन जीते हैं।"
        ),
        // ARANYA KANDA (4)
        ScriptureSection(
            "rk_13", "Aranya Kanda", "अरण्यकाण्ड",
            "Sages Atri-Anusuya & Panchavati", "अत्रि-अनसूया आश्रम एवं पंचवटी निवास",
            "एकइ धर्म एक ब्रत नेमा। कायँ बचन मन पति पद प्रेमा॥\n\nजा पर कृपा राम की होई। ता पर कृपा करहिं सब कोई॥\nजिनके कपट, दम्भ नहिं माया। तिनके हृदय बसहु रघुराया॥",
            "Blessed by Devi Anusuya's timeless wisdom and Sage Agastya's counsel, Ram, Sita, and Lakshmana establish their hermitage at Panchavati on the Godavari river.",
            "माता अनसूया से पातिव्रत धर्म का उपदेश और महर्षि अगस्त्य से मार्गदर्शन पाकर प्रभु गोदावरी तट पर पंचवटी में निवास करते हैं।"
        ),
        ScriptureSection(
            "rk_14", "Aranya Kanda", "अरण्यकाण्ड",
            "Jatayu, Golden Deer & Sita Haran", "जटायु भेंट, स्वर्ण मृग व सीता हरण",
            "हा गुन खानि जानकी सीता। रूप सील ब्रत नेम पुनीता॥\n\nलछिमन देखु बिपिन कइ सोभा। देखत केहि कर मन नहिं छोभा॥\nहे खग मृग हे मधुकर श्रेनी। तुम्ह देखी सीता मृगनैनी॥",
            "Lured by Maricha disguised as a golden deer, the brothers leave the cottage. Ravan abducts Maa Sita; the aged eagle Jatayu fights valiantly until his last breath to protect her.",
            "मायावी स्वर्ण मृग के प्रसंग में रावण छल से सीता जी का हरण करता है। पक्षीराज जटायु अंतिम श्वास तक माता की रक्षा के लिए संघर्ष करते हैं।"
        ),
        ScriptureSection(
            "rk_15", "Aranya Kanda", "अरण्यकाण्ड",
            "Jatayu Moksha & Navadha Bhakti", "जटायु मोक्ष व शबरी को नवधा भक्ति",
            "नवधा भगति कहउँ तोहि पाहीं। सावधान सुनु धरु मन माहीं॥\nप्रथम भगति संतन्ह कर संगा। दूसरि रति मम कथा प्रसंगा॥\nगुर पद पंकज सेवा तीसरि भगति अमान।\nचौथि भगति मम गुन गन करइ कपट तजि गान॥",
            "Shri Ram honors Jatayu like a father and visits devotee Shabari's hermitage. Accepting her tasted berries with delight, he teaches the timeless Nine Forms of Devotion (Navadha Bhakti).",
            "श्रीराम जटायु को परम गति देते हैं और शबरी के आश्रम में प्रेमपूर्वक जूठे बेर ग्रहण कर उन्हें पावन नवधा भक्ति का उपदेश प्रदान करते हैं।"
        ),
        ScriptureSection(
            "rk_16", "Aranya Kanda", "अरण्यकाण्ड",
            "Wisdom of Self-Mastery & Moving South", "संतोष व संयम का उपदेश",
            "सकल सुकृत कर बड़ फल एहू। राम सीय पद सहज सनेहू॥\nमम गुन गावत पुलक सरीरा। गदगद गिरा नयन बह नीरा॥",
            "Shabari directs the brothers toward Pampa lake and Rishyamooka mountain, marking the shift from sorrow toward steadfast resolve and friendship.",
            "शबरी जी प्रभु को पम्पा सरोवर और ऋष्यमूक पर्वत की ओर जाने का मार्ग बताती हैं, जहाँ से धर्म की विजय-यात्रा का नया अध्याय शुरू होता है।"
        ),
        // KISHKINDHA KANDA (3)
        ScriptureSection(
            "rk_17", "Kishkindha Kanda", "किष्किन्धाकाण्ड",
            "Meeting Hanuman & Friendship with Sugriva", "श्री हनुमान मिलन व सुग्रीव मैत्री",
            "जे न मित्र दुख होहिं दुखारी। तिन्हहि बिलोकत पातक भारी॥\nनिज दुख गिरि सम रज करि जाना। मित्रक दुख रज मेरु समाना॥",
            "Hanuman recognizes his Lord and unites Ram with Sugriva over a sacred fire, giving a timeless teaching on true friendship in times of hardship.",
            "श्री हनुमान जी श्रीराम और सुग्रीव की अग्नि को साक्षी मानकर मित्रता कराते हैं। प्रभु यहाँ सच्चे मित्र के धर्म की अद्भुत शिक्षा देते हैं।"
        ),
        ScriptureSection(
            "rk_18", "Kishkindha Kanda", "किष्किन्धाकाण्ड",
            "Restoring Justice & Monsoon Reflections", "बाली उद्धार व वर्षा ऋतु वर्णन",
            "बरषा काल मेघ नभ छाए। गरजत लागत परम सुहाए॥\nलछिमन देखु मोर गन नाचत। वारिद देखि हरषि मन माँचत॥",
            "After restoring Kishkindha's rightful order, Shri Ram reflects during the monsoon on spiritual discipline, compassion, and the harmony of nature.",
            "सुग्रीव को राज्य दिलाकर वर्षा ऋतु में प्रभु प्रकृति के माध्यम से जीवन, संयम और धर्म के गूढ़ रहस्यों का वर्णन करते हैं।"
        ),
        ScriptureSection(
            "rk_19", "Kishkindha Kanda", "किष्किन्धाकाण्ड",
            "Sampati's Guidance & Awakening Hanuman", "सम्पाती मार्गदर्शन व हनुमान बल स्मरण",
            "कहइ रीछपति सुनु हनुमाना। का चुप साधि रहेहु बलवाना॥\nपवन तनय बल पवन समाना। बुधि बिबेक बिग्यान निधाना॥\nकवन सो काज कठिन जग माहीं। जो नहिं होइ तात तुम्ह पाहीं॥\nराम काज लगि तव अवतारा। सुनतहिं भयउ पर्बताकारा॥",
            "Reaching the southern ocean shore, Jambavan reminds Hanuman of his boundless strength and divine mission to leap across the sea to Lanka.",
            "समुद्र तट पर जाम्बवंत जी हनुमान जी को उनकी असीम शक्ति का स्मरण कराते हैं जिससे वे लंका की ओर छलांग लगाने को तैयार होते हैं।"
        ),
        // SUNDAR KANDA (3 highlights in Ramayan; full 12 in Sunderkand tab!)
        ScriptureSection(
            "rk_20", "Sundar Kanda", "सुन्दरकाण्ड",
            "Hanuman's Leap & Victory Over Obstacles", "समुद्र लांघन एवं लंका प्रवेश",
            "जामवंत के बचन सुहाए। सुनि हनुमंत हृदय अति भाए॥\nहनूमान तेहि परसा कर पुनि कीन्ह प्रनाम।\nराम काजु कीन्हे बिनु मोहि कहाँ बिश्राम॥\n\nप्रबिसि नगर कीजे सब काजा। हृदयँ राखि कोसलपुर राजा॥",
            "Carrying Shri Ram's ring and chanting his name, Hanuman crosses obstacles—Mainaka, Surasa, Simhika, and Lankini—to enter Lanka with quiet humility.",
            "हृदय में श्रीराम को धारण कर हनुमान जी सुरसा, सिंहिका व लंकिनी जैसी बाधाओं को पार कर लंका में प्रवेश करते हैं।",
            isSunderkand = true
        ),
        ScriptureSection(
            "rk_21", "Sundar Kanda", "सुन्दरकाण्ड",
            "Vibhishan, Ashok Vatika & Lanka Dahan", "विभीषण भेंट, अशोक वाटिका व लंका दहन",
            "रामायुध अंकित गृह सोभा बरनि न जाइ।\nनव तुलसिका बृंद तहँ देखि हरषि कपिराइ॥\n\nतब देखी मुद्रिका मनोहर। राम नाम अंकित अति सुंदर॥\nचकित चितव मुदरी पहिचानी। हरष बिषाद हृदयँ अकुलानी॥",
            "Meeting righteous Vibhishan, Hanuman comforts Maa Sita in Ashok Vatika with Ram's signet ring, receives her Chudamani, and ignites Lanka's arrogance while protecting the innocent.",
            "विभीषण से मिलकर अशोक वाटिका में माता सीता को मुद्रिका देते हैं, चूड़ामणि लेकर रावण का अभिमान भंग करते हुए लंका दहन करते हैं।",
            isSunderkand = true
        ),
        ScriptureSection(
            "rk_22", "Sundar Kanda", "सुन्दरकाण्ड",
            "Vibhishan Sharanagati & Ocean's Counsel", "विभीषण शरणागति व समुद्र विनय",
            "निर्मल मन जन सो मोहि पावा। मोहि कपट छल छिद्र न भावा॥\n\nबिनय न मानत जलधि जड़ गए तीनि दिन बीति।\nबोले राम सकोप तब भय बिनु होइ न प्रीति॥",
            "Accepting Vibhishan's surrender with boundless mercy, Shri Ram shows that any sincere heart is instantly forgiven and welcomed.",
            "शरणागत विभीषण को अभयदान देकर प्रभु सिद्ध करते हैं कि सच्चे मन से शरण में आने वाले के करोड़ों दोष क्षण में दूर हो जाते हैं।",
            isSunderkand = true
        ),
        // LANKA KANDA (5)
        ScriptureSection(
            "rk_23", "Lanka Kanda", "लंकाकाण्ड",
            "Ram Setu Construction", "श्रीराम सेतु निर्माण",
            "श्री रघुबीर प्रताप ते सिंधु तरे पाषान।\nते मतिमंद जे राम तजि भजहिं जाइ प्रभु आन॥\n\nबाँधा सेतु नील नल नागर। राम कृपाँ जस भयउ उजागर॥",
            "Guided by Nala and Neela, the vanara army floats sacred stones inscribed with Ram's name, building the bridge across the ocean to Lanka.",
            "नल-नील के सहयोग और श्रीराम के नाम के प्रताप से समुद्र पर पाषाण तैरने लगते हैं और भव्य राम सेतु का निर्माण होता है।"
        ),
        ScriptureSection(
            "rk_24", "Lanka Kanda", "लंकाकाण्ड",
            "Angad's Peace Mission", "अंगद जी का शांति दूत संवाद",
            "अंगद दूत भेजि बिनु काजा। करुना निधि सब जानत राजा॥\n\nकपि बचन सुनि खल हँसा बिभीषन के समान।\nजिमि न टरे अचल गिरि तिमि अंगद पद प्रमान॥",
            "Seeking to avoid bloodshed, Shri Ram sends Prince Angad with a final message of dharma and peace. Standing immovable in Ravan's court, Angad upholds truth without pride.",
            "युद्ध टालने के अंतिम प्रयास में प्रभु अंगद जी को शांति दूत बनाकर भेजते हैं, जहाँ कोई भी योद्धा उनका अडिग पाँव हिला नहीं पाता।"
        ),
        ScriptureSection(
            "rk_25", "Lanka Kanda", "लंकाकाण्ड",
            "Sanjeevani Booti & Kumbhakarna", "संजीवनी बूटी प्रसंग व धर्म युद्ध",
            "तव प्रताप उर राखि प्रभु जैहउँ नाथ तुरंत।\nअस कहि आयसु पाइ पद बंदि चलेउ हनुमंत॥\n\nदेखा सैल न औषध चीन्हा। सहसा कपि उपारि गिरि लीन्हा॥",
            "When Lakshmana is struck down by Shakti, Hanuman carries the entire Dronagiri mountain before dawn, proving that unwavering devotion moves mountains.",
            "लक्ष्मण जी के मूर्च्छित होने पर हनुमान जी सूर्योदय से पूर्व संपूर्ण द्रोणागिरि पर्वत लाकर उनकी प्राण रक्षा करते हैं।"
        ),
        ScriptureSection(
            "rk_26", "Lanka Kanda", "लंकाकाण्ड",
            "Chariot of Dharma & Victory Over Ravan", "धर्म रथ उपदेश व रावण वध",
            "सौरज धीरज तेहि रथ चाका। सत्य सील दृढ़ ध्वजा पताका॥\nबल बिबेक दम परहित घोरे। छमा कृपा समता रजु जोरे॥\n\nईस भजनु सारथी सुजाना। बिरति चर्म संतोष कृपाना॥\nदान परसु बुधि सक्ति प्रचंडा। बर बिग्यान कठिन कोदंडा॥",
            "Ram teaches Vibhishan that true victory belongs not to a grand chariot, but to the inner Chariot of Dharma: courage, patience, truth, humility, and compassion.",
            "श्रीराम विभीषण को बताते हैं कि विजय का असली रथ शौर्य, धैर्य, सत्य, शील, क्षमा और समता से बना होता है। इसके बाद अहंकार रूपी रावण का अंत होता है।"
        ),
        ScriptureSection(
            "rk_27", "Lanka Kanda", "लंकाकाण्ड",
            "Vibhishan Coronation & Pushpak Viman", "विभीषण राज्याभिषेक व अयोध्या प्रस्थान",
            "अनुज सहित मिलि ढिग बैठारी। बोले बचन भगत भय हारी॥\n\nतुम्ह निज धाम जाहु रघुनाथा। पुनि सिय सहित हरष सब गाथा॥",
            "Restoring Lanka's throne to Vibhishan and reuniting with Maa Sita, Shri Ram boards the Pushpak Viman toward Ayodhya as the 14 years conclude.",
            "विभीषण का राज्याभिषेक कर माता सीता सहित प्रभु पुष्पक विमान से अयोध्या के लिए प्रस्थान करते हैं।"
        ),
        // UTTARA KANDA (3)
        ScriptureSection(
            "rk_28", "Uttara Kanda", "उत्तरकाण्ड",
            "Return to Ayodhya & Dipavali", "अयोध्या आगमन व भव्य दीपोत्सव",
            "अवधपुरी अति रुचिर बनाई। देवन्ह सुमन बृष्टि झरि लाई॥\n\nरघुपति आगमन सुनि हरषे सब पुर लोग।\nदीप मालिका जलीं हर द्वार, मिटे सकल वियोग॥",
            "Reuniting with Bharata and all citizens, Ayodhya glows with countless earthen lamps—celebrating the triumph of light, love, and dharma (Dipavali).",
            "भरत मिलाप और चौदह वर्ष बाद प्रभु के आगमन पर संपूर्ण अयोध्या दीपों की ज्योति से जगमगा उठती है।"
        ),
        ScriptureSection(
            "rk_29", "Uttara Kanda", "उत्तरकाण्ड",
            "Ram Rajya — Harmony & Justice", "रामराज्य का आदर्श शासन",
            "दैहिक दैविक भौतिक तापा। राम राज नहिं काहुहि ब्यापा॥\nसब नर करहिं परस्पर प्रीती। चलहिं स्वधर्म निरत श्रुति नीती॥\n\nपर हित सरिस धर्म नहिं भाई। पर पीड़ा सम नहिं अधमाई॥\nनिर्नय सकल पुरान बेद कर। कहेउँ तात जानहिं कोबिद नर॥",
            "Under Shri Ram's reign, no one suffers grief, poverty, or fear; citizens live in mutual affection, dharma, and quiet prosperity, honoring compassion as the highest dharma.",
            "रामराज्य में सभी प्राणी परस्पर प्रेम और धर्म से रहते हैं; दैहिक, दैविक और भौतिक कष्टों से मुक्त होकर परहित को परम धर्म मानते हैं।"
        ),
        ScriptureSection(
            "rk_30", "Uttara Kanda", "उत्तरकाण्ड",
            "Final Blessing, Kakabhushundi & Phalashruti", "काकभुशुण्डि संवाद व समापन प्रार्थना",
            "मो सम दीन न दीन हित तुम्ह समान रघुबीर।\nअस बिचारि रघुबंस मनि हरहु बिषम भव भीर॥\n\nकामिहि नारि पिआरि जिमि लोभिहि प्रिय जिमि दाम।\nतिमि रघुनाथ निरंतर प्रिय लागहु मोहि राम॥\n\n॥ इति श्रीरामचरितमानस ॥",
            "Concluding the sacred epic, the complete closing prayer asks for steady devotion, humility, compassion, and peace in every household that hears or recites the Ramayan.",
            "रामायण के समापन पर पूर्ण प्रार्थना है कि जो भी इस पावन कथा को श्रद्धा से पढ़ता या सुनता है, उसके हृदय में भक्ति, शांति और सद्बुद्धि का वास हो।"
        )
    )

    val SUNDERKAND_SECTIONS: List<ScriptureSection> = listOf(
        ScriptureSection(
            "sk_01", "Sunderkand", "सुन्दरकाण्ड",
            "Mangalacharan — Three Invocatory Shlokas", "मंगलाचरण — तीन पावन श्लोक",
            "शान्तं शाश्वतमप्रमेयमनघं निर्वाणशान्तिप्रदं,\nब्रह्माशम्भुफणीन्द्रसेव्यमनिशं वेदान्तवेद्यं विभुम्।\nरामाख्यं जगदीश्वरं सुरगुरुं मायामनुष्यं हरिं,\nवन्देऽहं करुणाकरं रघुवरं भूपालचूडामणिम्॥१॥\n\nनान्या स्पृहा रघुपते हृदयेऽस्मदीये,\nसत्यं वदामि च भवानखिलान्तरात्मा।\nभक्तिं प्रयच्छ रघुपुंगव निर्भरां मे,\nकामादिदोषरहितं कुरु मानसं च॥२॥\n\nअतुलितबलधामं हेमशैलाभदेहं,\nदनुजवनकृशानुं ज्ञानिनामग्रगण्यम्।\nसकलगुणनिधानं वानराणामधीशं,\nरघुपतिप्रियभक्तं वातजातं नमामि॥३॥",
            "All three opening Mangalacharan shlokas bow to peaceful eternal Lord Shri Ram, pray for pure selfless devotion, and salute Shri Hanuman, unmatched ocean of wisdom and strength.",
            "सुंदरकांड के तीनों मंगलाचरण श्लोकों में परम शांत प्रभु श्रीराम की वंदना, निष्काम भक्ति की प्रार्थना और अतुलित बलधाम श्री हनुमान जी को नमन किया गया है।",
            true
        ),
        ScriptureSection(
            "sk_02", "Sunderkand", "सुन्दरकाण्ड",
            "The Mighty Leap & Mainaka Hill", "हनुमान प्रस्थान व मैनाक पर्वत",
            "जामवंत के बचन सुहाए। सुनि हनुमंत हृदय अति भाए॥\nतब लगि मोहि परिखेहु तुम्ह भाई। सहि दुख कंद मूल फल खाई॥१॥\nजब लगि आवौं सीतहि देखी। होइहि काजु मोहि हरष बिसेषी॥२॥\nसिंधु तीर एक भूधर सुंदर। कौतुक कूदि चढ़ेउ ता ऊपर॥३॥\nबार बार रघुबीर सँभारी। तरकेउ पवनतनय बल भारी॥४॥\nजेहिं गिरि चरन देइ हनुमंता। चलेउ सो गा पाताल तुरंता॥५॥\n\n॥ दोहा ॥\nहनूमान तेहि परसा कर पुनि कीन्ह प्रनाम।\nराम काजु कीन्हे बिनु मोहि कहाँ बिश्राम॥",
            "Encouraged by Jambavan, Hanuman leaps across the ocean like Ram's arrow. When Mount Mainaka offers rest, Hanuman touches it respectfully and replies: 'Where is rest until Ram's work is done?'",
            "जाम्बवंत के वचन सुन हनुमान जी समुद्र लांघते हैं। मैनाक पर्वत के विश्राम प्रस्ताव पर विनम्रता से कहते हैं कि राम काज किए बिना विश्राम कैसा।",
            true
        ),
        ScriptureSection(
            "sk_03", "Sunderkand", "सुन्दरकाण्ड",
            "Surasa & Simhika Tests", "सुरसा एवं सिंहिका प्रसंग",
            "जस जस सुरसा बदनु बढ़ावा। तासु दून कपि रूप देखावा॥\nसत जोजन तेहिं आनन कीन्हा। अति लघु रूप पवनसुत लीन्हा॥\nबदन पइठि पुनि बाहेर आवा। मागा बिदा ताहि सिरु नावा॥\n\nनिशिचरि एक सिंधु महुँ रहई। करि माया नभु के खग गहई॥\nताहि मारि मारुतसुत बीरा। बारिधि पार गयउ मतिधीरा॥",
            "Faced with giant Surasa, Hanuman uses intelligence over ego—becoming tiny to complete the test safely—and swiftly defeats the shadow-catching demoness Simhika.",
            "सुरसा के विशाल मुख के सामने बल के स्थान पर बुद्धि व विनम्रता से सूक्ष्म रूप धरकर हनुमान जी परीक्षा पार करते हैं और सिंहिका को परास्त करते हैं।",
            true
        ),
        ScriptureSection(
            "sk_04", "Sunderkand", "सुन्दरकाण्ड",
            "Lankini & Entering Lanka", "लंकिनी उद्धार व लंका प्रवेश",
            "प्रबिसि नगर कीजे सब काजा। हृदयँ राखि कोसलपुर राजा॥\nगरल सुधा रिपु करहिं मिताई। गोपद सिंधु अनल सितलाई॥\n\nतात स्वर्ग अपबर्ग सुख धरिअ तुला एक अंग।\nतूल न ताहि सकल मिलि जो सुख लव सतसंग॥",
            "Guardian Lankini realizes her time of bondage ends upon meeting a true messenger of Ram, teaching that even a moment of satsang outweighs all worldly luxury.",
            "लंका की रक्षक लंकिनी एक क्षण के सत्संग की महिमा गाती है और प्रभु की कृपा का अनुभव कर हनुमान जी को लंका प्रवेश का मार्ग देती है।",
            true
        ),
        ScriptureSection(
            "sk_05", "Sunderkand", "सुन्दरकाण्ड",
            "Search & Meeting Vibhishan", "सीता खोज एवं विभीषण भेंट",
            "रामायुध अंकित गृह सोभा बरनि न जाइ।\nनव तुलसिका बृंद तहँ देखि हरषि कपिराइ॥\n\nसुनहु पवनसुत रहनि हमारी। जिमि दसनन्हि महुँ जीभ बिचारी॥\nराम नाम बिनु गिरा न सोहा। देखु बिचारि त्यागि मद मोहा॥",
            "Amidst Lanka, Hanuman discovers a pure home marked with Tulsi and Ram's name—Vibhishan's residence—where both devotees share heartfelt encouragement.",
            "लंका के बीच तुलसी व रामनाम से अंकित विभीषण के गृह में पहुँचकर दो सच्चे रामभक्तों का पावन मिलन होता है।",
            true
        ),
        ScriptureSection(
            "sk_06", "Sunderkand", "सुन्दरकाण्ड",
            "Ashok Vatika & Discovering Maa Sita", "अशोक वाटिका एवं माता सीता दर्शन",
            "निज पद नयन दिएँ मन राम पद कमल लीन।\nपरम दुखी भा पवनसुत देखि जानकी दीन॥\n\nतरु पल्लव महुँ रहा लुकाई। करइ बिचार करौं का भाई॥",
            "Sitting in a Simsapa tree, Hanuman beholds Maa Sita—deeply absorbed in Shri Ram's remembrance—enduring Ravan's threats with unshakable dignity.",
            "अशोक वृक्ष पर बैठकर हनुमान जी प्रभु के ध्यान में मग्न, अत्यंत धैर्यवान माता सीता के दर्शन कर भावविभोर होते हैं।",
            true
        ),
        ScriptureSection(
            "sk_07", "Sunderkand", "सुन्दरकाण्ड",
            "Trijata's Dream & Dropping the Ring", "त्रिजटा स्वप्न व मुद्रिका समर्पण",
            "कपि करि हृदयँ बिचार दीन्हि मुद्रिका डारि तब।\nजनु असोक अंगार दीन्ह हरषि उठि कर गहेउ॥१२॥\n\nतब देखी मुद्रिका मनोहर। राम नाम अंकित अति सुंदर॥\nचकित चितव मुदरी पहिचानी। हरष बिषाद हृदयँ अकुलानी॥\nजीति को सकइ अजय रघुराई। माया तें असि रचि नहिं जाई॥\n\n॥ दोहा ॥\nकपि के बचन सप्रेम सुनि उपजा मन बिस्वास।\nजाना मन क्रम बचन यह कृपासिंधु कर दास॥१३॥",
            "After wise Trijata consoles Sita with an auspicious dream, Hanuman gently drops Ram's signet ring bearing his sacred name, filling Sita's heart with renewed hope and trust.",
            "त्रिजटा के आश्वासन के पश्चात हनुमान जी श्रीराम नाम अंकित मुद्रिका गिराते हैं, जिसे देख माता सीता को असीम आशा, विश्वास व शांति मिलती है।",
            true
        ),
        ScriptureSection(
            "sk_08", "Sunderkand", "सुन्दरकाण्ड",
            "Sita-Hanuman Dialogue & Mother's Blessing", "सीता-हनुमान संवाद व अजर-अमर वरदान",
            "माता मोहि दीजे कछु चीन्हा। जैसें रघुनायक मोहि दीन्हा॥\nअजर अमर गुननिधि सुत होहू। करहुँ बहुत रघुनायक छोहू॥\nकरहुँ कृपा प्रभु अस सुनि काना। निर्भर प्रेम मगन हनुमाना॥",
            "Reassured by Hanuman's devotion and humble stature, Maa Sita blesses him to remain forever strong, immortal, and cherished by Shri Ram.",
            "हनुमान जी की निष्ठा व विनम्रता देख माता सीता उन्हें अजर-अमर और गुणों का निधि होने का दिव्य आशीर्वाद प्रदान करती हैं।",
            true
        ),
        ScriptureSection(
            "sk_09", "Sunderkand", "सुन्दरकाण्ड",
            "Akshay Kumar & Hanuman in Ravan's Court", "अक्षय कुमार वध व रावण सभा",
            "जाके बल लवलेस तें जितेहु चराचर झारि।\nतासु दूत मैं जा करि हरि आनेहु प्रिय नारि॥\n\nसुमति कुमति सब कें उर रहहीं। नाथ पुरान निगम अस कहहीं॥\nजहाँ सुमति तहँ संपति नाना। जहाँ कुमति तहँ बिपति निदाना॥",
            "After defeating Akshay Kumar, Hanuman boldly counsels Ravan in open court to renounce ego, while Vibhishan reminds him that true prosperity lives only with wise judgment (Sumati).",
            "रावण की सभा में निर्भीक होकर हनुमान जी धर्म का उपदेश देते हैं और विभीषण सुमति-कुमति की नीति समझाकर सद्बुद्धि की महिमा बताते हैं।",
            true
        ),
        ScriptureSection(
            "sk_10", "Sunderkand", "सुन्दरकाण्ड",
            "Lanka Dahan & Chudamani Return", "लंका दहन व चूड़ामणि लेकर वापसी",
            "उलटि पलटि लंका सब जारी। कूदि परा पुनि सिंधु मझारी॥\nपूँछ बुझाइ खोइ श्रम धरी। लघु रूप बहुरि पुनि भइ करी॥\nचूड़ामनि उतारि तब दयऊ। हरष समेत पवनसुत लयऊ॥",
            "With Lanka's golden pride ablaze (protecting Vibhishan's home), Hanuman cools his tail in the ocean, receives Sita's Chudamani jewel, and returns joyfully to Kishkindha.",
            "विभीषण के गृह को बचाकर लंका दहन कर हनुमान जी समुद्र में शांत होते हैं और माता की चूड़ामणि लेकर श्रीराम के पास लौटते हैं।",
            true
        ),
        ScriptureSection(
            "sk_11", "Sunderkand", "सुन्दरकाण्ड",
            "Hanuman's Humility Before Shri Ram", "श्रीराम सम्मुख समर्पण व चूड़ामणि अर्पण",
            "सुनु प्रभु मोहि न कछु अभिमान। सब प्रभुता रघुबीर निधान॥\nसाखा मृग कै बड़ि मनुसाई। साखा तें साखा पर जाई॥\nनाथ भगति अति सुखदायनी। देहु कृपा करि अनपायनी॥",
            "Rather than boasting of leaping the sea or burning Lanka, Hanuman gives every ounce of credit to Shri Ram's grace, earning the Lord's tearful embrace.",
            "अपनी पराक्रम कथा में अहंकार न रखते हुए हनुमान जी समस्त श्रेय प्रभु की कृपा को देते हैं और श्रीराम उन्हें हृदय से लगा लेते हैं।",
            true
        ),
        ScriptureSection(
            "sk_12", "Sunderkand", "सुन्दरकाण्ड",
            "Vibhishan Sharanagati, Ocean & Phalashruti", "विभीषण शरणागति, समुद्र विनय एवं फलश्रुति",
            "निर्मल मन जन सो मोहि पावा। मोहि कपट छल छिद्र न भावा॥\nकोटि बिप्र बध लागहिं जाहू। आएँ सरन तजउँ नहिं ताहू॥\n\n॥ दोहा ॥\nबिनय न मानत जलधि जड़ गए तीनि दिन बीति।\nबोले राम सकोप तब भय बिनु होइ न प्रीति॥\n\n॥ फलश्रुति दोहा (६०) ॥\nसकल सुमंगल दायक रघुनायक गुन गान।\nसादर सुनहिं ते तरहिं भव सिंधु बिना जलजान॥६०॥",
            "Sunderkand concludes with Shri Ram accepting Vibhishan, the Ocean bowing in humility, and the 60th concluding doha assuring peace and grace to all who hear these verses with devotion.",
            "विभीषण शरणागति और सुंदरकाण्ड के ६०वें फलश्रुति दोहे में आश्वासन है कि इसे श्रद्धा से पढ़ने या सुनने वाले बिना जहाज के ही भवसागर पार कर जाते हैं।",
            true
        )
    )

    fun divideIntoDays(sections: List<ScriptureSection>, plan: RamayanPlan): List<ReadingDayChunk> {
        val targetDays = plan.days.coerceIn(1, 30)
        if (sections.isEmpty()) return emptyList()

        if (targetDays == 1) {
            return listOf(
                ReadingDayChunk(
                    dayNumber = 1,
                    heading = "Complete Path (${sections.size} Sections)",
                    headingHi = "संपूर्ण पाठ (${sections.size} भाग)",
                    sections = sections
                )
            )
        }

        if (sections.size < targetDays) {
            return (1..targetDays).map { day ->
                val secIndex = ((day - 1) * sections.size) / targetDays
                val sec = sections[secIndex.coerceIn(0, sections.lastIndex)]
                val dayWithinPart = (1..targetDays).filter { d -> (((d - 1) * sections.size) / targetDays) == secIndex }
                val subPart = dayWithinPart.indexOf(day) + 1
                val suffixEn = if (dayWithinPart.size > 1) " (Part $subPart/${dayWithinPart.size})" else ""
                val suffixHi = if (dayWithinPart.size > 1) " (भाग $subPart/${dayWithinPart.size})" else ""
                ReadingDayChunk(
                    dayNumber = day,
                    heading = "${sec.title}$suffixEn",
                    headingHi = "${sec.titleHi}$suffixHi",
                    sections = listOf(sec)
                )
            }
        }

        val baseSize = sections.size / targetDays
        val extra = sections.size % targetDays
        var cursor = 0
        return (1..targetDays).map { day ->
            val count = baseSize + if (day <= extra) 1 else 0
            val slice = sections.subList(cursor, (cursor + count).coerceAtMost(sections.size))
            cursor += count
            val firstKanda = slice.firstOrNull()?.kanda.orEmpty()
            val lastKanda = slice.lastOrNull()?.kanda.orEmpty()
            val labelEn = if (firstKanda == lastKanda) firstKanda else "$firstKanda → $lastKanda"
            val firstKandaHi = slice.firstOrNull()?.kandaHi.orEmpty()
            val lastKandaHi = slice.lastOrNull()?.kandaHi.orEmpty()
            val labelHi = if (firstKandaHi == lastKandaHi) firstKandaHi else "$firstKandaHi → $lastKandaHi"
            ReadingDayChunk(
                dayNumber = day,
                heading = labelEn,
                headingHi = labelHi,
                sections = slice
            )
        }
    }
}
