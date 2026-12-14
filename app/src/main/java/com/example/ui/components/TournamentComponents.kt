package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.MatchMode
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.ui.theme.LocalArenaColors

@DrawableRes
fun modeBannerRes(mode: MatchMode): Int = when (mode) {
    MatchMode.BATTLE_ROYALE -> R.drawable.img_banner_battle_royale
    MatchMode.CLASH_SQUAD -> R.drawable.img_banner_clash_squad
    MatchMode.LONE_WOLF -> R.drawable.img_banner_lone_wolf
    MatchMode.BR_SURVIVAL -> R.drawable.img_banner_survival
}

fun modeIcon(mode: MatchMode): ImageVector = when (mode) {
    MatchMode.BATTLE_ROYALE -> Icons.Filled.LocalFireDepartment
    MatchMode.CLASH_SQUAD -> Icons.Filled.Groups
    MatchMode.LONE_WOLF -> Icons.Filled.SportsMma
    MatchMode.BR_SURVIVAL -> Icons.Filled.Shield
}

@Composable
fun modeAccentColor(mode: MatchMode): Color {
    val arenaColors = LocalArenaColors.current
    return when (mode) {
        MatchMode.BATTLE_ROYALE -> MaterialTheme.colorScheme.primary
        MatchMode.CLASH_SQUAD -> arenaColors.cyan
        MatchMode.LONE_WOLF -> MaterialTheme.colorScheme.error
        MatchMode.BR_SURVIVAL -> arenaColors.emerald
    }
}

