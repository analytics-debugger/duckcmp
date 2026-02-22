package com.analyticsdebugger.cmp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.analyticsdebugger.cmp.DuckCMP
import com.analyticsdebugger.cmp.model.*

@Composable
fun ConsentDialog(
    config: ConsentConfig,
    currentResult: ConsentResult?,
    onAcceptAll: () -> Unit,
    onRejectAll: () -> Unit,
    onSaveChoices: (Map<Int, Boolean>) -> Unit,
    onDismiss: () -> Unit
) {
    val theme = config.theme
    val radius = theme.cornerRadius.dp

    // Track toggle states — pre-populate from saved consent
    val toggleStates = remember {
        mutableStateMapOf<Int, Boolean>().apply {
            config.categories.forEach { cat ->
                this[cat.id] = when {
                    cat.isRequired -> true
                    currentResult != null -> currentResult.hasConsent(cat.id)
                    else -> false
                }
            }
        }
    }

    // Banner layout starts collapsed (no toggles), others follow config
    var showDetails by remember {
        mutableStateOf(
            when (config.layout) {
                ConsentLayout.BANNER -> false
                else -> config.showCategoryToggles
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.overlayComposeColor)
            .then(
                if (config.requireConsent) Modifier
                else Modifier.clickable(onClick = onDismiss)
            ),
        contentAlignment = when (config.layout) {
            ConsentLayout.BANNER -> Alignment.BottomCenter
            ConsentLayout.BOTTOM_SHEET -> Alignment.BottomCenter
            ConsentLayout.FULLSCREEN -> Alignment.TopCenter
            ConsentLayout.POPUP -> Alignment.Center
        }
    ) {
        when (config.layout) {
            ConsentLayout.POPUP -> PopupContent(config, theme, radius, toggleStates, showDetails, { showDetails = it }, onAcceptAll, onRejectAll, onSaveChoices)
            ConsentLayout.BANNER -> BannerContent(config, theme, radius, toggleStates, showDetails, { showDetails = it }, onAcceptAll, onRejectAll, onSaveChoices)
            ConsentLayout.BOTTOM_SHEET -> BottomSheetContent(config, theme, radius, toggleStates, showDetails, { showDetails = it }, onAcceptAll, onRejectAll, onSaveChoices)
            ConsentLayout.FULLSCREEN -> FullscreenContent(config, theme, toggleStates, showDetails, { showDetails = it }, onAcceptAll, onRejectAll, onSaveChoices)
        }
    }
}

// ── POPUP ─────────────────────────────────────────────────────────────────────

@Composable
private fun PopupContent(
    config: ConsentConfig, theme: ConsentTheme, radius: androidx.compose.ui.unit.Dp,
    toggleStates: MutableMap<Int, Boolean>, showDetails: Boolean, setShowDetails: (Boolean) -> Unit,
    onAcceptAll: () -> Unit, onRejectAll: () -> Unit, onSaveChoices: (Map<Int, Boolean>) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .clickable(enabled = false, onClick = {}),
        shape = RoundedCornerShape(radius),
        colors = CardDefaults.cardColors(containerColor = theme.backgroundComposeColor)
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .heightIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
        ) {
            DialogHeader(config, theme)
            if (showDetails) {
                CategoryToggles(config, theme, toggleStates)
                Spacer(modifier = Modifier.height(16.dp))
            }
            ButtonsColumn(config, theme, radius, toggleStates, showDetails, setShowDetails, onAcceptAll, onRejectAll, onSaveChoices)
        }
    }
}

// ── BANNER ────────────────────────────────────────────────────────────────────

@Composable
private fun BannerContent(
    config: ConsentConfig, theme: ConsentTheme, radius: androidx.compose.ui.unit.Dp,
    toggleStates: MutableMap<Int, Boolean>, showDetails: Boolean, setShowDetails: (Boolean) -> Unit,
    onAcceptAll: () -> Unit, onRejectAll: () -> Unit, onSaveChoices: (Map<Int, Boolean>) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = false, onClick = {}),
        shape = RoundedCornerShape(topStart = radius, topEnd = radius, bottomStart = 0.dp, bottomEnd = 0.dp),
        colors = CardDefaults.cardColors(containerColor = theme.backgroundComposeColor)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Drag handle indicator
            DragHandle(theme, Modifier.align(Alignment.CenterHorizontally))

            Text(
                text = config.dialogTitle,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = theme.titleComposeColor
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = config.dialogMessage,
                fontSize = 13.sp,
                color = theme.textComposeColor,
                lineHeight = 18.sp,
                maxLines = if (showDetails) Int.MAX_VALUE else 2
            )

            if (showDetails) {
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .heightIn(max = 200.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    CategoryToggles(config, theme, toggleStates)
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Banner uses compact side-by-side for accept/reject, stacked for others
            BannerButtons(config, theme, radius, toggleStates, showDetails, setShowDetails, onAcceptAll, onRejectAll, onSaveChoices)
        }
    }
}

