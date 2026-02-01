package com.example.studiaprojekt.data.database

import androidx.room.*
import com.example.studiaprojekt.data.model.WeatherRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherDao {
    @Query("SELECT * FROM weather_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<WeatherRecord>>
    
    @Query("SELECT * FROM weather_records WHERE id = :id")
    suspend fun getRecordById(id: Long): WeatherRecord?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: WeatherRecord): Long
    
    @Update
    suspend fun updateRecord(record: WeatherRecord)
    
    @Delete
    suspend fun deleteRecord(record: WeatherRecord)
    
    @Query("DELETE FROM weather_records WHERE id = :id")
    suspend fun deleteRecordById(id: Long)
}
