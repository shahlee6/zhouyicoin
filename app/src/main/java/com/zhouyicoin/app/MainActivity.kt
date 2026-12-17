package com.zhouyicoin.app

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Typeface
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

class MainActivity : Activity() {
    private val bg = Color.rgb(21, 19, 15)
    private val panel = Color.rgb(37, 32, 24)
    private val gold = Color.rgb(205, 169, 105)
    private val cream = Color.rgb(239, 226, 200)
    private val muted = Color.rgb(169, 154, 128)
    private val lines = mutableListOf<Int>()
    private val history = mutableListOf<String>()
    private lateinit var root: LinearLayout
    private lateinit var progressText: TextView
    private lateinit var linePreview: LinearLayout
    private lateinit var resultArea: LinearLayout
    private lateinit var tossButton: Button
    private lateinit var historyButton: Button

    // King Wen sequence number indexed by upper trigram row, lower trigram column.
    // Trigram order: 乾、兑、离、震、巽、坎、艮、坤.
    private val kingWen = arrayOf(
        intArrayOf(1, 10, 13, 25, 44, 6, 33, 12),
        intArrayOf(43, 58, 49, 17, 28, 47, 31, 45),
        intArrayOf(14, 38, 30, 21, 50, 64, 56, 35),
        intArrayOf(34, 54, 55, 51, 32, 40, 62, 16),
        intArrayOf(9, 61, 37, 42, 57, 59, 53, 20),
        intArrayOf(5, 60, 63, 3, 48, 29, 39, 8),
        intArrayOf(26, 41, 22, 27, 18, 4, 52, 23),
        intArrayOf(11, 19, 36, 24, 46, 7, 15, 2)
    )
    private val trigramNames = arrayOf("乾", "兑", "离", "震", "巽", "坎", "艮", "坤")
    private val hexNames = arrayOf(
        "", "乾为天", "坤为地", "水雷屯", "山水蒙", "水天需", "天水讼", "地水师", "水地比",
        "风天小畜", "天泽履", "地天泰", "天地否", "天火同人", "火天大有", "地山谦", "雷地豫",
        "泽雷随", "山风蛊", "地泽临", "风地观", "火雷噬嗑", "山火贲", "山地剥", "地雷复",
        "天雷无妄", "山天大畜", "山雷颐", "泽风大过", "坎为水", "离为火", "泽山咸", "雷风恒",
        "天山遁", "雷天大壮", "火地晋", "地火明夷", "风火家人", "火泽睽", "水山蹇", "雷水解",
        "山泽损", "风雷益", "泽天夬", "天风姤", "泽地萃", "地风升", "泽水困", "水风井",
        "泽火革", "火风鼎", "震为雷", "艮为山", "风山渐", "雷泽归妹", "雷火丰", "火山旅",
        "巽为风", "兑为泽", "风水涣", "水泽节", "风泽中孚", "雷山小过", "水火既济", "火水未济"
    )
    private val hexMeanings = arrayOf(
        "", "刚健自强，宜守正而积极行动。", "厚德载物，以包容、承载与安定为要。",
        "万事初生，宜耐心规划，勿急于求成。", "启蒙学习，虚心求教，循序渐进。",
        "时机未熟，宜蓄势等待，保持诚信。", "争端宜止，明辨立场，以和解为先。",
        "组织协作，严明纪律，重在公正与担当。", "亲比相助，择善而从，珍惜可信的关系。",
        "力量尚需积累，先做好准备再推进。", "谨慎行事，重视分寸与礼节。", "天地交泰，沟通顺畅，适合协调推进。",
        "上下不交，宜检视方法，守静蓄力。", "志同道合，坦诚合作可成事。", "收获丰盛，更应谦逊并合理分配。",
        "谦逊自持，踏实做事，终能获益。", "顺势而动，择善跟随，不失原则。",
        "整顿积弊，从根源着手更新。", "临事负责，亲近实际，留意变化。", "观察全局，反省自身，以示范带动。",
        "辨明是非，依法依理处理阻碍。", "文饰修养，重内在诚实，不尚浮华。", "盛极渐衰，宜知止、简化与保全。",
        "复归正道，循序恢复生机。", "不妄为，守正心，行动须合乎道理。",
        "积蓄实力，学习积累，等待合宜时机。", "节制饮食言行，养正自律。", "非常之时宜调整旧法，避免过度。",
        "险阻重重，保持信念，谨慎通过。", "光明内守，以明辨与柔韧应对环境。",
        "感应相通，以真诚交流促进关系。", "持久经营，贵在恒心与稳定。",
        "适时退让，保存实力，避免无谓消耗。", "力量增长，仍须守礼，不可躁进。",
        "循序上进，凭借德行与能力获得认可。", "处境受阻，守护内在光明，等待转机。",
        "家庭与团队重在各守其位、互相支持。", "观点不同，宜求同存异，避免强求。",
        "前路艰难，先修正方向，寻求助力。", "困难有解，及时释疑，轻装前行。",
        "减去不必要之物，专注根本。", "互助增益，利于主动改善与分享。",
        "决断须明，去除积弊但不可逞强。", "机缘忽至，审慎辨别，不轻率承诺。",
        "聚集资源与人心，明确共同目标。", "由低处渐进，持续积累。", "受困之时守信自省，寻找可行出口。",
        "井养不穷，改善基础，惠及众人。", "革故鼎新，先明其理，再择时行动。",
        "建立新秩序，重视人才与制度。", "震动警醒，临变不乱，反思调整。",
        "止于当止，安定心念，专注当下。", "渐进有序，基础稳固方能长久。",
        "关系与选择需审慎，尊重彼此节奏。", "盛大之时保持清醒，防止短暂遮蔽。",
        "在变化环境中保持简朴，随机应变。", "柔顺沟通，细致推进，避免强硬。",
        "和悦相处，表达真意，守住诚信。", "疏通阻隔，消除误会，使关系重新流动。",
        "有所节制，尺度适中，不可过严。", "内外诚信相应，以诚意建立信任。",
        "小事谨慎可行，大事不宜冒进。", "条件已具，仍需谨慎维护成果。",
        "尚未完成，保持耐心，继续校准方向。"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = 0
        loadHistory()
        buildHome()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun shape(color: Int, radius: Int = 18, stroke: Int = 0): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
            if (stroke != 0) setStroke(dp(1), stroke)
        }

