// SPDX-License-Identifier: GPL-3.0-or-later
// "Élan" personal redesign: small custom views for the home screen header.

package com.ichi2.anki.elan

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import kotlin.math.max
import kotlin.math.min

object ElanColors {
    val ORANGE = Color.parseColor("#C2410C")
    val ORANGE_DARK = Color.parseColor("#B23F00")
    val ORANGE_SOFT = Color.parseColor("#FFF1E6")
    val INK = Color.parseColor("#1C1917")
    val BROWN = Color.parseColor("#6B4E3D")
    val GREY = Color.parseColor("#57534E")
    val LINE = Color.parseColor("#F0E6DE")
    val HEAT = intArrayOf(
        Color.parseColor("#F5F0EB"),
        Color.parseColor("#FFD9BF"),
        Color.parseColor("#FDA872"),
        Color.parseColor("#F97316"),
        Color.parseColor("#B23F00"),
    )
}

private fun View.dp(value: Float): Float = value * resources.displayMetrics.density

private fun View.sp(value: Float): Float = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.displayMetrics)

/** Daily goal progress ring with the count in the middle. */
class GoalRingView
    @JvmOverloads
    constructor(
        context: Context,
        attrs: AttributeSet? = null,
    ) : View(context, attrs) {
        private var done = 0
        private var goal = ElanPrefs.DEFAULT_GOAL
        private val oval = RectF()
        private val track =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = Color.parseColor("#FFD9BF")
            }
        private val progress =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                color = ElanColors.ORANGE_DARK
            }
        private val valuePaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = ElanColors.INK
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
        private val labelPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = ElanColors.BROWN
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

        fun set(
            done: Int,
            goal: Int,
        ) {
            this.done = done
            this.goal = max(1, goal)
            contentDescription = "$done sur $goal"
            invalidate()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val stroke = dp(9f)
            track.strokeWidth = stroke
            progress.strokeWidth = stroke
            val size = min(width, height).toFloat()
            val left = (width - size) / 2f + stroke / 2f
            val top = (height - size) / 2f + stroke / 2f
            oval.set(left, top, left + size - stroke, top + size - stroke)
            canvas.drawArc(oval, 0f, 360f, false, track)
            val fraction = min(1f, done.toFloat() / goal)
            if (fraction > 0f) canvas.drawArc(oval, -90f, 360f * fraction, false, progress)
            valuePaint.textSize = sp(20f)
            labelPaint.textSize = sp(11f)
            val cx = width / 2f
            val cy = height / 2f
            canvas.drawText(done.toString(), cx, cy + sp(4f), valuePaint)
            canvas.drawText("sur $goal", cx, cy + sp(18f), labelPaint)
        }
    }

/** 5-week review heatmap, 7 columns, oldest first, today in the last cell. */
class HeatmapView
    @JvmOverloads
    constructor(
        context: Context,
        attrs: AttributeSet? = null,
    ) : View(context, attrs) {
        private var data = IntArray(ElanStats.HEATMAP_DAYS)
        private var goal = ElanPrefs.DEFAULT_GOAL
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val rect = RectF()
        private val rows get() = (data.size + 6) / 7

        fun set(
            data: IntArray,
            goal: Int,
        ) {
            this.data = data
            this.goal = max(1, goal)
            requestLayout()
            invalidate()
        }

        override fun onMeasure(
            widthMeasureSpec: Int,
            heightMeasureSpec: Int,
        ) {
            val width = MeasureSpec.getSize(widthMeasureSpec)
            val height = (rows * dp(12f) + (rows - 1) * dp(5f)).toInt()
            setMeasuredDimension(width, height)
        }

        private fun level(count: Int): Int =
            when {
                count <= 0 -> 0
                count < goal / 4f -> 1
                count < goal / 2f -> 2
                count < goal -> 3
                else -> 4
            }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val gap = dp(5f)
            val cellW = (width - 6 * gap) / 7f
            val cellH = dp(12f)
            val radius = dp(3.5f)
            data.forEachIndexed { index, count ->
                val col = index % 7
                val row = index / 7
                val x = col * (cellW + gap)
                val y = row * (cellH + gap)
                rect.set(x, y, x + cellW, y + cellH)
                paint.color = ElanColors.HEAT[level(count)]
                canvas.drawRoundRect(rect, radius, radius, paint)
            }
        }
    }

/** Monday→Sunday dots on the streak card. */
class WeekDotsView
    @JvmOverloads
    constructor(
        context: Context,
        attrs: AttributeSet? = null,
    ) : View(context, attrs) {
        private val letters = arrayOf("L", "M", "M", "J", "V", "S", "D")
        private var done = BooleanArray(7)
        private var todayIndex = 0
        private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        private val ring =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = Color.WHITE
            }
        private val text =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

        fun set(
            done: BooleanArray,
            todayIndex: Int,
        ) {
            this.done = done
            this.todayIndex = todayIndex
            invalidate()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val diameter = min(height.toFloat(), (width - 6 * dp(3f)) / 7f)
            val gap = (width - 7 * diameter) / 6f
            val r = diameter / 2f
            text.textSize = diameter * 0.55f
            ring.strokeWidth = dp(1.5f)
            for (i in 0 until 7) {
                val cx = r + i * (diameter + gap)
                val cy = height / 2f
                val isDone = done[i]
                fill.color =
                    when {
                        isDone -> Color.WHITE
                        i > todayIndex -> Color.argb(40, 255, 255, 255)
                        else -> Color.argb(72, 255, 255, 255)
                    }
                canvas.drawCircle(cx, cy, r, fill)
                if (i == todayIndex && !isDone) canvas.drawCircle(cx, cy, r - ring.strokeWidth / 2f, ring)
                text.color = if (isDone) ElanColors.ORANGE_DARK else Color.WHITE
                canvas.drawText(letters[i], cx, cy + text.textSize * 0.36f, text)
            }
        }
    }
