/*
 * SPDX-FileCopyrightText: Cosmic-OS
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.twelve.cosmic

import android.app.Activity
import android.app.Application
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.Toolbar
import androidx.compose.ui.unit.dp
import androidx.core.view.children
import androidx.core.view.descendants
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.preference.PreferenceFragmentCompat
import androidx.recyclerview.widget.RecyclerView
import app.cosmic.glass.GlassKind
import app.cosmic.pages.AppLook
import app.cosmic.pages.CosmicPages
import app.cosmic.pages.Dresser
import app.cosmic.pages.PageBook
import app.cosmic.pages.PageLook
import app.cosmic.pages.RowCards
import app.cosmic.pages.Rows
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.appbar.CollapsingToolbarLayout
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.floatingtoolbar.FloatingToolbarLayout
import com.google.android.material.navigationrail.NavigationRailView
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.search.SearchView
import com.google.android.material.slider.Slider
import com.google.android.material.tabs.TabLayout
import org.lineageos.twelve.MainActivity
import org.lineageos.twelve.R
import org.lineageos.twelve.fragments.ActivityFragment
import org.lineageos.twelve.fragments.AlbumsFragment
import org.lineageos.twelve.fragments.LyricsFragment
import org.lineageos.twelve.fragments.ManageProviderFragment
import org.lineageos.twelve.fragments.NowPlayingFragment
import org.lineageos.twelve.ui.views.ActivityTabView
import org.lineageos.twelve.ui.views.BaseMediaItemView
import org.lineageos.twelve.ui.views.ListItem
import org.lineageos.twelve.ui.views.SortingChip

/** Music in the theme of the phone: covers stand on the sky, songs on glass, and what plays has a pane of its own. */
object MusicLook : PageBook {
    fun install(app: Application) = CosmicPages.install(app, this)

    override fun dress(activity: Activity, fragment: Fragment?, view: View, dresser: Dresser): Boolean {
        if (activity !is MainActivity) return false
        if (fragment == null) {
            bar(activity.findViewById(R.id.nowPlayingBar), dresser)
            return true
        }
        if (fragment is PreferenceFragmentCompat || view !is ViewGroup) return false
        view.background = null
        dresser.head(view)
        view.descendants.toList().forEach {
            part(it, dresser)
            if (it is RecyclerView) {
                val isCovers = fragment is ActivityFragment || fragment is AlbumsFragment || fragment is LyricsFragment || it.id != R.id.recyclerView && it.id != R.id.searchRecyclerView
                list(it, dresser, isSongs = !isCovers)
                if (fragment is ActivityFragment) it.room(0, 10, 0, 0)
            }
        }
        when (fragment) {
            is NowPlayingFragment -> player(view, dresser)
            is LyricsFragment -> AppLook.sheet(dresser, view.findViewById(R.id.recyclerView))
            is ManageProviderFragment -> form(view, dresser)
        }
        return true
    }