    private fun text(value: String, size: Float, color: Int = cream, bold: Boolean = false): TextView =
        TextView(this).apply {
            this.text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
            includeFontPadding = false
        }

    private fun button(label: String, primary: Boolean = false, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            textSize = 14f
            isAllCaps = false
            setTextColor(if (primary) bg else gold)
            background = shape(if (primary) gold else panel, 14, if (primary) 0 else gold)
            setPadding(dp(14), dp(8), dp(14), dp(8))
            setOnClickListener { action() }
        }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(16), dp(18), dp(16))
        background = shape(panel, 18)
    }

    private fun buildHome() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(28))
        }
        scroll.addView(content)
        root.addView(scroll, ViewGroup.LayoutParams(-1, 0).apply { height = 0; })
        (root.layoutParams as? LinearLayout.LayoutParams)?.weight = 1f

        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val brand = text("易 · 周易铜钱", 22f, gold, true)
        top.addView(brand, LinearLayout.LayoutParams(0, dp(42), 1f))
        top.addView(button("起卦记录") { showHistory() })
        content.addView(top)
        content.addView(text("以三钱成卦，观象明理", 13f, muted).apply { setPadding(0, dp(3), 0, dp(18)) })

        val hero = card().apply {
            gravity = Gravity.CENTER
            background = shape(Color.rgb(31, 27, 20), 22, Color.rgb(105, 82, 48))
        }
        hero.addView(text("☯", 56f, gold).apply { gravity = Gravity.CENTER; setPadding(0, dp(4), 0, dp(5)) })
        hero.addView(text("观象 · 玩辞 · 明理", 18f, cream, true).apply { gravity = Gravity.CENTER })
        hero.addView(text("心有所问，静心起卦", 13f, muted).apply { gravity = Gravity.CENTER; setPadding(0, dp(8), 0, dp(4)) })
        content.addView(hero, LinearLayout.LayoutParams(-1, dp(178)).apply { bottomMargin = dp(18) })

        val how = card()
        how.addView(text("三枚铜钱起卦", 18f, gold, true))
        how.addView(text("每次投掷三枚铜钱，连续六次。系统按传统记数生成六爻，先得初爻，逐步向上排列。", 14f, cream).apply { setPadding(0, dp(10), 0, dp(12)) })
        how.addView(text("正面记 3 · 反面记 2", 13f, muted))
        content.addView(how, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(16) })

        val start = button("开始第一次投掷", true) { startReading() }
        content.addView(start, LinearLayout.LayoutParams(-1, dp(54)).apply { bottomMargin = dp(10) })
        content.addView(button("了解起卦规则") { showRules() }, LinearLayout.LayoutParams(-1, dp(48)))
        content.addView(text("仅供传统文化学习与自我思考，不作为确定性预测。", 11f, muted).apply {
            gravity = Gravity.CENTER; setPadding(0, dp(22), 0, 0)
        })
        setContentView(root)
    }

    private fun startReading() {
        lines.clear()
        showCasting()
    }

    private fun showCasting() {
        root.removeAllViews()
        val wrap = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(20))
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this)
        scroll.addView(wrap)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        wrap.addView(text("铜钱起卦", 24f, gold, true))
        wrap.addView(text("静心默念所问之事，依次投掷六次", 13f, muted).apply { setPadding(0, dp(7), 0, dp(18)) })
        val panelCard = card()
        progressText = text("第 1 / 6 爻 · 初爻", 17f, cream, true)
        panelCard.addView(progressText)
        panelCard.addView(text("每次投掷三枚铜钱，正面 3，反面 2。", 13f, muted).apply { setPadding(0, dp(8), 0, dp(14)) })
        linePreview = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER }
        panelCard.addView(linePreview)
        wrap.addView(panelCard, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(16) })
        resultArea = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        wrap.addView(resultArea)
        tossButton = button("掷出三枚铜钱", true) { tossOnce() }
        wrap.addView(tossButton, LinearLayout.LayoutParams(-1, dp(54)).apply { bottomMargin = dp(10) })
        wrap.addView(button("手动记录正反面") { manualToss() }, LinearLayout.LayoutParams(-1, dp(48)).apply { bottomMargin = dp(10) })
        wrap.addView(button("重新开始") { startReading() }, LinearLayout.LayoutParams(-1, dp(48)))
        renderProgress()
    }

    private fun renderProgress() {
        if (!::progressText.isInitialized) return
        val n = lines.size
        progressText.text = if (n < 6) "第 ${n + 1} / 6 爻 · ${arrayOf("初", "二", "三", "四", "五", "上")[n]}爻" else "六爻已成 · 卦象生成"
        linePreview.removeAllViews()
        for (i in 5 downTo 0) {
            val row = LinearLayout(this).apply {
                gravity = Gravity.CENTER
                setPadding(0, dp(4), 0, dp(4))
            }
            val label = text(if (i < lines.size) arrayOf("初", "二", "三", "四", "五", "上")[i] + "爻" else "第 ${i + 1} 爻", 12f, muted)
            row.addView(label, LinearLayout.LayoutParams(dp(48), dp(26)))
            val value = if (i < lines.size) lines[i] else 0
            row.addView(lineView(value, dp(132)))
            row.addView(text(if (value == 6) "老阴" else if (value == 7) "少阳" else if (value == 8) "少阴" else if (value == 9) "老阳" else "待起", 12f, if (value == 6 || value == 9) gold else muted).apply {
                gravity = Gravity.CENTER
            }, LinearLayout.LayoutParams(dp(54), dp(26)))
            linePreview.addView(row)
        }
        tossButton.text = if (lines.size < 6) "掷出第 ${lines.size + 1} 次" else "查看卦象解读"
        resultArea.removeAllViews()
        if (lines.size == 6) {
            resultArea.addView(text("六爻已完成。点击下方按钮查看本卦、动爻与变卦。", 13f, gold).apply {
                gravity = Gravity.CENTER; setPadding(0, dp(8), 0, dp(8))
            })
        }
    }

    private fun lineView(value: Int, width: Int): View {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        val color = gold
        val thick = dp(7)
        if (value == 8 || value == 6) {
            row.addView(View(this).apply { background = shape(color, 3) }, LinearLayout.LayoutParams(width / 2 - dp(5), thick))
            val gap = View(this)
            row.addView(gap, LinearLayout.LayoutParams(dp(10), thick))
            row.addView(View(this).apply { background = shape(color, 3) }, LinearLayout.LayoutParams(width / 2 - dp(5), thick))
        } else {
            row.addView(View(this).apply { background = shape(color, 3) }, LinearLayout.LayoutParams(width, thick))
        }
        return row
    }

    private fun tossOnce() {
        if (lines.size >= 6) {
            showResult()
            return
        }
        val faces = List(3) { Random.nextBoolean() }
        val sum = faces.sumOf { if (it) 3 else 2 }
        lines.add(sum)
        try {
            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (android.os.Build.VERSION.SDK_INT >= 26) vibrator.vibrate(VibrationEffect.createOneShot(35, 70))
        } catch (_: Exception) {}
        Toast.makeText(this, "铜钱：${faces.joinToString("、") { if (it) "正" else "反" }} · ${lineName(sum)}", Toast.LENGTH_SHORT).show()
        renderProgress()
        if (lines.size == 6) tossButton.text = "查看卦象解读"
    }

    private fun manualToss() {
        if (lines.size >= 6) { showResult(); return }
        val choices = arrayOf("正 · 正面（3）", "反 · 反面（2）")
        val selected = BooleanArray(3)
        val labels = arrayOf("第一枚铜钱", "第二枚铜钱", "第三枚铜钱")
        fun ask(index: Int) {
            if (index == 3) {
                val sum = selected.sumOf { if (it) 3 else 2 }
                lines.add(sum)
                renderProgress()
                Toast.makeText(this, "已记录：${lineName(sum)}", Toast.LENGTH_SHORT).show()
                return
            }
            AlertDialog.Builder(this).setTitle(labels[index])
                .setItems(choices) { _, which ->
                    selected[index] = which == 0
                    ask(index + 1)
                }.setOnCancelListener { }.show()
        }
        ask(0)
    }

    private fun lineName(v: Int) = when (v) { 6 -> "老阴（动爻）"; 7 -> "少阳"; 8 -> "少阴"; else -> "老阳（动爻）" }

    private fun trigramIndex(bits: List<Int>): Int {
        val pattern = (if (bits[0]) 1 else 0) + (if (bits[1]) 2 else 0) + (if (bits[2]) 4 else 0)
        return when (pattern) { 7 -> 0; 3 -> 1; 5 -> 2; 1 -> 3; 2 -> 4; 4 -> 5; 6 -> 6; else -> 7 }
    }

    private fun hexNumber(values: List<Int>): Int {
        val lower = trigramIndex(values.take(3).map { it == 7 || it == 9 })
        val upper = trigramIndex(values.drop(3).map { it == 7 || it == 9 })
        return kingWen[upper][lower]
    }

    private fun changed(values: List<Int>) = values.map { when (it) { 6 -> 7; 9 -> 8; else -> it } }

    private fun showResult() {
        if (lines.size != 6) return
        val original = hexNumber(lines)
        val changedLines = changed(lines)
        val changedNo = hexNumber(changedLines)
        val moving = lines.withIndex().filter { it.value == 6 || it.value == 9 }.map { it.index + 1 }
        val name = hexNames[original]
        val changedName = hexNames[changedNo]
        val record = "${System.currentTimeMillis()}|${original}|${changedNo}|${lines.joinToString(",")}"
        history.add(0, record)
        saveHistory()
        root.removeAllViews()
        val scroll = ScrollView(this)
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(30))
            setBackgroundColor(bg)
        }
        scroll.addView(body)
        root.addView(scroll)
        body.addView(text("卦象解读", 24f, gold, true))
        body.addView(text("六爻已成 · 以下为传统文化参考", 13f, muted).apply { setPadding(0, dp(6), 0, dp(18)) })

        val mainCard = card()
        mainCard.addView(text("本卦 · 第 ${original} 卦", 13f, muted))
        mainCard.addView(text(name, 25f, gold, true).apply { setPadding(0, dp(6), 0, dp(8)) })
        mainCard.addView(hexDrawing(lines))
        mainCard.addView(text(hexMeanings[original], 15f, cream).apply { setPadding(0, dp(12), 0, 0) })
        body.addView(mainCard, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) })

        val movingCard = card()
        movingCard.addView(text("动爻分析", 17f, gold, true))
        movingCard.addView(text(if (moving.isEmpty()) "本卦没有动爻，六爻皆静。可着重理解本卦整体卦意。" else "动爻位置：${moving.joinToString("、") { "第${it}爻" }}。传统解卦通常重点参看对应爻辞，并结合本卦整体卦意。", 14f, cream).apply { setPadding(0, dp(8), 0, 0) })
        body.addView(movingCard, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) })

        val changeCard = card()
        changeCard.addView(text("变卦 · 第 ${changedNo} 卦", 13f, muted))
        changeCard.addView(text(changedName, 22f, gold, true).apply { setPadding(0, dp(6), 0, dp(8)) })
        changeCard.addView(hexDrawing(changedLines))
        changeCard.addView(text(hexMeanings[changedNo], 14f, cream).apply { setPadding(0, dp(10), 0, 0) })
        body.addView(changeCard, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) })

        val advice = card()
        advice.addView(text("如何理解这次卦象", 17f, gold, true))
        advice.addView(text("可以先读本卦所表达的整体处境，再结合动爻所在位置反思当前变化，最后参考变卦理解可能的趋势。古籍中的卦辞、爻辞有丰富的历史语境，本应用提供的是便于入门的白话提示。", 14f, cream).apply { setPadding(0, dp(8), 0, 0) })
        body.addView(advice, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(16) })
        body.addView(button("再起一卦", true) { startReading() }, LinearLayout.LayoutParams(-1, dp(52)).apply { bottomMargin = dp(10) })
        body.addView(button("返回首页") { buildHome() }, LinearLayout.LayoutParams(-1, dp(48)))
    }

    private fun hexDrawing(values: List<Int>): LinearLayout {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER }
        for (i in 5 downTo 0) {
            val row = LinearLayout(this).apply { gravity = Gravity.CENTER; setPadding(0, dp(4), 0, dp(4)) }
            row.addView(text(arrayOf("初", "二", "三", "四", "五", "上")[i] + "爻", 11f, muted), LinearLayout.LayoutParams(dp(48), dp(22)))
            row.addView(lineView(values[i], dp(150)))
            row.addView(text(if (values[i] == 6 || values[i] == 9) "动" else "", 11f, gold), LinearLayout.LayoutParams(dp(28), dp(22)))
            box.addView(row)
        }
        return box
    }

    private fun showRules() {
        AlertDialog.Builder(this).setTitle("三枚铜钱法")
            .setMessage("每次同时投掷三枚铜钱，连续六次。传统记数：正面记 3，反面记 2。\n\n三正为 9：老阳，阳爻发动；两正一反为 8：少阴，阴爻静；一正两反为 7：少阳，阳爻静；三反为 6：老阴，阴爻发动。\n\n第一次所得为初爻，画在最下方；第六次为上爻，画在最上方。老阴变阳、老阳变阴，形成变卦。")
            .setPositiveButton("明白", null).show()
    }

    private fun showHistory() {
        val items = history.map { record ->
            val p = record.split("|")
            if (p.size >= 4) "${hexNames[p[1].toIntOrNull() ?: 1]} → ${hexNames[p[2].toIntOrNull() ?: 1]} · ${java.text.SimpleDateFormat("MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date(p[0].toLongOrNull() ?: 0))}" else record
        }.toTypedArray()
        if (items.isEmpty()) {
            AlertDialog.Builder(this).setTitle("起卦记录").setMessage("还没有保存的起卦记录。")
                .setPositiveButton("知道了", null).show()
        } else {
            AlertDialog.Builder(this).setTitle("起卦记录（最近在前）").setItems(items) { _, which ->
                val p = history[which].split("|")
                if (p.size >= 4) {
                    lines.clear()
                    p[3].split(",").mapNotNull { it.toIntOrNull() }.forEach { lines.add(it) }
                    showResultWithoutSaving()
                }
            }.setPositiveButton("关闭", null).show()
        }
    }

    private fun showResultWithoutSaving() {
        val old = history.toList()
        showResult()
        if (history.isNotEmpty()) history.removeAt(0)
        history.clear()
        history.addAll(old)
        saveHistory()
    }

    private fun loadHistory() {
        val raw = getSharedPreferences("zhouyi", MODE_PRIVATE).getString("history", "[]") ?: "[]"
        try {
            val a = JSONArray(raw)
            for (i in 0 until a.length()) history.add(a.getString(i))
        } catch (_: Exception) {}
    }

    private fun saveHistory() {
        val a = JSONArray()
        history.take(100).forEach { a.put(it) }
        getSharedPreferences("zhouyi", MODE_PRIVATE).edit().putString("history", a.toString()).apply()
    }
}
