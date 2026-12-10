package com.example

import com.example.domain.CurriculumData
import com.example.domain.QuranAndFamilyData
import com.example.domain.SalahSlot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PathShareCodecTest {

    @Test
    fun curriculum_hasAllFourWorldsWithLessons() {
        val worlds = CurriculumData.lessons.map { it.world }.toSet()
        assertEquals(4, worlds.size)
        assertTrue(CurriculumData.lessons.size >= 16)
        assertTrue(CurriculumData.sorterChallenges.size >= 15)
        assertTrue(CurriculumData.matchPairs.size >= 8)
    }

    @Test
    fun lessons_allHaveValidCorrectOptionIndices() {
        CurriculumData.lessons.forEach { lesson ->
            assertTrue(
                "Lesson ${lesson.id} invalid correctOptionIndex",
                lesson.correctOptionIndex in lesson.options.indices
            )
        }
    }

    @Test
    fun quranTasmia_normalizesTashkeelAndHamzaCorrectly() {
        val expected = "قُلْ هُوَ اللَّهُ أَحَدٌ"
        val userTypedWithoutTashkeel = "قل هو الله احد"
        val eval = QuranAndFamilyData.evaluateTasmia(expected, userTypedWithoutTashkeel)
        assertEquals(100, eval.accuracyPercent)
        assertEquals(4, eval.matchedWords)
    }

    @Test
    fun quranAndFamily_hasSurahsPrayersTimesAndHadiths() {
        assertTrue(QuranAndFamilyData.surahs.size >= 8)
        assertEquals(5, SalahSlot.entries.size)
        assertTrue(QuranAndFamilyData.familyTimeSlots.size >= 4)
        assertTrue(QuranAndFamilyData.hadiths.size >= 6)
    }

    @Test
    fun husaryUrlsAndTajweedTips_areValidForAllSurahs() {
        val fatiha = QuranAndFamilyData.surahs.first { it.id == "fatiha" }
        assertEquals(
            "https://www.everyayah.com/data/Husary_Muallim_128kbps/001001.mp3",
            fatiha.getHusaryMuallimUrl(0)
        )
        assertEquals(
            "https://cdn.islamic.network/quran/audio/128/ar.husary/1.mp3",
            fatiha.getHusaryBackupUrl(0)
        )

        val ikhlas = QuranAndFamilyData.surahs.first { it.id == "ikhlas" }
        assertEquals(
            "https://www.everyayah.com/data/Husary_Muallim_128kbps/112004.mp3",
            ikhlas.getHusaryMuallimUrl(3)
        )
        assertEquals(
            "https://cdn.islamic.network/quran/audio/128/ar.husary/6225.mp3",
            ikhlas.getHusaryBackupUrl(3)
        )

        QuranAndFamilyData.surahs.forEach { surah ->
            assertEquals(
                "Tajweed tips count mismatch in ${surah.id}",
                surah.ayahs.size,
                surah.ayahTajweedTips.size
            )
            surah.ayahs.forEachIndexed { idx, ayah ->
                val tips = surah.ayahTajweedTips[idx]
                assertTrue("Missing Tajweed tips for ${surah.id} ayah ${idx + 1}", tips.isNotEmpty())
                tips.forEach { tip ->
                    val phrases = tip.word.split("/").map { it.trim() }.filter { it.isNotEmpty() }
                    assertTrue(
                        "Phrase '${tip.word}' not found in ${surah.id} ayah ${idx + 1}",
                        phrases.any { phrase -> ayah.contains(phrase) }
                    )
                }
            }
        }
    }
}

