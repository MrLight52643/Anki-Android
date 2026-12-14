// SPDX-License-Identifier: GPL-3.0-or-later
// "Élan" personal redesign: icons in the home screen overflow menu.

package com.ichi2.anki.elan

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.view.Menu
import androidx.appcompat.view.menu.MenuBuilder
import androidx.core.content.ContextCompat
import androidx.core.view.MenuItemCompat
import com.ichi2.anki.R

object ElanMenu {
    @SuppressLint("RestrictedApi")
    fun decorateDeckPickerMenu(
        context: Context,
        menu: Menu,
    ) {
        (menu as? MenuBuilder)?.setOptionalIconsVisible(true)
        val icons =
            mapOf(
                R.id.action_undo to R.drawable.ic_undo_2,
                R.id.checks to R.drawable.ic_build_black_24,
                R.id.action_create_backup to R.drawable.ic_baseline_backup_24,
                R.id.action_restore_backup to R.drawable.ic_restore_variant,
                R.id.action_model_browser_open to R.drawable.ic_notes,
                R.id.action_import to R.drawable.ic_file_download_white,
                R.id.action_export_collection to R.drawable.ic_export_file,
            )
        val tint = ColorStateList.valueOf(ElanColors.GREY)
        for ((id, icon) in icons) {
            val item = menu.findItem(id) ?: continue
            item.icon = ContextCompat.getDrawable(context, icon)?.mutate()
            MenuItemCompat.setIconTintList(item, tint)
        }
    }
}
