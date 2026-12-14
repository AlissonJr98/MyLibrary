package io.github.alissonjr98.mylibrary.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import io.github.alissonjr98.mylibrary.data.local.entity.PriceRecordEntity
import io.github.alissonjr98.mylibrary.data.local.entity.ReadingGoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PriceRecordDao {
    @Query("SELECT * FROM price_records WHERE book_id = :bookId ORDER BY recorded_at DESC")
    fun observePricesForBook(bookId: Long): Flow<List<PriceRecordEntity>>

    @Query("SELECT * FROM price_records")
    suspend fun getAllOnce(): List<PriceRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: PriceRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<PriceRecordEntity>)

    @Delete
    suspend fun delete(record: PriceRecordEntity)
}

@Dao
interface ReadingGoalDao {
    @Query("SELECT * FROM reading_goals WHERE year = :year")
    fun observeGoal(year: Int): Flow<ReadingGoalEntity?>

    @Query("SELECT * FROM reading_goals")
    suspend fun getAllOnce(): List<ReadingGoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(goal: ReadingGoalEntity)
}
