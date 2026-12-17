package com.tk.quicksearch.search.core.intentHelpers

import android.app.ActivityOptions
import android.graphics.Point
import android.os.Build
import android.os.Bundle
import java.lang.reflect.Method

/**
 * Samsung pop-up view. Samsung exposes it as a hidden `ActivityOptions` extension, so it is
 * called by reflection and reports unsupported on every other device or One UI build.
 */
internal object PopupViewLaunch {
    private const val SET_POP_OVER_OPTIONS = "semSetPopOverOptions"
    private const val POP_OVER_WIDTH_DP = 360
    private const val POP_OVER_HEIGHT_PORTRAIT_DP = 731
    private const val POP_OVER_HEIGHT_LANDSCAPE_DP = 574
    /** Samsung position flags: top (1) | horizontally centered (64). */
    private const val TOP_CENTER_FLAG = 1 or 64

    private val setPopOverOptions: Method? by lazy {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P || !Build.MANUFACTURER.equals("samsung", ignoreCase = true)) {
            null
        } else {
            runCatching {
                ActivityOptions::class.java.getMethod(
                    SET_POP_OVER_OPTIONS,
                    IntArray::class.java,
                    IntArray::class.java,
                    Array<Point>::class.java,
                    IntArray::class.java,
                )
            }.getOrNull()
        }
    }

    val isSupported: Boolean
        get() = setPopOverOptions != null

    /** Activity options that open the next launch as a pop-up, or null when unsupported. */
    fun optionsBundle(): Bundle? {
        val method = setPopOverOptions ?: return null
        return runCatching {
            val options = ActivityOptions.makeBasic()
            method.invoke(
                options,
                intArrayOf(POP_OVER_WIDTH_DP, POP_OVER_WIDTH_DP),
                intArrayOf(POP_OVER_HEIGHT_LANDSCAPE_DP, POP_OVER_HEIGHT_PORTRAIT_DP),
                arrayOf(Point(), Point()),
                intArrayOf(TOP_CENTER_FLAG, TOP_CENTER_FLAG),
            )
            options.toBundle()
        }.getOrNull()
    }
}
