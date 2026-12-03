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
import androidx.glance.LocalSize
import androidx.glance.action.actionParametersOf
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

class NextDoseWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NextDoseWidget()
}

class NextDoseWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = WidgetDataLoader.loadSnapshot(context)
        provideContent {
            NextDoseContent(context = context, snapshot = snapshot)
        }
    }

    override fun onCompositionError(
        context: Context,
        glanceId: GlanceId,
        appWidgetId: Int,
        throwable: Throwable
    ) {
        val fallback = RemoteViews(context.packageName, android.R.layout.simple_list_item_1).apply {
            setTextViewText(android.R.id.text1, "MiaCura: tocca per aprire")
        }
        AppWidgetManager.getInstance(context).updateAppWidget(appWidgetId, fallback)
    }

    @Composable
    private fun NextDoseContent(context: Context, snapshot: WidgetSnapshot) {
        val size = LocalSize.current
        val isCompactHeight = size.height < 135.dp
        val nextDose = snapshot.nextPendingDose

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .miaCuraWidgetContainer()
                .background(WidgetColors.background)
                .clickable(WidgetDeepLinks.openMainAppAction(context, tab = "CASA"))
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Top bar: Profile + Progress Pill
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = GlanceModifier
                        .size(26.dp)
                        .cornerRadius(13.dp)
                        .background(WidgetColors.headerBg),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_pill),
                        contentDescription = "MiaCura",
                        colorFilter = ColorFilter.tint(WidgetColors.onPrimary),
                        modifier = GlanceModifier.size(15.dp)
                    )
                }

                Spacer(modifier = GlanceModifier.width(8.dp))

                Text(
                    text = snapshot.profileLabel,
                    style = TextStyle(
                        color = WidgetColors.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    modifier = GlanceModifier.defaultWeight()
                )

                Box(
                    modifier = GlanceModifier
                        .cornerRadius(10.dp)
                        .background(
                            if (snapshot.totalCount > 0 && snapshot.takenCount >= snapshot.totalCount)
                                WidgetColors.successContainer
                            else
                                WidgetColors.surfaceSubtle
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${snapshot.takenCount}/${snapshot.totalCount}",
                        style = TextStyle(
                            color = if (snapshot.totalCount > 0 && snapshot.takenCount >= snapshot.totalCount)
                                WidgetColors.onSuccessContainer
                            else
                                WidgetColors.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = GlanceModifier.height(8.dp))

            if (nextDose != null) {
                val displayName = if (snapshot.privacyMode) {
                    "Medicina programmata"
                } else {
                    nextDose.medication.name
                }
                val displayDosage = if (snapshot.privacyMode) {
                    "Tocca per dettagli nell'app"
                } else {
                    nextDose.schedule.dosageQuantity
                }

                // Next Dose Card
                Column(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .defaultWeight()
                        .cornerRadius(14.dp)
                        .background(WidgetColors.surfaceCard)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .cornerRadius(8.dp)
                                .background(WidgetColors.headerBg)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = nextDose.timeFormatted,
                                style = TextStyle(
                                    color = WidgetColors.onPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                        }
                        Spacer(modifier = GlanceModifier.width(8.dp))
                        Text(
                            text = "Prossima dose",
                            style = TextStyle(
                                color = WidgetColors.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1
                        )
                    }

                    Spacer(modifier = GlanceModifier.height(4.dp))

                    Text(
                        text = displayName,
                        style = TextStyle(
                            color = WidgetColors.textPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )

                    if (!isCompactHeight) {
                        Text(
                            text = displayDosage,
                            style = TextStyle(
                                color = WidgetColors.textSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = GlanceModifier.height(8.dp))

                // Big 1-Tap "Prendi ora" Button
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .cornerRadius(12.dp)
                        .background(WidgetColors.primarySolidBg)
                        .clickable(
                            actionRunCallback<MarkDoseTakenAction>(
                                actionParametersOf(
                                    MarkDoseTakenAction.KEY_MED_ID to nextDose.medication.id,
                                    MarkDoseTakenAction.KEY_SCHED_ID to nextDose.schedule.id,
                                    MarkDoseTakenAction.KEY_DATE_STR to nextDose.dateString,
                                    MarkDoseTakenAction.KEY_TIME_STR to nextDose.timeFormatted,
                                    MarkDoseTakenAction.KEY_TOGGLE_MODE to false,
                                    MarkDoseTakenAction.KEY_CURRENTLY_TAKEN to false
                                )
                            )
                        )
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_check),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(WidgetColors.onPrimary),
                        modifier = GlanceModifier.size(18.dp)
                    )
                    Spacer(modifier = GlanceModifier.width(6.dp))
                    Text(
                        text = "Prendi ora",
                        style = TextStyle(
                            color = WidgetColors.onPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            } else {
                // All doses taken OR no doses scheduled today
                val hasDosesToday = snapshot.totalCount > 0
                Column(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .defaultWeight()
                        .cornerRadius(14.dp)
                        .background(if (hasDosesToday) WidgetColors.successContainer else WidgetColors.surfaceCard)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        provider = ImageProvider(
                            if (hasDosesToday) R.drawable.ic_widget_check else R.drawable.ic_widget_pill
                        ),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(
                            if (hasDosesToday) WidgetColors.success else WidgetColors.primary
                        ),
                        modifier = GlanceModifier.size(28.dp)
                    )
                    Spacer(modifier = GlanceModifier.height(6.dp))
                    Text(
                        text = if (hasDosesToday) "Tutto preso oggi!" else "Nessuna dose oggi",
                        style = TextStyle(
                            color = if (hasDosesToday) WidgetColors.onSuccessContainer else WidgetColors.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    if (!isCompactHeight) {
                        Spacer(modifier = GlanceModifier.height(2.dp))
                        Text(
                            text = if (hasDosesToday) {
                                "${snapshot.takenCount} su ${snapshot.totalCount} completate"
                            } else {
                                "Tocca per aprire MiaCura"
                            },
                            style = TextStyle(
                                color = if (hasDosesToday) WidgetColors.onSuccessContainer else WidgetColors.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
