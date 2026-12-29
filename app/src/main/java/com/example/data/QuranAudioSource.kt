package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Clean, swappable audio-provider adapter.
 * Ensures every displayed reciter and Surah resolves to a real HTTPS audio recording
 * returned dynamically by the authorized streaming API — never fabricated URLs.
 */
interface QuranAudioSourceProvider {
    val providerName: String
    suspend fun loadCatalog(): CatalogLoadState
    suspend fun resolveSurahUrl(
        reciter: Reciter,
        surah: Surah,
        preferredEditionId: String = "",
        preferMujawwad: Boolean = false,
    ): AudioSourceResult
    fun getEditionsForReciter(reciterId: String): List<RecitationEdition>
}

/**
 * Official MP3Quran.net API v3 adapter (no secret API key required).
 * Fetches real reciter & Moshaf catalogues dynamically, parses ALL valid editions
 * (Murattal, Mujawwad, Hafs, Warsh, Qaloon, etc.), and filters out any reciter or Surah
 * lacking a verified HTTPS server and surah_list.
 */
class Mp3QuranAudioSourceProvider(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .build(),
) : QuranAudioSourceProvider {

    override val providerName: String = "MP3Quran.net API v3"

    private val mutex = Mutex()
    private val editionsByReciterId = mutableMapOf<String, List<RecitationEdition>>()
    private var resolvedList: List<ResolvedReciter> = emptyList()
    private var catalogLoaded = false
    private var lastErrorAr: String? = null
    private var lastErrorEn: String? = null

    override suspend fun loadCatalog(): CatalogLoadState = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (!catalogLoaded || resolvedList.isEmpty()) {
                fetchCatalogLocked()
            }
            if (resolvedList.isNotEmpty()) {
                CatalogLoadState.Ready(
                    reciters = resolvedList,
                    providerName = providerName,
                    totalLiveReciters = resolvedList.size,
                )
            } else {
                CatalogLoadState.Unavailable(
                    reasonAr = lastErrorAr
                        ?: "تعذر تحميل مكتبة القراء الرسمية حالياً. تحقق من اتصال الإنترنت وأعد المحاولة.",
                    reasonEn = lastErrorEn
                        ?: "Unable to load the official reciters library. Please check your internet connection and retry.",
                )
            }
        }
    }

    override fun getEditionsForReciter(reciterId: String): List<RecitationEdition> =
        editionsByReciterId[reciterId].orEmpty()

    override suspend fun resolveSurahUrl(
        reciter: Reciter,
        surah: Surah,
        preferredEditionId: String,
        preferMujawwad: Boolean,
    ): AudioSourceResult = withContext(Dispatchers.IO) {
        val editions = mutex.withLock {
            if (!catalogLoaded || !editionsByReciterId.containsKey(reciter.id)) {
                fetchCatalogLocked()
            }
            editionsByReciterId[reciter.id].orEmpty()
        }

        if (editions.isEmpty()) {
            return@withContext AudioSourceResult.Unavailable(
                reasonAr = lastErrorAr
                    ?: "تلاوات ${reciter.nameAr} غير متوفرة حالياً عبر المصدر الرسمي.",
                reasonEn = lastErrorEn
                    ?: "Recordings for ${reciter.nameEn} are currently unavailable from the official source.",
            )
        }

        val matchingSurahEditions = editions.filter { surah.number in it.availableSurahs }
        if (matchingSurahEditions.isEmpty()) {
            return@withContext AudioSourceResult.Unavailable(
                reasonAr = "سورة ${surah.nameAr} غير متوفرة حالياً للقارئ ${reciter.shortNameAr}.",
                reasonEn = "Surah ${surah.nameEn} is currently unavailable for ${reciter.shortNameEn}.",
            )
        }

        val chosen = when {
            preferredEditionId.isNotBlank() ->
                matchingSurahEditions.firstOrNull { it.id == preferredEditionId }
            preferMujawwad ->
                matchingSurahEditions.firstOrNull { it.isMujawwad }
            else -> null
        } ?: matchingSurahEditions.first()

        val url = chosen.urlForSurah(surah)
        AudioSourceResult.Ready(
            url = url,
            providerName = providerName,
            serverLabel = chosen.nameAr.ifBlank { providerName },
            editionId = chosen.id,
            riwayahLabel = chosen.riwayahAr,
        )
    }

    private fun fetchCatalogLocked() {
        try {
            val request = Request.Builder()
                .url(API_ENDPOINT_AR)
                .header("Accept", "application/json")
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    lastErrorAr = "تعذر تحميل قائمة القراء (رمز ${response.code})."
                    lastErrorEn = "Failed to fetch reciters list (HTTP ${response.code})."
                    return
                }
                val body = response.body?.string() ?: run {
                    lastErrorAr = "استجابة فارغة من مصدر التلاوة الرسمي."
                    lastErrorEn = "Empty response from official audio provider."
                    return
                }

                val json = JSONObject(body)
                val recitersArray = json.optJSONArray("reciters") ?: return
                val parsedEditions = mutableMapOf<String, MutableList<RecitationEdition>>()
                val matchedApiIds = mutableSetOf<Int>()

                // Step 1: Match our curated library of 25 renowned reciters
                for (curated in QuranCatalog.reciters) {
                    val collected = mutableListOf<RecitationEdition>()
                    for (i in 0 until recitersArray.length()) {
                        val obj = recitersArray.optJSONObject(i) ?: continue
                        val apiId = obj.optInt("id", -1)
                        val apiName = obj.optString("name")
                        val normApi = normalizeArabicForSearch(apiName)
                        val matches = curated.apiMatchKeywords.any { kw ->
                            normApi.contains(normalizeArabicForSearch(kw)) ||
                                apiName.contains(kw, ignoreCase = true)
                        }
                        if (!matches) continue

                        val editions = parseEditions(obj, apiId)
                        if (editions.isNotEmpty()) {
                            matchedApiIds.add(apiId)
                            collected.addAll(editions)
                        }
                    }

                    if (collected.isNotEmpty()) {
                        val sorted = collected
                            .distinctBy { it.serverUrl }
                            .sortedWith(
                                compareByDescending<RecitationEdition> { it.riwayahAr.contains("حفص") }
                                    .thenByDescending { !it.isMujawwad }
                                    .thenByDescending { it.availableSurahs.size },
                            )
                        parsedEditions[curated.id] = sorted.toMutableList()
                    }
                }

                // Step 2: Dynamically discover additional verified complete-Mushaf reciters from API
                val dynamicReciters = mutableListOf<Reciter>()
                for (i in 0 until recitersArray.length()) {
                    val obj = recitersArray.optJSONObject(i) ?: continue
                    val apiId = obj.optInt("id", -1)
                    if (apiId in matchedApiIds || apiId <= 0) continue
                    val apiName = obj.optString("name").trim()
                    if (apiName.isBlank()) continue
                    val editions = parseEditions(obj, apiId)
                    // Only auto-surface complete/near-complete verified recitations to keep quality high
                    val bestComplete = editions.firstOrNull { it.availableSurahs.size >= 114 } ?: continue
                    val dynId = "mp3q_$apiId"
                    val dynReciter = Reciter(
                        id = dynId,
                        nameAr = "الشيخ $apiName",
                        nameEn = apiName,
                        shortNameAr = apiName,
                        shortNameEn = apiName,
                        styleAr = bestComplete.riwayahAr,
                        styleEn = if (bestComplete.isMujawwad) "Mujawwad" else "Murattal",
                        region = ReciterRegion.OTHER,
                        bioAr = "قارئ متاح عبر البث المباشر من مصدر MP3Quran.net الرسمي.",
                        bioEn = "Reciter streamed live from the official MP3Quran.net API.",
                        apiMatchKeywords = listOf(apiName),
                        tags = if (bestComplete.isMujawwad) setOf("mujawwad") else setOf("murattal"),
                        isDynamic = true,
                    )
                    dynamicReciters.add(dynReciter)
                    parsedEditions[dynId] = editions.toMutableList()
                    if (dynamicReciters.size >= 25) break
                }

                QuranCatalog.registerDynamicReciters(dynamicReciters)
                editionsByReciterId.clear()
                editionsByReciterId.putAll(parsedEditions)

                resolvedList = QuranCatalog.allReciters().mapNotNull { r ->
                    val eds = editionsByReciterId[r.id].orEmpty()
                    if (eds.isEmpty()) null else ResolvedReciter(reciter = r, editions = eds)
                }
                catalogLoaded = true
                lastErrorAr = null
                lastErrorEn = null
            }
        } catch (_: Exception) {
            lastErrorAr = "تعذر الاتصال بمصدر التلاوة الرسمي. تحقق من اتصال الإنترنت."
            lastErrorEn = "Could not connect to the official recitation source. Check your connection."
        }
    }

    private fun parseEditions(reciterObj: JSONObject, apiId: Int): List<RecitationEdition> {
        val moshafArray = reciterObj.optJSONArray("moshaf") ?: return emptyList()
        val result = mutableListOf<RecitationEdition>()
        for (j in 0 until moshafArray.length()) {
            val m = moshafArray.optJSONObject(j) ?: continue
            val rawServer = m.optString("server").trim()
            if (!rawServer.startsWith("https://") && !rawServer.startsWith("http://")) continue
            val safeServer = if (rawServer.startsWith("http://")) {
                rawServer.replaceFirst("http://", "https://")
            } else {
                rawServer
            }
            val rawName = m.optString("name").trim()
            // Skip teacher/repeat-with-children editions in primary calm listening catalog
            if (rawName.contains("المعلم") || rawName.contains("معلم")) continue

            val available = m.optString("surah_list")
                .split(",")
                .mapNotNull { it.trim().toIntOrNull() }
                .filter { it in 1..114 }
                .toSet()
            if (available.isEmpty()) continue

            val isMujawwad = rawName.contains("مجود") || rawName.contains("المجود")
            val moshafId = m.optInt("id", j)
            val riwayah = when {
                rawName.contains("ورش") -> "ورش عن نافع"
                rawName.contains("قالون") -> "قالون عن نافع"
                rawName.contains("شعبة") -> "شعبة عن عاصم"
                rawName.contains("السوسي") -> "السوسي عن أبي عمرو"
                rawName.contains("الدوري") -> "الدوري عن أبي عمرو"
                rawName.contains("حفص") -> "حفص عن عاصم"
                else -> rawName.ifBlank { "حفص عن عاصم" }
            }
            val styleLabel = if (isMujawwad) "مجود" else "مرتل"
            result.add(
                RecitationEdition(
                    id = "${apiId}_$moshafId",
                    nameAr = "$styleLabel • $riwayah",
                    riwayahAr = riwayah,
                    styleLabelAr = styleLabel,
                    isMujawwad = isMujawwad,
                    serverUrl = safeServer,
                    availableSurahs = available,
                    providerName = providerName,
                ),
            )
        }
        return result
    }

    companion object {
        private const val API_ENDPOINT_AR = "https://www.mp3quran.net/api/v3/reciters?language=ar"
    }
}
