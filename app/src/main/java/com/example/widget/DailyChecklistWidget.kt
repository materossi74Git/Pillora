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
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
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
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle
import com.example.R
import com.example.data.model.IntakeStatus
import com.example.data.model.ScheduledDoseItem

class DailyChecklistWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DailyChecklistWidget()
}

class DailyChecklistWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = WidgetDataLoader.loadSnapshot(context)
        provideContent {
            DailyChecklistContent(context = context, snapshot = snapshot)
        }
    }

    override fun onCompositionError(
        context: Context,
        glanceId: GlanceId,
        appWidgetId: Int,
        throwable: Throwable
    ) {
        val fallback = RemoteViews(context.packageName, android.R.layout.simple_list_item_1).apply {
            setTextViewText(android.R.id.text1, "MiaCura: Piano di oggi")
        }
        AppWidgetManager.getInstance(context).updateAppWidget(appWidgetId, fallback)
    }

    @Composable
    private fun DailyChecklistContent(context: Context, snapshot: WidgetSnapshot) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .miaCuraWidgetContainer()
                .background(WidgetColors.background)
        ) {
            // Header Bar
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .background(WidgetColors.headerBg)
                    .clickable(WidgetDeepLinks.openMainAppAction(context, tab = "CASA"))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_pill),
                    contentDescription = "MiaCura",
                    colorFilter = ColorFilter.tint(WidgetColors.onPrimary),
                    modifier = GlanceModifier.size(18.dp)
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = "Oggi • ${snapshot.todayDisplayDate}",
                        style = TextStyle(
                            color = WidgetColors.onPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = snapshot.profileLabel,
                        style = TextStyle(
                            color = WidgetColors.onPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        maxLines = 1
                    )
                }

                // Progress chip
                Box(
                    modifier = GlanceModifier
                        .cornerRadius(10.dp)
                        .background(
                            if (snapshot.totalCount > 0 && snapshot.takenCount >= snapshot.totalCount)
                                WidgetColors.successContainer
                            else
                                WidgetColors.primarySolidBg
                        )
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${snapshot.takenCount}/${snapshot.totalCount}",
                        style = TextStyle(
                            color = if (snapshot.totalCount > 0 && snapshot.takenCount >= snapshot.totalCount)
                                WidgetColors.onSuccessContainer
                            else
                                WidgetColors.onPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }

                Spacer(modifier = GlanceModifier.width(6.dp))

                Box(
                    modifier = GlanceModifier
                        .size(32.dp)
                        .cornerRadius(16.dp)
                        .clickable(actionRunCallback<RefreshWidgetsAction>()),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_refresh),
                        contentDescription = "Aggiorna",
                        colorFilter = ColorFilter.tint(WidgetColors.onPrimary),
                        modifier = GlanceModifier.size(18.dp)
                    )
                }
            }

            // Optional compact low-stock strip
            if (snapshot.lowStockMeds.isNotEmpty() && !snapshot.privacyMode) {
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(WidgetColors.warningContainer)
                        .clickable(WidgetDeepLinks.openMainAppAction(context, subScreen = "RICARICHE"))
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_warning),
                        contentDescription = "Scorte basse",
                        colorFilter = ColorFilter.tint(WidgetColors.onWarningContainer),
                        modifier = GlanceModifier.size(14.dp)
                    )
                    Spacer(modifier = GlanceModifier.width(6.dp))
                    Text(
                        text = "Scorte basse: ${snapshot.lowStockMeds.joinToString(", ") { it.name }}",
                        style = TextStyle(
                            color = WidgetColors.onWarningContainer,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }

            if (snapshot.doses.isEmpty()) {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .clickable(WidgetDeepLinks.openMainAppAction(context, tab = "CASA"))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Nessuna medicina prevista oggi",
                        style = TextStyle(
                            color = WidgetColors.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = "Tocca per aprire il piano giornaliero",
                        style = TextStyle(
                            color = WidgetColors.textSecondary,
                            fontSize = 13.sp
                        ),
                        maxLines = 1
                    )
                }
            } else {
                LazyColumn(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    items(
                        items = snapshot.doses,
                        itemId = { it.schedule.id }
                    ) { dose ->
                        Column(modifier = GlanceModifier.fillMaxWidth().padding(bottom = 6.dp)) {
                            DoseChecklistRow(
                                context = context,
                                dose = dose,
                                privacyMode = snapshot.privacyMode
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun DoseChecklistRow(
        context: Context,
        dose: ScheduledDoseItem,
        privacyMode: Boolean
    ) {
        val isTaken = dose.status == IntakeStatus.TAKEN
        val medName = if (privacyMode) "Dose programmata" else dose.medication.name
        val medDosage = if (privacyMode) "Tocca per aprire" else dose.schedule.dosageQuantity

        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .cornerRadius(12.dp)
                .background(if (isTaken) WidgetColors.successContainer else WidgetColors.surfaceCard)
                .clickable(WidgetDeepLinks.openMainAppAction(context, tab = "CASA"))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Time Badge
            Box(
                modifier = GlanceModifier
                    .cornerRadius(8.dp)
                    .background(if (isTaken) WidgetColors.success else WidgetColors.surfaceSubtle)
                    .padding(horizontal = 7.dp, vertical = 4.dp)
            ) {
                Text(
                    text = dose.timeFormatted,
                    style = TextStyle(
                        color = if (isTaken) WidgetColors.onPrimary else WidgetColors.primary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
            }

            Spacer(modifier = GlanceModifier.width(10.dp))

            // Name & Dosage
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = medName,
                    style = TextStyle(
                        color = if (isTaken) WidgetColors.onSuccessContainer else WidgetColors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textDecoration = if (isTaken) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    maxLines = 1
                )
                Text(
                    text = medDosage,
                    style = TextStyle(
                        color = if (isTaken) WidgetColors.onSuccessContainer else WidgetColors.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    maxLines = 1
                )
            }

            Spacer(modifier = GlanceModifier.width(8.dp))

            // 1-Tap Check / Prendi Toggle
            Box(
                modifier = GlanceModifier
                    .cornerRadius(10.dp)
                    .background(if (isTaken) WidgetColors.surfaceCard else WidgetColors.primarySolidBg)
                    .clickable(
                        actionRunCallback<MarkDoseTakenAction>(
                            actionParametersOf(
                                MarkDoseTakenAction.KEY_MED_ID to dose.medication.id,
                                MarkDoseTakenAction.KEY_SCHED_ID to dose.schedule.id,
                                MarkDoseTakenAction.KEY_DATE_STR to dose.dateString,
                                MarkDoseTakenAction.KEY_TIME_STR to dose.timeFormatted,
                                MarkDoseTakenAction.KEY_TOGGLE_MODE to true,
                                MarkDoseTakenAction.KEY_CURRENTLY_TAKEN to isTaken
                            )
                        )
                    )
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        provider = ImageProvider(
                            if (isTaken) R.drawable.ic_widget_check else R.drawable.ic_widget_unchecked
                        ),
                        contentDescription = if (isTaken) "Annulla presa" else "Segna come preso",
                        colorFilter = ColorFilter.tint(
                            if (isTaken) WidgetColors.success else WidgetColors.onPrimary
                        ),
                        modifier = GlanceModifier.size(16.dp)
                    )
                    Spacer(modifier = GlanceModifier.width(4.dp))
                    Text(
                        text = if (isTaken) "Preso" else "Prendi",
                        style = TextStyle(
                            color = if (isTaken) WidgetColors.success else WidgetColors.onPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}
