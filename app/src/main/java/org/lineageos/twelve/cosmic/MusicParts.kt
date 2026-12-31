/*
 * SPDX-FileCopyrightText: Cosmic-OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.twelve.cosmic

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Outline
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.widget.LinearLayout
import androidx.core.graphics.Insets
import androidx.core.view.updateLayoutParams
import app.cosmic.pages.AppLook
import app.cosmic.pages.Dresser
import app.cosmic.pages.GlobeView

/** What the pages of Music are made of. */
object MusicParts {
    /** The corners of a cover in a list, in dp. */
    const val COVER = 22f

    /** Cuts [view] to corners of [corner] dp. */
    fun round(view: View, corner: Float) {
        view.clipToOutline = true
        view.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) =
                outline.setRoundRect(0, 0, view.width, view.height, corner * view.resources.displayMetrics.density)
        }
    }

    /** [ink], and a quieter one for what can't be used. */
    fun shades(ink: Int) = ColorStateList(arrayOf(intArrayOf(-android.R.attr.state_enabled), intArrayOf()), intArrayOf(AppLook.faded(ink, 0.4f), ink))

    /** Lets [view] float [apart] dp above the bar of the system and beside the edges of the screen. */
    fun float(view: View, insets: Insets, apart: Int) {
        val density = view.resources.displayMetrics.density
        val side = (12 * density).toInt()
        view.updateLayoutParams<ViewGroup.MarginLayoutParams> {
            leftMargin = insets.left + side
            rightMargin = insets.right + side
            bottomMargin = insets.bottom + (apart * density).toInt()
        }
    }

    /** What stands behind the tab that is chosen. It gets its colour from the tabs. */
    fun pill(view: View) = GradientDrawable().apply {
        cornerRadius = 24 * view.resources.displayMetrics.density
        setColor(Color.WHITE)
    }

    /** The planet of the theme, for a page without anything on it. */
    fun planet(room: ViewGroup, dresser: Dresser): View {
        val view = GlobeView(room.context)
        val density = room.resources.displayMetrics.density
        dresser.wear(view) {
            view.globe = dresser.theme.world.globe
            view.pace = dresser.theme.motion.pace
            view.invalidate()
        }
        view.layoutParams = LinearLayout.LayoutParams((170 * density).toInt(), (170 * density).toInt()).apply { gravity = Gravity.CENTER_HORIZONTAL }
        return view
    }
}