// ── BOTTOM SHEET ──────────────────────────────────────────────────────────────

@Composable
private fun BottomSheetContent(
    config: ConsentConfig, theme: ConsentTheme, radius: androidx.compose.ui.unit.Dp,
    toggleStates: MutableMap<Int, Boolean>, showDetails: Boolean, setShowDetails: (Boolean) -> Unit,
    onAcceptAll: () -> Unit, onRejectAll: () -> Unit, onSaveChoices: (Map<Int, Boolean>) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.85f)
            .clickable(enabled = false, onClick = {}),
        shape = RoundedCornerShape(topStart = radius, topEnd = radius, bottomStart = 0.dp, bottomEnd = 0.dp),
        colors = CardDefaults.cardColors(containerColor = theme.backgroundComposeColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            DragHandle(theme, Modifier.align(Alignment.CenterHorizontally))

            DialogHeader(config, theme)

            // Scrollable categories fill available space
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                if (showDetails) {
                    CategoryToggles(config, theme, toggleStates)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Fixed bottom buttons
            ButtonsColumn(config, theme, radius, toggleStates, showDetails, setShowDetails, onAcceptAll, onRejectAll, onSaveChoices)
        }
    }
}

// ── FULLSCREEN ────────────────────────────────────────────────────────────────

@Composable
private fun FullscreenContent(
    config: ConsentConfig, theme: ConsentTheme,
    toggleStates: MutableMap<Int, Boolean>, showDetails: Boolean, setShowDetails: (Boolean) -> Unit,
    onAcceptAll: () -> Unit, onRejectAll: () -> Unit, onSaveChoices: (Map<Int, Boolean>) -> Unit
) {
    val radius = theme.cornerRadius.dp

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .clickable(enabled = false, onClick = {}),
        color = theme.backgroundComposeColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            DialogHeader(config, theme)

            // Scrollable categories fill available space
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                if (showDetails) {
                    CategoryToggles(config, theme, toggleStates)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Fixed bottom buttons
            ButtonsColumn(config, theme, radius, toggleStates, showDetails, setShowDetails, onAcceptAll, onRejectAll, onSaveChoices)
        }
    }
}

// ── SHARED COMPONENTS ─────────────────────────────────────────────────────────

@Composable
private fun DragHandle(theme: ConsentTheme, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(bottom = 12.dp)
            .width(40.dp)
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(theme.textComposeColor.copy(alpha = 0.2f))
    )
}

@Composable
private fun DialogHeader(config: ConsentConfig, theme: ConsentTheme) {
    Text(
        text = config.dialogTitle,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = theme.titleComposeColor
    )

    Spacer(modifier = Modifier.height(12.dp))

    Text(
        text = config.dialogMessage,
        fontSize = 14.sp,
        color = theme.textComposeColor,
        lineHeight = 20.sp
    )

    Spacer(modifier = Modifier.height(20.dp))
}

@Composable
private fun CategoryToggles(config: ConsentConfig, theme: ConsentTheme, toggleStates: MutableMap<Int, Boolean>) {
    config.categories.forEach { category ->
        CategoryToggleRow(
            category = category,
            isEnabled = toggleStates[category.id] ?: category.isRequired,
            onToggle = { enabled ->
                if (!category.isRequired) {
                    toggleStates[category.id] = enabled
                }
            },
            theme = theme
        )
        if (category != config.categories.last()) {
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                color = theme.textComposeColor.copy(alpha = 0.1f)
            )
        }
    }
}

/**
 * Renders buttons in the order defined by config.buttons.
 * Only buttons present in the list are shown.
 * SAVE_CHOICES and MANAGE are conditional on showDetails state.
 */
