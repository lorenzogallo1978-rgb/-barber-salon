package com.barber.salon.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.barber.salon.data.local.converter.DateTimeConverters
import com.barber.salon.data.local.dao.AppointmentDao
import com.barber.salon.data.local.dao.BlockedSlotDao
import com.barber.salon.data.local.dao.CustomerDao
import com.barber.salon.data.local.dao.SalonSettingsDao
import com.barber.salon.data.local.entity.AppointmentEntity
import com.barber.salon.data.local.entity.BlockedSlotEntity
import com.barber.salon.data.local.entity.CustomerEntity
import com.barber.salon.data.local.entity.SalonSettingsEntity

@Database(
    entities = [
        AppointmentEntity::class,
        CustomerEntity::class,
        BlockedSlotEntity::class,
        SalonSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(DateTimeConverters::class)
abstract class BarberDatabase : RoomDatabase() {

    abstract fun appointmentDao(): AppointmentDao
    abstract fun customerDao(): CustomerDao
    abstract fun blockedSlotDao(): BlockedSlotDao
    abstract fun salonSettingsDao(): SalonSettingsDao

    companion object {
        @Volatile
        private var INSTANCE: BarberDatabase? = null

        fun getDatabase(context: Context): BarberDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BarberDatabase::class.java,
                    "barber_salah_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