    /** What is the same wherever it is. */
    private fun part(part: View, dresser: Dresser) {
        when (part) {
            is CollapsingToolbarLayout -> header(part, dresser)
            is SearchView -> search(part, dresser)
            is BottomNavigationView -> tabs(part, dresser)
            is NavigationRailView -> dresser.wear(part) {
                part.background = null
                val inks = AppLook.choices(AppLook.onAccent(dresser), AppLook.ink(dresser))
                part.itemIconTintList = inks
                part.itemTextColor = ColorStateList.valueOf(AppLook.ink(dresser))
                part.itemActiveIndicatorColor = ColorStateList.valueOf(AppLook.accent(dresser))
            }
            is TabLayout -> tabs(part, dresser)
            is SortingChip -> chip(part, dresser)
            is FloatingToolbarLayout -> {
                AppLook.glass(dresser, part, 40f, GlassKind.CARD)
                dresser.wear(part) {
                    part.descendants.filterIsInstance<MaterialButton>().forEach {
                        it.backgroundTintList = ColorStateList.valueOf(Color.TRANSPARENT)
                        it.tint(AppLook.cardInk(part))
                    }
                }
            }
            is FloatingActionButton -> dresser.wear(part) {
                part.backgroundTintList = ColorStateList.valueOf(AppLook.accent(dresser))
                part.imageTintList = ColorStateList.valueOf(AppLook.onAccent(dresser))
            }
            is LinearProgressIndicator -> dresser.wear(part) {
                part.setIndicatorColor(AppLook.accent(dresser))
                part.trackColor = Color.TRANSPARENT
            }
        }
        when (part.id) {
            R.id.settingsMaterialButton, R.id.providerMaterialButton, R.id.confirmMaterialButton, R.id.deleteMaterialButton -> key(part as MaterialButton, dresser)
            R.id.playRandomSongsButton -> {
                AppLook.glass(dresser, part, 40f, GlassKind.CHOSEN)
                dresser.wear(part) { (part as MaterialButton).tint(AppLook.onAccent(dresser)) }
            }
            R.id.noElementsLinearLayout, R.id.searchNoElementsLinearLayout -> empty(part as ViewGroup, dresser)
            R.id.noElementsNestedScrollView -> ((part as ViewGroup).getChildAt(0) as? ViewGroup)?.let { empty(it, dresser) }
        }
    }

    // ---- The bars

    private fun MaterialButton.tint(ink: Int) {
        setTextColor(ink)
        iconTint = ColorStateList.valueOf(ink)
    }

    /** A drop of glass with a sign on it. */
    private fun key(button: MaterialButton, dresser: Dresser) {
        button.backgroundTintList = null
        AppLook.glass(dresser, button, 40f, GlassKind.CHIP)
        dresser.wear(button) { button.tint(AppLook.cardInk(button)) }
    }

    /** What is chosen stands in a drop of the accent. */
    private fun tabs(bar: BottomNavigationView, dresser: Dresser) {
        bar.elevation = 0f
        AppLook.glass(dresser, bar, 32f, GlassKind.CARD)
        dresser.wear(bar) {
            bar.itemIconTintList = AppLook.choices(AppLook.onAccent(dresser), AppLook.faded(AppLook.cardInk(bar), 0.74f))
            bar.itemTextColor = AppLook.choices(AppLook.cardInk(bar), AppLook.faded(AppLook.cardInk(bar), 0.74f))
            bar.itemActiveIndicatorColor = ColorStateList.valueOf(AppLook.accent(dresser))
        }
    }

    private fun tabs(tabs: TabLayout, dresser: Dresser) {
        tabs.room(16, 4, 16, 4)
        tabs.clipToOutline = true
        tabs.setSelectedTabIndicatorGravity(TabLayout.INDICATOR_GRAVITY_STRETCH)
        tabs.setSelectedTabIndicator(MusicParts.pill(tabs))
        tabs.isTabIndicatorFullWidth = true
        AppLook.glass(dresser, tabs, 24f, GlassKind.CHIP)
        dresser.wear(tabs) {
            tabs.setSelectedTabIndicatorColor(AppLook.accent(dresser))
            tabs.setTabTextColors(AppLook.cardInk(tabs), AppLook.onAccent(dresser))
        }
    }

    private fun chip(chip: SortingChip, dresser: Dresser) = dresser.wear(chip) {
        val ink = AppLook.cardInk(chip)
        chip.setInk(ink)
        chip.setPane(AppLook.pane(dresser, chip, 16f))
    }

    /** What plays, and how far it is. */
    private fun bar(bar: View, dresser: Dresser) {
        AppLook.glass(dresser, bar, 32f, GlassKind.CARD)
        dresser.wear(bar) {
            val ink = AppLook.cardInk(bar)
            bar.findViewById<TextView>(R.id.titleTextView).setTextColor(ink)
            bar.findViewById<TextView>(R.id.artistNameTextView).setTextColor(AppLook.faded(ink, 0.68f))
            bar.findViewById<MaterialButton>(R.id.playPauseMaterialButton).iconTint = ColorStateList.valueOf(ink)
        }
    }

