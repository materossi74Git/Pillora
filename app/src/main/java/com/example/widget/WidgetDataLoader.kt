package com.example.widget

import android.content.Context
import com.example.MedicationApplication
import com.example.data.db.AppDatabase
import com.example.data.model.AppointmentEntity
import com.example.data.model.IntakeStatus
import com.example.data.model.MedicationEntity
import com.example.data.model.ScheduledDoseItem
import com.example.data.repository.MedicationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class WidgetSnapshot(
    val profileLabel: String,
    val todayDateStr: String,
    val todayDisplayDate: String,
    val doses: List<ScheduledDoseItem>,
    val takenCount: Int,
    val totalCount: Int,
    val nextPendingDose: ScheduledDoseItem?,
    val lowStockMeds: List<MedicationEntity>,
    val nextAppointment: AppointmentEntity?,
    val privacyMode: Boolean
)

object WidgetDataLoader {

    fun getRepository(context: Context): MedicationRepository {
        val app = context.applicationContext as? MedicationApplication
        if (app != null) return app.repository
        val db = AppDatabase.getDatabase(context.applicationContext)
        return MedicationRepository(db.medicationDao(), db.healthDao(), db.profileDao())
    }

    suspend fun loadSnapshot(context: Context): WidgetSnapshot = withContext(Dispatchers.IO) {
        val repo = getRepository(context)
        val privacyMode = WidgetPreferences.isPrivacyModeEnabled(context)

        val storedProfileId = WidgetPreferences.getSelectedProfileId(context)
        val (resolvedProfileId, profileLabel) = when {
            storedProfileId == 0L -> 0L to "Tutti i profili"
            storedProfileId > 0L -> {
                val prof = repo.getProfileById(storedProfileId)
                if (prof != null) prof.id to prof.name
                else {
                    val first = repo.getFirstProfile()
                    (first?.id ?: 0L) to (first?.name ?: "MiaCura")
                }
            }
            else -> {
                val first = repo.getFirstProfile()
                (first?.id ?: 0L) to (first?.name ?: "MiaCura")
            }
        }

        val cal = Calendar.getInstance()
        val todayDateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
        val rawDisplayDate = SimpleDateFormat("EEE d MMM", Locale.ITALIAN).format(cal.time)
        val todayDisplayDate = rawDisplayDate.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.ITALIAN) else it.toString()
        }
        val dayOfWeek1To7 = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }

        val doses = repo.getScheduledDosesForDay(todayDateStr, dayOfWeek1To7, resolvedProfileId).first()
        val takenCount = doses.count { it.status == IntakeStatus.TAKEN }
        val totalCount = doses.size
        val nextPendingDose = doses.firstOrNull {
            it.status == IntakeStatus.PENDING || it.status == IntakeStatus.SNOOZED
        }

        val activeMeds = repo.getActiveMedicationsWithSchedules(resolvedProfileId).first()
        val lowStockMeds = activeMeds
            .map { it.medication }
            .filter { it.stockRemaining <= it.stockThresholdAlert }
            .sortedBy { it.stockRemaining }

        val appointments = repo.getAppointmentsForProfile(resolvedProfileId).first()
        val cutoffMillis = System.currentTimeMillis() - 3_600_000L
        val nextAppointment = appointments.firstOrNull { it.timestamp >= cutoffMillis }

        WidgetSnapshot(
            profileLabel = profileLabel,
            todayDateStr = todayDateStr,
            todayDisplayDate = todayDisplayDate,
            doses = doses,
            takenCount = takenCount,
            totalCount = totalCount,
            nextPendingDose = nextPendingDose,
            lowStockMeds = lowStockMeds,
            nextAppointment = nextAppointment,
            privacyMode = privacyMode
        )
    }
}
