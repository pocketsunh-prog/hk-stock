package com.hkstock.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.hkstock.app.data.model.IndexCache
import com.hkstock.app.data.model.Stock
import com.hkstock.app.data.model.StockCache
import com.hkstock.app.data.model.StockPrice
import com.hkstock.app.data.model.User

@Database(
    entities = [User::class, Stock::class, StockPrice::class, StockCache::class, IndexCache::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun stockDao(): StockDao
    abstract fun stockCacheDao(): StockCacheDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "hkstock_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
