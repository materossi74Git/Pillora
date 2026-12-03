package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CareSummaryWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CareSummaryWidget()
}

class CareSummaryWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = WidgetDataLoader.loadSnapshot(context)
        provideContent {
            CareSummaryContent(context = context, snapshot = snapshot)
        }
    }

    override fun onCompositionError(
        context: Context,
        glanceId: GlanceId,
        appWidgetId: Int,
        throwable: Throwable
    ) {
        val fallback = RemoteViews(context.packageName, android.R.layout.simple_list_item_1).apply {
            setTextViewText(android.R.id.text1, "MiaCura: Scorte e Visite")
        }
        AppWidgetManager.getInstance(context).updateAppWidget(appWidgetId, fallback)
    }

    @Composable
    private fun CareSummaryContent(context: Context, snapshot: WidgetSnapshot) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .miaCuraWidgetContainer()
                .background(WidgetColors.background)
        ) {
            // Header
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .background(WidgetColors.headerBg)
                    .clickable(WidgetDeepLinks.openMainAppAction(context, tab = "ALTRO"))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_calendar),
                    contentDescription = "Scorte e Visite",
                    colorFilter = ColorFilter.tint(WidgetColors.onPrimary),
                    modifier = GlanceModifier.size(18.dp)
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                Text(
                    text = "Scorte & Visite • ${snapshot.profileLabel}",
                    style = TextStyle(
                        color = WidgetColors.onPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    modifier = GlanceModifier.defaultWeight()
                )
                Box(
                    modifier = GlanceModifier
                        .size(30.dp)
                        .cornerRadius(15.dp)
                        .clickable(actionRunCallback<RefreshWidgetsAction>()),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_refresh),
                        contentDescription = "Aggiorna",
                        colorFilter = ColorFilter.tint(WidgetColors.onPrimary),
                        modifier = GlanceModifier.size(17.dp)
                    )
                }
            }

            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Low Stock Section -> opens SubScreen.RICARICHE
                val lowCount = snapshot.lowStockMeds.size
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .defaultWeight()
                        .cornerRadius(12.dp)
                        .background(
                            if (lowCount > 0) WidgetColors.warningContainer else WidgetColors.successContainer
                        )
                        .clickable(WidgetDeepLinks.openMainAppAction(context, subScreen = "RICARICHE"))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        provider = ImageProvider(
                            if (lowCount > 0) R.drawable.ic_widget_warning else R.drawable.ic_widget_check
                        ),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(
                            if (lowCount > 0) WidgetColors.onWarningContainer else WidgetColors.success
                        ),
                        modifier = GlanceModifier.size(20.dp)
                    )
                    Spacer(modifier = GlanceModifier.width(10.dp))
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = if (lowCount > 0) "Ricariche necessarie ($lowCount)" else "Scorte farmaci OK",
                            style = TextStyle(
                                color = if (lowCount > 0) WidgetColors.onWarningContainer else WidgetColors.onSuccessContainer,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                        val detail = when {
                            lowCount == 0 -> "Nessun farmaco sotto soglia"
                            snapshot.privacyMode -> "Tocca per controllare le scorte"
                            else -> snapshot.lowStockMeds.take(2).joinToString(" • ") {
                                "${it.name} (${it.stockRemaining})"
                            }
                        }
                        Text(
                            text = detail,
                            style = TextStyle(
                                color = if (lowCount > 0) WidgetColors.onWarningContainer else WidgetColors.onSuccessContainer,
                                fontSize = 12.sp
                            ),
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = GlanceModifier.height(8.dp))

                // 2. Next Appointment Section -> opens SubScreen.APPUNTAMENTI
                val appt = snapshot.nextAppointment
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .defaultWeight()
                        .cornerRadius(12.dp)
                        .background(WidgetColors.surfaceCard)
                        .clickable(WidgetDeepLinks.openMainAppAction(context, subScreen = "APPUNTAMENTI"))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_calendar),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(WidgetColors.primary),
                        modifier = GlanceModifier.size(20.dp)
                    )
                    Spacer(modifier = GlanceModifier.width(10.dp))
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        if (appt != null) {
                            val dateStr = SimpleDateFormat("EEE d MMM • HH:mm", Locale.ITALIAN)
                                .format(Date(appt.timestamp))
                            Text(
                                text = if (snapshot.privacyMode) "Prossima visita medica" else appt.title,
                                style = TextStyle(
                                    color = WidgetColors.textPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = if (snapshot.privacyMode) dateStr else "$dateStr • ${appt.doctorOrSpecialty}",
                                style = TextStyle(
                                    color = WidgetColors.textSecondary,
                                    fontSize = 12.sp
                                ),
                                maxLines = 1
                            )
                        } else {
                            Text(
                                text = "Nessuna visita in programma",
                                style = TextStyle(
                                    color = WidgetColors.textPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                            Text(
                                text = "Tocca per aggiungere un appuntamento",
                                style = TextStyle(
                                    color = WidgetColors.textSecondary,
                                    fontSize = 12.sp
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
