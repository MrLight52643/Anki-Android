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

    /** Again / Hard / Good / Easy */
    fun styleAnswerButtons(
        context: Context,
        again: EaseButton,
        hard: EaseButton,
        good: EaseButton,
        easy: EaseButton,
    ) {
        val big = context.px(64)
        val small = context.px(44)
        val margin = context.px(5)
        again.applyElanStyle(
            rounded(context, Color.WHITE, ElanColors.INK),
            ElanColors.INK,
            context.getString(R.string.elan_not_known),
            big,
            margin,
        )
        good.applyElanStyle(
            rounded(context, ElanColors.ORANGE),
            Color.WHITE,
            context.getString(R.string.elan_known),
            big,
            margin,
        )
        hard.applyElanStyle(
            rounded(context, Color.TRANSPARENT, radiusDp = 12),
            ElanColors.GREY,
            context.getString(R.string.elan_hard),
            small,
            margin,
        )
        easy.applyElanStyle(
            rounded(context, Color.TRANSPARENT, radiusDp = 12),
            ElanColors.GREY,
            context.getString(R.string.elan_too_easy),
            small,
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