@Composable
private fun ButtonsColumn(
    config: ConsentConfig, theme: ConsentTheme, radius: androidx.compose.ui.unit.Dp,
    toggleStates: MutableMap<Int, Boolean>, showDetails: Boolean, setShowDetails: (Boolean) -> Unit,
    onAcceptAll: () -> Unit, onRejectAll: () -> Unit, onSaveChoices: (Map<Int, Boolean>) -> Unit
) {
    config.buttons.forEach { button ->
        when (button) {
            ConsentButton.ACCEPT_ALL -> {
                Button(
                    onClick = onAcceptAll,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(radius),
                    colors = ButtonDefaults.buttonColors(containerColor = theme.primaryComposeColor)
                ) {
                    Text(config.acceptAllLabel, color = theme.buttonTextComposeColor, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            ConsentButton.REJECT_ALL -> {
                OutlinedButton(
                    onClick = onRejectAll,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(radius),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = theme.secondaryButtonTextComposeColor)
                ) {
                    Text(config.rejectAllLabel, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            ConsentButton.SAVE_CHOICES -> {
                if (showDetails) {
                    Button(
                        onClick = { onSaveChoices(toggleStates.toMap()) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(radius),
                        colors = ButtonDefaults.buttonColors(containerColor = theme.primaryComposeColor)
                    ) {
                        Text(config.saveChoicesLabel, color = theme.buttonTextComposeColor, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
            ConsentButton.MANAGE -> {
                if (!showDetails) {
                    TextButton(
                        onClick = { setShowDetails(true) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(config.manageLabel, color = theme.secondaryButtonTextComposeColor)
                    }
                }
            }
        }
    }
}

/**
 * Banner variant: accept/reject side-by-side, others stacked.
 */
@Composable
private fun BannerButtons(
    config: ConsentConfig, theme: ConsentTheme, radius: androidx.compose.ui.unit.Dp,
    toggleStates: MutableMap<Int, Boolean>, showDetails: Boolean, setShowDetails: (Boolean) -> Unit,
    onAcceptAll: () -> Unit, onRejectAll: () -> Unit, onSaveChoices: (Map<Int, Boolean>) -> Unit
) {
    val hasAccept = ConsentButton.ACCEPT_ALL in config.buttons
    val hasReject = ConsentButton.REJECT_ALL in config.buttons

    // Save Choices first (if toggled on and in list)
    if (showDetails && ConsentButton.SAVE_CHOICES in config.buttons) {
        Button(
            onClick = { onSaveChoices(toggleStates.toMap()) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(radius),
            colors = ButtonDefaults.buttonColors(containerColor = theme.primaryComposeColor)
        ) {
            Text(config.saveChoicesLabel, color = theme.buttonTextComposeColor, fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.height(4.dp))
    }

    // Accept + Reject side-by-side when both present
    if (hasAccept && hasReject) {
        // Respect config order: which comes first?
        val acceptFirst = config.buttons.indexOf(ConsentButton.ACCEPT_ALL) < config.buttons.indexOf(ConsentButton.REJECT_ALL)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (acceptFirst) {
                AcceptButton(Modifier.weight(1f), config, theme, radius, onAcceptAll, compact = true)
                RejectButton(Modifier.weight(1f), config, theme, radius, onRejectAll, compact = true)
            } else {
                RejectButton(Modifier.weight(1f), config, theme, radius, onRejectAll, compact = true)
                AcceptButton(Modifier.weight(1f), config, theme, radius, onAcceptAll, compact = true)
            }
        }
    } else {
        if (hasAccept) AcceptButton(Modifier.fillMaxWidth(), config, theme, radius, onAcceptAll, compact = true)
        if (hasReject) RejectButton(Modifier.fillMaxWidth(), config, theme, radius, onRejectAll, compact = true)
    }

    // Manage link
    if (!showDetails && ConsentButton.MANAGE in config.buttons) {
        TextButton(
            onClick = { setShowDetails(true) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(config.manageLabel, color = theme.secondaryButtonTextComposeColor, fontSize = 12.sp)
        }
    }
}

@Composable
private fun AcceptButton(
    modifier: Modifier, config: ConsentConfig, theme: ConsentTheme,
    radius: androidx.compose.ui.unit.Dp, onAcceptAll: () -> Unit, compact: Boolean = false
) {
    Button(
        onClick = onAcceptAll,
        modifier = modifier,
        shape = RoundedCornerShape(radius),
        colors = ButtonDefaults.buttonColors(containerColor = theme.primaryComposeColor)
    ) {
        Text(config.acceptAllLabel, color = theme.buttonTextComposeColor, fontWeight = FontWeight.SemiBold, fontSize = if (compact) 13.sp else 14.sp)
    }
}

@Composable
private fun RejectButton(
    modifier: Modifier, config: ConsentConfig, theme: ConsentTheme,
    radius: androidx.compose.ui.unit.Dp, onRejectAll: () -> Unit, compact: Boolean = false
) {
    OutlinedButton(
        onClick = onRejectAll,
        modifier = modifier,
        shape = RoundedCornerShape(radius),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = theme.secondaryButtonTextComposeColor)
    ) {
        Text(config.rejectAllLabel, fontWeight = FontWeight.SemiBold, fontSize = if (compact) 13.sp else 14.sp)
    }
}

@Composable
private fun CategoryToggleRow(
    category: ConsentCategory,
    isEnabled: Boolean,
    onToggle: (Boolean) -> Unit,
    theme: ConsentTheme
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = category.name,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = theme.titleComposeColor
            )
            Text(
                text = category.description,
                fontSize = 12.sp,
                color = theme.textComposeColor.copy(alpha = 0.7f),
                lineHeight = 16.sp
            )
            if (category.isRequired) {
                Text(
                    text = "Always active",
                    fontSize = 11.sp,
                    color = theme.primaryComposeColor,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Switch(
            checked = isEnabled,
            onCheckedChange = onToggle,
            enabled = !category.isRequired,
            colors = SwitchDefaults.colors(
                checkedThumbColor = theme.backgroundComposeColor,
                checkedTrackColor = theme.primaryComposeColor,
                uncheckedThumbColor = theme.backgroundComposeColor,
                uncheckedTrackColor = theme.textComposeColor.copy(alpha = 0.3f)
            )
        )
    }
}
