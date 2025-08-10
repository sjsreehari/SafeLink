package com.example.safelink20

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val msgId: String,
    @ColumnInfo val srcId: String,
    @ColumnInfo val dstId: String,
    @ColumnInfo val ttl: Int,
    @ColumnInfo val text: String,
    @ColumnInfo val timestamp: Long
)

