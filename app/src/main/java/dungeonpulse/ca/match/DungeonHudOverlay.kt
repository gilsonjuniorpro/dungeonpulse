package dungeonpulse.ca.match

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import dungeonpulse.ca.R
import dungeonpulse.ca.gameplay.CampaignCatalog
import dungeonpulse.ca.model.HeroId

/**
 * Android View HUD strip + control labels + onboarding hint + Pause/Help/Result modals stacked over
 * Pulse's GLES 2 surface via `PulseActivity.wrapContent`.
 */
class DungeonHudOverlay(
    private val context: Context,
) {
    val root: FrameLayout = FrameLayout(context)

    var onResume: () -> Unit = {}
    var onRestart: () -> Unit = {}
    var onNextVault: () -> Unit = {}
    var onToggleMute: () -> Unit = {}
    var onQuitToMenu: () -> Unit = {}
    var onOpenHelp: () -> Unit = {}
    var onDismissHelp: () -> Unit = {}

    private val topBar: LinearLayout
    private val heroStatsText: TextView
    private val objectiveText: TextView
    private val keysText: TextView
    private val toastBanner: TextView
    private val onboardingHint: TextView

    private val moveLabel: TextView
    private val attackLabel: TextView
    private val dashLabel: TextView
    private val specialLabel: TextView

    private val pauseModal: FrameLayout
    private val muteButton: Button
    private val helpModal: FrameLayout
    private val resultModal: FrameLayout
    private val resultTitle: TextView
    private val resultDetails: TextView
    private val nextVaultButton: Button

    init {
        val density = context.resources.displayMetrics.density
        fun dp(v: Int): Int = (v * density).toInt()

        topBar = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(8), dp(14), dp(8))
            background = panelDrawable(Color.argb(210, 16, 23, 32), Color.rgb(185, 139, 76), dp(8).toFloat())
        }

        heroStatsText = labelView(12f, Color.rgb(230, 238, 242), bold = true)
        keysText = labelView(12f, Color.rgb(242, 185, 86), bold = true).apply {
            setPadding(dp(14), 0, dp(14), 0)
        }
        objectiveText = labelView(11f, Color.rgb(56, 232, 214), bold = true).apply {
            maxLines = 2
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val helpBtn = Button(context).apply {
            text = "?"
            setTextColor(Color.rgb(13, 17, 23))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            typeface = Typeface.DEFAULT_BOLD
            minWidth = dp(34)
            minimumWidth = dp(34)
            minHeight = dp(30)
            minimumHeight = dp(30)
            setPadding(dp(8), dp(2), dp(8), dp(2))
            background = panelDrawable(Color.rgb(185, 139, 76), Color.rgb(236, 200, 134), dp(6).toFloat())
            setOnClickListener { onOpenHelp() }
        }

        topBar.addView(heroStatsText)
        topBar.addView(keysText)
        topBar.addView(objectiveText)
        topBar.addView(helpBtn)

        root.addView(
            topBar,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP or Gravity.START,
            ).apply {
                setMargins(dp(106), dp(6), dp(238), 0)
            },
        )

        toastBanner = labelView(14f, Color.rgb(230, 238, 242), bold = true).apply {
            setPadding(dp(16), dp(6), dp(16), dp(6))
            background = panelDrawable(Color.argb(225, 22, 94, 99), Color.rgb(56, 232, 214), dp(8).toFloat())
            visibility = View.GONE
        }
        root.addView(
            toastBanner,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP or Gravity.CENTER_HORIZONTAL,
            ).apply {
                topMargin = dp(58)
            },
        )

        onboardingHint = labelView(11.5f, Color.rgb(230, 238, 242), bold = false).apply {
            text = context.getString(R.string.hud_onboarding_hint)
            setPadding(dp(14), dp(6), dp(14), dp(6))
            background = panelDrawable(Color.argb(215, 18, 26, 36), Color.rgb(56, 232, 214), dp(8).toFloat())
        }
        root.addView(
            onboardingHint,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP or Gravity.CENTER_HORIZONTAL,
            ).apply {
                topMargin = dp(74)
            },
        )

        moveLabel = badgeLabel(context.getString(R.string.hud_btn_move))
        attackLabel = badgeLabel(context.getString(R.string.hud_btn_attack))
        dashLabel = badgeLabel(context.getString(R.string.hud_btn_dash))
        specialLabel = badgeLabel(context.getString(R.string.hud_btn_special))
        root.addView(moveLabel, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT))
        root.addView(attackLabel, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT))
        root.addView(dashLabel, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT))
        root.addView(specialLabel, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT))

        muteButton = makeActionButton(context.getString(R.string.action_mute_audio), primary = false) { onToggleMute() }
        pauseModal = buildPauseModal(muteButton)
        root.addView(pauseModal, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))

        helpModal = buildModal(
            title = context.getString(R.string.how_to_play_title),
            subtitle = context.getString(R.string.hud_quick_help_body),
            actions = listOf(context.getString(R.string.action_got_it) to { onDismissHelp() }),
        )
        root.addView(helpModal, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))

        resultTitle = labelView(24f, Color.rgb(56, 232, 214), bold = true).apply { gravity = Gravity.CENTER }
        resultDetails = labelView(14f, Color.rgb(230, 238, 242), bold = false).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, dp(16))
        }
        nextVaultButton = makeActionButton(context.getString(R.string.action_next_vault), primary = true) { onNextVault() }
        resultModal = buildDynamicResultModal(resultTitle, resultDetails, nextVaultButton)
        root.addView(resultModal, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
    }

    fun updateMuteLabel(isMuted: Boolean) {
        muteButton.text = context.getString(if (isMuted) R.string.action_unmute_audio else R.string.action_mute_audio)
    }

    fun alignControlLabels(session: PlayableVaultSession) {
        val cam = session.cameraRig.camera
        if (cam.surfaceWidth <= 0 || cam.surfaceHeight <= 0) return
        val chrome = session.chrome
        chrome.syncToCamera(cam)
        placeLabel(moveLabel, cam.worldToSurface(chrome.stickCenterX, chrome.stickCenterY + chrome.stickRadius + 12f))
        placeLabel(attackLabel, cam.worldToSurface(chrome.attackBox.centerX, chrome.attackBox.bottom + 11f))
        placeLabel(dashLabel, cam.worldToSurface(chrome.dashBox.centerX, chrome.dashBox.bottom + 11f))
        placeLabel(specialLabel, cam.worldToSurface(chrome.specialBox.centerX, chrome.specialBox.top - 13f))
    }

    fun render(state: DungeonHudState, showingHelp: Boolean) {
        val heroName = when (state.heroId) {
            HeroId.Vanguard -> context.getString(R.string.hero_vanguard_name)
            HeroId.Shadow -> context.getString(R.string.hero_shadow_name)
            HeroId.Arcane -> context.getString(R.string.hero_arcane_name)
        }
        heroStatsText.text = context.getString(R.string.hud_hero_vitals_fmt, heroName, state.hp, state.maxHp, state.shield)
        keysText.text = context.getString(R.string.hud_keys_fmt, state.vaultKeys)
        objectiveText.text = when (state.objective) {
            VaultObjective.ExploreRooms -> context.getString(R.string.hud_obj_explore_fmt, state.clearedRooms, state.totalRooms)
            VaultObjective.DefeatRoomEnemies -> context.getString(R.string.hud_obj_combat_fmt, state.aliveEnemies)
            VaultObjective.UnlockBossDoor -> context.getString(R.string.hud_obj_unlock_boss)
            VaultObjective.DefeatBoss -> context.getString(R.string.hud_obj_defeat_boss)
        }

        val toast = state.activeToast
        if (toast != null) {
            toastBanner.text = when (toast.kind) {
                HudToastKind.RoomClear -> context.getString(R.string.toast_room_clear)
                HudToastKind.KeyFound -> context.getString(R.string.toast_key_found)
                HudToastKind.DoorLocked -> context.getString(R.string.toast_door_locked)
                HudToastKind.BossIncoming -> context.getString(R.string.toast_boss_incoming)
                HudToastKind.LootPickup -> context.getString(R.string.toast_loot_pickup, toast.amount)
            }
            toastBanner.visibility = View.VISIBLE
        } else {
            toastBanner.visibility = View.GONE
        }

        onboardingHint.visibility = if (state.showOnboardingHint && !state.isPaused && state.phase == DungeonRunPhase.Running) {
            View.VISIBLE
        } else {
            View.GONE
        }

        helpModal.visibility = if (showingHelp) View.VISIBLE else View.GONE
        pauseModal.visibility = if (state.isPaused && !showingHelp && state.phase == DungeonRunPhase.Running) {
            View.VISIBLE
        } else {
            View.GONE
        }

        if (state.phase == DungeonRunPhase.Victory || state.phase == DungeonRunPhase.Defeat) {
            resultModal.visibility = View.VISIBLE
            val isWin = state.phase == DungeonRunPhase.Victory
            resultTitle.text = if (isWin) context.getString(R.string.result_victory_title) else context.getString(R.string.result_defeat_title)
            resultTitle.setTextColor(if (isWin) Color.rgb(56, 232, 214) else Color.rgb(224, 79, 95))
            val stars = if (isWin) "★".repeat(state.victoryStars()) + "☆".repeat(3 - state.victoryStars()) else "☆☆☆"
            resultDetails.text = context.getString(R.string.result_stats_fmt, stars, state.clearedRooms, state.totalRooms, state.peakCombo, state.damageTaken)
            nextVaultButton.visibility = if (isWin && state.levelId < CampaignCatalog.TOTAL_LEVELS) View.VISIBLE else View.GONE
        } else {
            resultModal.visibility = View.GONE
        }
    }

    private fun placeLabel(view: TextView, pt: dungeonpulse.ca.pulse.math.Vector2) {
        view.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
        view.x = (pt.x - view.measuredWidth * 0.5f).coerceAtLeast(8f)
        view.y = (pt.y - view.measuredHeight * 0.5f).coerceAtLeast(8f)
    }

    private fun badgeLabel(text: String): TextView {
        val density = context.resources.displayMetrics.density
        return labelView(10.5f, Color.rgb(230, 238, 242), bold = true).apply {
            this.text = text
            setPadding((6 * density).toInt(), (2 * density).toInt(), (6 * density).toInt(), (2 * density).toInt())
            background = panelDrawable(Color.argb(185, 13, 17, 23), Color.argb(130, 185, 139, 76), 4 * density)
        }
    }

    private fun makeActionButton(label: String, primary: Boolean, onClick: () -> Unit): Button {
        val density = context.resources.displayMetrics.density
        fun dp(v: Int): Int = (v * density).toInt()
        return Button(context).apply {
            text = label
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(if (primary) Color.rgb(13, 17, 23) else Color.rgb(230, 238, 242))
            background = panelDrawable(
                if (primary) Color.rgb(56, 232, 214) else Color.rgb(36, 49, 64),
                if (primary) Color.rgb(56, 232, 214) else Color.rgb(185, 139, 76),
                dp(8).toFloat(),
            )
            setPadding(dp(14), dp(8), dp(14), dp(8))
            setOnClickListener { onClick() }
        }
    }

    private fun labelView(sp: Float, color: Int, bold: Boolean): TextView =
        TextView(context).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }

    private fun panelDrawable(fillColor: Int, strokeColor: Int, radiusPx: Float): GradientDrawable =
        GradientDrawable().apply {
            setColor(fillColor)
            setStroke(2, strokeColor)
            cornerRadius = radiusPx
        }

    private fun buildPauseModal(muteBtn: Button): FrameLayout {
        val density = context.resources.displayMetrics.density
        fun dp(v: Int): Int = (v * density).toInt()
        val scrim = FrameLayout(context).apply {
            setBackgroundColor(Color.argb(188, 6, 9, 14))
            visibility = View.GONE
            isClickable = true
        }
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(20), dp(24), dp(20))
            background = panelDrawable(Color.rgb(23, 32, 42), Color.rgb(185, 139, 76), dp(12).toFloat())
        }
        card.addView(labelView(21f, Color.rgb(230, 238, 242), bold = true).apply {
            text = context.getString(R.string.pause_title)
            gravity = Gravity.CENTER
        })
        card.addView(labelView(13.5f, Color.rgb(170, 190, 206), bold = false).apply {
            text = context.getString(R.string.pause_subtitle)
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(14))
        })
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val lp = { LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(dp(5), 0, dp(5), 0) } }
        row.addView(makeActionButton(context.getString(R.string.action_resume), true) { onResume() }, lp())
        row.addView(muteBtn, lp())
        row.addView(makeActionButton(context.getString(R.string.action_how_to_play), false) { onOpenHelp() }, lp())
        row.addView(makeActionButton(context.getString(R.string.action_restart), false) { onRestart() }, lp())
        row.addView(makeActionButton(context.getString(R.string.action_back_to_menu), false) { onQuitToMenu() }, lp())
        card.addView(row)
        scrim.addView(card, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER))
        return scrim
    }

    private fun buildModal(
        title: String,
        subtitle: String,
        actions: List<Pair<String, () -> Unit>>,
    ): FrameLayout {
        val density = context.resources.displayMetrics.density
        fun dp(v: Int): Int = (v * density).toInt()
        val scrim = FrameLayout(context).apply {
            setBackgroundColor(Color.argb(188, 6, 9, 14))
            visibility = View.GONE
            isClickable = true
        }
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(28), dp(22), dp(28), dp(22))
            background = panelDrawable(Color.rgb(23, 32, 42), Color.rgb(185, 139, 76), dp(12).toFloat())
        }
        card.addView(labelView(21f, Color.rgb(230, 238, 242), bold = true).apply { text = title; gravity = Gravity.CENTER })
        card.addView(labelView(13.5f, Color.rgb(170, 190, 206), bold = false).apply { text = subtitle; gravity = Gravity.CENTER; setPadding(0, dp(8), 0, dp(16)) })
        val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        actions.forEachIndexed { idx, (label, onClick) ->
            row.addView(
                makeActionButton(label, idx == 0, onClick),
                LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(dp(6), 0, dp(6), 0) },
            )
        }
        card.addView(row)
        scrim.addView(card, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER))
        return scrim
    }

    private fun buildDynamicResultModal(titleView: TextView, detailsView: TextView, nextBtn: Button): FrameLayout {
        val density = context.resources.displayMetrics.density
        fun dp(v: Int): Int = (v * density).toInt()
        val scrim = FrameLayout(context).apply {
            setBackgroundColor(Color.argb(200, 6, 9, 14))
            visibility = View.GONE
            isClickable = true
        }
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(32), dp(24), dp(32), dp(24))
            background = panelDrawable(Color.rgb(23, 32, 42), Color.rgb(185, 139, 76), dp(12).toFloat())
        }
        card.addView(titleView)
        card.addView(detailsView)
        val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        val lp = { LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(dp(8), 0, dp(8), 0) } }
        row.addView(nextBtn, lp())
        row.addView(makeActionButton(context.getString(R.string.action_restart), false) { onRestart() }, lp())
        row.addView(makeActionButton(context.getString(R.string.action_back_to_menu), false) { onQuitToMenu() }, lp())
        card.addView(row)
        scrim.addView(card, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER))
        return scrim
    }
}