    private fun search(search: SearchView, dresser: Dresser) = dresser.wear(search) {
        val ink = AppLook.ink(dresser)
        // Behind what is found there is only the sky, out of focus.
        search.findViewById<View>(com.google.android.material.R.id.open_search_view_background)?.background = PageLook.glass(search, dresser.sky.backdrop, dresser.theme, 0.dp, GlassKind.SHEET)
        search.findViewById<View>(com.google.android.material.R.id.open_search_view_status_bar_spacer)?.setBackgroundColor(Color.TRANSPARENT)
        search.editText.setPaddingRelative(search.px(12), 0, 0, 0)
        search.editText.setTextColor(ink)
        search.editText.setHintTextColor(AppLook.muted(dresser))
    }

    // ---- The page of an album, an artist, a genre or a playlist

    /** The cover stands in a frame of glass, with its name on the sky below. Both are gone by the time the bar has the name. */
    private fun header(bar: CollapsingToolbarLayout, dresser: Dresser) {
        val header = bar.findViewById<ViewGroup>(R.id.cosmicHeader) ?: return
        bar.setExpandedTitleColor(Color.TRANSPARENT)
        dresser.wear(bar) { bar.setExpandedTitleColor(Color.TRANSPARENT) }
        (bar.parent as? AppBarLayout)?.addOnOffsetChangedListener { all, y ->
            val gone = -y / all.totalScrollRange.coerceAtLeast(1).toFloat()
            header.alpha = (1f - gone * 1.5f).coerceIn(0f, 1f)
        }
        frame(header.findViewById(R.id.cosmicCover), dresser)
        labels(header, dresser)
    }

    private fun frame(frame: View, dresser: Dresser) = AppLook.glass(dresser, frame, 34f, GlassKind.CARD)

    private fun labels(header: View, dresser: Dresser) {
        val names = listOf(R.id.albumTitleTextView, R.id.artistNameTextView, R.id.genreNameTextView, R.id.playlistNameTextView).mapNotNull { header.findViewById<TextView>(it) }
        val name = names.firstOrNull() ?: return
        AppLook.title(dresser, name, 30f)
        dresser.wear(header) {
            val muted = ColorStateList.valueOf(AppLook.muted(dresser))
            names.drop(1).forEach {
                it.setTextColor(muted)
                it.compoundDrawableTintList = muted
            }
            listOf(R.id.yearTextView, R.id.tracksInfoTextView).forEach { header.findViewById<TextView>(it)?.setTextColor(muted) }
            header.findViewById<TextView>(R.id.fileTypeTextView)?.setTextColor(AppLook.cardInk(header))
        }
        header.findViewById<MaterialCardView>(R.id.fileTypeMaterialCardView)?.let { bare(it, dresser, 10f, GlassKind.CHIP) }
    }

    /** A card that is one of ours. */
    private fun bare(card: MaterialCardView, dresser: Dresser, corner: Float, kind: GlassKind = GlassKind.CARD) {
        card.setCardBackgroundColor(Color.TRANSPARENT)
        card.strokeWidth = 0
        card.cardElevation = 0f
        AppLook.glass(dresser, card, corner, kind)
    }

    // ---- What plays now

