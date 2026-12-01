package dev.udi.device

import android.graphics.Point
import android.graphics.Rect
import android.os.Build
import android.view.View
import android.view.WindowInsets
import android.view.WindowManager

/** Runtime display geometry; never assumes a fixed notch, status-bar height or density. */
data class DisplayGeometry(
    val displayWidthPx: Int,
    val displayHeightPx: Int,
    val topInsetPx: Int,
    val cutoutBounds: Rect?
) {
    val horizontalCenterOffsetPx: Int
        get() = cutoutBounds?.let { it.centerX() - displayWidthPx / 2 } ?: 0

    companion object {
        fun from(view: View, windowInsets: WindowInsets? = view.rootWindowInsets): DisplayGeometry {
            val context = view.context
            val manager = context.getSystemService(WindowManager::class.java)
            val realSize = Point()
            @Suppress("DEPRECATION")
            manager?.defaultDisplay?.getRealSize(realSize)
            val width = realSize.x.takeIf { it > 0 } ?: context.resources.displayMetrics.widthPixels
            val height = realSize.y.takeIf { it > 0 } ?: context.resources.displayMetrics.heightPixels

            val insets = if (Build.VERSION.SDK_INT >= 23) windowInsets else null
            val cutout = if (Build.VERSION.SDK_INT >= 28) insets?.displayCutout else null
            val bounds = cutout?.boundingRects
                ?.filter { it.width() > 0 && it.height() > 0 && it.top <= height / 4 }
                ?.maxByOrNull { it.width().toLong() * it.height().toLong() }
                ?.let(::Rect)

            val topInset = when {
                bounds != null -> bounds.top
                Build.VERSION.SDK_INT >= 23 -> insets?.stableInsetTop ?: 0
                else -> 0
            }.coerceAtLeast(0)
            return DisplayGeometry(width, height, topInset, bounds)
        }
    }
}
