package com.example.taztdinova_zd2_v1

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface HealthDao {

    @Query("SELECT * FROM health_records WHERE owner = :owner ORDER BY id DESC")
    fun getRecordsByOwner(owner: String): List<HealthRecord>

    @Insert
    fun insertRecord(record: HealthRecord)

    @Delete
    fun deleteRecord(record: HealthRecord)
}
