package io.github.alissonjr98.mylibrary.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import io.github.alissonjr98.mylibrary.data.local.dao.BookDao
import io.github.alissonjr98.mylibrary.data.local.dao.PriceRecordDao
import io.github.alissonjr98.mylibrary.data.local.dao.ReadingGoalDao
import io.github.alissonjr98.mylibrary.data.local.entity.BookEntity
import io.github.alissonjr98.mylibrary.data.local.entity.PriceRecordEntity
import io.github.alissonjr98.mylibrary.data.local.entity.ReadingGoalEntity

@Database(
    entities = [
        BookEntity::class,
        PriceRecordEntity::class,
        ReadingGoalEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class MyLibraryDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun priceRecordDao(): PriceRecordDao
    abstract fun readingGoalDao(): ReadingGoalDao

    companion object {
        const val DATABASE_NAME = "my_library.db"
        val MIGRATIONS: Array<Migration> = emptyArray()
    }
}
