package com.zhouyicoin.app

import android.content.Context
import org.json.JSONArray
import kotlin.random.Random

object DivinationEngine {
    private const val PREF_NAME = "zhouyi"
    private const val KEY_HISTORY = "history"
    private const val MAX_HISTORY = 100

    fun tossThreeCoins(): Pair<List<Boolean>, Int> {
        val faces = List(3) { Random.nextBoolean() }
        val sum = faces.fold(0) { total, face -> total + (if (face) 3 else 2) }
        return faces to sum
    }

    fun shortYaoState(value: Int): String = when (value) {
        6 -> "老阴"
        7 -> "少阳"
        8 -> "少阴"
        9 -> "老阳"
        else -> "待起"
    }

    fun detailYaoName(value: Int): String = when (value) {
        6 -> "老阴（动爻）"
        7 -> "少阳"
        8 -> "少阴"
        else -> "老阳（动爻）"
    }

    fun trigramIndex(bits: List<Boolean>): Int {
        val pattern = (if (bits[0]) 1 else 0) +
            (if (bits[1]) 2 else 0) +
            (if (bits[2]) 4 else 0)
        return when (pattern) {
            7 -> 0 // 乾
            3 -> 1 // 兑
            5 -> 2 // 离
            1 -> 3 // 震
            6 -> 4 // 巽
            2 -> 5 // 坎
            4 -> 6 // 艮
            else -> 7 // 坤
        }
    }

    fun analyze(lines: List<Int>): HexagramAnalysis {
        val origLower = trigramIndex(lines.take(3).map { it == 7 || it == 9 })
        val origUpper = trigramIndex(lines.drop(3).map { it == 7 || it == 9 })
        val originalNo = HexagramData.kingWen[origUpper][origLower]

        val changedLines = lines.map {
            when (it) {
                6 -> 7
                9 -> 8
                else -> it
            }
        }
        val chgLower = trigramIndex(changedLines.take(3).map { it == 7 || it == 9 })
        val chgUpper = trigramIndex(changedLines.drop(3).map { it == 7 || it == 9 })
        val changedNo = HexagramData.kingWen[chgUpper][chgLower]

        val moving = lines.mapIndexedNotNull { idx, v -> if (v == 6 || v == 9) idx + 1 else null }

        return HexagramAnalysis(
            originalNo = originalNo,
            changedNo = changedNo,
            originalUpper = origUpper,
            originalLower = origLower,
            changedUpper = chgUpper,
            changedLower = chgLower,
            movingPositions = moving,
            changedLines = changedLines
        )
    }

    fun trigramDesc(upper: Int, lower: Int): String {
        val uName = HexagramData.trigramNames[upper]
        val lName = HexagramData.trigramNames[lower]
        val uNat = HexagramData.trigramNatures[upper]
        val lNat = HexagramData.trigramNatures[lower]
        return "${uName}上${lName}下（$uNat / $lNat）"
    }

    fun movingRuleHint(movingCount: Int): String = when (movingCount) {
        0 -> "六爻皆静：传统多以「本卦卦辞」为核心参考，体察整体处境。"
        1 -> "一爻发动：重点参看本卦中「唯一动爻」的爻辞，并结合本卦大意。"
        2 -> "两爻发动：通常以本卦两动爻爻辞为主，且偏重上方那一爻的提示。"
        3 -> "三爻发动：本卦与变卦各占一半权重，需结合两者卦辞对比观察。"
        4 -> "四爻发动：多参看「变卦」中两个静爻的爻辞，并偏重下方静爻。"
        5 -> "五爻发动：多以「变卦」中唯一静爻的爻辞作为关键指引。"
        else -> "六爻全动：乾坤两卦可看「用九 / 用六」，其余卦多以「变卦卦辞」为主。"
    }

    fun loadHistory(context: Context): MutableList<ReadingRecord> {
        val raw = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_HISTORY, "[]") ?: "[]"
        val list = mutableListOf<ReadingRecord>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                ReadingRecord.fromJson(obj)?.let { list.add(it) }
            }
        } catch (_: Exception) {
        }
        return list
    }

    fun saveHistory(context: Context, history: MutableList<ReadingRecord>) {
        val trimmed = history.take(MAX_HISTORY)
        history.clear()
        history.addAll(trimmed)

        val array = JSONArray()
        trimmed.forEach { array.put(it.toJson()) }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_HISTORY, array.toString())
            .apply()
    }
}
