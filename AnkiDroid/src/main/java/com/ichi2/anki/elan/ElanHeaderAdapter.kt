// SPDX-License-Identifier: GPL-3.0-or-later
// "Élan" personal redesign: home screen header shown above the deck list.

package com.ichi2.anki.elan

import android.content.Context
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.ichi2.anki.R

class ElanHeaderAdapter(
    private val onResume: () -> Unit,
    private val onGoalChanged: () -> Unit,
) : RecyclerView.Adapter<ElanHeaderAdapter.Holder>() {
    private var stats: ElanStats? = null

    class Holder(
        view: View,
    ) : RecyclerView.ViewHolder(view)

    fun update(stats: ElanStats) {
        this.stats = stats
        notifyItemChanged(0)
    }

    override fun getItemCount(): Int = 1

    override fun getItemViewType(position: Int): Int = R.layout.item_elan_header

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): Holder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_elan_header, parent, false)
        view.findViewById<View>(R.id.elan_resume).setOnClickListener { onResume() }
        view.findViewById<View>(R.id.elan_goal_card).setOnClickListener { showGoalDialog(parent.context) }
        return Holder(view)
    }

    override fun onBindViewHolder(
        holder: Holder,
        position: Int,
    ) {
        val view = holder.itemView
        val context = view.context
        val goal = ElanPrefs.goal(context)
        val s = stats
        val streak = s?.streak ?: 0
        val today = s?.today ?: 0
        view.findViewById<TextView>(R.id.elan_streak_value).text = streak.toString()
        view.findViewById<TextView>(R.id.elan_streak_label).setText(
            if (streak == 1) R.string.elan_streak_day else R.string.elan_streak_days,
        )
        view.findViewById<WeekDotsView>(R.id.elan_week).set(s?.weekDone() ?: BooleanArray(7), s?.todayDow ?: 0)
        view.findViewById<GoalRingView>(R.id.elan_goal_ring).set(today, goal)
        view.findViewById<HeatmapView>(R.id.elan_heatmap).set(s?.heatmap() ?: IntArray(ElanStats.HEATMAP_DAYS), goal)
        view.findViewById<TextView>(R.id.elan_total).text =
            context.getString(R.string.elan_reviews_total, s?.heatmapTotal() ?: 0)
        view.findViewById<TextView>(R.id.elan_resume_subtitle).text =
            if (today >= goal) {
                context.getString(R.string.elan_goal_reached)
            } else {
                context.getString(R.string.elan_goal_remaining, goal - today)
            }
    }

    private fun showGoalDialog(context: Context) {
        val padding = (20 * context.resources.displayMetrics.density).toInt()
        val input =
            EditText(context).apply {
                inputType = InputType.TYPE_CLASS_NUMBER
                setText(ElanPrefs.goal(context).toString())
                hint = context.getString(R.string.elan_goal_dialog_hint)
                setSelection(text.length)
            }
        val container =
            FrameLayout(context).apply {
                setPadding(padding, padding / 2, padding, 0)
                addView(input)
            }
        AlertDialog
            .Builder(context)
            .setTitle(R.string.elan_goal_dialog_title)
            .setView(container)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                input.text.toString().toIntOrNull()?.let {
                    ElanPrefs.setGoal(context, it)
                    notifyItemChanged(0)
                    onGoalChanged()
                }
            }.setNegativeButton(android.R.string.cancel, null)
            .show()
    }
}
