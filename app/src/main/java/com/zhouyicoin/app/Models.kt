package com.zhouyicoin.app

import org.json.JSONArray
import org.json.JSONObject

data class ReadingRecord(
    val timestamp: Long,
    val originalHex: Int,
    val changedHex: Int,
    val lines: List<Int>,
    val question: String = ""
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("timestamp", timestamp)
        put("originalHex", originalHex)
        put("changedHex", changedHex)
        put("lines", JSONArray(lines))
        put("question", question)
    }

    companion object {
        fun fromJson(obj: JSONObject): ReadingRecord? {
            val orig = obj.optInt("originalHex", -1)
            val chg = obj.optInt("changedHex", -1)
            val ts = obj.optLong("timestamp", 0L)
            val question = obj.optString("question", "")
            val arr = obj.optJSONArray("lines") ?: return null
            val parsedLines = buildList {
                for (i in 0 until arr.length()) {
                    val v = arr.optInt(i, -1)
                    if (v in 6..9) add(v)
                }
            }
            if (orig !in 1..64 || chg !in 1..64 || parsedLines.size != 6) return null
            return ReadingRecord(ts, orig, chg, parsedLines, question)
        }
    }
}

data class HexagramAnalysis(
    val originalNo: Int,
    val changedNo: Int,
    val originalUpper: Int,
    val originalLower: Int,
    val changedUpper: Int,
    val changedLower: Int,
    val movingPositions: List<Int>, // 1-based: 1..6
    val changedLines: List<Int>
)
