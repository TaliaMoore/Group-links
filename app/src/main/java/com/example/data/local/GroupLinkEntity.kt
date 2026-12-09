package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.domain.JoinStatus

@Entity(
    tableName = "group_links",
    indices = [
        Index(value = ["normalized_url"], unique = true),
    ],
)
data class GroupLinkEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "normalized_url")
    val normalizedUrl: String,
    @ColumnInfo(name = "invite_code")
    val inviteCode: String,
    @ColumnInfo(name = "label")
    val label: String = "",
    @ColumnInfo(name = "join_status")
    val joinStatus: JoinStatus = JoinStatus.PENDING,
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),
)
