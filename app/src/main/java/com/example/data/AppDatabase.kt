package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ClientEntity::class,
        ServiceEntity::class,
        AppointmentEntity::class,
        SalonSettingsEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun clientDao(): ClientDao
    abstract fun serviceDao(): ServiceDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun settingsDao(): SalonSettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE salon_settings ADD COLUMN workingDays TEXT NOT NULL DEFAULT '2,3,4,5,6,7'")
                db.execSQL("ALTER TABLE salon_settings ADD COLUMN sizeSmallMultiplier REAL NOT NULL DEFAULT 1.0")
                db.execSQL("ALTER TABLE salon_settings ADD COLUMN sizeMediumMultiplier REAL NOT NULL DEFAULT 1.25")
                db.execSQL("ALTER TABLE salon_settings ADD COLUMN sizeLargeMultiplier REAL NOT NULL DEFAULT 1.55")
                db.execSQL("ALTER TABLE salon_settings ADD COLUMN sizeGiantMultiplier REAL NOT NULL DEFAULT 1.9")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE salon_settings SET salonName = 'Mr. Dog Grooming' WHERE salonName = 'GuauSpa Peluquería Canina'")
                db.execSQL("UPDATE salon_settings SET bookingBaseUrl = 'https://mrdoggrooming.app/reservar' WHERE bookingBaseUrl = 'https://guauspa.app/reservar'")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "guauspa.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            INSTANCE?.let { database ->
                                CoroutineScope(Dispatchers.IO).launch {
                                    seedCatalogAndSettings(database)
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        suspend fun seedCatalogAndSettings(db: AppDatabase) {
            if (db.serviceDao().count() == 0) {
                db.serviceDao().insertAll(defaultServices())
            }
            if (db.settingsDao().getOnce() == null) {
                db.settingsDao().upsert(SalonSettingsEntity())
            }
        }

        fun defaultServices(): List<ServiceEntity> = listOf(
            ServiceEntity(
                name = "Baño Esencial",
                description = "Shampoo hipoalergénico, secado, cepillado y perfume suave.",
                basePrice = 15000.0,
                durationMinutes = 60,
                iconKey = "bath"
            ),
            ServiceEntity(
                name = "Baño + Higiénico",
                description = "Baño completo, despeje sanitario, almohadillas, uñas y oídos.",
                basePrice = 20000.0,
                durationMinutes = 75,
                iconKey = "hygiene"
            ),
            ServiceEntity(
                name = "Spa + Corte Completo",
                description = "Baño hidratante, corte a tijera o máquina según raza y acabado premium.",
                basePrice = 28000.0,
                durationMinutes = 120,
                iconKey = "cut"
            ),
            ServiceEntity(
                name = "Deslanado & Hidratación",
                description = "Tratamiento de doble capa para reducir caída y mascarilla nutritiva.",
                basePrice = 24000.0,
                durationMinutes = 90,
                iconKey = "brush"
            ),
            ServiceEntity(
                name = "Solo Uñas y Oídos",
                description = "Corte y limado de uñas + limpieza profunda de oídos.",
                basePrice = 7500.0,
                durationMinutes = 30,
                iconKey = "paws"
            )
        )
    }
}
