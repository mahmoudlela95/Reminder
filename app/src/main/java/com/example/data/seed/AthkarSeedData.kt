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
            targetTotal = MorningAthkarData.items.sumOf { it.targetCount },
            items = MorningAthkarData.items
        ),
        AthkarCategory(
            id = "evening",
            title = "Evening Athkar",
            arabicTitle = "أذكار المساء",
            subtitle = "Serenity and protection at dusk",
            targetTotal = EveningAthkarData.items.sumOf { it.targetCount },
            items = EveningAthkarData.items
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
