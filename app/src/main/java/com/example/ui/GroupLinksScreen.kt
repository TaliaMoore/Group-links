package com.example.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AddLink
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.GroupLinkEntity
import com.example.domain.JoinStatus
import com.example.ui.theme.LocalStatusColors
import kotlinx.coroutines.launch

@Composable
fun GroupLinksScreen(
    viewModel: GroupLinksViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val listState = rememberLazyListState()

    val copiedMsg = stringResource(R.string.msg_copied)
    val noBrowserMsg = stringResource(R.string.msg_no_browser)
    val deletedMsg = stringResource(R.string.msg_deleted)
    val undoLabel = stringResource(R.string.action_undo)

    LaunchedEffect(uiState.highlightedDuplicateId) {
        val dupId = uiState.highlightedDuplicateId ?: return@LaunchedEffect
        val indexInFiltered = uiState.filteredLinks.indexOfFirst { it.id == dupId }
        if (indexInFiltered >= 0) {
            listState.animateScrollToItem(indexInFiltered + 2)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
            ) {
                HeaderSection(
                    totalCount = uiState.totalCount,
                    joinedCount = uiState.joinedCount,
                    notJoinedCount = uiState.notJoinedCount,
                )

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("links_list"),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = 28.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(key = "add_link_card") {
                        AddLinkCard(
                            linkInput = uiState.linkInput,
                            labelInput = uiState.labelInput,
                            feedback = uiState.feedback,
                            onLinkChange = viewModel::onLinkInputChange,
                            onLabelChange = viewModel::onLabelInputChange,
                            onPasteClick = {
                                val clipText = clipboardManager.getText()?.text.orEmpty()
                                if (clipText.isNotBlank()) {
                                    viewModel.onLinkInputChange(clipText)
                                }
                            },
                            onSaveClick = {
                                focusManager.clearFocus()
                                viewModel.saveLink()
                            },
                            onDismissFeedback = viewModel::dismissFeedback,
                        )
                    }

                    if (uiState.totalCount > 0) {
                        item(key = "filter_and_search") {
                            FilterAndSearchSection(
                                selectedFilter = uiState.selectedFilter,
                                searchQuery = uiState.searchQuery,
                                totalCount = uiState.totalCount,
                                pendingCount = uiState.pendingCount,
                                joinedCount = uiState.joinedCount,
                                notJoinedCount = uiState.notJoinedCount,
                                onFilterSelected = viewModel::onFilterSelected,
                                onSearchQueryChange = viewModel::onSearchQueryChange,
                            )
                        }
                    }

                    if (uiState.filteredLinks.isEmpty()) {
                        item(key = "empty_state") {
                            EmptyLinksState(
                                isFilteredEmpty = uiState.totalCount > 0,
                            )
                        }
                    } else {
                        items(
                            items = uiState.filteredLinks,
                            key = { it.id },
                        ) { link ->
                            GroupLinkCard(
                                link = link,
                                isDuplicateHighlighted = uiState.highlightedDuplicateId == link.id,
                                onCheckClick = { viewModel.onCheckBoxClicked(link) },
                                onXClick = { viewModel.onXBoxClicked(link) },
                                onOpenClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link.normalizedUrl))
                                    try {
                                        context.startActivity(intent)
                                    } catch (_: ActivityNotFoundException) {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(noBrowserMsg)
                                        }
                                    }
                                },
                                onCopyClick = {
                                    clipboardManager.setText(AnnotatedString(link.normalizedUrl))
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(copiedMsg)
                                    }
                                },
                                onDeleteClick = {
                                    viewModel.deleteLink(link)
                                    coroutineScope.launch {
                                        val result = snackbarHostState.showSnackbar(
                                            message = deletedMsg,
                                            actionLabel = undoLabel,
                                            duration = SnackbarDuration.Short,
                                        )
                                        if (result == SnackbarResult.ActionPerformed) {
                                            viewModel.restoreLink(link)
                                        }
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderSection(
    totalCount: Int,
    joinedCount: Int,
    notJoinedCount: Int,
) {
    val primary = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val statusColors = LocalStatusColors.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                primaryContainer.copy(alpha = 0.42f),
                                Color.Transparent,
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, size.height),
                        ),
                    )
                }
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.app_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = primary.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, primary.copy(alpha = 0.22f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storage,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = primary,
                        )
                        Text(
                            text = stringResource(R.string.local_storage_badge),
                            style = MaterialTheme.typography.labelMedium,
                            color = primary,
                        )
                    }
                }
            }

            if (totalCount > 0) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HeaderStatPill(
                        label = stringResource(R.string.filter_all),
                        count = totalCount,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    HeaderStatPill(
                        label = stringResource(R.string.status_joined),
                        count = joinedCount,
                        containerColor = statusColors.joinedCardTint,
                        contentColor = statusColors.joinedHighlight,
                        modifier = Modifier.weight(1f),
                    )
                    HeaderStatPill(
                        label = stringResource(R.string.filter_not_joined),
                        count = notJoinedCount,
                        containerColor = statusColors.notJoinedCardTint,
                        contentColor = statusColors.notJoinedHighlight,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderStatPill(
    label: String,
    count: Int,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleSmall,
                color = contentColor,
            )
        }
    }
}

