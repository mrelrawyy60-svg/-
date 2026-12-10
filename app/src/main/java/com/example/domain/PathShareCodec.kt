package com.example.domain

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

object PathShareCodec {

    private const val PREFIX = "MASAR1:"

    fun encode(title: String, creatorName: String, themeIndex: Int, stations: List<PathStation>): String {
        val root = JSONObject().apply {
            put("v", 1)
            put("t", title.trim().take(60))
            put("c", creatorName.trim().ifBlank { "صديقي" }.take(30))
            put("th", themeIndex.coerceIn(0, 3))
            val arr = JSONArray()
            stations.take(10).forEach { st ->
                val obj = JSONObject()
                when (st.kind) {
                    StationKind.LESSON_REF -> {
                        obj.put("k", "L")
                        obj.put("r", st.refId)
                    }
                    StationKind.SORTER_REF -> {
                        obj.put("k", "S")
                        obj.put("r", st.refId)
                    }
                    StationKind.CUSTOM_SCENARIO -> {
                        obj.put("k", "C")
                        obj.put("ti", st.title.take(50))
                        obj.put("p", st.prompt.take(180))
                        val opts = JSONArray()
                        st.options.take(3).forEach { opts.put(it.take(80)) }
                        obj.put("o", opts)
                        obj.put("ci", st.correctIndex.coerceIn(0, 2))
                        obj.put("e", st.explanation.take(160))
                    }
                }
                arr.put(obj)
            }
            put("s", arr)
        }
        val bytes = root.toString().toByteArray(Charsets.UTF_8)
        val encoded = Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        return "$PREFIX$encoded"
    }

    fun stationsToJson(stations: List<PathStation>): String {
        val arr = JSONArray()
        stations.forEach { st ->
            val obj = JSONObject().apply {
                put("id", st.id)
                put("kind", st.kind.name)
                put("refId", st.refId)
                put("title", st.title)
                put("prompt", st.prompt)
                put("correctIndex", st.correctIndex)
                put("explanation", st.explanation)
                put("isHalalTag", st.isHalalTag)
                val opts = JSONArray()
                st.options.forEach { opts.put(it) }
                put("options", opts)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    fun stationsFromJson(json: String): List<PathStation> {
        return try {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val kind = StationKind.entries.firstOrNull { it.name == obj.optString("kind") }
                        ?: StationKind.CUSTOM_SCENARIO
                    val optsArr = obj.optJSONArray("options") ?: JSONArray()
                    val opts = buildList {
                        for (j in 0 until optsArr.length()) {
                            add(optsArr.optString(j))
                        }
                    }
                    add(
                        PathStation(
                            id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                            kind = kind,
                            refId = obj.optString("refId"),
                            title = obj.optString("title"),
                            prompt = obj.optString("prompt"),
                            options = opts,
                            correctIndex = obj.optInt("correctIndex", 0),
                            explanation = obj.optString("explanation"),
                            isHalalTag = obj.optBoolean("isHalalTag", true)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun decode(rawInput: String): CustomPath? {
        val trimmed = rawInput.trim()
        val startIndex = trimmed.indexOf(PREFIX)
        if (startIndex == -1) return null
        val payloadPart = trimmed.substring(startIndex + PREFIX.length)
            .takeWhile { !it.isWhitespace() }
        if (payloadPart.isBlank()) return null

        return try {
            val decodedBytes = Base64.decode(payloadPart, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
            val root = JSONObject(String(decodedBytes, Charsets.UTF_8))
            val title = root.optString("t").trim()
            if (title.isBlank()) return null
            val creator = root.optString("c").ifBlank { "صديقي" }
            val themeIndex = root.optInt("th", 0).coerceIn(0, 3)
            val arr = root.optJSONArray("s") ?: return null
            val stations = buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    when (obj.optString("k")) {
                        "L" -> {
                            val refId = obj.optString("r")
                            val lesson = CurriculumData.lessons.firstOrNull { it.id == refId }
                            if (lesson != null) {
                                add(CurriculumData.lessonToStation(lesson))
                            }
                        }
                        "S" -> {
                            val refId = obj.optString("r")
                            val sorter = CurriculumData.sorterChallenges.firstOrNull { it.id == refId }
                            if (sorter != null) {
                                add(CurriculumData.sorterToStation(sorter))
                            }
                        }
                        "C" -> {
                            val optsArr = obj.optJSONArray("o") ?: JSONArray()
                            val opts = buildList {
                                for (j in 0 until optsArr.length()) {
                                    add(optsArr.optString(j))
                                }
                            }
                            if (opts.size >= 2) {
                                add(
                                    PathStation(
                                        id = "custom_${i}_${UUID.randomUUID().toString().take(6)}",
                                        kind = StationKind.CUSTOM_SCENARIO,
                                        title = obj.optString("ti").ifBlank { "سؤال من صديق" },
                                        prompt = obj.optString("p"),
                                        options = opts,
                                        correctIndex = obj.optInt("ci", 0).coerceIn(0, opts.lastIndex),
                                        explanation = obj.optString("e").ifBlank { "أحسنت التفكير في هذا السلوك الطيب!" },
                                        isHalalTag = true
                                    )
                                )
                            }
                        }
                    }
                }
            }
            if (stations.isEmpty()) return null
            CustomPath(
                title = title,
                creatorName = creator,
                themeIndex = themeIndex,
                stations = stations,
                isPeerImported = true,
                shareCode = "$PREFIX$payloadPart"
            )
        } catch (_: Exception) {
            null
        }
    }
}
