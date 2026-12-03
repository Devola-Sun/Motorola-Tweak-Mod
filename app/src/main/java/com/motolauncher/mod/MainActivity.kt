package com.motolauncher.mod

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SwitchCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.slider.Slider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.Future

/**
 * Settings screen. [SettingsStore] writes the module's prefs XML directly; the
 * launcher process reads that file through YukiHookAPI's prefs() bridge.
 */
class MainActivity : AppCompatActivity() {

    private val TAG = "MotoLauncherMod"

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }

    private lateinit var settings: SettingsStore

    private lateinit var hideLabelsSwitch: SwitchCompat
    private lateinit var iconShapeSpinner: Spinner
    private lateinit var folderPreview3x3Switch: SwitchCompat
    private lateinit var gridRowsSeekBar: SeekBar
    private lateinit var squareGridCellsSwitch: SwitchCompat
    private lateinit var gridColumnsSeekBar: SeekBar
    private lateinit var dockIconsSeekBar: SeekBar
    private lateinit var gridRowsValue: TextView
    private lateinit var gridColumnsValue: TextView
    private lateinit var dockIconsValue: TextView
    private lateinit var sbShowSeconds: SwitchCompat
    private lateinit var sbHideVolte: SwitchCompat
    private lateinit var sbIosIcons: SwitchCompat
    private lateinit var sbCustomPadding: SwitchCompat
    private lateinit var sbDisableFlagSecure: SwitchCompat
    private lateinit var disableCameraSoundSwitch: SwitchCompat
    private lateinit var ccSwapSliders: SwitchCompat
    private lateinit var ccIosConnectivity: SwitchCompat
    private lateinit var ccCompactLayout: SwitchCompat
    private lateinit var ccLiquidGlass: SwitchCompat
    private lateinit var notificationMediaFrostSwitch: SwitchCompat
    private lateinit var mediaArtworkLightBrightnessSwitch: SwitchCompat
    private lateinit var notificationKeepSilentVisibleSwitch: SwitchCompat
    private lateinit var lockMediaCompactSwitch: SwitchCompat
    private lateinit var lockIconAboveClockSwitch: SwitchCompat
    private lateinit var lockKeepLargeClockSwitch: SwitchCompat
    private lateinit var lockClockSizeSlider: Slider
    private lateinit var lockClockSizeValue: TextView
    private lateinit var lockClockLiquidGlassSwitch: SwitchCompat
    private lateinit var lockPinAutoConfirmSwitch: SwitchCompat
    private lateinit var lockPinLengthSpinner: Spinner
    private lateinit var lockShortcutBlurSwitch: SwitchCompat
    private lateinit var lockEdgeCameraSwitch: SwitchCompat
    private lateinit var lockShortcutSizeSlider: Slider
    private lateinit var lockShortcutSizeValue: TextView
    private lateinit var batteryIconStyleSpinner: Spinner
    private lateinit var batteryPercentStyleSpinner: Spinner
    private lateinit var batteryChargeLimitSwitch: SwitchCompat
    private lateinit var batteryChargeLimitSeekBar: SeekBar
    private lateinit var batteryChargeLimitValue: TextView
    private lateinit var batteryDisableOverheatSwitch: SwitchCompat
    private lateinit var corepatchBypassSignatures: SwitchCompat
    private lateinit var corepatchAllowDowngrade: SwitchCompat
    private lateinit var corepatchBypassDigest: SwitchCompat
    private lateinit var safeModeSwitch: SwitchCompat
    private lateinit var languageSpinner: Spinner
    private lateinit var coverDockSwitch: SwitchCompat
    private lateinit var coverDockFloatingIslandSwitch: SwitchCompat
    private lateinit var coverDockFrostSwitch: SwitchCompat
    private lateinit var coverDockLiquidGlassSwitch: SwitchCompat
    private lateinit var mainDockFrostSwitch: SwitchCompat
    private lateinit var mainDockLiquidGlassSwitch: SwitchCompat
    private lateinit var folderLiquidGlassSwitch: SwitchCompat
    private lateinit var coverDockHeightSlider: Slider
    private lateinit var coverDockWidthSlider: Slider
    private lateinit var coverDockSizeSlider: Slider
    private lateinit var coverDockHeightValue: TextView
    private lateinit var coverDockWidthValue: TextView
    private lateinit var coverDockSizeValue: TextView
    private lateinit var restartMenuButton: View

    private lateinit var statusText: TextView
    private lateinit var restartButton: Button
    private lateinit var clearCacheButton: Button
    private lateinit var appearanceShortcutButton: Button
    private lateinit var systemUiShortcutButton: Button

    private lateinit var backupButton: Button
    private lateinit var restoreButton: Button
    private lateinit var backupSpinner: Spinner
    private var backups: List<File> = emptyList()
    private var selectedBackup: File? = null

    private lateinit var textPageTitle: TextView
    private lateinit var textPageSubtitle: TextView
    private lateinit var textOverviewGrid: TextView
    private lateinit var textOverviewDock: TextView
    private lateinit var textOverviewFolder: TextView

    private lateinit var pages: List<ScrollView>
    private lateinit var navItems: List<View>
    private var currentPage = PAGE_HOME
    private var currentCategory = View.NO_ID
    private val settingsCategories = mutableMapOf<Int, List<SettingsCategory>>()

    private data class SettingsCategory(val entry: Button, val rows: List<View>)

    private lateinit var statusLeftRecycler: RecyclerView
    private lateinit var statusRightRecycler: RecyclerView
    private lateinit var statusLeftAdapter: StatusBarOrderAdapter
    private lateinit var statusRightAdapter: StatusBarOrderAdapter
    private lateinit var resetStatusOrderButton: Button

    private lateinit var backButton: View
    private val featureSectionBackCallback = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            goBack()
        }
    }
    private lateinit var widgetFreeResizeSwitch: SwitchCompat
    private val featureEntries = mutableMapOf<Int, View>()
    private lateinit var homeScopeSummary: TextView
    private lateinit var featureScopeSummary: TextView
    private lateinit var aboutScopeBody: TextView
    private lateinit var logRefreshButton: Button
    private lateinit var logClearButton: Button
    private lateinit var logContent: TextView
    private lateinit var logCount: TextView
    private var logsLoading = false
    private val refreshHandler = Handler(Looper.getMainLooper())
    private var scopeLoading = false
    private var screenResumed = false
    private var prefsSyncRunning = false
    private var prefsSyncPending = false
    private var rootCheckRunning = false
    private var rootDialog: AlertDialog? = null
    private var updateDialog: AlertDialog? = null
    private var pendingUpdateTag: String? = null
    private var pendingUpdateManual = false
    private var updateCheckManual = false
    private val updateExecutor = Executors.newSingleThreadExecutor()
    private var updateCheck: Future<*>? = null
    private var updateCheckGeneration = 0
    private val syncPrefsTask = Runnable { flushModulePrefs() }
    private val scopeRefreshTask = Runnable { refreshScopeList() }
    private val updateRefreshTask = object : Runnable {
        override fun run() {
            if (!screenResumed || isFinishing || isDestroyed) return
            checkForUpdates()
            refreshHandler.postDelayed(this, 60_000L)
        }
    }

    override fun onResume() {
        super.onResume()
        screenResumed = true
        checkRootAccess()
        checkForUpdates()
        refreshHandler.removeCallbacks(updateRefreshTask)
        refreshHandler.postDelayed(updateRefreshTask, 60_000L)
    }

    private fun checkRootAccess() {
        if (rootCheckRunning || rootDialog?.isShowing == true) return
        rootCheckRunning = true
        RootShell.run("id -u") { success, output ->
            rootCheckRunning = false
            if (!screenResumed || isFinishing || isDestroyed) return@run
            if (success && output.lineSequence().any { it.trim() == "0" }) {
                syncModulePrefs()
                refreshScopeList()
                showPendingUpdate()
            } else {
                showRootRequiredDialog()
            }
        }
    }

    private fun showRootRequiredDialog() {
        if (!screenResumed || isFinishing || isDestroyed || rootDialog?.isShowing == true) return
        refreshHandler.removeCallbacks(scopeRefreshTask)
        rootDialog = AlertDialog.Builder(this)
            .setTitle(R.string.root_required_title)
            .setMessage(R.string.root_required_message)
            .setPositiveButton(R.string.root_required_retry) { _, _ ->
                rootDialog = null
                checkRootAccess()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .create().also { dialog ->
                dialog.setOnDismissListener {
                    if (rootDialog === dialog) rootDialog = null
                    showPendingUpdate()
                }
                dialog.show()
            }
    }

    override fun onPause() {
        screenResumed = false
        refreshHandler.removeCallbacks(scopeRefreshTask)
        refreshHandler.removeCallbacks(updateRefreshTask)
        super.onPause()
    }

    private fun bindUpdateSettings() {
        findViewById<Button>(R.id.button_check_updates).setOnClickListener {
            checkForUpdates(manual = true)
        }
        findViewById<SwitchCompat>(R.id.switch_auto_update_check).apply {
            isChecked = settings.autoUpdateCheck
            setOnCheckedChangeListener { _, enabled ->
                settings.autoUpdateCheck = enabled
                if (enabled) {
                    checkForUpdates()
                } else {
                    if (!updateCheckManual) {
                        updateCheckGeneration++
                        updateCheck?.cancel(true)
                        updateCheck = null
                    }
                    if (!pendingUpdateManual) pendingUpdateTag = null
                    if (!updateCheckManual && !pendingUpdateManual) updateDialog?.dismiss()
                }
            }
        }
    }

    private fun checkForUpdates(manual: Boolean = false) {
        if ((!manual && !settings.autoUpdateCheck) || !screenResumed || isFinishing || isDestroyed) return
        if (!manual) showPendingUpdate()
        if (updateCheck != null) {
            if (!manual || updateCheckManual) {
                if (manual) Toast.makeText(this, R.string.update_checking, Toast.LENGTH_SHORT).show()
                return
            }
            // A manual retry must not silently reuse an automatic cached result.
            // Its generation invalidates the automatic callback; the single
            // executor serializes requests even if network I/O ignores cancel.
            updateCheck?.cancel(true)
            updateCheck = null
        }
        if (manual) Toast.makeText(this, R.string.update_checking, Toast.LENGTH_SHORT).show()
        updateCheckManual = manual
        val generation = ++updateCheckGeneration
        updateCheck = updateExecutor.submit {
            val result = GitHubReleaseChecker.check(force = manual)
            runOnUiThread {
                if (isFinishing || isDestroyed || generation != updateCheckGeneration) return@runOnUiThread
                updateCheck = null
                updateCheckManual = false
                if (!manual && !settings.autoUpdateCheck) return@runOnUiThread
                when (result) {
                    is ReleaseCheckResult.Success -> {
                        pendingUpdateTag = result.tag
                        pendingUpdateManual = manual
                        if (manual && result.tag == null && screenResumed) {
                            Toast.makeText(this, R.string.update_latest, Toast.LENGTH_LONG).show()
                        }
                        showPendingUpdate()
                    }
                    is ReleaseCheckResult.Failure -> if (manual && screenResumed) {
                        Toast.makeText(this, R.string.update_check_failed, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun showPendingUpdate() {
        val tag = pendingUpdateTag ?: return
        if (!screenResumed || (!pendingUpdateManual && !settings.autoUpdateCheck) || isFinishing || isDestroyed ||
            updateDialog?.isShowing == true || rootCheckRunning || rootDialog?.isShowing == true ||
            (!pendingUpdateManual && !GitHubReleaseChecker.canPrompt(tag))) return
        updateDialog = AlertDialog.Builder(this)
            .setTitle(R.string.update_available_title)
            .setMessage(getString(R.string.update_available_message, BuildConfig.VERSION_NAME, tag))
            .setPositiveButton(R.string.update_open_release) { _, _ ->
                runCatching {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(
                        GitHubReleaseChecker.RELEASE_PAGE + Uri.encode(tag)
                    )))
                }.onFailure {
                    Toast.makeText(this, R.string.update_open_failed, Toast.LENGTH_LONG).show()
                }
            }
            .setNegativeButton(R.string.update_later, null)
            .create().also { dialog ->
                dialog.setOnDismissListener {
                    if (updateDialog === dialog) updateDialog = null
                    refreshHandler.post { showPendingUpdate() }
                }
                dialog.show()
                GitHubReleaseChecker.recordPrompt(tag)
                pendingUpdateTag = null
                pendingUpdateManual = false
            }
    }

    private val backupRoot: File
        get() = getExternalFilesDir("launcher_backups") ?: File(filesDir, "launcher_backups")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // targetSdk 36 enforces edge-to-edge; keep the content clear of the
        // status and navigation bars.
        val root = findViewById<View>(R.id.root)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        ViewCompat.requestApplyInsets(root)

        settings = SettingsStore(this)
        settings.onChanged = { syncModulePrefs() }
        Log.i(TAG, "Settings prefs: dir=${applicationInfo.dataDir}, all=${settings.snapshot()}")

        bindViews()
        bindNavigation()
        bindSettingsCategories()
        bindAppearance()
        bindLayout()
        bindCoverDockSettings()
        bindSystemUiSettings()
        bindLockShortcutSettings()
        bindLockPinSettings()
        bindBatterySettings()
        bindCorePatchSettings()
        bindCameraSettings()
        bindInnerSnapSettings()
        bindLanguage()
        bindUpdateSettings()
        bindStatusBarOrder()
        bindFeatures()
        bindLog()
        bindBackupRestore()
        bindActions()
        bindVersionLabels()
        updateOverview()
        showPage(
            savedInstanceState?.getInt(STATE_CURRENT_PAGE, PAGE_HOME) ?: PAGE_HOME,
            savedInstanceState?.getInt(STATE_CURRENT_CATEGORY, View.NO_ID) ?: View.NO_ID
        )
        syncModulePrefs()
        if (settings.safeMode) forceErrorLogDump(showToast = false)
    }

    private fun bindViews() {
        textPageTitle = findViewById(R.id.text_page_title)
        textPageSubtitle = findViewById(R.id.text_page_subtitle)
        textOverviewGrid = findViewById(R.id.text_overview_grid)
        textOverviewDock = findViewById(R.id.text_overview_dock)
        textOverviewFolder = findViewById(R.id.text_overview_folder)
        pages = listOf(
            findViewById(R.id.page_home),
            findViewById(R.id.page_features),
            findViewById(R.id.page_log),
            findViewById(R.id.page_more),
            findViewById(R.id.page_appearance),
            findViewById(R.id.page_systemui),
            findViewById(R.id.page_framework),
            findViewById(R.id.page_lock_screen),
            findViewById(R.id.page_moto_widget)
        )
        navItems = listOf(
            findViewById(R.id.nav_home),
            findViewById(R.id.nav_features),
            findViewById(R.id.nav_log),
            findViewById(R.id.nav_more)
        )
        backButton = findViewById(R.id.button_back)
        widgetFreeResizeSwitch = findViewById(R.id.switch_widget_free_resize)
        homeScopeSummary = findViewById(R.id.text_home_scope_summary)
        featureScopeSummary = findViewById(R.id.text_feature_scope_summary)
        aboutScopeBody = findViewById(R.id.text_about_scope_body)
        logRefreshButton = findViewById(R.id.button_log_refresh)
        logClearButton = findViewById(R.id.button_log_clear)
        logContent = findViewById(R.id.text_log_content)
        logCount = findViewById(R.id.text_log_count)

        hideLabelsSwitch = findViewById(R.id.switch_hide_labels)
        iconShapeSpinner = findViewById(R.id.spinner_icon_shape)
        folderPreview3x3Switch = findViewById(R.id.switch_folder_preview_3x3)
        gridRowsSeekBar = findViewById(R.id.seek_grid_rows)
        squareGridCellsSwitch = findViewById(R.id.switch_square_grid_cells)
        gridColumnsSeekBar = findViewById(R.id.seek_grid_columns)
        dockIconsSeekBar = findViewById(R.id.seek_dock_icons)
        gridRowsValue = findViewById(R.id.text_grid_rows_value)
        gridColumnsValue = findViewById(R.id.text_grid_columns_value)
        dockIconsValue = findViewById(R.id.text_dock_icons_value)
        sbShowSeconds = findViewById(R.id.switch_sb_show_seconds)
        sbHideVolte = findViewById(R.id.switch_sb_hide_volte)
        sbIosIcons = findViewById(R.id.switch_sb_ios_icons)
        sbCustomPadding = findViewById(R.id.switch_sb_custom_padding)
        sbDisableFlagSecure = findViewById(R.id.switch_disable_flag_secure)
        disableCameraSoundSwitch = findViewById(R.id.switch_disable_camera_sound)
        ccSwapSliders = findViewById(R.id.switch_cc_swap_sliders)
        ccIosConnectivity = findViewById(R.id.switch_cc_ios_connectivity)
        ccCompactLayout = findViewById(R.id.switch_cc_compact_layout)
        ccLiquidGlass = findViewById(R.id.switch_cc_liquid_glass)
        notificationMediaFrostSwitch = findViewById(R.id.switch_notification_media_frost)
        mediaArtworkLightBrightnessSwitch = findViewById(R.id.switch_media_artwork_light_brightness)
        notificationKeepSilentVisibleSwitch = findViewById(R.id.switch_notification_keep_silent_visible)
        lockMediaCompactSwitch = findViewById(R.id.switch_lock_media_compact)
        lockIconAboveClockSwitch = findViewById(R.id.switch_lock_icon_above_clock)
        lockKeepLargeClockSwitch = findViewById(R.id.switch_lock_keep_large_clock)
        lockClockSizeSlider = findViewById(R.id.slider_lock_clock_size)
        lockClockSizeValue = findViewById(R.id.text_lock_clock_size_value)
        lockClockLiquidGlassSwitch = findViewById(R.id.switch_lock_clock_liquid_glass)
        lockPinAutoConfirmSwitch = findViewById(R.id.switch_lock_pin_auto_confirm)
        lockPinLengthSpinner = findViewById(R.id.spinner_lock_pin_length)
        lockShortcutBlurSwitch = findViewById(R.id.switch_lock_shortcut_blur)
        lockEdgeCameraSwitch = findViewById(R.id.switch_lock_edge_camera)
        lockShortcutSizeSlider = findViewById(R.id.slider_lock_shortcut_size)
        lockShortcutSizeValue = findViewById(R.id.text_lock_shortcut_size_value)
        batteryIconStyleSpinner = findViewById(R.id.spinner_battery_icon_style)
        batteryPercentStyleSpinner = findViewById(R.id.spinner_battery_percent_style)
        batteryChargeLimitSwitch = findViewById(R.id.switch_battery_charge_limit)
        batteryChargeLimitSeekBar = findViewById(R.id.seek_battery_charge_limit)
        batteryChargeLimitValue = findViewById(R.id.text_battery_charge_limit_value)
        batteryDisableOverheatSwitch = findViewById(R.id.switch_battery_disable_overheat)
        corepatchBypassSignatures = findViewById(R.id.switch_corepatch_bypass_signatures)
        corepatchAllowDowngrade = findViewById(R.id.switch_corepatch_allow_downgrade)
        corepatchBypassDigest = findViewById(R.id.switch_corepatch_bypass_digest)
        safeModeSwitch = findViewById(R.id.switch_safe_mode)
        languageSpinner = findViewById(R.id.spinner_language)
        coverDockSwitch = findViewById(R.id.switch_enable_cover_dock)
        coverDockFloatingIslandSwitch = findViewById(R.id.switch_cover_dock_floating_island)
        coverDockFrostSwitch = findViewById(R.id.switch_cover_dock_frost)
        coverDockLiquidGlassSwitch = findViewById(R.id.switch_cover_dock_liquid_glass)
        mainDockFrostSwitch = findViewById(R.id.switch_main_dock_frost)
        mainDockLiquidGlassSwitch = findViewById(R.id.switch_main_dock_liquid_glass)
        folderLiquidGlassSwitch = findViewById(R.id.switch_folder_liquid_glass)
        coverDockHeightSlider = findViewById(R.id.slider_cover_dock_height)
        coverDockWidthSlider = findViewById(R.id.slider_cover_dock_width)
        coverDockSizeSlider = findViewById(R.id.slider_cover_dock_size)
        coverDockHeightValue = findViewById(R.id.text_cover_dock_height_value)
        coverDockWidthValue = findViewById(R.id.text_cover_dock_width_value)
        coverDockSizeValue = findViewById(R.id.text_cover_dock_size_value)
        restartMenuButton = findViewById(R.id.button_restart_menu)
        statusText = findViewById(R.id.text_status)
        restartButton = findViewById(R.id.button_restart)
        clearCacheButton = findViewById(R.id.button_clear_cache)
        appearanceShortcutButton = findViewById(R.id.button_appearance_shortcut)
        systemUiShortcutButton = findViewById(R.id.button_systemui_shortcut)
        backupButton = findViewById(R.id.button_backup_layout)
        restoreButton = findViewById(R.id.button_restore_layout)
        backupSpinner = findViewById(R.id.spinner_backup_list)
        statusLeftRecycler = findViewById(R.id.recycler_status_left)
        statusRightRecycler = findViewById(R.id.recycler_status_right)
        resetStatusOrderButton = findViewById(R.id.button_reset_status_order)
    }

    private fun bindNavigation() {
        onBackPressedDispatcher.addCallback(this, featureSectionBackCallback)
        val navPages = intArrayOf(PAGE_HOME, PAGE_FEATURES, PAGE_LOG, PAGE_MORE)
        navItems.forEachIndexed { index, item ->
            item.setOnClickListener { showPage(navPages[index]) }
        }
        backButton.setOnClickListener { goBack() }
        restartMenuButton.setOnClickListener { showRestartMenu() }
    }

    private fun bindSettingsCategories() {
        for (page in listOf(PAGE_LAUNCHER, PAGE_SYSTEMUI, PAGE_LOCK_SCREEN, PAGE_FRAMEWORK)) {
            val content = pages[page].getChildAt(0) as LinearLayout
            val rows = (0 until content.childCount).map { content.getChildAt(it) }
            settingsCategories[page] = rows.mapIndexedNotNull { index, row ->
                if (row !is Button || row.tag != CATEGORY_ENTRY_TAG) return@mapIndexedNotNull null
                row.setOnClickListener { showPage(page, row.id) }
                SettingsCategory(row, rows.drop(index + 1).takeWhile { it.tag != CATEGORY_ENTRY_TAG })
            }
        }
    }

    private fun goBack() {
        if (currentCategory != View.NO_ID) {
            showPage(currentPage, focusEntry = currentCategory)
        } else {
            showPage(PAGE_FEATURES)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_CURRENT_PAGE, currentPage)
        outState.putInt(STATE_CURRENT_CATEGORY, currentCategory)
    }

    private fun showRestartMenu() {
        val popup = androidx.appcompat.widget.PopupMenu(this, restartMenuButton)
        fun addAction(id: Int, label: Int) = popup.menu.add(0, id, popup.menu.size(), label)

        when (currentPage) {
            PAGE_LAUNCHER -> addAction(MENU_RESTART_LAUNCHER, R.string.restart_button)
            PAGE_SYSTEMUI, PAGE_LOCK_SCREEN -> addAction(MENU_RESTART_SYSTEMUI, R.string.restart_systemui_button)
            PAGE_FRAMEWORK -> addAction(MENU_SOFT_REBOOT, R.string.button_soft_reboot)
            PAGE_MOTO_WIDGET -> addAction(MENU_RESTART_MOTO_WIDGET, R.string.restart_moto_widget_button)
            else -> {
                addAction(MENU_RESTART_LAUNCHER, R.string.restart_menu_launcher)
                addAction(MENU_RESTART_SYSTEMUI, R.string.restart_menu_systemui)
                addAction(MENU_SOFT_REBOOT, R.string.restart_menu_soft_reboot)
                addAction(MENU_REBOOT_DEVICE, R.string.restart_menu_device)
                addAction(MENU_CLEAR_CACHE, R.string.restart_menu_clear_cache)
            }
        }
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                MENU_RESTART_LAUNCHER -> restartButton.performClick()

                MENU_RESTART_SYSTEMUI -> runRootAction(
                    getString(R.string.status_restarting_systemui),
                    RESTART_SYSTEMUI_COMMAND
                )

                MENU_SOFT_REBOOT -> runRootAction(
                    getString(R.string.status_soft_rebooting),
                    SOFT_REBOOT_COMMAND
                )

                MENU_RESTART_MOTO_WIDGET -> runRootAction(
                    getString(R.string.status_restarting_moto_widget),
                    RESTART_MOTO_WIDGET_COMMAND
                )

                MENU_REBOOT_DEVICE -> runRootAction(
                    getString(R.string.status_rebooting),
                    REBOOT_COMMAND
                )

                MENU_CLEAR_CACHE -> clearCacheButton.performClick()
            }
            true
        }
        popup.show()
    }

    private fun showPage(index: Int, categoryId: Int = View.NO_ID, focusEntry: Int = View.NO_ID) {
        if (index !in pages.indices) return
        currentPage = index
        val categories = settingsCategories[index].orEmpty()
        val selectedCategory = categories.firstOrNull { it.entry.id == categoryId }
        currentCategory = selectedCategory?.entry?.id ?: View.NO_ID
        categories.forEach { category ->
            category.entry.visibility = if (selectedCategory == null) View.VISIBLE else View.GONE
            category.rows.forEach { row ->
                row.visibility = if (category === selectedCategory) View.VISIBLE else View.GONE
            }
        }

        pages.forEachIndexed { pageIndex, page ->
            page.visibility = if (pageIndex == index) View.VISIBLE else View.GONE
        }

        val selectedNav = when (index) {
            PAGE_HOME -> 0
            PAGE_FEATURES, PAGE_LAUNCHER, PAGE_SYSTEMUI, PAGE_FRAMEWORK, PAGE_LOCK_SCREEN, PAGE_MOTO_WIDGET -> 1
            PAGE_LOG -> 2
            PAGE_MORE -> 3
            else -> 0
        }
        navItems.forEachIndexed { navIndex, item ->
            item.isSelected = navIndex == selectedNav
        }
        val isFeatureSection = index == PAGE_LAUNCHER || index == PAGE_SYSTEMUI ||
            index == PAGE_FRAMEWORK || index == PAGE_LOCK_SCREEN || index == PAGE_MOTO_WIDGET
        featureSectionBackCallback.isEnabled = isFeatureSection
        backButton.visibility = if (isFeatureSection) View.VISIBLE else View.GONE

        val titles = intArrayOf(
            R.string.page_home_title,
            R.string.page_features_title,
            R.string.page_log_title,
            R.string.page_more_title,
            R.string.page_launcher_title,
            R.string.page_systemui_title,
            R.string.page_framework_title,
            R.string.section_lock_screen_title,
            R.string.section_moto_widget_title
        )
        val subtitles = intArrayOf(
            R.string.page_home_subtitle,
            R.string.page_features_subtitle,
            R.string.page_log_subtitle,
            R.string.page_more_subtitle,
            R.string.page_launcher_subtitle,
            R.string.page_systemui_subtitle,
            R.string.page_framework_subtitle,
            R.string.page_lock_screen_subtitle,
            R.string.page_moto_widget_subtitle
        )
        textPageTitle.text = selectedCategory?.entry?.text ?: getText(titles[index])
        textPageSubtitle.setText(subtitles[index])
        textPageSubtitle.visibility = if (selectedCategory == null && index != PAGE_FEATURES) View.VISIBLE else View.GONE
        backButton.contentDescription = getString(
            if (selectedCategory == null) R.string.nav_features else titles[index]
        )

        val page = pages[index]
        page.scrollTo(0, 0)
        if (focusEntry != View.NO_ID && !backButton.isInTouchMode) {
            page.findViewById<View>(focusEntry)?.requestFocus()
        }
        if (index == PAGE_LOG) {
            refreshLogs()
        }
    }

    private fun bindFeatures() {
        val list = findViewById<LinearLayout>(R.id.feature_menu_entries)
        fun addEntry(page: Int, title: Int, summary: Int, icon: Int) {
            val entry = layoutInflater.inflate(R.layout.item_feature_menu, list, false)
            entry.findViewById<TextView>(R.id.feature_menu_title).setText(title)
            entry.findViewById<TextView>(R.id.feature_menu_summary).setText(summary)
            entry.findViewById<ImageView>(R.id.feature_menu_icon).setImageResource(icon)
            entry.contentDescription = listOf(getText(title), getText(summary)).joinToString("\n")
            entry.setOnClickListener { showPage(page) }
            featureEntries[page] = entry
            list.addView(entry)
        }
        addEntry(PAGE_LAUNCHER, R.string.feature_launcher_title, R.string.feature_launcher_desc, R.drawable.ic_nav_home)
        addEntry(PAGE_SYSTEMUI, R.string.feature_systemui_title, R.string.feature_systemui_desc, R.drawable.ic_nav_systemui)
        addEntry(PAGE_LOCK_SCREEN, R.string.section_lock_screen_title, R.string.feature_lock_screen_desc, R.drawable.ic_lock_screen)
        addEntry(PAGE_FRAMEWORK, R.string.feature_framework_title, R.string.feature_framework_desc, R.drawable.ic_shield)
        addEntry(PAGE_MOTO_WIDGET, R.string.section_moto_widget_title, R.string.page_moto_widget_subtitle, R.drawable.ic_clock)
        findViewById<SwitchCompat>(R.id.switch_moto_widget_clock_liquid_glass).apply {
            isChecked = settings.motoWidgetClockLiquidGlass
            setOnCheckedChangeListener { _, enabled -> settings.motoWidgetClockLiquidGlass = enabled }
        }
    }

    /**
     * The scope list is not hard-coded: [ScopeDetector] reads LSPosed's config
     * database and the hook log markers, so only scopes that are really hooked
     * are shown. Entries stay readable and indicate when their scope is inactive.
     */
    private fun refreshScopeList() {
        if (!screenResumed || scopeLoading || isDestroyed) return
        scopeLoading = true
        refreshHandler.removeCallbacks(scopeRefreshTask)
        ScopeDetector.detect(this) { result ->
            scopeLoading = false
            if (isFinishing || isDestroyed) return@detect
            if (screenResumed) refreshHandler.postDelayed(scopeRefreshTask, 5000)

            if (!result.resolved) {
                // Nothing detectable yet (no root output): keep the declared
                // list and leave every settings screen reachable.
                homeScopeSummary.text = getString(R.string.home_scope_summary)
                featureScopeSummary.text = getString(R.string.feature_scope_summary)
                aboutScopeBody.text = getString(R.string.about_scope_body)
                featureEntries.keys.forEach { setFeatureEntryState(it, true) }
                return@detect
            }

            val hooked = result.hooked
            val list = if (hooked.isEmpty()) {
                getString(R.string.feature_scope_none)
            } else {
                hooked.joinToString("\n")
            }
            homeScopeSummary.text = list
            featureScopeSummary.text = list
            aboutScopeBody.text = if (hooked.isEmpty()) {
                getString(R.string.feature_scope_none)
            } else {
                getString(
                    R.string.about_scope_body_dynamic,
                    hooked.joinToString("\n") { "• $it" }
                )
            }

            setFeatureEntryState(PAGE_LAUNCHER, HookConfig.TARGET_PACKAGE in hooked)
            setFeatureEntryState(PAGE_SYSTEMUI, HookConfig.SYSTEM_UI_PACKAGE in hooked)
            setFeatureEntryState(PAGE_LOCK_SCREEN, HookConfig.SYSTEM_UI_PACKAGE in hooked)
            setFeatureEntryState(PAGE_FRAMEWORK, HookConfig.FRAMEWORK_PACKAGE in hooked)
            setFeatureEntryState(PAGE_MOTO_WIDGET, HookConfig.TARGET_PACKAGE in hooked)
        }
    }

    private fun setFeatureEntryState(page: Int, hooked: Boolean) {
        val entry = featureEntries.getValue(page)
        entry.isEnabled = hooked
        val chevron = entry.findViewById<ImageView>(R.id.feature_menu_chevron)
        chevron.setImageResource(if (hooked) R.drawable.ic_settings_chevron else R.drawable.ic_lock_screen)
        entry.stateDescription = if (hooked) null else getString(R.string.feature_scope_inactive)
    }

    private fun bindLog() {
        logRefreshButton.setOnClickListener { refreshLogs() }
        logClearButton.setOnClickListener {
            logContent.setText(R.string.log_empty)
            logCount.text = ""
        }
    }

    private fun refreshLogs() {
        if (logsLoading || !::logContent.isInitialized) return
        logsLoading = true
        logContent.setText(R.string.log_loading)
        logCount.text = ""

        val command = "logcat -d -v time -t 800 -s " +
            "MotoLauncherMod MotoControlCenterHooks MotoSignalIconHook"
        RootShell.run(command) { success, output ->
            logsLoading = false
            if (isFinishing || isDestroyed) return@run

            if (!success) {
                logContent.text = getString(
                    R.string.log_root_error,
                    output.take(300).ifBlank { getString(R.string.status_root_unavailable) }
                )
                return@run
            }

            val lines = output.lineSequence()
                .filter { it.isNotBlank() }
                .toList()
                .takeLast(500)
            if (lines.isEmpty()) {
                logContent.setText(R.string.log_empty)
                logCount.text = ""
            } else {
                logContent.text = lines.joinToString("\n")
                logCount.text = getString(R.string.log_line_count, lines.size)
            }
        }
    }

    private fun bindVersionLabels() {
        // Bind every version label to BuildConfig so the UI always matches the
        // installed APK (no hard-coded version strings in the UI layer).
        val version = getString(R.string.app_version_format, BuildConfig.VERSION_NAME)
        findViewById<TextView>(R.id.text_app_version).text = version
        findViewById<TextView>(R.id.text_about_version).text =
            getString(R.string.app_name) + " " + version
        findViewById<TextView>(R.id.text_footer).text =
            getString(R.string.home_footer, version)
    }

    private fun updateOverview() {
        textOverviewGrid.text = getString(
            R.string.value_grid_format,
            settings.gridColumns,
            settings.gridRows
        )
        textOverviewDock.text = getString(R.string.value_dock_format, settings.dockIcons)
        textOverviewFolder.text = getString(
            if (settings.folderPreview3x3) R.string.value_on else R.string.value_off
        )
    }

    private fun bindAppearance() {
        hideLabelsSwitch.isChecked = settings.hideLabels
        hideLabelsSwitch.setOnCheckedChangeListener { _, checked ->
            settings.hideLabels = checked
            updateOverview()
        }

        val shapes = HookConfig.IconShape.entries
        val adapter = ArrayAdapter(
            this,
            R.layout.item_spinner,
            shapes.map { getString(it.labelRes) }
        ).apply {
            setDropDownViewResource(R.layout.item_spinner_dropdown)
        }
        iconShapeSpinner.adapter = adapter

        folderPreview3x3Switch.isChecked = settings.folderPreview3x3
        folderPreview3x3Switch.setOnCheckedChangeListener { _, value ->
            settings.folderPreview3x3 = value
            updateOverview()
        }

        widgetFreeResizeSwitch.isChecked = settings.widgetFreeResize
        widgetFreeResizeSwitch.setOnCheckedChangeListener { _, value ->
            settings.widgetFreeResize = value
        }

        val storedShape = settings.iconShape
        val currentShape = HookConfig.IconShape.fromKey(storedShape)
        val currentIndex = shapes.indexOf(currentShape).coerceAtLeast(0)
        Log.i(TAG, "Spinner: stored=$storedShape parsed=${currentShape.key} index=$currentIndex")
        iconShapeSpinner.setSelection(currentIndex, false)

        iconShapeSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                settings.iconShape = shapes[position].key
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    private fun bindLayout() {
        squareGridCellsSwitch.isChecked = settings.squareGridCells
        squareGridCellsSwitch.setOnCheckedChangeListener { _, checked ->
            settings.squareGridCells = checked
        }
        bindSeekBar(
            gridRowsSeekBar,
            gridRowsValue,
            HookConfig.KEY_GRID_ROWS,
            settings.gridRows
        )
        bindSeekBar(
            gridColumnsSeekBar,
            gridColumnsValue,
            HookConfig.KEY_GRID_COLUMNS,
            settings.gridColumns
        )
        bindSeekBar(
            dockIconsSeekBar,
            dockIconsValue,
            HookConfig.KEY_DOCK_ICONS,
            settings.dockIcons
        )
    }

    private fun bindCoverDockSettings() {
        coverDockSwitch.isChecked = settings.coverDockEnabled
        coverDockSwitch.setOnCheckedChangeListener { _, enabled ->
            settings.coverDockEnabled = enabled
            updateCoverDockControls()
            syncModulePrefs()
        }

        coverDockFloatingIslandSwitch.isChecked = settings.coverDockFloatingIsland
        coverDockFloatingIslandSwitch.setOnCheckedChangeListener { _, enabled ->
            settings.coverDockFloatingIsland = enabled
            syncModulePrefs()
        }
        bindExclusiveGlassSwitches(coverDockFrostSwitch, coverDockLiquidGlassSwitch,
            settings.coverDockFrost, settings.coverDockLiquidGlass,
            { settings.coverDockFrost = it }, { settings.coverDockLiquidGlass = it })
        bindExclusiveGlassSwitches(mainDockFrostSwitch, mainDockLiquidGlassSwitch,
            settings.mainDockFrost, settings.mainDockLiquidGlass,
            { settings.mainDockFrost = it }, { settings.mainDockLiquidGlass = it })
        folderLiquidGlassSwitch.isChecked = settings.folderLiquidGlass
        folderLiquidGlassSwitch.setOnCheckedChangeListener { _, enabled ->
            settings.folderLiquidGlass = enabled
            syncModulePrefs()
        }

        bindCoverDockSlider(
            slider = coverDockHeightSlider,
            valueView = coverDockHeightValue,
            initialValue = settings.coverDockHeightPercent,
            minPercent = HookConfig.MIN_COVER_DOCK_HEIGHT_PERCENT,
            maxPercent = HookConfig.MAX_COVER_DOCK_HEIGHT_PERCENT,
            defaultPercent = HookConfig.DEFAULT_COVER_DOCK_HEIGHT_PERCENT,
            onValueChanged = { settings.coverDockHeightPercent = it }
        )
        bindCoverDockSlider(
            slider = coverDockWidthSlider,
            valueView = coverDockWidthValue,
            initialValue = settings.coverDockWidthPercent,
            minPercent = HookConfig.MIN_COVER_DOCK_WIDTH_PERCENT,
            maxPercent = HookConfig.MAX_COVER_DOCK_WIDTH_PERCENT,
            defaultPercent = HookConfig.DEFAULT_COVER_DOCK_WIDTH_PERCENT,
            onValueChanged = { settings.coverDockWidthPercent = it }
        )
        bindCoverDockSlider(
            slider = coverDockSizeSlider,
            valueView = coverDockSizeValue,
            initialValue = settings.coverDockSizePercent,
            onValueChanged = { settings.coverDockSizePercent = it }
        )
        updateCoverDockControls()
    }

    private fun updateCoverDockControls() {
        val enabled = coverDockSwitch.isChecked
        listOf(coverDockFloatingIslandSwitch, coverDockFrostSwitch, coverDockLiquidGlassSwitch).forEach { view ->
            view.isEnabled = enabled
            view.alpha = if (enabled) 1f else 0.4f
        }
    }

    private fun bindExclusiveGlassSwitches(
        frost: SwitchCompat, liquid: SwitchCompat,
        frostEnabled: Boolean, liquidEnabled: Boolean,
        saveFrost: (Boolean) -> Unit, saveLiquid: (Boolean) -> Unit
    ) {
        var updating = false
        frost.isChecked = frostEnabled && !liquidEnabled
        liquid.isChecked = liquidEnabled
        frost.setOnCheckedChangeListener { _, enabled ->
            if (updating) return@setOnCheckedChangeListener
            saveFrost(enabled)
            updating = true
            if (enabled) liquid.isChecked = false
            updating = false
            syncModulePrefs()
        }
        liquid.setOnCheckedChangeListener { _, enabled ->
            if (updating) return@setOnCheckedChangeListener
            saveLiquid(enabled)
            updating = true
            if (enabled) frost.isChecked = false
            updating = false
            syncModulePrefs()
        }
    }

    private fun bindCoverDockSlider(
        slider: Slider,
        valueView: TextView,
        initialValue: Int,
        minPercent: Int = HookConfig.MIN_COVER_DOCK_PERCENT,
        maxPercent: Int = HookConfig.MAX_COVER_DOCK_PERCENT,
        defaultPercent: Int = HookConfig.DEFAULT_COVER_DOCK_HEIGHT_PERCENT,
        onValueChanged: (Int) -> Unit
    ) {
        val coercedInitial = if (initialValue in minPercent..maxPercent) {
            initialValue
        } else {
            defaultPercent.coerceIn(minPercent, maxPercent)
        }
        slider.valueTo = maxPercent.toFloat()
        slider.value = minPercent.toFloat()
        slider.valueFrom = minPercent.toFloat()
        slider.stepSize = 1f
        slider.value = coercedInitial.toFloat()

        fun showValue(value: Int) {
            valueView.text = getString(R.string.cover_dock_percent_format, value)
        }
        showValue(slider.value.toInt())

        slider.addOnChangeListener { _, value, fromUser ->
            val percent = value.toInt().coerceIn(minPercent, maxPercent)
            showValue(percent)
            if (fromUser) onValueChanged(percent)
        }
        slider.addOnSliderTouchListener(object : Slider.OnSliderTouchListener {
            override fun onStartTrackingTouch(slider: Slider) = Unit

            override fun onStopTrackingTouch(slider: Slider) {
                onValueChanged(slider.value.toInt().coerceIn(minPercent, maxPercent))
                syncModulePrefs()
            }
        })
    }

    private fun bindSeekBar(
        seekBar: SeekBar,
        valueView: TextView,
        key: String,
        initialValue: Int
    ) {
        seekBar.max = HookConfig.MAX_GRID_VALUE - HookConfig.MIN_GRID_VALUE
        seekBar.progress = initialValue - HookConfig.MIN_GRID_VALUE
        valueView.text = initialValue.toString()

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val value = HookConfig.MIN_GRID_VALUE + progress
                valueView.text = value.toString()
                if (fromUser) {
                    settings.setGridValue(key, value)
                    updateOverview()
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                if (seekBar != null) {
                    settings.setGridValue(key, HookConfig.MIN_GRID_VALUE + seekBar.progress)
                }
            }
        })
    }

    private fun bindSystemUiSettings() {
        val backgroundBlur = findViewById<Slider>(R.id.slider_cc_background_blur)
        val backgroundBlurValue = findViewById<TextView>(R.id.value_cc_background_blur)
        backgroundBlur.value = settings.ccBackgroundBlurPercent.toFloat()
        fun showBackgroundBlur(value: Int) {
            backgroundBlurValue.text = getString(R.string.cover_dock_percent_format, value)
        }
        showBackgroundBlur(settings.ccBackgroundBlurPercent)
        var trackingBlur = false
        fun saveBackgroundBlur() {
            val value = backgroundBlur.value.toInt()
            if (settings.ccBackgroundBlurPercent == value) return
            settings.ccBackgroundBlurPercent = value
            syncModulePrefs()
        }
        backgroundBlur.addOnChangeListener { _, value, fromUser ->
            showBackgroundBlur(value.toInt())
            // Commit once per drag; accessibility/keyboard changes commit immediately.
            if (fromUser && !trackingBlur) saveBackgroundBlur()
        }
        backgroundBlur.addOnSliderTouchListener(object : Slider.OnSliderTouchListener {
            override fun onStartTrackingTouch(slider: Slider) { trackingBlur = true }
            override fun onStopTrackingTouch(slider: Slider) {
                trackingBlur = false
                saveBackgroundBlur()
            }
        })
        ccLiquidGlass.isChecked = settings.ccLiquidGlass
        ccLiquidGlass.setOnCheckedChangeListener { _, enabled ->
            settings.ccLiquidGlass = enabled
            syncModulePrefs()
        }
        notificationKeepSilentVisibleSwitch.isChecked = settings.notificationKeepSilentVisible
        notificationKeepSilentVisibleSwitch.setOnCheckedChangeListener { _, enabled ->
            settings.notificationKeepSilentVisible = enabled
            syncModulePrefs()
        }
        lockMediaCompactSwitch.isChecked = settings.lockMediaCompact
        lockMediaCompactSwitch.setOnCheckedChangeListener { _, enabled ->
            settings.lockMediaCompact = enabled
            syncModulePrefs()
        }
        lockIconAboveClockSwitch.isChecked = settings.lockIconAboveClock
        lockIconAboveClockSwitch.setOnCheckedChangeListener { _, enabled ->
            settings.lockIconAboveClock = enabled
            syncModulePrefs()
        }
        mediaArtworkLightBrightnessSwitch.isChecked = settings.mediaArtworkLightBrightness
        mediaArtworkLightBrightnessSwitch.setOnCheckedChangeListener { _, enabled ->
            settings.mediaArtworkLightBrightness = enabled
            syncModulePrefs()
        }
        notificationMediaFrostSwitch.isChecked = settings.notificationMediaFrost
        notificationMediaFrostSwitch.setOnCheckedChangeListener { _, enabled ->
            settings.notificationMediaFrost = enabled
            syncModulePrefs()
        }
        ccCompactLayout.isChecked = settings.ccCompactLayout
        ccCompactLayout.setOnCheckedChangeListener { _, value ->
            settings.ccCompactLayout = value
            syncModulePrefs()
        }

        sbShowSeconds.isChecked = settings.sbShowSeconds
        sbShowSeconds.setOnCheckedChangeListener { _, value ->
            settings.sbShowSeconds = value
        }

        findViewById<SwitchCompat>(R.id.switch_sb_hide_notification_icons).apply {
            isChecked = settings.sbHideNotificationIcons
            setOnCheckedChangeListener { _, enabled -> settings.sbHideNotificationIcons = enabled }
        }

        sbHideVolte.isChecked = settings.sbHideVolte
        sbHideVolte.setOnCheckedChangeListener { _, value ->
            settings.sbHideVolte = value
        }

        sbIosIcons.isChecked = settings.sbIosIcons
        sbIosIcons.setOnCheckedChangeListener { _, value ->
            settings.sbIosIcons = value
        }

        sbCustomPadding.isChecked = settings.sbEnableCustomPadding
        sbCustomPadding.setOnCheckedChangeListener { _, value ->
            settings.sbEnableCustomPadding = value
        }

        sbDisableFlagSecure.isChecked = settings.disableFlagSecure
        sbDisableFlagSecure.setOnCheckedChangeListener { _, value ->
            settings.disableFlagSecure = value
            syncModulePrefs()
        }

        ccSwapSliders.isChecked = settings.ccSwapSliders
        ccSwapSliders.setOnCheckedChangeListener { _, value ->
            settings.ccSwapSliders = value
        }

        ccIosConnectivity.isChecked = settings.ccIosConnectivity
        ccIosConnectivity.setOnCheckedChangeListener { _, value ->
            settings.ccIosConnectivity = value
        }
    }

    private fun bindLockShortcutSettings() {
        lockEdgeCameraSwitch.isChecked = settings.lockEdgeCamera
        lockEdgeCameraSwitch.setOnCheckedChangeListener { _, enabled ->
            settings.lockEdgeCamera = enabled
            syncModulePrefs()
        }
        lockKeepLargeClockSwitch.isChecked = settings.lockKeepLargeClock
        lockKeepLargeClockSwitch.setOnCheckedChangeListener { _, enabled ->
            settings.lockKeepLargeClock = enabled
            syncModulePrefs()
        }
        lockClockLiquidGlassSwitch.isChecked = settings.lockClockLiquidGlass
        lockClockLiquidGlassSwitch.setOnCheckedChangeListener { _, enabled ->
            settings.lockClockLiquidGlass = enabled
            syncModulePrefs()
        }
        lockClockSizeSlider.valueTo = HookConfig.MAX_LOCK_CLOCK_SIZE_PERCENT.toFloat()
        lockClockSizeSlider.value = HookConfig.MIN_LOCK_CLOCK_SIZE_PERCENT.toFloat()
        lockClockSizeSlider.valueFrom = HookConfig.MIN_LOCK_CLOCK_SIZE_PERCENT.toFloat()
        lockClockSizeSlider.stepSize = 1f
        lockClockSizeSlider.value = settings.lockClockSizePercent.toFloat()
        lockClockSizeSlider.setLabelFormatter { value ->
            getString(R.string.cover_dock_percent_format, value.toInt())
        }
        lockClockSizeValue.text = getString(R.string.cover_dock_percent_format, settings.lockClockSizePercent)
        lockClockSizeSlider.addOnChangeListener { _, value, fromUser ->
            val percent = HookConfig.coerceLockClockSize(value.toInt())
            lockClockSizeValue.text = getString(R.string.cover_dock_percent_format, percent)
            if (fromUser) settings.lockClockSizePercent = percent
        }
        lockShortcutBlurSwitch.isChecked = settings.lockShortcutBlur
        lockShortcutBlurSwitch.setOnCheckedChangeListener { _, enabled ->
            settings.lockShortcutBlur = enabled
            syncModulePrefs()
        }
        lockShortcutSizeSlider.valueTo = HookConfig.MAX_LOCK_SHORTCUT_SIZE_PERCENT.toFloat()
        lockShortcutSizeSlider.value = HookConfig.MIN_LOCK_SHORTCUT_SIZE_PERCENT.toFloat()
        lockShortcutSizeSlider.valueFrom = HookConfig.MIN_LOCK_SHORTCUT_SIZE_PERCENT.toFloat()
        lockShortcutSizeSlider.stepSize = 1f
        lockShortcutSizeSlider.value = settings.lockShortcutSizePercent.toFloat()
        lockShortcutSizeValue.text = getString(R.string.cover_dock_percent_format, settings.lockShortcutSizePercent)
        lockShortcutSizeSlider.addOnChangeListener { _, value, fromUser ->
            val percent = HookConfig.coerceLockShortcutSize(value.toInt())
            lockShortcutSizeValue.text = getString(R.string.cover_dock_percent_format, percent)
            if (fromUser) {
                settings.lockShortcutSizePercent = percent
                // Also sync keyboard/accessibility changes, not only touch drags.
                lockShortcutSizeSlider.removeCallbacks(syncLockShortcutPrefs)
                lockShortcutSizeSlider.postDelayed(syncLockShortcutPrefs, 300L)
            }
        }
    }

    private val syncLockShortcutPrefs = Runnable { syncModulePrefs() }

    private fun bindLockPinSettings() {
        val lengths = (HookConfig.MIN_LOCK_PIN_LENGTH..HookConfig.MAX_LOCK_PIN_LENGTH).toList()
        lockPinLengthSpinner.adapter = ArrayAdapter(
            this, R.layout.item_spinner,
            lengths.map { getString(R.string.lock_pin_length_format, it) }
        ).apply { setDropDownViewResource(R.layout.item_spinner_dropdown) }
        lockPinLengthSpinner.setSelection(lengths.indexOf(settings.lockPinLength), false)
        lockPinLengthSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (settings.lockPinLength != lengths[position]) {
                    settings.lockPinLength = lengths[position]
                    syncModulePrefs()
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        lockPinAutoConfirmSwitch.isChecked = settings.lockPinAutoConfirm
        lockPinLengthSpinner.isEnabled = settings.lockPinAutoConfirm
        lockPinLengthSpinner.alpha = if (settings.lockPinAutoConfirm) 1f else 0.4f
        lockPinAutoConfirmSwitch.setOnCheckedChangeListener { _, enabled ->
            settings.lockPinAutoConfirm = enabled
            lockPinLengthSpinner.isEnabled = enabled
            lockPinLengthSpinner.alpha = if (enabled) 1f else 0.4f
            syncModulePrefs()
        }
    }

    override fun onDestroy() {
        updateCheckGeneration++
        updateCheck?.cancel(true)
        updateExecutor.shutdownNow()
        updateDialog?.dismiss()
        updateDialog = null
        rootDialog?.dismiss()
        rootDialog = null
        settings.onChanged = null
        refreshHandler.removeCallbacks(scopeRefreshTask)
        if (::lockShortcutSizeSlider.isInitialized) {
            lockShortcutSizeSlider.removeCallbacks(syncLockShortcutPrefs)
        }
        super.onDestroy()
    }

    private fun bindBatterySettings() {
        val iconStyles = HookConfig.BatteryIconStyle.entries
        batteryIconStyleSpinner.adapter = ArrayAdapter(
            this,
            R.layout.item_spinner,
            iconStyles.map { getString(it.labelRes) }
        ).apply {
            setDropDownViewResource(R.layout.item_spinner_dropdown)
        }
        batteryIconStyleSpinner.setSelection(
            iconStyles.indexOf(
                HookConfig.BatteryIconStyle.fromKey(settings.batteryIconStyle)
            ).coerceAtLeast(0),
            false
        )
        batteryIconStyleSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    settings.batteryIconStyle = iconStyles[position].key
                }

                override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            }

        val percentStyles = HookConfig.BatteryPercentStyle.entries
        batteryPercentStyleSpinner.adapter = ArrayAdapter(
            this,
            R.layout.item_spinner,
            percentStyles.map { getString(it.labelRes) }
        ).apply {
            setDropDownViewResource(R.layout.item_spinner_dropdown)
        }
        batteryPercentStyleSpinner.setSelection(
            percentStyles.indexOf(
                HookConfig.BatteryPercentStyle.fromKey(settings.batteryPercentStyle)
            ).coerceAtLeast(0),
            false
        )
        batteryPercentStyleSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    settings.batteryPercentStyle = percentStyles[position].key
                }

                override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            }

        batteryChargeLimitSwitch.isChecked = settings.batteryChargeLimit
        batteryChargeLimitSwitch.setOnCheckedChangeListener { _, value ->
            settings.batteryChargeLimit = value
            syncModulePrefs()
            updateChargeLimitControls()
        }

        batteryChargeLimitSeekBar.max =
            HookConfig.MAX_BATTERY_CHARGE_LIMIT - HookConfig.MIN_BATTERY_CHARGE_LIMIT
        batteryChargeLimitSeekBar.progress =
            settings.batteryChargeLimitValue - HookConfig.MIN_BATTERY_CHARGE_LIMIT
        updateChargeLimitLabel(settings.batteryChargeLimitValue)
        batteryChargeLimitSeekBar.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    val value = HookConfig.MIN_BATTERY_CHARGE_LIMIT + progress
                    updateChargeLimitLabel(value)
                    if (fromUser) settings.batteryChargeLimitValue = value
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

                override fun onStopTrackingTouch(seekBar: SeekBar?) {
                    if (seekBar != null) {
                        settings.batteryChargeLimitValue =
                            HookConfig.MIN_BATTERY_CHARGE_LIMIT + seekBar.progress
                        syncModulePrefs()
                    }
                }
            }
        )

        batteryDisableOverheatSwitch.isChecked = settings.batteryDisableOverheatShutdown
        batteryDisableOverheatSwitch.setOnCheckedChangeListener { _, value ->
            settings.batteryDisableOverheatShutdown = value
            syncModulePrefs()
        }

        updateChargeLimitControls()
    }

    private fun updateChargeLimitLabel(value: Int) {
        batteryChargeLimitValue.text =
            getString(R.string.battery_charge_limit_value_format, value)
    }

    private fun updateChargeLimitControls() {
        val enabled = batteryChargeLimitSwitch.isChecked
        batteryChargeLimitSeekBar.isEnabled = enabled
        batteryChargeLimitSeekBar.alpha = if (enabled) 1f else 0.4f
        batteryChargeLimitValue.alpha = if (enabled) 1f else 0.4f
    }

    private fun bindCorePatchSettings() {
        corepatchBypassSignatures.isChecked = settings.corepatchBypassSignatures
        corepatchBypassSignatures.setOnCheckedChangeListener { _, value ->
            settings.corepatchBypassSignatures = value
            syncModulePrefs()
        }

        corepatchAllowDowngrade.isChecked = settings.corepatchAllowDowngrade
        corepatchAllowDowngrade.setOnCheckedChangeListener { _, value ->
            settings.corepatchAllowDowngrade = value
            syncModulePrefs()
        }

        corepatchBypassDigest.isChecked = settings.corepatchBypassDigest
        corepatchBypassDigest.setOnCheckedChangeListener { _, value ->
            settings.corepatchBypassDigest = value
            syncModulePrefs()
        }

        safeModeSwitch.isChecked = settings.safeMode
        safeModeSwitch.setOnCheckedChangeListener { _, value ->
            settings.safeMode = value
            syncModulePrefs()
            forceErrorLogDump()
        }
    }

    /**
     * Camera shutter sound (system framework).
     *
     * The toggle is read by the system_server hook, so the prefs are pushed to
     * the LSPosed prefs location right away.
     */
    private fun bindInnerSnapSettings() {
        val three = findViewById<SwitchCompat>(R.id.switch_three_column)
        three.isChecked = settings.threeColumnEnabled
        three.setOnCheckedChangeListener { _, value -> settings.threeColumnEnabled = value }
        val enabled = findViewById<SwitchCompat>(R.id.switch_inner_snap)
        val gestures = findViewById<SwitchCompat>(R.id.switch_inner_snap_double_tap)
        val mode = findViewById<Spinner>(R.id.spinner_inner_snap_mode)
        val modes = HookConfig.InnerSnapMode.entries
        mode.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
            modes.map { getString(it.labelRes) })
        mode.setSelection(modes.indexOf(HookConfig.InnerSnapMode.fromKey(settings.innerSnapMode)), false)
        fun updateControls() {
            mode.isEnabled = settings.innerSnapEnabled
            gestures.isEnabled = settings.innerSnapEnabled &&
                settings.innerSnapMode != HookConfig.InnerSnapMode.FREEFORM.key
            mode.alpha = if (mode.isEnabled) 1f else 0.4f
            gestures.alpha = if (gestures.isEnabled) 1f else 0.4f
        }
        enabled.isChecked = settings.innerSnapEnabled
        gestures.isChecked = settings.innerSnapDoubleTap
        enabled.setOnCheckedChangeListener { _, value ->
            settings.innerSnapEnabled = value
            updateControls()
        }
        gestures.setOnCheckedChangeListener { _, value -> settings.innerSnapDoubleTap = value }
        mode.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                settings.innerSnapMode = modes[position].key
                updateControls()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        updateControls()
    }

    private fun bindCameraSettings() {
        disableCameraSoundSwitch.isChecked = settings.disableCameraSound
        disableCameraSoundSwitch.setOnCheckedChangeListener { _, value ->
            settings.disableCameraSound = value
            syncModulePrefs()
        }
    }

    /**
     * Pushes the freshly written prefs XML to the LSPosed prefs location so the
     * hooked processes (system_server / SystemUI / launcher) can read the new
     * values through XSharedPreferences without a reboot.
     */
    private fun syncModulePrefs() {
        prefsSyncPending = true
        refreshHandler.removeCallbacks(syncPrefsTask)
        refreshHandler.postDelayed(syncPrefsTask, 250)
    }

    private fun flushModulePrefs() {
        if (prefsSyncRunning || !prefsSyncPending) return
        prefsSyncRunning = true
        prefsSyncPending = false
        RootShell.run(SYNC_PREFS_COMMAND) { success, output ->
            prefsSyncRunning = false
            if (!success) Log.w(TAG, "Prefs sync failed: $output")
            if (success) {
                runCatching {
                    sendBroadcast(Intent(HookConfig.ACTION_INNER_SNAP_REFRESH).setPackage("android"))
                }.onFailure { Log.w(TAG, "Inner snap refresh notification failed", it) }
            }
            if (prefsSyncPending) syncModulePrefs()
        }
    }

    /**
     * 強制出力: crash buffer + LSPosed module logs to /sdcard/Download/Errorlog
     * so every hook error can be diagnosed later.
     */
    private fun forceErrorLogDump(showToast: Boolean = true) {
        RootShell.run(DUMP_ERROR_LOG_COMMAND) { success, output ->
            if (!success) Log.w(TAG, "Error log dump failed: $output")
            if (isFinishing || isDestroyed) return@run
            if (!showToast) return@run
            val message = getString(R.string.status_safe_mode_log)
            statusText.text = message
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Other tab: display language switcher. The selection is stored in the
     * shared prefs and applied through [LocaleHelper] on the next attach, so
     * the activity is recreated immediately.
     */
    private fun bindLanguage() {
        val languageKeys = listOf(
            HookConfig.LANGUAGE_JA,
            HookConfig.LANGUAGE_EN,
            HookConfig.LANGUAGE_ZH_CN,
            HookConfig.LANGUAGE_RU
        )
        val adapter = ArrayAdapter(
            this,
            R.layout.item_spinner,
            listOf(
                getString(R.string.language_ja),
                getString(R.string.language_en),
                getString(R.string.language_zh_cn),
                getString(R.string.language_ru)
            )
        ).apply {
            setDropDownViewResource(R.layout.item_spinner_dropdown)
        }
        languageSpinner.adapter = adapter
        languageSpinner.setSelection(languageKeys.indexOf(settings.appLanguage).coerceAtLeast(0), false)

        languageSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selected = languageKeys[position]
                if (selected != settings.appLanguage) {
                    settings.appLanguage = selected
                    recreate()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    private fun bindStatusBarOrder() {
        statusLeftAdapter = StatusBarOrderAdapter { element ->
            moveStatusElementToOtherSide(element)
        }
        statusRightAdapter = StatusBarOrderAdapter { element ->
            moveStatusElementToOtherSide(element)
        }

        statusLeftRecycler.layoutManager = LinearLayoutManager(this)
        statusRightRecycler.layoutManager = LinearLayoutManager(this)
        statusLeftRecycler.adapter = statusLeftAdapter
        statusRightRecycler.adapter = statusRightAdapter
        attachStatusBarDrag(statusLeftRecycler, statusLeftAdapter)
        attachStatusBarDrag(statusRightRecycler, statusRightAdapter)

        resetStatusOrderButton.setOnClickListener {
            applyStatusBarOrder(
                StatusBarElement.defaults(left = true),
                StatusBarElement.defaults(left = false)
            )
        }

        val (left, right) = loadStatusBarOrder()
        applyStatusBarOrder(left, right)
    }

    private fun loadStatusBarOrder(): Pair<List<StatusBarElement>, List<StatusBarElement>> {
        val left = mutableListOf<StatusBarElement>()
        val right = mutableListOf<StatusBarElement>()

        fun addTo(target: MutableList<StatusBarElement>, key: String) {
            val element = StatusBarElement.fromKey(key) ?: return
            if (element !in left && element !in right) {
                target.add(element)
            }
        }

        settings.statusBarLeftOrder.split(',').forEach { addTo(left, it.trim()) }
        settings.statusBarRightOrder.split(',').forEach { addTo(right, it.trim()) }

        StatusBarElement.entries.forEach { element ->
            if (element !in left && element !in right) {
                if (element.defaultOnLeft) left.add(element) else right.add(element)
            }
        }

        return left to right
    }

    private fun applyStatusBarOrder(
        left: List<StatusBarElement>,
        right: List<StatusBarElement>
    ) {
        statusLeftAdapter.submit(left)
        statusRightAdapter.submit(right)
        statusLeftRecycler.requestLayout()
        statusRightRecycler.requestLayout()
        persistStatusBarOrder()
    }

    private fun persistStatusBarOrder() {
        if (!::statusLeftAdapter.isInitialized || !::statusRightAdapter.isInitialized) {
            return
        }
        settings.statusBarLeftOrder = statusLeftAdapter.keys().joinToString(",")
        settings.statusBarRightOrder = statusRightAdapter.keys().joinToString(",")
    }

    private fun moveStatusElementToOtherSide(element: StatusBarElement) {
        when {
            statusLeftAdapter.remove(element) -> statusRightAdapter.add(element)
            statusRightAdapter.remove(element) -> statusLeftAdapter.add(element)
            else -> return
        }
        statusLeftRecycler.requestLayout()
        statusRightRecycler.requestLayout()
        persistStatusBarOrder()
    }

    private fun attachStatusBarDrag(
        recycler: RecyclerView,
        adapter: StatusBarOrderAdapter
    ) {
        val callback = object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN,
            0
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val from = viewHolder.bindingAdapterPosition
                val to = target.bindingAdapterPosition
                if (from == RecyclerView.NO_POSITION || to == RecyclerView.NO_POSITION) {
                    return false
                }
                adapter.move(from, to)
                persistStatusBarOrder()
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) = Unit

            override fun isLongPressDragEnabled(): Boolean = true
        }
        val helper = ItemTouchHelper(callback)
        helper.attachToRecyclerView(recycler)
        adapter.attachDragHelper(helper)
    }

    private fun bindBackupRestore() {
        backupButton.setOnClickListener { createLayoutBackup() }
        restoreButton.setOnClickListener { restoreLayoutBackup() }
        refreshBackupList()
    }

    private fun createLayoutBackup() {
        val dir = File(
            backupRoot,
            SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        )
        if (!dir.mkdirs()) {
            Toast.makeText(this, R.string.status_failed, Toast.LENGTH_SHORT).show()
            return
        }

        setBusy(true)
        statusText.text = getString(R.string.status_backing_up)

        RootShell.run(STOP_LAUNCHER_COMMAND) { stopped, stopOutput ->
            if (!stopped) {
                finishBackup(false, stopOutput, dir)
                return@run
            }

            RootShell.run(LIST_LAUNCHER_FILES_COMMAND) { _, listOutput ->
                val paths = listOutput.lineSequence()
                    .map { it.trim() }
                    .filter { it.startsWith("/data/data/${HookConfig.TARGET_PACKAGE}/") }
                    .toList()

                if (paths.isEmpty()) {
                    finishBackup(false, listOutput, dir)
                    return@run
                }

                copyBackupFiles(paths, 0, dir) { success, error ->
                    finishBackup(success, error, dir)
                }
            }
        }
    }

    private fun copyBackupFiles(
        paths: List<String>,
        index: Int,
        dir: File,
        callback: (Boolean, String) -> Unit
    ) {
        if (index >= paths.size) {
            callback(true, "")
            return
        }

        val path = paths[index]
        RootShell.runBytes("cat '$path'") { success, output, bytes ->
            if (!success) {
                callback(false, "read failed: $path $output")
                return@runBytes
            }

            val file = File(dir, path.substringAfterLast('/'))
            if (runCatching { file.writeBytes(bytes) }.isFailure) {
                callback(false, "write failed: ${file.name}")
                return@runBytes
            }

            copyBackupFiles(paths, index + 1, dir, callback)
        }
    }

    private fun finishBackup(success: Boolean, detail: String, dir: File) {
        RootShell.run(START_LAUNCHER_COMMAND) { _, _ ->
            if (isFinishing || isDestroyed) return@run

            setBusy(false)
            if (!success) dir.deleteRecursively()

            val message = if (success) {
                getString(R.string.status_backup_success)
            } else {
                getString(
                    R.string.status_failed,
                    detail.take(500).ifBlank { getString(R.string.status_root_unavailable) }
                )
            }
            statusText.text = message
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            if (success) refreshBackupList(selectLatest = true)
        }
    }

    private fun restoreLayoutBackup() {
        val backup = selectedBackup
        if (backup == null) {
            Toast.makeText(this, R.string.backup_none_selected, Toast.LENGTH_SHORT).show()
            return
        }

        val files = backup.listFiles()?.filter { it.isFile }.orEmpty()
        if (files.isEmpty()) {
            Toast.makeText(this, R.string.backup_none_selected, Toast.LENGTH_SHORT).show()
            return
        }

        setBusy(true)
        statusText.text = getString(R.string.status_restoring)

        RootShell.run(STOP_LAUNCHER_COMMAND) { stopped, stopOutput ->
            if (!stopped) {
                finishRestore(false, stopOutput)
                return@run
            }

            RootShell.run(REMOVE_OLD_DB_COMMAND) { removed, removeOutput ->
                if (!removed) {
                    finishRestore(false, removeOutput)
                    return@run
                }

                restoreBackupFiles(files, 0) { success, error ->
                    if (!success) {
                        finishRestore(false, error)
                        return@restoreBackupFiles
                    }

                    RootShell.run(FIX_OWNER_COMMAND) { fixed, fixOutput ->
                        finishRestore(fixed, fixOutput)
                    }
                }
            }
        }
    }

    private fun restoreBackupFiles(
        files: List<File>,
        index: Int,
        callback: (Boolean, String) -> Unit
    ) {
        if (index >= files.size) {
            callback(true, "")
            return
        }

        val file = files[index]
        val name = file.name
        val destination = when {
            name.startsWith("launcher") ->
                "/data/data/${HookConfig.TARGET_PACKAGE}/databases/$name"

            name.endsWith(".xml") ->
                "/data/data/${HookConfig.TARGET_PACKAGE}/shared_prefs/$name"

            else -> null
        }

        if (destination == null) {
            restoreBackupFiles(files, index + 1, callback)
            return
        }

        val bytes = runCatching { file.readBytes() }.getOrElse {
            callback(false, "read failed: $name")
            return
        }

        RootShell.runWithInput("cat > '$destination'", bytes) { success, output ->
            if (!success) {
                callback(false, "write failed: $name $output")
            } else {
                restoreBackupFiles(files, index + 1, callback)
            }
        }
    }

    private fun finishRestore(success: Boolean, detail: String) {
        RootShell.run(START_LAUNCHER_COMMAND) { _, _ ->
            if (isFinishing || isDestroyed) return@run

            setBusy(false)
            val message = if (success) {
                getString(R.string.status_restore_success)
            } else {
                getString(
                    R.string.status_failed,
                    detail.take(500).ifBlank { getString(R.string.status_root_unavailable) }
                )
            }
            statusText.text = message
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            if (success) refreshBackupList()
        }
    }

    private fun refreshBackupList(selectLatest: Boolean = false) {
        val dirs = backupRoot.listFiles { file ->
            file.isDirectory &&
                BACKUP_NAME_PATTERN.matches(file.name) &&
                file.listFiles { child ->
                    child.isFile && child.name.startsWith("launcher") && child.name.contains(".db")
                }?.isNotEmpty() == true
        }?.sortedByDescending { it.name }.orEmpty()
        backups = dirs

        val labels = if (dirs.isEmpty()) {
            listOf(getString(R.string.backup_empty))
        } else {
            dirs.map { formatBackupLabel(it.name) }
        }

        backupSpinner.adapter = ArrayAdapter(
            this,
            R.layout.item_spinner,
            labels
        ).apply {
            setDropDownViewResource(R.layout.item_spinner_dropdown)
        }

        backupSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                selectedBackup = dirs.getOrNull(position)
                restoreButton.isEnabled = selectedBackup != null
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                selectedBackup = null
                restoreButton.isEnabled = false
            }
        }

        if (dirs.isNotEmpty()) {
            val index = if (selectLatest) {
                0
            } else {
                backupSpinner.selectedItemPosition.coerceIn(0, dirs.lastIndex)
            }
            backupSpinner.setSelection(index, false)
            selectedBackup = dirs[index]
            restoreButton.isEnabled = true
        } else {
            selectedBackup = null
            restoreButton.isEnabled = false
        }
    }

    private fun formatBackupLabel(name: String): String = runCatching {
        val parser = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
        val date = parser.parse(name) ?: return@runCatching name
        SimpleDateFormat("yyyy/MM/dd HH:mm:ss", Locale.JAPAN).format(date)
    }.getOrDefault(name)

    private fun bindActions() {
        appearanceShortcutButton.setOnClickListener { showPage(PAGE_LAUNCHER) }
        systemUiShortcutButton.setOnClickListener { showPage(PAGE_SYSTEMUI) }

        restartButton.setOnClickListener {
            val shapeChanged = settings.iconShape != settings.lastAppliedShape
            val command = if (shapeChanged) CLEAR_CACHE_COMMAND else RESTART_COMMAND
            val progress = if (shapeChanged) {
                getString(R.string.status_clearing_cache)
            } else {
                getString(R.string.status_restarting)
            }

            runRootAction(progress, command) {
                if (shapeChanged) {
                    settings.lastAppliedShape = settings.iconShape
                }
            }
        }
        clearCacheButton.setOnClickListener {
            runRootAction(getString(R.string.status_clearing_cache), CLEAR_CACHE_COMMAND) {
                settings.lastAppliedShape = settings.iconShape
            }
        }
    }

    private fun runRootAction(
        progressMessage: String,
        command: String,
        successMessage: String = getString(R.string.status_success),
        onSuccess: (() -> Unit)? = null
    ) {
        setBusy(true)
        statusText.text = progressMessage

        RootShell.run(command) { success, output ->
            if (isFinishing || isDestroyed) return@run

            setBusy(false)
            val message = if (success) {
                onSuccess?.invoke()
                successMessage
            } else {
                val detail = output.take(500).ifBlank { getString(R.string.status_root_unavailable) }
                checkRootAccess()
                getString(R.string.status_failed, detail)
            }
            statusText.text = message
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        }
    }

    private fun setBusy(busy: Boolean) {
        restartButton.isEnabled = !busy
        clearCacheButton.isEnabled = !busy
        restartMenuButton.isEnabled = !busy
        backupButton.isEnabled = !busy
        restoreButton.isEnabled = !busy && selectedBackup != null
        backupSpinner.isEnabled = !busy
        if (::resetStatusOrderButton.isInitialized) {
            resetStatusOrderButton.isEnabled = !busy
        }
    }

    private companion object {
        private const val CATEGORY_ENTRY_TAG = "settings_category"
        private const val STATE_CURRENT_PAGE = "current_page"
        private const val STATE_CURRENT_CATEGORY = "current_category"
        private const val PAGE_HOME = 0
        private const val PAGE_FEATURES = 1
        private const val PAGE_LOG = 2
        private const val PAGE_MORE = 3
        private const val PAGE_LAUNCHER = 4
        private const val PAGE_SYSTEMUI = 5
        private const val PAGE_FRAMEWORK = 6
        private const val PAGE_LOCK_SCREEN = 7
        private const val PAGE_MOTO_WIDGET = 8

        private const val HOME_START =
            "am start --user current -a android.intent.action.MAIN -c android.intent.category.HOME -p ${HookConfig.TARGET_PACKAGE}"

        /** Restarts the Zygote processes (= soft reboot) so system_server reloads the module. */
        private const val SOFT_REBOOT_COMMAND = "setprop ctl.restart zygote"

        /** Restart menu commands (run through root). */
        private val DUMP_ERROR_LOG_COMMAND = buildString {
            append("mkdir -p /sdcard/Download; { ")
            append("echo '===== MockingBatwing error log dump ====='; date; ")
            append("logcat -d -b crash -t 300 2>/dev/null; ")
            append("echo '===== LSPosed module log ====='; ")
            append("tail -n 200 /data/adb/lspd/log/modules_* 2>/dev/null; ")
            append("} >> ${HookConfig.ERROR_LOG_PATH}")
        }
        private const val MENU_RESTART_LAUNCHER = 1
        private const val MENU_RESTART_SYSTEMUI = 2
        private const val MENU_SOFT_REBOOT = 3
        private const val MENU_REBOOT_DEVICE = 4
        private const val MENU_CLEAR_CACHE = 5
        private const val MENU_RESTART_MOTO_WIDGET = 6

        private const val REBOOT_COMMAND = "reboot"

        private val BACKUP_NAME_PATTERN = Regex("^\\d{8}_\\d{6}$")
        private val STOP_LAUNCHER_COMMAND = "am force-stop ${HookConfig.TARGET_PACKAGE}"
        private const val START_LAUNCHER_COMMAND = HOME_START

        private val LIST_LAUNCHER_FILES_COMMAND = buildString {
            append("ls -1 ")
            append("/data/data/${HookConfig.TARGET_PACKAGE}/databases/launcher*.db* ")
            append("/data/data/${HookConfig.TARGET_PACKAGE}/shared_prefs/*.xml ")
            append("2>/dev/null")
        }

        private val REMOVE_OLD_DB_COMMAND = buildString {
            append("DB=/data/data/${HookConfig.TARGET_PACKAGE}/databases; ")
            append("rm -f \$DB/launcher*.db \$DB/launcher*.db-wal ")
            append("\$DB/launcher*.db-shm \$DB/launcher*.db-journal")
        }

        private val FIX_OWNER_COMMAND = buildString {
            append("DB=/data/data/${HookConfig.TARGET_PACKAGE}/databases; ")
            append("PREFS=/data/data/${HookConfig.TARGET_PACKAGE}/shared_prefs; ")
            append("owner=\$(stat -c '%u:%g' \$DB); ")
            append("chown \$owner \$DB/launcher*.db* 2>/dev/null; ")
            append("chmod 660 \$DB/launcher*.db* 2>/dev/null; ")
            append("owner2=\$(stat -c '%u:%g' \$PREFS); ")
            append("chown \$owner2 \$PREFS/*.xml 2>/dev/null; ")
            append("chmod 660 \$PREFS/*.xml 2>/dev/null; true")
        }

        private const val DATABASE_DIR =
            "/data/data/${HookConfig.TARGET_PACKAGE}/databases"

        /** The module's own package (applicationId) that stores the prefs. */
        private val MODULE_PACKAGE: String = BuildConfig.APPLICATION_ID

        private val SOURCE_PREFS =
            "/data/user/0/$MODULE_PACKAGE/shared_prefs/${HookConfig.PREFS_NAME}.xml"

        /**
         * LSPosed's New XSharedPreferences copies module prefs to
         * /data/misc/apexdata/<uuid>/prefs/<module>/ and creates the copy with
         * mode 660. The launcher (a different UID) then cannot read it, so the
         * host sees empty settings. Copy our directly-written XML into that
         * location and make it world-readable before restarting the launcher.
         *
         * The location differs between the LSPosed generations, so every known
         * layout is covered: /data/misc/apexdata/<uuid>/prefs (older builds),
         * /data/misc/apexdata/<x>/<uuid>/prefs and /data/misc/<uuid>/prefs
         * (newer builds).
         */
        private val PREFS_TARGET_DIRS = listOf(
            "/data/misc/apexdata/*/prefs",
            "/data/misc/apexdata/*/*/prefs",
            "/data/misc/*/prefs",
            "/data/misc/*/*/prefs"
        )

        private val SYNC_PREFS_COMMAND = buildString {
            append("[ -f $SOURCE_PREFS ] || { echo 'Settings file missing'; exit 1; }; ")
            append("synced=0; ")
            append("for p in ${PREFS_TARGET_DIRS.joinToString(" ")}; do ")
            append("d=\"\$p/$MODULE_PACKAGE\"; ")
            // Only touch a module directory provisioned by LSPosed. Broad
            // */prefs globs also match Android's update_engine directory.
            append("if [ -d \"\$d\" ] && [ \"\$p\" != /data/misc/update_engine/prefs ]; then ")
            append("cp $SOURCE_PREFS \"\$d/${HookConfig.PREFS_NAME}.xml\" && ")
            append("chmod 644 \"\$d/${HookConfig.PREFS_NAME}.xml\" && synced=1; ")
            append("fi; done; ")
            append("[ \"\$synced\" = 1 ] || { echo 'LSPosed prefs directory unavailable'; exit 1; }")
        }

        private val RESTART_COMMAND =
            "$SYNC_PREFS_COMMAND && am force-stop --user current ${HookConfig.TARGET_PACKAGE} && $HOME_START"

        private val RESTART_SYSTEMUI_COMMAND = buildString {
            append("$SYNC_PREFS_COMMAND; ")
            append("pid=\$(pidof ${HookConfig.SYSTEM_UI_PACKAGE}); ")
            append("if [ -n \"\$pid\" ]; then kill \$pid; fi")
        }

        // Force-stop would disable widget updates; kill only, then recreate its host.
        private val RESTART_MOTO_WIDGET_COMMAND = buildString {
            append("$SYNC_PREFS_COMMAND && { ")
            append("pid=\$(pidof ${HookConfig.MOTO_WIDGET_PACKAGE}); ")
            append("if [ -n \"\$pid\" ]; then kill \$pid || exit 1; fi; ")
            append("am force-stop --user current ${HookConfig.TARGET_PACKAGE} && $HOME_START; }")
        }

        /**
         * Explicit file names instead of relying on shell glob expansion, and a
         * post-delete existence check so a silent rm failure is reported.
         */
        private val CLEAR_CACHE_COMMAND = buildString {
            append("rm -f ")
            append("$DATABASE_DIR/app_icons.db ")
            append("$DATABASE_DIR/app_icons.db-journal ")
            append("$DATABASE_DIR/app_icons.db-wal ")
            append("$DATABASE_DIR/app_icons.db-shm")
            append("; if [ -e $DATABASE_DIR/app_icons.db ]; then ")
            append("echo 'app_icons.db could not be removed'; exit 1; fi")
            append("; $SYNC_PREFS_COMMAND")
            append("; am force-stop ${HookConfig.TARGET_PACKAGE}")
            append("; $HOME_START")
        }
    }
}
