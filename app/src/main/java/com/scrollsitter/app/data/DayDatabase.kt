package com.scrollsitter.app.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface DayDao {
    @Query("SELECT * FROM days ORDER BY epochDay")
    fun observeAll(): Flow<List<Day>>

    @Query("SELECT * FROM days WHERE epochDay = :epochDay")
    suspend fun get(epochDay: Long): Day?

    @Upsert
    suspend fun save(day: Day)
}

@Database(entities = [Day::class], version = 1)
abstract class DayDatabase : RoomDatabase() {
    abstract fun days(): DayDao
}
