package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val category: String,
    val priority: String, // "Tinggi", "Sedang", "Rendah"
    val dueDate: String,  // YYYY-MM-DD
    val dueTime: String,  // HH:MM
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val position: Int = 0
) : Serializable
