package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GalleryDao {
    @Query("SELECT * FROM gallery_items ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<GalleryItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: GalleryItemEntity): Long

    @Query("DELETE FROM gallery_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM gallery_items")
    suspend fun deleteAll()
}
