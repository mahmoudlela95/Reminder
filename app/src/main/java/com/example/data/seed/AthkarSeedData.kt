package com.example.data.seed

import com.example.data.local.ReminderEntity
import com.example.data.model.AthkarCategory
import com.example.data.model.Reciter
import com.example.data.model.ThikrItem

object AthkarSeedData {

    val reciters: List<Reciter> = listOf(
        Reciter("ar.alafasy", "Mishary Alafasy", "مشاري العفاسي", "Murattal • Clear & Melodic"),
        Reciter("ar.husary", "Mahmoud Al-Husary", "محمود خليل الحصري", "Murattal • Classic Tajweed"),
        Reciter("ar.abdurrahmaansudais", "Abdur-Rahman As-Sudais", "عبد الرحمن السديس", "Haramain • Resonant"),
        Reciter("ar.minshawi", "Siddiq El-Minshawi", "محمد صديق المنشاوي", "Murattal • Contemplative")
    )

    val defaultReminders: List<ReminderEntity> = listOf(
        ReminderEntity(
            title = "Morning Athkar",
            message = "Begin your morning with remembrance, gratitude, and calm protection.",
            category = "morning",
            hour = 6,
            minute = 30,
            daysCsv = "1,2,3,4,5,6,7",
            isEnabled = true,
            vibrate = true,
            playSound = true
        ),
        ReminderEntity(
            title = "Evening Athkar",
            message = "Pause as the day winds down and renew peace with your evening Athkar.",
            category = "evening",
            hour = 17,
            minute = 30,
            daysCsv = "1,2,3,4,5,6,7",
            isEnabled = true,
            vibrate = true,
            playSound = true
        ),
        ReminderEntity(
            title = "Night Quran Reading",
            message = "A few quiet verses before sleep bring stillness to the heart.",
            category = "quran",
            hour = 21,
            minute = 30,
            daysCsv = "1,2,3,4,5,6,7",
            isEnabled = true,
            vibrate = true,
            playSound = true
        )
    )

