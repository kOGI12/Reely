package com.example.reely

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface SavedReelDao {

    @Insert
    fun insert(reel: SavedReel): Long

    @Query("SELECT * FROM saved_reels ORDER BY createdAt DESC, id DESC")
    fun getAll(): List<SavedReel>

    @Query("SELECT * FROM saved_reels WHERE id = :reelId LIMIT 1")
    fun getById(reelId: Long): SavedReel?

    @Delete
    fun delete(reel: SavedReel): Int
}