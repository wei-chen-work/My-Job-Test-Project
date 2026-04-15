package com.wayne.database.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.wayne.database.db.converter.DatabaseConverters
import com.wayne.database.db.dao.LocationDao
import com.wayne.database.db.dao.LocusDao
import com.wayne.database.db.dao.LocusTransactionDao
import com.wayne.database.db.entity.LocationEntity
import com.wayne.database.db.entity.LocusEntity

@Database(
    entities = [LocusEntity::class, LocationEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(DatabaseConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun locusDao(): LocusDao
    abstract fun locationDao(): LocationDao
    abstract fun locusTransactionDao(): LocusTransactionDao

//    companion object {
//        //資料表異動，並且保留原資料
//        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
//            override fun migrate(database: SupportSQLiteDatabase) {
//                // 在這裡編寫 SQL 語句來更新資料庫表結構
//                database.execSQL("ALTER TABLE users ADD COLUMN phone TEXT NOT NULL DEFAULT ''")
//            }
//        }
//    }
}