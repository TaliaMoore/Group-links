package com.example.data

import com.example.data.local.GroupLinkDao
import com.example.data.local.GroupLinkEntity
import com.example.domain.JoinStatus
import com.example.domain.ParsedWhatsAppLink
import com.example.domain.WhatsAppLinkNormalizer
import kotlinx.coroutines.flow.Flow

sealed interface AddLinkOutcome {
    data class Saved(val link: GroupLinkEntity) : AddLinkOutcome
    data class Duplicate(val existingLink: GroupLinkEntity) : AddLinkOutcome
    data object InvalidEmpty : AddLinkOutcome
    data object InvalidFormat : AddLinkOutcome
}

class GroupLinkRepository(
    private val dao: GroupLinkDao,
) {
    fun observeAllLinks(): Flow<List<GroupLinkEntity>> = dao.observeAllLinks()

    suspend fun addLink(rawInput: String, rawLabel: String = ""): AddLinkOutcome {
        return when (val parsed = WhatsAppLinkNormalizer.parse(rawInput)) {
            ParsedWhatsAppLink.Empty -> AddLinkOutcome.InvalidEmpty
            ParsedWhatsAppLink.Invalid -> AddLinkOutcome.InvalidFormat
            is ParsedWhatsAppLink.Valid -> {
                val existing = dao.findByNormalizedUrl(parsed.normalizedUrl)
                if (existing != null) {
                    return AddLinkOutcome.Duplicate(existing)
                }
                val now = System.currentTimeMillis()
                val entity = GroupLinkEntity(
                    normalizedUrl = parsed.normalizedUrl,
                    inviteCode = parsed.inviteCode,
                    label = rawLabel.trim(),
                    joinStatus = JoinStatus.PENDING,
                    createdAt = now,
                    updatedAt = now,
                )
                val insertedId = dao.insertIgnore(entity)
                if (insertedId == -1L) {
                    val concurrentExisting = dao.findByNormalizedUrl(parsed.normalizedUrl)
                    if (concurrentExisting != null) {
                        AddLinkOutcome.Duplicate(concurrentExisting)
                    } else {
                        AddLinkOutcome.Saved(entity)
                    }
                } else {
                    AddLinkOutcome.Saved(entity.copy(id = insertedId))
                }
            }
        }
    }

    suspend fun setJoinStatus(id: Long, status: JoinStatus) {
        dao.updateJoinStatus(
            id = id,
            status = status,
            updatedAt = System.currentTimeMillis(),
        )
    }

    suspend fun deleteLink(id: Long) {
        dao.deleteById(id)
    }

    suspend fun restoreLink(link: GroupLinkEntity) {
        dao.upsert(link)
    }
}
