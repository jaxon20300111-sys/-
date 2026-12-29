package com.example

import com.example.data.AppLanguage
import com.example.data.LibrarySortOption
import com.example.data.QuranCatalog
import com.example.data.RecitationEdition
import com.example.data.ReciterRegion
import com.example.data.ReciterStyleFilter
import com.example.data.ResolvedReciter
import com.example.data.SukoonEnvironments
import com.example.data.TimerMode
import com.example.data.filterReciters
import com.example.data.filterSurahs
import com.example.data.normalizeArabicForSearch
import com.example.data.stringsFor
import com.example.timer.TimerEngine
import com.example.timer.formatAudioTime
import com.example.timer.formatCountdownParts
import com.example.timer.formatTimerParts
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SukoonCoreLogicTest {

    @Test
    fun `quran catalog has all 114 surahs and 25 renowned reciters across all regions`() {
        assertEquals(114, QuranCatalog.surahs.size)
        assertEquals((1..114).toList(), QuranCatalog.surahs.map { it.number })

        assertEquals(25, QuranCatalog.reciters.size)
        assertEquals(7, QuranCatalog.reciters.count { it.region == ReciterRegion.EGYPT })
        assertEquals(10, QuranCatalog.reciters.count { it.region == ReciterRegion.SAUDI_GULF })
        assertEquals(8, QuranCatalog.reciters.count { it.region == ReciterRegion.OTHER })

        val reciterIds = QuranCatalog.reciters.map { it.id }.toSet()
        assertEquals(25, reciterIds.size)
        assertTrue(reciterIds.contains("abdulbasit"))
        assertTrue(reciterIds.contains("minshawi"))
        assertTrue(reciterIds.contains("husary"))
        assertTrue(reciterIds.contains("sudais"))
        assertTrue(reciterIds.contains("luhaidan"))
        assertTrue(reciterIds.contains("alafasy"))
        assertTrue(reciterIds.contains("raad_kurdi"))
    }

    @Test
    fun `featured collections cover all 9 editorial groups and 12 featured surahs`() {
        assertEquals(9, QuranCatalog.featuredCollections.size)
        assertEquals(
            listOf(19, 12, 55, 67, 18, 36, 2, 56, 73, 89, 75, 44),
            QuranCatalog.featuredSurahNumbers,
        )
        QuranCatalog.featuredCollections.forEach { collection ->
            assertTrue(collection.items.isNotEmpty())
            collection.items.forEach { item ->
                assertTrue(QuranCatalog.reciters.any { it.id == item.reciterId })
                assertTrue(item.surahNumber in 1..114)
            }
        }
    }

    @Test
    fun `reciter filters support region style arabic search and sorting`() {
        val sampleEditions = mapOf(
            "minshawi" to listOf(
                RecitationEdition("1_1", "مرتل • حفص", "حفص عن عاصم", "مرتل", false, "https://example.com/m/", (1..114).toSet(), "test"),
                RecitationEdition("1_2", "مجود • حفص", "حفص عن عاصم", "مجود", true, "https://example.com/mj/", (1..60).toSet(), "test"),
            ),
            "luhaidan" to listOf(
                RecitationEdition("2_1", "مرتل • حفص", "حفص عن عاصم", "مرتل", false, "https://example.com/l/", (1..114).toSet(), "test"),
            ),
            "alafasy" to listOf(
                RecitationEdition("3_1", "مرتل • حفص", "حفص عن عاصم", "مرتل", false, "https://example.com/a/", (1..114).toSet(), "test"),
            ),
        )
        val resolved = QuranCatalog.reciters.map { r ->
            ResolvedReciter(reciter = r, editions = sampleEditions[r.id].orEmpty())
        }

        val egypt = filterReciters("", region = ReciterRegion.EGYPT, all = resolved)
        assertEquals(7, egypt.size)

        val mujawwad = filterReciters("", style = ReciterStyleFilter.MUJAWWAD, all = resolved)
        assertTrue(mujawwad.any { it.reciter.id == "minshawi" })

        val searchAr = filterReciters("المنشاوي", all = resolved)
        assertTrue(searchAr.any { it.reciter.id == "minshawi" })

        val searchEn = filterReciters("Alafasy", all = resolved)
        assertTrue(searchEn.any { it.reciter.id == "alafasy" })

        val sortedByCount = filterReciters("", sort = LibrarySortOption.AVAILABLE_COUNT, all = resolved)
        assertEquals(114, sortedByCount.first().totalAvailableSurahs)

        val url = sampleEditions["minshawi"]!!.first().urlForSurah(QuranCatalog.surahByNumber(18))
        assertEquals("https://example.com/m/018.mp3", url)
    }

    @Test
    fun `environments gallery has all 10 unique scenes`() {
        assertEquals(10, SukoonEnvironments.all.size)
        assertEquals(10, SukoonEnvironments.all.map { it.id }.toSet().size)
        assertEquals(10, SukoonEnvironments.all.map { it.imageRes }.toSet().size)
    }

    @Test
    fun `arabic surah search normalizes alef hamza taa marbuta and diacritics`() {
        assertEquals("الفاتحه", normalizeArabicForSearch("الفاتحة"))
        assertEquals("ابراهيم", normalizeArabicForSearch("إبراهيم"))
        assertEquals("الرحمن", normalizeArabicForSearch("سورة الرَّحْمَٰن"))

        assertTrue(filterSurahs("الفاتحه").any { it.number == 1 })
        assertTrue(filterSurahs("ابراهيم").any { it.number == 14 })
        assertTrue(filterSurahs("18").any { it.number == 18 && it.nameAr == "الكهف" })
        assertTrue(filterSurahs("Mulk").any { it.number == 67 })
    }

    @Test
    fun `strings flags match rtl and ltr languages`() {
        assertTrue(stringsFor(AppLanguage.ARABIC).isArabic)
        assertFalse(stringsFor(AppLanguage.ENGLISH).isArabic)
        assertTrue(stringsFor(AppLanguage.ARABIC).peacefulGreeting().isNotBlank())
        assertTrue(stringsFor(AppLanguage.ENGLISH).peacefulGreeting().isNotBlank())
    }

    @Test
    fun `time formatting renders exact hh mm ss and audio labels`() {
        assertEquals(Triple("00", "30", "00"), formatCountdownParts(30L * 60L * 1000L))
        assertEquals(Triple("00", "00", "01"), formatCountdownParts(200L))
        assertEquals(Triple("00", "00", "00"), formatCountdownParts(0L))
        assertEquals(Triple("01", "02", "03"), formatTimerParts((3600L + 123L) * 1000L))
        assertEquals("04:05", formatAudioTime(245_000L))
        assertEquals("1:02:03", formatAudioTime(3_723_000L))
    }

    @Test
    fun `countdown timer engine uses accurate timestamps across pause resume reset and finish`() = runTest(StandardTestDispatcher()) {
        var fakeNow = 10_000L
        var finishedCalls = 0
        val engine = TimerEngine(
            scope = backgroundScope,
            onCountdownFinished = { finishedCalls++ },
            nowMs = { fakeNow },
        )

        engine.setDurationMinutes(1) // 60_000 ms
        assertEquals(60_000L, engine.state.value.displayTimeMs)

        engine.startOrResume()
        assertTrue(engine.state.value.isRunning)

        fakeNow += 25_000L
        advanceTimeBy(250L)
        runCurrent()
        assertEquals(35_000L, engine.state.value.displayTimeMs)

        engine.pause()
        assertFalse(engine.state.value.isRunning)
        assertTrue(engine.state.value.isPaused)

        fakeNow += 15_000L
        advanceTimeBy(500L)
        runCurrent()
        assertEquals(35_000L, engine.state.value.displayTimeMs)

        engine.startOrResume()
        fakeNow += 35_000L
        advanceTimeBy(250L)
        runCurrent()
        assertTrue(engine.state.value.isFinished)
        assertEquals(0L, engine.state.value.displayTimeMs)
        assertEquals(1, finishedCalls)

        engine.reset()
        assertFalse(engine.state.value.isFinished)
        assertEquals(60_000L, engine.state.value.displayTimeMs)
    }

    @Test
    fun `stopwatch engine counts up accurately and resets cleanly`() = runTest(StandardTestDispatcher()) {
        var fakeNow = 5_000L
        val engine = TimerEngine(
            scope = backgroundScope,
            onCountdownFinished = {},
            nowMs = { fakeNow },
        )

        engine.setMode(TimerMode.STOPWATCH)
        assertEquals(0L, engine.state.value.displayTimeMs)

        engine.startOrResume()
        fakeNow += 12_500L
        advanceTimeBy(250L)
        runCurrent()
        assertEquals(12_500L, engine.state.value.displayTimeMs)

        engine.pause()
        fakeNow += 4_000L
        assertEquals(12_500L, engine.state.value.displayTimeMs)

        engine.reset()
        assertEquals(0L, engine.state.value.displayTimeMs)
        assertFalse(engine.state.value.isRunning)
    }
}
