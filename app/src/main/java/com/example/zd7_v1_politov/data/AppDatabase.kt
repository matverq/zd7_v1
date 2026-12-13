package com.example.zd7_v1_politov.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Tour::class, Client::class, Order::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tourDao(): TourDao
    abstract fun clientDao(): ClientDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "travel_db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                val dbInstance = getDatabase(context)
                                dbInstance.tourDao().insertTour(Tour(countryName = "Egypt", title = "Sharm El-Sheikh Resort", price = 50000.0))
                                dbInstance.tourDao().insertTour(Tour(countryName = "Turkey", title = "All Inclusive Antalya", price = 40000.0))
                                dbInstance.tourDao().insertTour(Tour(countryName = "Egypt", title = "Cairo Excursions", price = 30000.0))
                                dbInstance.tourDao().insertTour(Tour(countryName = "Italy", title = "Rome Historical Tour", price = 65000.0))
                                dbInstance.tourDao().insertTour(Tour(countryName = "Spain", title = "Barcelona Beach Holiday", price = 70000.0))
                                dbInstance.tourDao().insertTour(Tour(countryName = "Turkey", title = "Istanbul City Break", price = 35000.0))

                                dbInstance.clientDao().insertClient(Client(fullName = "John Doe", discount = 5))
                                dbInstance.clientDao().insertClient(Client(fullName = "Anna Smith", discount = 10))
                                dbInstance.clientDao().insertClient(Client(fullName = "Ivan Ivanov", discount = 15))

                                dbInstance.orderDao().insertOrder(Order(clientId = 1, tourId = 1))
                                dbInstance.orderDao().insertOrder(Order(clientId = 1, tourId = 2))
                                dbInstance.orderDao().insertOrder(Order(clientId = 2, tourId = 4))
                            }
                        }
                    }).build()
                INSTANCE = instance
                instance
            }
        }
    }
}