    val categories: List<AthkarCategory> = listOf(
        AthkarCategory(
            id = "morning",
            title = "Morning Athkar",
            arabicTitle = "أذكار الصباح",
            subtitle = "Remembrance to greet the dawn",
            targetTotal = 18,
            items = listOf(
                ThikrItem(
                    id = "m_1",
                    categoryId = "morning",
                    arabic = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
                    transliteration = "Asbahna wa asbahal-mulku lillah, walhamdu lillah, la ilaha illallahu wahdahu la sharika lah, lahul-mulku wa lahul-hamdu wa huwa 'ala kulli shay'in qadir.",
                    translation = "We have reached the morning and at this very time unto Allah belongs all sovereignty, and all praise is for Allah. None has the right to be worshipped except Allah, alone, without partner; to Him belongs all sovereignty and praise, and He is over all things omnipotent.",
                    virtue = "Recite once each morning upon waking.",
                    targetCount = 1
                ),
                ThikrItem(
                    id = "m_2",
                    categoryId = "morning",
                    arabic = "اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ وَإِلَيْكَ النُّشُورُ",
                    transliteration = "Allahumma bika asbahna, wa bika amsayna, wa bika nahya, wa bika namutu wa ilaykan-nushur.",
                    translation = "O Allah, by You we enter the morning and by You we enter the evening, by You we live and by You we die, and to You is the final return.",
                    virtue = "Recite once in the morning.",
                    targetCount = 1
                ),
                ThikrItem(
                    id = "m_3",
                    categoryId = "morning",
                    arabic = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ ﷺ نَبِيًّا",
                    transliteration = "Raditu billahi rabba, wa bil-islami dina, wa bi-Muhammadin nabiyya.",
                    translation = "I am pleased with Allah as my Lord, with Islam as my religion, and with Muhammad (peace be upon him) as my Prophet.",
                    virtue = "Whoever says this three times in the morning and evening earns Allah's pleasure.",
                    targetCount = 3
                ),
                ThikrItem(
                    id = "m_4",
                    categoryId = "morning",
                    arabic = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
                    transliteration = "Bismillahil-ladhi la yadurru ma'asmihi shay'un fil-ardi wa la fis-sama'i wa huwas-sami'ul-'alim.",
                    translation = "In the name of Allah, with whose name nothing is harmed on earth nor in the heavens, and He is the All-Hearing, the All-Knowing.",
                    virtue = "Recite three times for protection throughout the day.",
                    targetCount = 3
                ),
                ThikrItem(
                    id = "m_5",
                    categoryId = "morning",
                    arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، عَدَدَ خَلْقِهِ، وَرِضَا نَفْسِهِ، وَزِنَةَ عَرْشِهِ، وَمِدَادَ كَلِمَاتِهِ",
                    transliteration = "Subhanallahi wa bihamdihi, 'adada khalqihi, wa rida nafsihi, wa zinata 'arshihi, wa midada kalimatih.",
                    translation = "Glory is to Allah and praise is to Him, by the multitude of His creation, by His pleasure, by the weight of His Throne, and by the extent of His words.",
                    virtue = "Recite three times in the morning.",
                    targetCount = 3
                ),
                ThikrItem(
                    id = "m_6",
                    categoryId = "morning",
                    arabic = "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ",
                    transliteration = "Astaghfirullaha wa atubu ilayh.",
                    translation = "I seek the forgiveness of Allah and turn to Him in repentance.",
                    virtue = "Sunnah to recite abundantly every morning.",
                    targetCount = 7
                )
            )
        ),
        AthkarCategory(
            id = "evening",
            title = "Evening Athkar",
            arabicTitle = "أذكار المساء",
            subtitle = "Serenity and protection at dusk",
            targetTotal = 18,
            items = listOf(
                ThikrItem(
                    id = "e_1",
                    categoryId = "evening",
                    arabic = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
                    transliteration = "Amsayna wa amsal-mulku lillah, walhamdu lillah, la ilaha illallahu wahdahu la sharika lah, lahul-mulku wa lahul-hamdu wa huwa 'ala kulli shay'in qadir.",
                    translation = "We have reached the evening and at this very time unto Allah belongs all sovereignty, and all praise is for Allah. None has the right to be worshipped except Allah, alone, without partner.",
                    virtue = "Recite once each evening.",
                    targetCount = 1
                ),
                ThikrItem(
                    id = "e_2",
                    categoryId = "evening",
                    arabic = "اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ وَإِلَيْكَ الْمَصِيرُ",
                    transliteration = "Allahumma bika amsayna, wa bika asbahna, wa bika nahya, wa bika namutu wa ilaykal-masir.",
                    translation = "O Allah, by You we enter the evening and by You we enter the morning, by You we live and by You we die, and to You is the final destination.",
                    virtue = "Recite once in the evening.",
                    targetCount = 1
                ),
                ThikrItem(
                    id = "e_3",
                    categoryId = "evening",
                    arabic = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
                    transliteration = "A'udhu bi-kalimatillahit-tammati min sharri ma khalaq.",
                    translation = "I seek refuge in the perfect words of Allah from the evil of what He has created.",
                    virtue = "Recite three times for peaceful protection at night.",
                    targetCount = 3
                ),
                ThikrItem(
                    id = "e_4",
                    categoryId = "evening",
                    arabic = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ، أَصْلِحْ لِي شَأْنِي كُلَّهُ وَلَا تَكِلْنِي إِلَىٰ نَفْسِي طَرْفَةَ عَيْنٍ",
                    transliteration = "Ya Hayyu ya Qayyum, birahmatika astaghith, aslih li sha'ni kullahu wa la takilni ila nafsi tarfata 'ayn.",
                    translation = "O Ever-Living, O Sustainer, in Your mercy I seek relief; rectify all of my affairs and do not leave me to myself even for the blink of an eye.",
                    virtue = "A comforting prophetic supplication for morning and evening.",
                    targetCount = 3
                ),
                ThikrItem(
                    id = "e_5",
                    categoryId = "evening",
                    arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
                    transliteration = "Subhanallahi wa bihamdihi.",
                    translation = "Glory is to Allah and praise is to Him.",
                    virtue = "Light on the tongue, heavy on the scale of good deeds.",
                    targetCount = 10
                )
            )
        ),
        AthkarCategory(
            id = "after_prayer",
            title = "After Prayer",
            arabicTitle = "أذكار بعد الصلاة",
            subtitle = "Complete your Salah in stillness",
            targetTotal = 100,
            items = listOf(
                ThikrItem(
                    id = "ap_1",
                    categoryId = "after_prayer",
                    arabic = "أَسْتَغْفِرُ اللَّهَ",
                    transliteration = "Astaghfirullah.",
                    translation = "I seek forgiveness from Allah.",
                    virtue = "Recite three times immediately after concluding prayer.",
                    targetCount = 3
                ),
                ThikrItem(
                    id = "ap_2",
                    categoryId = "after_prayer",
                    arabic = "سُبْحَانَ اللَّهِ",
                    transliteration = "SubhanAllah.",
                    translation = "Glory be to Allah.",
                    virtue = "Part of the prophetic tasbih after each obligatory prayer.",
                    targetCount = 33
                ),
                ThikrItem(
                    id = "ap_3",
                    categoryId = "after_prayer",
                    arabic = "الْحَمْدُ لِلَّهِ",
                    transliteration = "Alhamdulillah.",
                    translation = "All praise is due to Allah.",
                    virtue = "Part of the prophetic tasbih after each obligatory prayer.",
                    targetCount = 33
                ),
                ThikrItem(
                    id = "ap_4",
                    categoryId = "after_prayer",
                    arabic = "اللَّهُ أَكْبَرُ",
                    transliteration = "Allahu Akbar.",
                    translation = "Allah is the Greatest.",
                    virtue = "Completes the 99 praises after prayer.",
                    targetCount = 33
                )
            )
        ),
        AthkarCategory(
            id = "sleep",
            title = "Before Sleep",
            arabicTitle = "أذكار النوم",
            subtitle = "Gentle words for restful sleep",
            targetTotal = 7,
            items = listOf(
                ThikrItem(
                    id = "s_1",
                    categoryId = "sleep",
                    arabic = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
                    transliteration = "Bismika Allahumma amutu wa ahya.",
                    translation = "In Your name, O Allah, I die and I live.",
                    virtue = "Recite before closing your eyes to rest.",
                    targetCount = 1
                ),
                ThikrItem(
                    id = "s_2",
                    categoryId = "sleep",
                    arabic = "اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ",
                    transliteration = "Allahumma qini 'adhabaka yawma tab'athu 'ibadak.",
                    translation = "O Allah, protect me from Your punishment on the Day You resurrect Your servants.",
                    virtue = "Recite three times before sleep.",
                    targetCount = 3
                ),
                ThikrItem(
                    id = "s_3",
                    categoryId = "sleep",
                    arabic = "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنَا وَسَقَانَا وَكَفَانَا وَآوَانَا",
                    transliteration = "Alhamdulillahil-ladhi at'amana wa saqana wa kafana wa awana.",
                    translation = "All praise is to Allah who fed us, gave us drink, sufficed us, and sheltered us.",
                    virtue = "A grateful closing to the day.",
                    targetCount = 3
                )
            )
        )
    )
}