@Composable
fun TournamentCard(
    tournament: TournamentEntity,
    registration: RegistrationEntity?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mode = MatchMode.fromKey(tournament.modeKey)
    val accent = modeAccentColor(mode)
    val arenaColors = LocalArenaColors.current
    val isJoined = registration != null
    val isFull = tournament.filledSlots >= tournament.maxSlots
    val progress = (tournament.filledSlots.toFloat() / tournament.maxSlots.coerceAtLeast(1)).coerceIn(0f, 1f)
    val spotsLeft = (tournament.maxSlots - tournament.filledSlots).coerceAtLeast(0)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag("tournament_card_${tournament.id}"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(
            width = if (isJoined) 1.5.dp else 1.dp,
            color = if (isJoined) arenaColors.emerald.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline
        )
    ) {
        Column {
            // Mode Artwork Strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            ) {
                Image(
                    painter = painterResource(id = modeBannerRes(mode)),
                    contentDescription = "${mode.displayName} banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = accent.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = modeIcon(mode),
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = mode.shortName.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Text(
                                text = tournament.formatLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        if (isJoined) {
                            Surface(
                                shape = CircleShape,
                                color = arenaColors.emeraldContainer,
                                border = BorderStroke(1.dp, arenaColors.emerald)
                            ) {
                                Text(
                                    text = "SLOT #${registration.assignedSlotNumber}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = arenaColors.emerald,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = tournament.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Map & Time Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Place,
                            contentDescription = "Map",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = tournament.mapName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = "Schedule",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = tournament.scheduleLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Entry Fee vs Winning Prize Tiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PrizeStatBox(
                        label = "ENTRY FEE",
                        value = "${tournament.entryFee} Coins",
                        icon = Icons.Filled.MonetizationOn,
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    PrizeStatBox(
                        label = "WINNING PRIZE",
                        value = "${tournament.winningPrize} Coins",
                        icon = Icons.Filled.EmojiEvents,
                        accent = arenaColors.gold,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (tournament.perKillPrize > 0 || tournament.runnerUpPrize > 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (tournament.runnerUpPrize > 0) {
                            BonusMiniPill("2nd Place: ${tournament.runnerUpPrize} Coins")
                        }
                        if (tournament.perKillPrize > 0) {
                            BonusMiniPill("Per Kill: +${tournament.perKillPrize} Coins")
                        }
                    }
                }

                // Slot Progress & Action Row
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${tournament.filledSlots} / ${tournament.maxSlots} ${tournament.slotUnitLabel} Filled",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isFull) "LOBBY FULL" else "$spotsLeft left",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isFull) MaterialTheme.colorScheme.error else arenaColors.emerald
                        )
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape),
                        color = if (isFull) MaterialTheme.colorScheme.error else accent,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                isJoined -> arenaColors.emeraldContainer
                                isFull -> MaterialTheme.colorScheme.surfaceContainerHigh
                                else -> MaterialTheme.colorScheme.primary
                            },
                            contentColor = when {
                                isJoined -> arenaColors.emerald
                                isFull -> MaterialTheme.colorScheme.onSurfaceVariant
                                else -> MaterialTheme.colorScheme.onPrimary
                            }
                        )
                    ) {
                        if (isJoined) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Joined · View Room ID",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text(
                                text = if (isFull) "Lobby Full · Details" else "Join Match · ${tournament.entryFee} Coins",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrizeStatBox(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun BonusMiniPill(text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailSheet(
    tournament: TournamentEntity,
    registration: RegistrationEntity?,
    playerIgn: String,
    playerCoins: Int,
    onDismiss: () -> Unit,
    onJoin: (squadNote: String) -> Unit,
    onLeave: () -> Unit,
    onCopyMessage: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val mode = MatchMode.fromKey(tournament.modeKey)
    val arenaColors = LocalArenaColors.current
    val clipboard = LocalClipboardManager.current
    val isTeamFormat = tournament.formatLabel in listOf("2vs2", "3vs3", "4vs4")
    var squadNote by rememberSaveable(tournament.id) {
        mutableStateOf(registration?.squadNote.orEmpty())
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(MaterialTheme.shapes.large)
            ) {
                Image(
                    painter = painterResource(id = modeBannerRes(mode)),
                    contentDescription = tournament.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = "${mode.displayName.uppercase()} · ${tournament.formatLabel.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = modeAccentColor(mode)
                    )
                    Text(
                        text = tournament.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                }
            }

            // Prize & Entry Breakdown
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PrizeStatBox(
                    label = "ENTRY FEE",
                    value = "${tournament.entryFee} Coins",
                    icon = Icons.Filled.MonetizationOn,
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                PrizeStatBox(
                    label = "1ST PRIZE",
                    value = "${tournament.winningPrize} Coins",
                    icon = Icons.Filled.EmojiEvents,
                    accent = arenaColors.gold,
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DetailRow("Map", tournament.mapName)
                    DetailRow("Schedule", tournament.scheduleLabel)
                    DetailRow(
                        "Slots",
                        "${tournament.filledSlots} / ${tournament.maxSlots} ${tournament.slotUnitLabel}"
                    )
                    if (tournament.runnerUpPrize > 0) {
                        DetailRow("2nd Place Prize", "${tournament.runnerUpPrize} Coins")
                    }
                    if (tournament.perKillPrize > 0) {
                        DetailRow("Per-Kill Bonus", "+${tournament.perKillPrize} Coins / kill")
                    }
                    DetailRow("Your IGN", playerIgn)
                    DetailRow("Wallet Balance", "$playerCoins Coins")
                }
            }

            // Rules Card
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "MATCH RULES",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = tournament.rulesSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (registration != null) {
                // Room ID & Password Unlocked Card
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = arenaColors.emeraldContainer,
                    border = BorderStroke(1.dp, arenaColors.emerald)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Key,
                                contentDescription = "Room credentials",
                                tint = arenaColors.emerald
                            )
                            Text(
                                text = "SLOT #${registration.assignedSlotNumber} CONFIRMED · ROOM READY",
                                style = MaterialTheme.typography.labelSmall,
                                color = arenaColors.emerald
                            )
                        }
                        if (registration.squadNote.isNotBlank()) {
                            Text(
                                text = "Squad / Teammate: ${registration.squadNote}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        HorizontalDivider(color = arenaColors.emerald.copy(alpha = 0.25f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "ROOM ID: ${tournament.roomId}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "PASSWORD: ${tournament.roomPassword}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = arenaColors.gold
                                )
                            }
                            IconButton(
                                onClick = {
                                    clipboard.setText(
                                        AnnotatedString("Room ID: ${tournament.roomId} | Pass: ${tournament.roomPassword}")
                                    )
                                    onCopyMessage("Room ID & Password copied!")
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = "Copy room credentials",
                                    tint = arenaColors.emerald
                                )
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = onLeave,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("leave_match_button"),
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(
                        text = "Leave Match & Refund ${registration.entryFeePaid} Coins",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                if (isTeamFormat) {
                    OutlinedTextField(
                        value = squadNote,
                        onValueChange = { squadNote = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Teammate IGN(s) for ${tournament.formatLabel} (optional)") },
                        placeholder = { Text("e.g. RAISTAR_FF, VINCENZO") },
                        shape = MaterialTheme.shapes.medium
                    )
                }

                val canJoin = tournament.filledSlots < tournament.maxSlots &&
                    playerCoins >= tournament.entryFee

                Button(
                    onClick = { onJoin(squadNote) },
                    enabled = tournament.filledSlots < tournament.maxSlots,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("confirm_join_button"),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canJoin) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = when {
                            tournament.filledSlots >= tournament.maxSlots -> "Lobby Full"
                            playerCoins < tournament.entryFee -> "Insufficient Coins (Need ${tournament.entryFee})"
                            else -> "Confirm Entry · ${tournament.entryFee} Coins"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
