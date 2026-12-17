package com.zhouyicoin.app

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

object Palette {
    val bg = Color.rgb(21, 19, 15)
    val panel = Color.rgb(37, 32, 24)
    val heroBg = Color.rgb(31, 27, 20)
    val heroBorder = Color.rgb(105, 82, 48)
    val gold = Color.rgb(205, 169, 105)
    val cream = Color.rgb(239, 226, 200)
    val muted = Color.rgb(169, 154, 128)
    val danger = Color.rgb(190, 96, 80)
}

class UiFactory(private val context: Context) {

    fun dp(value: Int): Int = (value * context.resources.displayMetrics.density).toInt()

    fun shape(color: Int, radiusDp: Int = 18, strokeColor: Int = 0): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radiusDp).toFloat()
            if (strokeColor != 0) setStroke(dp(1), strokeColor)
        }

    fun text(
        value: String,
        sizeSp: Float,
        color: Int = Palette.cream,
        bold: Boolean = false
    ): TextView = TextView(context).apply {
        text = value
        textSize = sizeSp
        setTextColor(color)
        if (bold) setTypeface(typeface, Typeface.BOLD)
        gravity = Gravity.CENTER_VERTICAL
        includeFontPadding = false
    }

    fun button(
        label: String,
        primary: Boolean = false,
        borderColor: Int = Palette.gold,
        textColor: Int = if (primary) Palette.bg else Palette.gold,
        action: () -> Unit
    ): Button = Button(context).apply {
        text = label
        textSize = 14f
        isAllCaps = false
        setTextColor(textColor)
        background = shape(
            color = if (primary) Palette.gold else Palette.panel,
            radiusDp = 14,
            strokeColor = if (primary) 0 else borderColor
        )
        setPadding(dp(14), dp(8), dp(14), dp(8))
        setOnClickListener { action() }
    }

    fun input(hintText: String, initialValue: String = ""): EditText = EditText(context).apply {
        hint = hintText
        setText(initialValue)
        setTextColor(Palette.cream)
        setHintTextColor(Palette.muted)
        textSize = 14f
        background = shape(Palette.heroBg, 12, Palette.heroBorder)
        setPadding(dp(14), dp(12), dp(14), dp(12))
        isSingleLine = true
    }

    fun card(
        bgColor: Int = Palette.panel,
        radiusDp: Int = 18,
        strokeColor: Int = 0
    ): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(16), dp(18), dp(16))
        background = shape(bgColor, radiusDp, strokeColor)
    }

    fun coinBadge(label: String): TextView = TextView(context).apply {
        text = label
        textSize = 16f
        setTypeface(typeface, Typeface.BOLD)
        setTextColor(Palette.gold)
        gravity = Gravity.CENTER
        background = shape(Palette.heroBg, 28, Palette.gold)
    }

    fun lineView(value: Int, width: Int): View {
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val thick = dp(7)
        val isBroken = value == 8 || value == 6
        if (isBroken) {
            val halfWidth = width / 2 - dp(5)
            row.addView(View(context).apply { background = shape(Palette.gold, 3) }, LinearLayout.LayoutParams(halfWidth, thick))
            row.addView(View(context), LinearLayout.LayoutParams(dp(10), thick))
            row.addView(View(context).apply { background = shape(Palette.gold, 3) }, LinearLayout.LayoutParams(halfWidth, thick))
        } else {
            row.addView(View(context).apply { background = shape(Palette.gold, 3) }, LinearLayout.LayoutParams(width, thick))
        }
        return row
    }

    fun hexDrawing(values: List<Int>, highlightMoving: Boolean = true): LinearLayout {
        val box = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
        }
        for (i in 5 downTo 0) {
            val value = values[i]
            val isMoving = value == 6 || value == 9
            val row = LinearLayout(context).apply {
                gravity = Gravity.CENTER
                setPadding(0, dp(4), 0, dp(4))
            }
            row.addView(text(HexagramData.yaoLabels[i], 11f, Palette.muted), LinearLayout.LayoutParams(dp(48), dp(22)))
            row.addView(lineView(value, dp(150)))
            row.addView(
                text(if (highlightMoving && isMoving) "动" else "", 11f, Palette.gold).apply {
                    gravity = Gravity.CENTER
                },
                LinearLayout.LayoutParams(dp(28), dp(22))
            )
            box.addView(row)
        }
        return box
    }
}