    private fun player(page: View, dresser: Dresser) {
        val bar = page.findViewById<Toolbar>(R.id.toolbar)
        // This page goes down again.
        dresser.wear(bar) { bar.navigationIcon = page.context.getDrawable(R.drawable.ic_keyboard_arrow_down)?.mutate()?.apply { setTint(AppLook.ink(dresser)) } }
        page.findViewById<MaterialCardView>(R.id.albumArtMaterialCardView)?.let {
            val room = it.px(12)
            bare(it, dresser, 38f)
            it.setContentPadding(room, room, room, room)
            it.getChildAt(0)?.let { cover -> MusicParts.round(cover, 27f) }
        }
        page.findViewById<MaterialCardView>(R.id.statsMaterialCardView)?.let {
            bare(it, dresser, 18f, GlassKind.CHIP)
            dresser.wear(it) { inks(it, AppLook.cardInk(it)) }
        }
        page.findViewById<MaterialCardView>(R.id.lyricsMaterialCardView)?.let {
            bare(it, dresser, 28f)
            dresser.wear(it) {
                inks(it, AppLook.cardInk(it))
                listOf(R.id.previousLyricsTextView, R.id.nextLyricsTextView).forEach { id -> it.findViewById<TextView>(id).setTextColor(AppLook.faded(AppLook.cardInk(it), 0.5f)) }
            }
        }
        page.findViewById<MaterialCardView>(R.id.bottomBarMaterialCardView)?.let {
            bare(it, dresser, 30f)
            dresser.wear(it) {
                it.descendants.filterIsInstance<MaterialButton>().forEach { button ->
                    button.backgroundTintList = ColorStateList.valueOf(Color.TRANSPARENT)
                    button.tint(AppLook.cardInk(it))
                }
            }
        }
        page.findViewById<TextView>(R.id.audioTitleTextView)?.let { AppLook.title(dresser, it, 27f) }
        listOf(R.id.previousTrackMaterialButton, R.id.nextTrackMaterialButton).forEach { key(page.findViewById(it), dresser) }
        val play = page.findViewById<MaterialButton>(R.id.playPauseMaterialButton)
        play.backgroundTintList = null
        AppLook.glass(dresser, play, 34f, GlassKind.CHOSEN)
        val slider = page.findViewById<Slider>(R.id.progressSlider)
        dresser.wear(page) {
            val ink = AppLook.ink(dresser)
            play.tint(AppLook.onAccent(dresser))
            listOf(R.id.artistNameTextView, R.id.albumTitleTextView, R.id.currentTimestampTextView, R.id.durationTimestampTextView)
                .forEach { page.findViewById<TextView>(it)?.setTextColor(AppLook.muted(dresser)) }
            listOf(R.id.shuffleMaterialButton, R.id.repeatMaterialButton).forEach { page.findViewById<MaterialButton>(it).iconTint = ColorStateList.valueOf(ink) }
            listOf(R.id.shuffleMarkerImageView, R.id.repeatMarkerImageView).forEach { page.findViewById<ImageView>(it).imageTintList = ColorStateList.valueOf(AppLook.accent(dresser)) }
            slider.thumbTintList = ColorStateList.valueOf(AppLook.accent(dresser))
            slider.trackActiveTintList = ColorStateList.valueOf(AppLook.accent(dresser))
            slider.trackInactiveTintList = ColorStateList.valueOf(AppLook.faded(ink, 0.24f))
        }
    }

    private fun inks(card: ViewGroup, ink: Int) = card.descendants.forEach {
        when (it) {
            is MaterialButton -> it.tint(ink)
            is TextView -> it.setTextColor(ink)
            is ImageView -> it.imageTintList = ColorStateList.valueOf(ink)
        }
    }

    private fun form(page: View, dresser: Dresser) {
        val form = page.findViewById<ViewGroup>(R.id.nestedScrollView).getChildAt(0)
        val room = form.px(16)
        form.setPadding(room, room, room, room)
        AppLook.glass(dresser, form, 28f)
    }

    // ---- Lists

