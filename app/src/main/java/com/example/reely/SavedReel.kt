package com.example.reely

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_reels")
data class SavedReel(
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0,
    var topic: String = "",
    var category: String = "",
    var style: String = "",
    var filmingGuide: String = "",
    var caption: String = "",
    var hashtags: String = "",
    var createdAt: Long = 0
)