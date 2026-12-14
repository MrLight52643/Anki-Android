// SPDX-License-Identifier: GPL-3.0-or-later
// "Élan" personal redesign: statistics shown on the home screen header.

package com.ichi2.anki.elan

import android.content.Context
import androidx.core.content.edit
import com.ichi2.anki.libanki.Collection
import java.util.Calendar

/**
 * @param days review counts per day, index 0 = today, index 1 = yesterday...
 */
class ElanStats(
    val days: IntArray,
    val streak: Int,
    val todayReviews: Int,
    /** 0 = Monday ... 6 = Sunday */
    val todayDow: Int,
) {
    val today: Int get() = todayReviews

    /** Review counts for the heatmap, oldest first, today last. */
    fun heatmap(): IntArray = IntArray(HEATMAP_DAYS) { i -> days[HEATMAP_DAYS - 1 - i] }

    fun heatmapTotal(): Int = (0 until HEATMAP_DAYS).sumOf { days[it] }

    /** For each day of the current week (Monday first): did the user review that day? */
    fun weekDone(): BooleanArray =
        BooleanArray(7) { i ->
            val offset = todayDow - i
            offset >= 0 && days[offset] > 0
        }

    companion object {
        const val HEATMAP_DAYS = 35
        private const val LOOKBACK_DAYS = 400
        private const val SECONDS_PER_DAY = 86_400L

        fun compute(col: Collection): ElanStats {
            val cutoff = col.sched.dayCutoff
            val since = (cutoff - LOOKBACK_DAYS * SECONDS_PER_DAY) * 1000
            val counts = IntArray(LOOKBACK_DAYS)
            col.db
                .query(
                    "select (? - id / 1000 - 1) / 86400 as d, count() from revlog " +
                        "where id > ? and ease > 0 group by d",
                    cutoff,
                    since,
                ).use { cursor ->
                    while (cursor.moveToNext()) {
                        val day = cursor.getInt(0)
                        if (day in 0 until LOOKBACK_DAYS) counts[day] = cursor.getInt(1)
                    }
                }
            var streak = 0
            var i = if (counts[0] > 0) 0 else 1
            while (i < LOOKBACK_DAYS && counts[i] > 0) {
                streak++
                i++
            }
            val calendarDow = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) // Sunday = 1
            val todayDow = (calendarDow + 5) % 7
            return ElanStats(counts, streak, counts[0], todayDow)
        }
    }
}

object ElanPrefs {
    private const val FILE = "elan_prefs"
    private const val KEY_GOAL = "daily_goal"
    const val DEFAULT_GOAL = 50

    fun goal(context: Context): Int = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getInt(KEY_GOAL, DEFAULT_GOAL)

    fun setGoal(
        context: Context,
        goal: Int,
    ) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit { putInt(KEY_GOAL, goal.coerceIn(1, 9999)) }
    }
}
