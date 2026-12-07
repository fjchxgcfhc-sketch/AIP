package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gallery_items")
data class GalleryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val filePath: String,
    val prompt: String,
    val styleName: String,
    val sourceType: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)
