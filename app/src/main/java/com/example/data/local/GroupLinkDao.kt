package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.domain.JoinStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface GroupLinkDao {
    @Query("SELECT * FROM group_links ORDER BY created_at DESC, id DESC")
    fun observeAllLinks(): Flow<List<GroupLinkEntity>>

    @Query("SELECT * FROM group_links WHERE normalized_url = :normalizedUrl LIMIT 1")
    suspend fun findByNormalizedUrl(normalizedUrl: String): GroupLinkEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(link: GroupLinkEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(link: GroupLinkEntity): Long

    @Query("UPDATE group_links SET join_status = :status, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateJoinStatus(id: Long, status: JoinStatus, updatedAt: Long)

    @Query("DELETE FROM group_links WHERE id = :id")
    suspend fun deleteById(id: Long)
}
