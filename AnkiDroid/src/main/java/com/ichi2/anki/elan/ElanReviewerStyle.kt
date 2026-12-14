// SPDX-License-Identifier: GPL-3.0-or-later
// "Élan" personal redesign: styling of the study screen buttons.

package com.ichi2.anki.elan

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.content.res.ColorStateList
import android.view.View
import android.view.ViewGroup
import com.ichi2.anki.R
import com.ichi2.anki.reviewer.EaseButton

object ElanReviewerStyle {
    private fun Context.px(dp: Int): Int = (dp * resources.displayMetrics.density).toInt()

    private fun rounded(
        context: Context,
        fill: Int,
        strokeColor: Int? = null,
        radiusDp: Int = 20,
    ): Drawable {
        val shape =
            GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = context.px(radiusDp).toFloat()
                setColor(fill)
                if (strokeColor != null) setStroke(context.px(2), strokeColor)
            }
        val mask =
            GradientDrawable().apply {
                cornerRadius = context.px(radiusDp).toFloat()
                setColor(Color.WHITE)
            }
        return RippleDrawable(ColorStateList.valueOf(Color.argb(40, 0, 0, 0)), shape, mask)
    }

    /** Again / Hard / Good / Easy: 4 equal buttons in a 2×2 grid */
    fun styleAnswerButtons(
        context: Context,
        again: EaseButton,
        hard: EaseButton,
        good: EaseButton,
        easy: EaseButton,
    ) {
        val height = context.px(60)
        val margin = context.px(5)
        val red = Color.parseColor("#B91C1C")
        again.applyElanStyle(
            rounded(context, Color.WHITE, red, radiusDp = 18),
            red,
            context.getString(R.string.elan_not_known),
            height,
            margin,
        )
        hard.applyElanStyle(
            rounded(context, Color.parseColor("#FFEDD5"), radiusDp = 18),
            Color.parseColor("#9A3412"),
            context.getString(R.string.elan_hard),
            height,
            margin,
        )
        good.applyElanStyle(
            rounded(context, ElanColors.ORANGE, radiusDp = 18),
            Color.WHITE,
            context.getString(R.string.elan_known),
            height,
            margin,
        )
        easy.applyElanStyle(
            rounded(context, Color.parseColor("#15803D"), radiusDp = 18),
            Color.WHITE,
            context.getString(R.string.elan_too_easy),
            height,
            margin,
        )
    }

    fun styleShowAnswer(view: View) {
        val context = view.context
        view.background = rounded(context, ElanColors.INK)
        val params = view.layoutParams
        params.height = context.px(56)
        if (params is ViewGroup.MarginLayoutParams) {
            val m = context.px(12)
            params.setMargins(m, context.px(8), m, context.px(10))
        }
        view.layoutParams = params
    }
}
