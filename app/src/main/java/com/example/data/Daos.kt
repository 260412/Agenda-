package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ClientDao {
    @Query("SELECT * FROM clients ORDER BY ownerName COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<ClientEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(client: ClientEntity): Long

    @Update
    suspend fun update(client: ClientEntity)

    @Delete
    suspend fun delete(client: ClientEntity)

    @Query("SELECT COUNT(*) FROM clients")
    suspend fun count(): Int
}

@Dao
interface ServiceDao {
    @Query("SELECT * FROM services ORDER BY basePrice ASC")
    fun observeAll(): Flow<List<ServiceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(services: List<ServiceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(service: ServiceEntity): Long

    @Update
    suspend fun update(service: ServiceEntity)

    @Delete
    suspend fun delete(service: ServiceEntity)

    @Query("SELECT COUNT(*) FROM services")
    suspend fun count(): Int
}

@Dao
interface AppointmentDao {
    @Query("SELECT * FROM appointments ORDER BY dateKey ASC, timeSlot ASC")
    fun observeAll(): Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM appointments WHERE dateKey = :dateKey ORDER BY timeSlot ASC")
    fun observeByDate(dateKey: String): Flow<List<AppointmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(appointment: AppointmentEntity): Long

    @Update
    suspend fun update(appointment: AppointmentEntity)

    @Delete
    suspend fun delete(appointment: AppointmentEntity)

    @Query("SELECT COUNT(*) FROM appointments")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM appointments WHERE dateKey = :dateKey AND timeSlot = :timeSlot AND status != 'CANCELADO'")
    suspend fun countSlotConflicts(dateKey: String, timeSlot: String): Int
}

@Dao
interface SalonSettingsDao {
    @Query("SELECT * FROM salon_settings WHERE id = 1")
    fun observe(): Flow<SalonSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(settings: SalonSettingsEntity)

    @Query("SELECT * FROM salon_settings WHERE id = 1")
    suspend fun getOnce(): SalonSettingsEntity?
}
