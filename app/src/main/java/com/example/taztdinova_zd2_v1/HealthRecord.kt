package com.example.taztdinova_zd2_v1

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "health_records")
data class HealthRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val owner: String,
    val recordType: String,
    val recordValue: String
)