    /** Songs stand on one card, and covers on the sky. */
    private fun list(list: RecyclerView, dresser: Dresser, isSongs: Boolean) {
        // Its songs look like rows of a list, but those of a form don't.
        if (list.id == R.id.argumentsRecyclerView) return
        if (isSongs) RowCards(list, dresser, Songs, side = 12)
        fun look(row: View) {
            when (row) {
                is ListItem -> {
                    row.hasRoundedCorners = true
                    // The number of a song on its album.
                    row.findViewById<TextView>(R.id.trackTextView)?.let {
                        it.setTextColor(AppLook.cardInk(row))
                        (it.parent as? MaterialCardView)?.setCardBackgroundColor(AppLook.faded(AppLook.cardInk(row), 0.12f))
                    }
                }
                is BaseMediaItemView -> cover(row, dresser)
                is ActivityTabView -> {
                    row.findViewById<TextView>(R.id.titleTextView).let {
                        it.typeface = AppLook.typeface(dresser, it)
                        it.textSize = PageLook.fit(dresser.theme, 24f)
                        it.setTextColor(AppLook.ink(dresser))
                    }
                    val covers = row.findViewById<RecyclerView>(R.id.recyclerView)
                    if (covers.getTag(R.id.cosmicCover) == null) {
                        covers.setTag(R.id.cosmicCover, true)
                        list(covers, dresser, isSongs = false)
                    }
                    covers.children.forEach { (it as? BaseMediaItemView)?.let { item -> cover(item, dresser) } }
                }
            }
        }
        list.addOnChildAttachStateChangeListener(object : RecyclerView.OnChildAttachStateChangeListener {
            override fun onChildViewAttachedToWindow(row: View) = look(row)
            override fun onChildViewDetachedFromWindow(row: View) = Unit
        })
        dresser.wear(list) { list.children.forEach(::look) }
        // The titles of an artist's covers.
        (list.parent as? ViewGroup)?.children?.filterIsInstance<TextView>()?.forEach { AppLook.title(dresser, it, 22f) }
    }

    private object Songs : Rows {
        override fun cardOf(row: View): View = row

        // The name of a disc begins a card.
        override fun begins(row: View): Boolean = !row.isClickable || (row.parent as? RecyclerView)?.getChildAdapterPosition(row) == 0

        override fun textOf(row: View): View? = row.findViewById(R.id.headlineTextView)
    }

    /** Without a picture the cover is a pane of glass with a sign in the accent. */
    private fun cover(item: BaseMediaItemView, dresser: Dresser) {
        val ink = AppLook.ink(dresser)
        val muted = AppLook.muted(dresser)
        item.findViewById<TextView>(R.id.headlineTextView).setTextColor(MusicParts.shades(ink))
        item.findViewById<TextView>(R.id.subheadTextView).setTextColor(MusicParts.shades(muted))
        item.findViewById<TextView>(R.id.supportingTextView).setTextColor(MusicParts.shades(muted))
        val sign = item.findViewById<ImageView>(R.id.placeholderImageView)
        sign.imageTintList = ColorStateList.valueOf(AppLook.cardAccent(dresser, sign))
        if (sign.getTag(R.id.cosmicCover) != dresser.theme) {
            sign.setTag(R.id.cosmicCover, dresser.theme)
            sign.background = AppLook.pane(dresser, sign, MusicParts.COVER)
        }
    }

    // ---- Nothing there

    /** The planet of the theme takes the place of a sign. */
    private fun empty(room: ViewGroup, dresser: Dresser) {
        val sign = room.getChildAt(0)
        sign.isVisible = false
        room.addView(MusicParts.planet(room, dresser), 0)
        dresser.wear(room) {
            room.children.filterIsInstance<TextView>().filter { it !is android.widget.Button }.forEach { it.setTextColor(AppLook.ink(dresser)) }
            room.children.filterIsInstance<MaterialButton>().forEach { it.tint(AppLook.onAccent(dresser)) }
        }
    }

    private fun View.px(dp: Int) = (dp * resources.displayMetrics.density).toInt()

    private fun View.room(left: Int, top: Int, right: Int, bottom: Int) {
        val room = layoutParams as? ViewGroup.MarginLayoutParams ?: return
        room.setMargins(px(left), px(top), px(right), px(bottom))
        layoutParams = room
    }
}
