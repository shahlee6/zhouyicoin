package com.zhouyicoin.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.Gravity
import android.view.animation.DecelerateInterpolator
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var ui: UiFactory
    private lateinit var root: LinearLayout

    private val lines = mutableListOf<Int>()
    private val history = mutableListOf<ReadingRecord>()
    private var currentQuestion: String = ""

    private var progressText: TextView? = null
    private var linePreview: LinearLayout? = null
    private var resultArea: LinearLayout? = null
    private var tossButton: Button? = null
    private var coinViews: List<TextView> = emptyList()
    private var isAnimating = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Palette.bg
        window.navigationBarColor = Palette.bg
        ui = UiFactory(this)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Palette.bg)
        }
        setContentView(root)
        history.addAll(DivinationEngine.loadHistory(this))
        buildHome()
    }

    private fun setScrollContent(buildBody: (LinearLayout) -> Unit) {
        progressText = null
        linePreview = null
        resultArea = null
        tossButton = null
        coinViews = emptyList()
        isAnimating = false

        root.removeAllViews()
        val scroll = ScrollView(this)
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(ui.dp(20), ui.dp(22), ui.dp(20), ui.dp(28))
            setBackgroundColor(Palette.bg)
        }
        buildBody(body)
        scroll.addView(body)
        root.addView(scroll, LinearLayout.LayoutParams(-1, -1))
    }

    private fun buildHome() = setScrollContent { content ->
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        top.addView(ui.text("易 · 周易铜钱", 22f, Palette.gold, true), LinearLayout.LayoutParams(0, ui.dp(42), 1f))
        top.addView(ui.button("起卦记录") { showHistory() })
        content.addView(top)
        content.addView(ui.text("以三钱成卦，观象明理", 13f, Palette.muted).apply {
            setPadding(0, ui.dp(3), 0, ui.dp(18))
        })

        val hero = ui.card(Palette.heroBg, 22, Palette.heroBorder).apply { gravity = Gravity.CENTER }
        hero.addView(ui.text("☯", 56f, Palette.gold).apply {
            gravity = Gravity.CENTER
            setPadding(0, ui.dp(4), 0, ui.dp(5))
        })
        hero.addView(ui.text("观象 · 玩辞 · 明理", 18f, Palette.cream, true).apply { gravity = Gravity.CENTER })
        hero.addView(ui.text("心有所问，静心起卦", 13f, Palette.muted).apply {
            gravity = Gravity.CENTER
            setPadding(0, ui.dp(8), 0, ui.dp(4))
        })
        content.addView(hero, LinearLayout.LayoutParams(-1, ui.dp(178)).apply { bottomMargin = ui.dp(18) })

        val askCard = ui.card()
        askCard.addView(ui.text("所问之事（可选）", 15f, Palette.gold, true))
        val questionInput: EditText = ui.input("例如：近期换工作是否合适", currentQuestion)
        askCard.addView(questionInput, LinearLayout.LayoutParams(-1, -2).apply { topMargin = ui.dp(10) })
        askCard.addView(ui.text("记录后会随起卦结果一并保存在历史记录中。", 12f, Palette.muted).apply {
            setPadding(0, ui.dp(8), 0, 0)
        })
        content.addView(askCard, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = ui.dp(16) })

        content.addView(
            ui.button("开始第一次投掷", primary = true) {
                currentQuestion = questionInput.text.toString().trim()
                startReading()
            },
            LinearLayout.LayoutParams(-1, ui.dp(54)).apply { bottomMargin = ui.dp(10) }
        )
        content.addView(
            ui.button("了解起卦规则") { showRules() },
            LinearLayout.LayoutParams(-1, ui.dp(48))
        )
        content.addView(
            ui.text("仅供传统文化学习与自我思考，不作为确定性预测。", 11f, Palette.muted).apply {
                gravity = Gravity.CENTER
                setPadding(0, ui.dp(22), 0, 0)
            }
        )
    }

    private fun startReading() {
        lines.clear()
        showCasting()
    }

    private fun showCasting() = setScrollContent { wrap ->
        wrap.addView(ui.text("铜钱起卦", 24f, Palette.gold, true))
        val subtitle = if (currentQuestion.isNotEmpty()) "所问：$currentQuestion" else "静心默念所问之事，依次投掷六次"
        wrap.addView(ui.text(subtitle, 13f, Palette.muted).apply {
            setPadding(0, ui.dp(7), 0, ui.dp(14))
        })

        // 三枚铜钱动画展示区
        val coinRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, ui.dp(6), 0, ui.dp(14))
        }
        val badges = List(3) {
            ui.coinBadge("易").also { badge ->
                val lp = LinearLayout.LayoutParams(ui.dp(56), ui.dp(56)).apply {
                    marginStart = ui.dp(10)
                    marginEnd = ui.dp(10)
                }
                coinRow.addView(badge, lp)
            }
        }
        coinViews = badges
        wrap.addView(coinRow)

        val panelCard = ui.card()
        val pText = ui.text("第 1 / 6 爻 · 初爻", 17f, Palette.cream, true)
        val preview = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        progressText = pText
        linePreview = preview

        panelCard.addView(pText)
        panelCard.addView(ui.text("每次投掷三枚铜钱，正面 3，反面 2。", 13f, Palette.muted).apply {
            setPadding(0, ui.dp(8), 0, ui.dp(14))
        })
        panelCard.addView(preview)
        wrap.addView(panelCard, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = ui.dp(16) })

        val resArea = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        resultArea = resArea
        wrap.addView(resArea)

        val tBtn = ui.button("掷出三枚铜钱", primary = true) { tossOnceWithAnimation() }
        tossButton = tBtn
        wrap.addView(tBtn, LinearLayout.LayoutParams(-1, ui.dp(54)).apply { bottomMargin = ui.dp(10) })
        wrap.addView(ui.button("手动记录正反面") { manualToss() }, LinearLayout.LayoutParams(-1, ui.dp(48)).apply {
            bottomMargin = ui.dp(10)
        })
        wrap.addView(ui.button("重新开始") { startReading() }, LinearLayout.LayoutParams(-1, ui.dp(48)))

        renderProgress()
    }

    private fun renderProgress() {
        val pText = progressText ?: return
        val preview = linePreview ?: return
        val resArea = resultArea ?: return
        val tBtn = tossButton ?: return

        val count = lines.size
        pText.text = if (count < 6) {
            "第 ${count + 1} / 6 爻 · ${HexagramData.yaoLabels[count]}"
        } else {
            "六爻已成 · 卦象生成"
        }

        preview.removeAllViews()
        for (i in 5 downTo 0) {
            val value = lines.getOrElse(i) { 0 }
            val isMoving = value == 6 || value == 9
            val row = LinearLayout(this).apply {
                gravity = Gravity.CENTER
                setPadding(0, ui.dp(4), 0, ui.dp(4))
            }
            val posLabel = if (i < count) HexagramData.yaoLabels[i] else "第 ${i + 1} 爻"
            row.addView(ui.text(posLabel, 12f, Palette.muted), LinearLayout.LayoutParams(ui.dp(48), ui.dp(26)))
            row.addView(ui.lineView(value, ui.dp(132)))
            row.addView(
                ui.text(DivinationEngine.shortYaoState(value), 12f, if (isMoving) Palette.gold else Palette.muted).apply {
                    gravity = Gravity.CENTER
                },
                LinearLayout.LayoutParams(ui.dp(54), ui.dp(26))
            )
            preview.addView(row)
        }

        tBtn.text = if (count < 6) "掷出第 ${count + 1} 次" else "查看卦象解读"
        resArea.removeAllViews()
        if (count == 6) {
            resArea.addView(
                ui.text("六爻已完成。点击下方按钮查看本卦、动爻与变卦。", 13f, Palette.gold).apply {
                    gravity = Gravity.CENTER
                    setPadding(0, ui.dp(8), 0, ui.dp(8))
                }
            )
        }
    }

    private fun tossOnceWithAnimation() {
        if (isAnimating) return
        if (lines.size >= 6) {
            completeAndShowResult()
            return
        }

        val (faces, sum) = DivinationEngine.tossThreeCoins()
        isAnimating = true
        vibrateBriefly()

        if (coinViews.size == 3) {
            var finished = 0
            coinViews.forEachIndexed { idx, view ->
                view.animate()
                    .rotationYBy(360f)
                    .scaleX(0.82f)
                    .scaleY(0.82f)
                    .setDuration(180L + idx * 45L)
                    .setInterpolator(DecelerateInterpolator())
                    .withEndAction {
                        view.text = if (faces[idx]) "正" else "反"
                        view.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(120L)
                            .withEndAction {
                                finished++
                                if (finished == 3) {
                                    isAnimating = false
                                    lines.add(sum)
                                    val faceText = faces.joinToString("、") { if (it) "正" else "反" }
                                    Toast.makeText(
                                        this,
                                        "铜钱：$faceText · ${DivinationEngine.detailYaoName(sum)}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    renderProgress()
                                }
                            }
                            .start()
                    }
                    .start()
            }
        } else {
            isAnimating = false
            lines.add(sum)
            renderProgress()
        }
    }

    private fun manualToss() {
        if (isAnimating) return
        if (lines.size >= 6) {
            completeAndShowResult()
            return
        }
        val choices = arrayOf("正 · 正面（3）", "反 · 反面（2）")
        val selected = BooleanArray(3)
        val labels = arrayOf("第一枚铜钱", "第二枚铜钱", "第三枚铜钱")

        fun ask(index: Int) {
            if (index == 3) {
                val sum = selected.fold(0) { total, face -> total + (if (face) 3 else 2) }
                coinViews.forEachIndexed { idx, view ->
                    view.text = if (selected[idx]) "正" else "反"
                }
                lines.add(sum)
                renderProgress()
                Toast.makeText(this, "已记录：${DivinationEngine.detailYaoName(sum)}", Toast.LENGTH_SHORT).show()
                return
            }
            AlertDialog.Builder(this)
                .setTitle(labels[index])
                .setItems(choices) { _, which ->
                    selected[index] = which == 0
                    ask(index + 1)
                }
                .show()
        }
        ask(0)
    }

    private fun vibrateBriefly() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(35, 70))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createOneShot(35, 70))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(35)
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun completeAndShowResult() {
        if (lines.size != 6) return
        val snapshot = lines.toList()
        val analysis = DivinationEngine.analyze(snapshot)
        history.add(
            0,
            ReadingRecord(
                timestamp = System.currentTimeMillis(),
                originalHex = analysis.originalNo,
                changedHex = analysis.changedNo,
                lines = snapshot,
                question = currentQuestion
            )
        )
        DivinationEngine.saveHistory(this, history)
        renderResultScreen(snapshot, currentQuestion)
    }

    private fun renderResultScreen(targetLines: List<Int>, question: String) = setScrollContent { body ->
        val a = DivinationEngine.analyze(targetLines)

        body.addView(ui.text("卦象解读", 24f, Palette.gold, true))
        val sub = if (question.isNotEmpty()) "所问：$question" else "六爻已成 · 以下为传统文化参考"
        body.addView(ui.text(sub, 13f, Palette.muted).apply {
            setPadding(0, ui.dp(6), 0, ui.dp(18))
        })

        // 本卦卡片
        val mainCard = ui.card()
        mainCard.addView(ui.text("本卦 · 第 ${a.originalNo} 卦 · ${DivinationEngine.trigramDesc(a.originalUpper, a.originalLower)}", 13f, Palette.muted))
        mainCard.addView(ui.text(HexagramData.hexNames[a.originalNo], 25f, Palette.gold, true).apply {
            setPadding(0, ui.dp(6), 0, ui.dp(8))
        })
        mainCard.addView(ui.hexDrawing(targetLines, highlightMoving = true))
        mainCard.addView(ui.text(HexagramData.hexMeanings[a.originalNo], 15f, Palette.cream).apply {
            setPadding(0, ui.dp(12), 0, 0)
        })
        mainCard.addView(ui.text("白话解读", 15f, Palette.gold, true).apply {
            setPadding(0, ui.dp(16), 0, ui.dp(6))
        })
        mainCard.addView(ui.text(ModernInterpretation.explanation(a.originalNo), 14f, Palette.cream).apply {
            setLineSpacing(ui.dp(3).toFloat(), 1f)
        })
        body.addView(mainCard, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = ui.dp(14) })

        // 动爻分析与变化轨迹
        val movingCard = ui.card()
        movingCard.addView(ui.text("动爻分析（共 ${a.movingPositions.size} 爻动）", 17f, Palette.gold, true))
        if (a.movingPositions.isNotEmpty()) {
            val trace = a.movingPositions.joinToString("\n") { pos ->
                val idx = pos - 1
                val from = targetLines[idx]
                val to = a.changedLines[idx]
                "· ${HexagramData.yaoLabels[idx]}：${DivinationEngine.shortYaoState(from)}($from) → ${DivinationEngine.shortYaoState(to)}($to)"
            }
            movingCard.addView(ui.text(trace, 14f, Palette.gold).apply {
                setPadding(0, ui.dp(8), 0, ui.dp(6))
            })
        }
        movingCard.addView(ui.text(DivinationEngine.movingRuleHint(a.movingPositions.size), 14f, Palette.cream).apply {
            setPadding(0, ui.dp(4), 0, 0)
        })
        body.addView(movingCard, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = ui.dp(14) })

        // 变卦卡片
        val changeCard = ui.card()
        changeCard.addView(ui.text("变卦 · 第 ${a.changedNo} 卦 · ${DivinationEngine.trigramDesc(a.changedUpper, a.changedLower)}", 13f, Palette.muted))
        changeCard.addView(ui.text(HexagramData.hexNames[a.changedNo], 22f, Palette.gold, true).apply {
            setPadding(0, ui.dp(6), 0, ui.dp(8))
        })
        changeCard.addView(ui.hexDrawing(a.changedLines, highlightMoving = false))
        changeCard.addView(ui.text(HexagramData.hexMeanings[a.changedNo], 14f, Palette.cream).apply {
            setPadding(0, ui.dp(10), 0, 0)
        })
        changeCard.addView(ui.text("白话解读", 15f, Palette.gold, true).apply {
            setPadding(0, ui.dp(16), 0, ui.dp(6))
        })
        changeCard.addView(ui.text(ModernInterpretation.explanation(a.changedNo), 14f, Palette.cream).apply {
            setLineSpacing(ui.dp(3).toFloat(), 1f)
        })
        body.addView(changeCard, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = ui.dp(14) })

        body.addView(
            ui.button("再起一卦", primary = true) { startReading() },
            LinearLayout.LayoutParams(-1, ui.dp(52)).apply { bottomMargin = ui.dp(10) }
        )
        body.addView(
            ui.button("返回首页") { buildHome() },
            LinearLayout.LayoutParams(-1, ui.dp(48))
        )
    }

    private fun showRules() {
        AlertDialog.Builder(this)
            .setTitle("三枚铜钱法")
            .setMessage(
                "每次同时投掷三枚铜钱，连续六次。传统记数：正面记 3，反面记 2。\n\n" +
                    "三正为 9：老阳，阳爻发动；两正一反为 8：少阴，阴爻静；" +
                    "一正两反为 7：少阳，阳爻静；三反为 6：老阴，阴爻发动。\n\n" +
                    "第一次所得为初爻，画在最下方；第六次为上爻，画在最上方。老阴变阳、老阳变阴，形成变卦。"
            )
            .setPositiveButton("明白", null)
            .show()
    }

    private fun showHistory() {
        if (history.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle("起卦记录")
                .setMessage("还没有保存的起卦记录。")
                .setPositiveButton("知道了", null)
                .show()
            return
        }

        val formatter = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())
        val items = history.map { record ->
            val origName = HexagramData.hexNames.getOrElse(record.originalHex) { "未知卦" }
            val chgName = HexagramData.hexNames.getOrElse(record.changedHex) { "未知卦" }
            val timeStr = formatter.format(Date(record.timestamp))
            val qPrefix = if (record.question.isNotEmpty()) "「${record.question}」 " else ""
            "$qPrefix$origName → $chgName · $timeStr"
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("起卦记录（点击查看）")
            .setItems(items) { _, which ->
                val selected = history.getOrNull(which) ?: return@setItems
                AlertDialog.Builder(this)
                    .setTitle(HexagramData.hexNames.getOrElse(selected.originalHex) { "卦象" })
                    .setMessage(if (selected.question.isNotEmpty()) "所问：${selected.question}" else "请选择操作")
                    .setPositiveButton("查看解读") { _, _ ->
                        lines.clear()
                        lines.addAll(selected.lines)
                        currentQuestion = selected.question
                        renderResultScreen(selected.lines, selected.question)
                    }
                    .setNegativeButton("删除此条") { _, _ ->
                        history.removeAt(which)
                        DivinationEngine.saveHistory(this, history)
                        Toast.makeText(this, "已删除", Toast.LENGTH_SHORT).show()
                        showHistory()
                    }
                    .setNeutralButton("取消", null)
                    .show()
            }
            .setNeutralButton("清空全部") { _, _ ->
                AlertDialog.Builder(this)
                    .setTitle("确认清空")
                    .setMessage("将删除全部 ${history.size} 条起卦记录，不可恢复。")
                    .setPositiveButton("清空") { _, _ ->
                        history.clear()
                        DivinationEngine.saveHistory(this, history)
                        Toast.makeText(this, "已清空记录", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("取消", null)
                    .show()
            }
            .setPositiveButton("关闭", null)
            .show()
    }
}