@Composable
private fun AddLinkCard(
    linkInput: String,
    labelInput: String,
    feedback: InputFeedback?,
    onLinkChange: (String) -> Unit,
    onLabelChange: (String) -> Unit,
    onPasteClick: () -> Unit,
    onSaveClick: () -> Unit,
    onDismissFeedback: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddLink,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    text = stringResource(R.string.add_link_section_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            OutlinedTextField(
                value = linkInput,
                onValueChange = onLinkChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("link_input"),
                label = { Text(stringResource(R.string.link_input_label)) },
                placeholder = { Text(stringResource(R.string.link_input_placeholder)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Link,
                        contentDescription = null,
                    )
                },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (linkInput.isNotEmpty()) {
                            IconButton(
                                onClick = { onLinkChange("") },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("clear_link_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Clear,
                                    contentDescription = stringResource(R.string.clear_input_cd),
                                )
                            }
                        }
                        IconButton(
                            onClick = onPasteClick,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("paste_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentPaste,
                                contentDescription = stringResource(R.string.paste_button_cd),
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = { onSaveClick() },
                ),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = labelInput,
                    onValueChange = onLabelChange,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("label_input"),
                    label = { Text(stringResource(R.string.label_input_label)) },
                    placeholder = { Text(stringResource(R.string.label_input_placeholder)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onSaveClick() }),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                )

                Button(
                    onClick = onSaveClick,
                    modifier = Modifier
                        .height(56.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("save_link_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                ) {
                    Text(
                        text = stringResource(R.string.save_link_button),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            AnimatedVisibility(
                visible = feedback != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                feedback?.let { fb ->
                    FeedbackBanner(
                        feedback = fb,
                        onDismiss = onDismissFeedback,
                    )
                }
            }
        }
    }
}

@Composable
private fun FeedbackBanner(
    feedback: InputFeedback,
    onDismiss: () -> Unit,
) {
    val statusColors = LocalStatusColors.current
    val (bg, fg, icon, message, tag) = when (feedback) {
        is InputFeedback.Saved -> FeedbackStyle(
            bg = statusColors.joinedCardTint,
            fg = statusColors.joinedHighlight,
            icon = Icons.Rounded.CheckCircle,
            message = stringResource(R.string.msg_saved),
            tag = "feedback_saved",
        )

        is InputFeedback.Duplicate -> FeedbackStyle(
            bg = MaterialTheme.colorScheme.tertiaryContainer,
            fg = MaterialTheme.colorScheme.onTertiaryContainer,
            icon = Icons.Rounded.WarningAmber,
            message = stringResource(R.string.msg_duplicate),
            tag = "feedback_duplicate",
        )

        InputFeedback.InvalidEmpty -> FeedbackStyle(
            bg = MaterialTheme.colorScheme.errorContainer,
            fg = MaterialTheme.colorScheme.onErrorContainer,
            icon = Icons.Rounded.ErrorOutline,
            message = stringResource(R.string.msg_invalid_empty),
            tag = "feedback_invalid_empty",
        )

        InputFeedback.InvalidFormat -> FeedbackStyle(
            bg = MaterialTheme.colorScheme.errorContainer,
            fg = MaterialTheme.colorScheme.onErrorContainer,
            icon = Icons.Rounded.ErrorOutline,
            message = stringResource(R.string.msg_invalid_format),
            tag = "feedback_invalid_format",
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag),
        shape = RoundedCornerShape(12.dp),
        color = bg,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = fg,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

private data class FeedbackStyle(
    val bg: Color,
    val fg: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val message: String,
    val tag: String,
)

@Composable
private fun FilterAndSearchSection(
    selectedFilter: LinkFilter,
    searchQuery: String,
    totalCount: Int,
    pendingCount: Int,
    joinedCount: Int,
    notJoinedCount: Int,
    onFilterSelected: (LinkFilter) -> Unit,
    onSearchQueryChange: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                LinkFilterChip(
                    selected = selectedFilter == LinkFilter.ALL,
                    label = "${stringResource(R.string.filter_all)} ($totalCount)",
                    onClick = { onFilterSelected(LinkFilter.ALL) },
                    testTag = "filter_all",
                )
            }
            item {
                LinkFilterChip(
                    selected = selectedFilter == LinkFilter.PENDING,
                    label = "${stringResource(R.string.filter_pending)} ($pendingCount)",
                    onClick = { onFilterSelected(LinkFilter.PENDING) },
                    testTag = "filter_pending",
                )
            }
            item {
                LinkFilterChip(
                    selected = selectedFilter == LinkFilter.JOINED,
                    label = "${stringResource(R.string.filter_joined)} ($joinedCount)",
                    onClick = { onFilterSelected(LinkFilter.JOINED) },
                    testTag = "filter_joined",
                )
            }
            item {
                LinkFilterChip(
                    selected = selectedFilter == LinkFilter.NOT_JOINED,
                    label = "${stringResource(R.string.filter_not_joined)} ($notJoinedCount)",
                    onClick = { onFilterSelected(LinkFilter.NOT_JOINED) },
                    testTag = "filter_not_joined",
                )
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_input"),
            placeholder = { Text(stringResource(R.string.search_placeholder)) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = stringResource(R.string.clear_input_cd),
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
        )
    }
}

@Composable
private fun LinkFilterChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    testTag: String,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag),
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    )
}

@Composable
private fun GroupLinkCard(
    link: GroupLinkEntity,
    isDuplicateHighlighted: Boolean,
    onCheckClick: () -> Unit,
    onXClick: () -> Unit,
    onOpenClick: () -> Unit,
    onCopyClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val statusColors = LocalStatusColors.current

    val targetContainerColor = when {
        isDuplicateHighlighted -> MaterialTheme.colorScheme.tertiaryContainer
        link.joinStatus == JoinStatus.JOINED -> statusColors.joinedCardTint
        link.joinStatus == JoinStatus.NOT_JOINED -> statusColors.notJoinedCardTint
        else -> MaterialTheme.colorScheme.surface
    }
    val targetBorderColor = when {
        isDuplicateHighlighted -> MaterialTheme.colorScheme.tertiary
        link.joinStatus == JoinStatus.JOINED -> statusColors.joinedBorder
        link.joinStatus == JoinStatus.NOT_JOINED -> statusColors.notJoinedBorder
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    val containerColor by animateColorAsState(targetValue = targetContainerColor, label = "cardBg")
    val borderColor by animateColorAsState(targetValue = targetBorderColor, label = "cardBorder")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("link_card_${link.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(
            width = if (link.joinStatus == JoinStatus.PENDING && !isDuplicateHighlighted) 1.dp else 1.5.dp,
            color = borderColor,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (link.label.isNotBlank()) {
                        Text(
                            text = link.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                    StatusBadge(joinStatus = link.joinStatus)
                }

                Text(
                    text = link.normalizedUrl,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, lineHeight = 17.sp),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    IconButton(
                        onClick = onOpenClick,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("open_link_${link.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = stringResource(R.string.open_link_cd),
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    IconButton(
                        onClick = onCopyClick,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("copy_link_${link.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.copy_link_cd),
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("delete_link_${link.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.delete_link_cd),
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Two tactile status boxes beside the link: Check (Joined) and X (Could not join)
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusActionBox(
                    isSelected = link.joinStatus == JoinStatus.JOINED,
                    selectedColor = statusColors.joinedHighlight,
                    onSelectedColor = statusColors.onJoinedHighlight,
                    unselectedBorderColor = statusColors.joinedHighlight.copy(alpha = 0.45f),
                    icon = Icons.Rounded.Check,
                    caption = stringResource(R.string.filter_joined),
                    contentDescription = stringResource(R.string.check_box_cd),
                    testTag = "check_box_${link.id}",
                    onClick = onCheckClick,
                )

                StatusActionBox(
                    isSelected = link.joinStatus == JoinStatus.NOT_JOINED,
                    selectedColor = statusColors.notJoinedHighlight,
                    onSelectedColor = statusColors.onNotJoinedHighlight,
                    unselectedBorderColor = statusColors.notJoinedHighlight.copy(alpha = 0.45f),
                    icon = Icons.Rounded.Close,
                    caption = stringResource(R.string.filter_not_joined),
                    contentDescription = stringResource(R.string.x_box_cd),
                    testTag = "x_box_${link.id}",
                    onClick = onXClick,
                )
            }
        }
    }
}

@Composable
private fun StatusActionBox(
    isSelected: Boolean,
    selectedColor: Color,
    onSelectedColor: Color,
    unselectedBorderColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    caption: String,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit,
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) selectedColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        label = "statusBoxBg",
    )
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) onSelectedColor else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "statusBoxIcon",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) selectedColor else unselectedBorderColor,
        label = "statusBoxBorder",
    )
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.06f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "statusBoxScale",
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .scale(scale)
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(bgColor)
                .border(
                    width = if (isSelected) 2.dp else 1.5.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(12.dp),
                )
                .semantics {
                    this.selected = isSelected
                    this.contentDescription = contentDescription
                }
                .clickable(
                    role = Role.Button,
                    onClick = onClick,
                )
                .testTag(testTag),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(26.dp),
            )
        }
        Text(
            text = caption,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 10.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (isSelected) selectedColor else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun StatusBadge(joinStatus: JoinStatus) {
    val statusColors = LocalStatusColors.current
    val (label, bg, fg) = when (joinStatus) {
        JoinStatus.JOINED -> Triple(
            stringResource(R.string.status_joined),
            statusColors.joinedHighlight.copy(alpha = 0.14f),
            statusColors.joinedHighlight,
        )

        JoinStatus.NOT_JOINED -> Triple(
            stringResource(R.string.status_not_joined),
            statusColors.notJoinedHighlight.copy(alpha = 0.14f),
            statusColors.notJoinedHighlight,
        )

        JoinStatus.PENDING -> Triple(
            stringResource(R.string.status_pending),
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    Surface(
        shape = CircleShape,
        color = bg,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun EmptyLinksState(
    isFilteredEmpty: Boolean,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .testTag("empty_state"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!isFilteredEmpty) {
                Image(
                    painter = painterResource(id = R.drawable.img_empty_links_1796845676076),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .height(170.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop,
                )
            }
            Text(
                text = stringResource(
                    if (isFilteredEmpty) R.string.empty_filtered_title else R.string.empty_title,
                ),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(
                    if (isFilteredEmpty) R.string.empty_filtered_body else R.string.empty_body,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
