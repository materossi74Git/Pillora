package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AppointmentEntity
import com.example.data.model.DiaryNoteEntity
import com.example.data.model.DoctorContactEntity
import com.example.data.model.HealthMeasurementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthDao {

    // Health measurements
    @Query("SELECT * FROM health_measurements ORDER BY timestamp DESC")
    fun getAllMeasurements(): Flow<List<HealthMeasurementEntity>>

    @Query("SELECT * FROM health_measurements WHERE (:profileId <= 0 OR profileId = :profileId) ORDER BY timestamp DESC")
    fun getMeasurementsForProfile(profileId: Long): Flow<List<HealthMeasurementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeasurement(item: HealthMeasurementEntity): Long

    @Delete
    suspend fun deleteMeasurement(item: HealthMeasurementEntity)

    @Query("DELETE FROM health_measurements WHERE profileId = :profileId")
    suspend fun deleteMeasurementsForProfile(profileId: Long)

    // Appointments
    @Query("SELECT * FROM appointments ORDER BY timestamp ASC")
    fun getAllAppointments(): Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM appointments WHERE (:profileId <= 0 OR profileId = :profileId) ORDER BY timestamp ASC")
    fun getAppointmentsForProfile(profileId: Long): Flow<List<AppointmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(item: AppointmentEntity): Long

    @Update
    suspend fun updateAppointment(item: AppointmentEntity)

    @Delete
    suspend fun deleteAppointment(item: AppointmentEntity)

    @Query("DELETE FROM appointments WHERE profileId = :profileId")
    suspend fun deleteAppointmentsForProfile(profileId: Long)

    // Doctors
    @Query("SELECT * FROM doctor_contacts ORDER BY name ASC")
    fun getAllDoctors(): Flow<List<DoctorContactEntity>>

    @Query("SELECT * FROM doctor_contacts WHERE (:profileId <= 0 OR profileId = :profileId) ORDER BY name ASC")
    fun getDoctorsForProfile(profileId: Long): Flow<List<DoctorContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoctor(item: DoctorContactEntity): Long

    @Update
    suspend fun updateDoctor(item: DoctorContactEntity)

    @Delete
    suspend fun deleteDoctor(item: DoctorContactEntity)

    @Query("DELETE FROM doctor_contacts WHERE profileId = :profileId")
    suspend fun deleteDoctorsForProfile(profileId: Long)

    // Diary notes
    @Query("SELECT * FROM diary_notes ORDER BY timestamp DESC")
    fun getAllDiaryNotes(): Flow<List<DiaryNoteEntity>>

    @Query("SELECT * FROM diary_notes WHERE (:profileId <= 0 OR profileId = :profileId) ORDER BY timestamp DESC")
    fun getDiaryNotesForProfile(profileId: Long): Flow<List<DiaryNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiaryNote(item: DiaryNoteEntity): Long

    @Delete
    suspend fun deleteDiaryNote(item: DiaryNoteEntity)

    @Query("DELETE FROM diary_notes WHERE profileId = :profileId")
    suspend fun deleteDiaryNotesForProfile(profileId: Long)
}
