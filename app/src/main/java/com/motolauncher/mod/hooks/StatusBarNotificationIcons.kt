package com.motolauncher.mod.hooks

import android.view.View
import android.view.ViewTreeObserver
import com.motolauncher.mod.ErrorLogger

/** Hides only the notification icon area inside the collapsed phone status bar. */
internal object StatusBarNotificationIcons {
    private const val TAG = "StatusBarNotificationIcons"

    fun hideOn(root: View) {
        val areaId = root.resources.getIdentifier("notification_icon_area", "id", root.context.packageName)
        if (areaId != 0) HiddenIconArea(root, areaId).install()
    }

    private class HiddenIconArea(private val root: View, private val areaId: Int) :
        View.OnAttachStateChangeListener, ViewTreeObserver.OnGlobalLayoutListener {

        private var observer: ViewTreeObserver? = null

        fun install() {
            hideIcons()
            root.addOnAttachStateChangeListener(this)
            if (root.isAttachedToWindow) onViewAttachedToWindow(root)
        }

        override fun onViewAttachedToWindow(view: View) {
            runCatching {
                observer = view.viewTreeObserver.also { it.addOnGlobalLayoutListener(this) }
            }.onFailure { ErrorLogger.log(TAG, "Could not track the status bar icon area", it) }
        }

        override fun onViewDetachedFromWindow(view: View) {
            stopObserving()
        }

        override fun onGlobalLayout() {
            // SystemUI can reveal the area again after heads-up or shade transitions.
            // Check only this status bar's area; leave other hosts and ongoing chips alone.
            runCatching { hideIcons() }.onFailure {
                stopObserving()
                root.removeOnAttachStateChangeListener(this)
                ErrorLogger.log(TAG, "Could not keep the status bar icon area hidden", it)
            }
        }

        private fun stopObserving() {
            observer?.takeIf { it.isAlive }?.removeOnGlobalLayoutListener(this)
            observer = null
        }

        private fun hideIcons() {
            val area = root.findViewById<View>(areaId) ?: return
            if (area.visibility != View.GONE) area.visibility = View.GONE
        }
    }
}
