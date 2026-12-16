package com.example.data.local

import android.content.Context
import com.example.data.model.JummahContent
import com.example.data.model.JummahItem
import com.example.data.model.PdfHadisEntry
import com.example.data.model.QuranEntry
import com.example.data.model.SunnahEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class IslamicContentRepository(private val context: Context) {

    private val mutex = Mutex()

    @Volatile
    private var cachedQuran: List<QuranEntry>? = null

    @Volatile
    private var cachedHadis: List<PdfHadisEntry>? = null

    @Volatile
    private var cachedJummah: JummahContent? = null

    @Volatile
    private var cachedSunnah: List<SunnahEntry>? = null

    suspend fun getQuranEntries(): List<QuranEntry> {
        cachedQuran?.let { return it }
        return mutex.withLock {
            cachedQuran?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                val raw = readAssetText("quran_entries.json")
                val arr = JSONArray(raw)
                buildList(arr.length()) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        add(
                            QuranEntry(
                                id = obj.getInt("id"),
                                numberLabel = obj.getString("numberLabel"),
                                text = obj.getString("text")
                            )
                        )
                    }
                }
            }
            cachedQuran = loaded
            loaded
        }
    }

    suspend fun getHadisEntries(): List<PdfHadisEntry> {
        cachedHadis?.let { return it }
        return mutex.withLock {
            cachedHadis?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                val raw = readAssetText("hadis_entries.json")
                val arr = JSONArray(raw)
                buildList(arr.length()) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        add(
                            PdfHadisEntry(
                                id = obj.getInt("id"),
                                numberLabel = obj.getString("numberLabel"),
                                section = obj.optString("section", ""),
                                title = obj.optString("title", ""),
                                text = obj.getString("text"),
                                reference = obj.optString("reference", "")
                            )
                        )
                    }
                }
            }
            cachedHadis = loaded
            loaded
        }
    }

    suspend fun getJummahContent(): JummahContent {
        cachedJummah?.let { return it }
        return mutex.withLock {
            cachedJummah?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                val raw = readAssetText("jummah_content.json")
                val obj = JSONObject(raw)
                val itemsArr = obj.getJSONArray("items")
                val items = buildList(itemsArr.length()) {
                    for (i in 0 until itemsArr.length()) {
                        val itemObj = itemsArr.getJSONObject(i)
                        add(
                            JummahItem(
                                number = itemObj.getInt("number"),
                                numberLabel = itemObj.getString("numberLabel"),
                                text = itemObj.getString("text")
                            )
                        )
                    }
                }
                val evArr = obj.getJSONArray("evidences")
                val evidences = buildList(evArr.length()) {
                    for (i in 0 until evArr.length()) {
                        add(evArr.getString(i))
                    }
                }
                JummahContent(
                    title = obj.getString("title"),
                    items = items,
                    evidencesTitle = obj.getString("evidencesTitle"),
                    evidences = evidences
                )
            }
            cachedJummah = loaded
            loaded
        }
    }

    suspend fun getSunnahEntries(): List<SunnahEntry> {
        cachedSunnah?.let { return it }
        return mutex.withLock {
            cachedSunnah?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                val raw = readAssetText("sunnah_entries.json")
                val arr = JSONArray(raw)
                buildList(arr.length()) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val pointsArr = obj.getJSONArray("points")
                        val points = buildList(pointsArr.length()) {
                            for (j in 0 until pointsArr.length()) {
                                add(pointsArr.getString(j))
                            }
                        }
                        add(
                            SunnahEntry(
                                id = obj.getInt("id"),
                                numberLabel = obj.getString("numberLabel"),
                                title = obj.getString("title"),
                                points = points,
                                reference = obj.getString("reference")
                            )
                        )
                    }
                }
            }
            cachedSunnah = loaded
            loaded
        }
    }

    suspend fun getQuranById(id: Int): QuranEntry? =
        getQuranEntries().firstOrNull { it.id == id }

    suspend fun getHadisById(id: Int): PdfHadisEntry? =
        getHadisEntries().firstOrNull { it.id == id }

    private fun readAssetText(fileName: String): String {
        return context.assets.open(fileName).bufferedReader(Charsets.UTF_8).use { it.readText() }
    }
}
