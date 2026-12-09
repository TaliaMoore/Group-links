package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AddLinkOutcome
import com.example.data.GroupLinkRepository
import com.example.data.local.GroupLinkEntity
import com.example.domain.JoinStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LinkFilter {
    ALL,
    PENDING,
    JOINED,
    NOT_JOINED,
}

sealed interface InputFeedback {
    data class Saved(val url: String) : InputFeedback
    data class Duplicate(val existingLink: GroupLinkEntity) : InputFeedback
    data object InvalidEmpty : InputFeedback
    data object InvalidFormat : InputFeedback
}

data class GroupLinksUiState(
    val allLinks: List<GroupLinkEntity> = emptyList(),
    val filteredLinks: List<GroupLinkEntity> = emptyList(),
    val linkInput: String = "",
    val labelInput: String = "",
    val searchQuery: String = "",
    val selectedFilter: LinkFilter = LinkFilter.ALL,
    val feedback: InputFeedback? = null,
    val highlightedDuplicateId: Long? = null,
    val totalCount: Int = 0,
    val joinedCount: Int = 0,
    val notJoinedCount: Int = 0,
    val pendingCount: Int = 0,
)

class GroupLinksViewModel(
    private val repository: GroupLinkRepository,
) : ViewModel() {

    private val linkInput = MutableStateFlow("")
    private val labelInput = MutableStateFlow("")
    private val searchQuery = MutableStateFlow("")
    private val selectedFilter = MutableStateFlow(LinkFilter.ALL)
    private val feedback = MutableStateFlow<InputFeedback?>(null)
    private val highlightedDuplicateId = MutableStateFlow<Long?>(null)

    private val formState = combine(
        linkInput,
        labelInput,
        searchQuery,
        selectedFilter,
        feedback,
    ) { link, label, query, filter, fb ->
        FormSnapshot(
            linkInput = link,
            labelInput = label,
            searchQuery = query,
            selectedFilter = filter,
            feedback = fb,
        )
    }

    val uiState: StateFlow<GroupLinksUiState> = combine(
        repository.observeAllLinks(),
        formState,
        highlightedDuplicateId,
    ) { links, form, duplicateId ->
        val joinedCount = links.count { it.joinStatus == JoinStatus.JOINED }
        val notJoinedCount = links.count { it.joinStatus == JoinStatus.NOT_JOINED }
        val pendingCount = links.count { it.joinStatus == JoinStatus.PENDING }

        val queryLower = form.searchQuery.trim().lowercase()
        val filtered = links.filter { entity ->
            val matchesFilter = when (form.selectedFilter) {
                LinkFilter.ALL -> true
                LinkFilter.PENDING -> entity.joinStatus == JoinStatus.PENDING
                LinkFilter.JOINED -> entity.joinStatus == JoinStatus.JOINED
                LinkFilter.NOT_JOINED -> entity.joinStatus == JoinStatus.NOT_JOINED
            }
            val matchesQuery = queryLower.isEmpty() ||
                entity.normalizedUrl.lowercase().contains(queryLower) ||
                entity.inviteCode.lowercase().contains(queryLower) ||
                entity.label.lowercase().contains(queryLower)
            matchesFilter && matchesQuery
        }

        GroupLinksUiState(
            allLinks = links,
            filteredLinks = filtered,
            linkInput = form.linkInput,
            labelInput = form.labelInput,
            searchQuery = form.searchQuery,
            selectedFilter = form.selectedFilter,
            feedback = form.feedback,
            highlightedDuplicateId = duplicateId,
            totalCount = links.size,
            joinedCount = joinedCount,
            notJoinedCount = notJoinedCount,
            pendingCount = pendingCount,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = GroupLinksUiState(),
    )

    fun onLinkInputChange(value: String) {
        linkInput.value = value
        if (feedback.value != null) {
            feedback.value = null
        }
        if (highlightedDuplicateId.value != null) {
            highlightedDuplicateId.value = null
        }
    }

    fun onLabelInputChange(value: String) {
        labelInput.value = value
    }

    fun onSearchQueryChange(value: String) {
        searchQuery.value = value
    }

    fun onFilterSelected(filter: LinkFilter) {
        selectedFilter.value = filter
    }

    fun dismissFeedback() {
        feedback.value = null
        highlightedDuplicateId.value = null
    }

    fun saveLink() {
        val rawUrl = linkInput.value
        val rawLabel = labelInput.value
        viewModelScope.launch {
            when (val outcome = repository.addLink(rawUrl, rawLabel)) {
                is AddLinkOutcome.Saved -> {
                    linkInput.value = ""
                    labelInput.value = ""
                    highlightedDuplicateId.value = null
                    feedback.value = InputFeedback.Saved(outcome.link.normalizedUrl)
                }

                is AddLinkOutcome.Duplicate -> {
                    feedback.value = InputFeedback.Duplicate(outcome.existingLink)
                    highlightedDuplicateId.value = outcome.existingLink.id
                    launch {
                        delay(2_500L)
                        if (highlightedDuplicateId.value == outcome.existingLink.id) {
                            highlightedDuplicateId.value = null
                        }
                    }
                }

                AddLinkOutcome.InvalidEmpty -> {
                    feedback.value = InputFeedback.InvalidEmpty
                }

                AddLinkOutcome.InvalidFormat -> {
                    feedback.value = InputFeedback.InvalidFormat
                }
            }
        }
    }

    fun onCheckBoxClicked(link: GroupLinkEntity) {
        val nextStatus = if (link.joinStatus == JoinStatus.JOINED) {
            JoinStatus.PENDING
        } else {
            JoinStatus.JOINED
        }
        viewModelScope.launch {
            repository.setJoinStatus(link.id, nextStatus)
        }
    }

    fun onXBoxClicked(link: GroupLinkEntity) {
        val nextStatus = if (link.joinStatus == JoinStatus.NOT_JOINED) {
            JoinStatus.PENDING
        } else {
            JoinStatus.NOT_JOINED
        }
        viewModelScope.launch {
            repository.setJoinStatus(link.id, nextStatus)
        }
    }

    fun deleteLink(link: GroupLinkEntity) {
        viewModelScope.launch {
            repository.deleteLink(link.id)
        }
    }

    fun restoreLink(link: GroupLinkEntity) {
        viewModelScope.launch {
            repository.restoreLink(link)
        }
    }

    private data class FormSnapshot(
        val linkInput: String,
        val labelInput: String,
        val searchQuery: String,
        val selectedFilter: LinkFilter,
        val feedback: InputFeedback?,
    )

    companion object {
        fun provideFactory(repository: GroupLinkRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    GroupLinksViewModel(repository)
                }
            }
    }
}
