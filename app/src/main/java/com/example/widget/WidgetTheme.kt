package com.example.widget

import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.appWidgetBackground
import androidx.glance.appwidget.cornerRadius
import androidx.glance.color.ColorProvider
import androidx.glance.unit.ColorProvider as GlanceColorProvider

object WidgetColors {
    val background: GlanceColorProvider = ColorProvider(
        day = Color(0xFFF8FAFC),
        night = Color(0xFF0F172A)
    )
    val surfaceCard: GlanceColorProvider = ColorProvider(
        day = Color(0xFFFFFFFF),
        night = Color(0xFF1E293B)
    )
    val surfaceSubtle: GlanceColorProvider = ColorProvider(
        day = Color(0xFFE0F2FE),
        night = Color(0xFF0C3860)
    )
    val headerBg: GlanceColorProvider = ColorProvider(
        day = Color(0xFF0C2D48),
        night = Color(0xFF072744)
    )
    val primary: GlanceColorProvider = ColorProvider(
        day = Color(0xFF0369A1),
        night = Color(0xFF38BDF8)
    )
    val primarySolidBg: GlanceColorProvider = ColorProvider(
        day = Color(0xFF0369A1),
        night = Color(0xFF0284C7)
    )
    val onPrimary: GlanceColorProvider = ColorProvider(
        day = Color(0xFFFFFFFF),
        night = Color(0xFFFFFFFF)
    )
    val textPrimary: GlanceColorProvider = ColorProvider(
        day = Color(0xFF0F172A),
        night = Color(0xFFF8FAFC)
    )
    val textSecondary: GlanceColorProvider = ColorProvider(
        day = Color(0xFF475569),
        night = Color(0xFF94A3B8)
    )
    val success: GlanceColorProvider = ColorProvider(
        day = Color(0xFF047857),
        night = Color(0xFF34D399)
    )
    val successContainer: GlanceColorProvider = ColorProvider(
        day = Color(0xFFD1FAE5),
        night = Color(0xFF064E3B)
    )
    val onSuccessContainer: GlanceColorProvider = ColorProvider(
        day = Color(0xFF064E3B),
        night = Color(0xFFA7F3D0)
    )
    val warning: GlanceColorProvider = ColorProvider(
        day = Color(0xFFB45309),
        night = Color(0xFFFBBF24)
    )
    val warningContainer: GlanceColorProvider = ColorProvider(
        day = Color(0xFFFEF3C7),
        night = Color(0xFF451A03)
    )
    val onWarningContainer: GlanceColorProvider = ColorProvider(
        day = Color(0xFF78350F),
        night = Color(0xFFFDE68A)
    )
    val danger: GlanceColorProvider = ColorProvider(
        day = Color(0xFFDC2626),
        night = Color(0xFFF87171)
    )
    val dangerContainer: GlanceColorProvider = ColorProvider(
        day = Color(0xFFFEE2E2),
        night = Color(0xFF450A0A)
    )
    val onDangerContainer: GlanceColorProvider = ColorProvider(
        day = Color(0xFF991B1B),
        night = Color(0xFFFECACA)
    )
}

fun GlanceModifier.miaCuraWidgetContainer(): GlanceModifier {
    val rounded = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        this.cornerRadius(android.R.dimen.system_app_widget_background_radius)
    } else {
        this.cornerRadius(20.dp)
    }
    return rounded.appWidgetBackground()
}
