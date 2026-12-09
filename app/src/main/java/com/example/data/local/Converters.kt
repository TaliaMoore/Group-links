package com.example.data.local

import androidx.room.TypeConverter
import com.example.domain.JoinStatus

class Converters {
    @TypeConverter
    fun fromJoinStatus(status: JoinStatus): String = status.name

    @TypeConverter
    fun toJoinStatus(raw: String): JoinStatus =
        enumValues<JoinStatus>().firstOrNull { it.name == raw } ?: JoinStatus.PENDING
}
