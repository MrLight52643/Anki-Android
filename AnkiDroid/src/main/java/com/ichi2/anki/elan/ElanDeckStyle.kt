// SPDX-License-Identifier: GPL-3.0-or-later
// "Élan" personal redesign: deck list rows as rounded cards.

package com.ichi2.anki.elan

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

object ElanDeckStyle {
    private val NEW_BG = Color.parseColor("#E8EEFD")
    private val NEW_FG = Color.parseColor("#1D4ED8")
    private val LRN_BG = Color.parseColor("#FFF1E6")
    private val LRN_FG = Color.parseColor("#C2410C")
    private val REV_BG = Color.parseColor("#E9F5EE")
    private val REV_FG = Color.parseColor("#15803D")

    private fun Context.px(dp: Int): Int = (dp * resources.displayMetrics.density).toInt()

    /** Margins around each deck card. */
    fun prepareRow(row: View) {
        val context = row.context
        val params =
            (row.layoutParams as? RecyclerView.LayoutParams)
                ?: RecyclerView.LayoutParams(RecyclerView.LayoutParams.MATCH_PARENT, RecyclerView.LayoutParams.WRAP_CONTENT)
        params.setMargins(context.px(16), context.px(5), context.px(16), context.px(5))
        row.layoutParams = params
        row.minimumHeight = context.px(68)
    }

    fun card(
        context: Context,
        selected: Boolean,
    ): Drawable {
        val radius = context.px(18).toFloat()
        val shape =
            GradientDrawable().apply {
                cornerRadius = radius
                if (selected) {
                    setColor(ElanColors.ORANGE_SOFT)
                    setStroke(context.px(2), ElanColors.ORANGE)
                } else {
                    setColor(Color.WHITE)
                    setStroke(context.px(1), ElanColors.LINE)
                }
            }
        val mask =
            GradientDrawable().apply {
                cornerRadius = radius
                setColor(Color.WHITE)
            }
        return RippleDrawable(ColorStateList.valueOf(Color.argb(30, 194, 65, 12)), shape, mask)
    }

    private fun pill(
        view: TextView,
        count: Int,
        bg: Int,
        fg: Int,
        zeroColor: Int,
    ) {
        val context = view.context
        val h = context.px(7)
        val v = context.px(3)
        view.setPadding(h, v, h, v)
        (view.layoutParams as? LinearLayout.LayoutParams)?.let {
            it.marginStart = context.px(4)
            it.marginEnd = 0
            view.layoutParams = it
        }
        view.textSize = 13f
        if (count == 0) {
            view.background = null
            view.setTextColor(zeroColor)
        } else {
            view.background =
                GradientDrawable().apply {
                    cornerRadius = context.px(8).toFloat()
                    setColor(bg)
                }
            view.setTextColor(fg)
        }
    }

    fun styleCounts(
        newView: TextView,
        learnView: TextView,
        reviewView: TextView,
        newCount: Int,
        learnCount: Int,
        reviewCount: Int,
        zeroColor: Int,
    ) {
        pill(newView, newCount, NEW_BG, NEW_FG, zeroColor)
        pill(learnView, learnCount, LRN_BG, LRN_FG, zeroColor)
        pill(reviewView, reviewCount, REV_BG, REV_FG, zeroColor)
    }

    fun styleDueChip(
        chip: TextView,
        total: Int,
    ) {
        val context = chip.context
        val done = total == 0
        chip.text = if (done) "À jour" else "$total à faire"
        chip.setTextColor(if (done) Color.parseColor("#1D6B3F") else Color.parseColor("#8A3100"))
        chip.background =
            GradientDrawable().apply {
                cornerRadius = context.px(6).toFloat()
                setColor(if (done) REV_BG else LRN_BG)
            }
    }
}
