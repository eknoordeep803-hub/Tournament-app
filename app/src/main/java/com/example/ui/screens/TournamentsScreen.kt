package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.MatchMode
import com.example.data.local.PlayerEntity
import com.example.data.local.RegistrationEntity
import com.example.data.local.TournamentEntity
import com.example.ui.components.TournamentCard
import com.example.ui.components.modeAccentColor
import com.example.ui.components.modeBannerRes
import com.example.ui.components.modeIcon
import com.example.ui.theme.LocalArenaColors
import com.example.ui.viewmodel.ArenaFilterState

@Composable
fun TournamentsScreen(
    player: PlayerEntity,
    tournaments: List<TournamentEntity>,
    registrationsByTournamentId: Map<String, RegistrationEntity>,
    filterState: ArenaFilterState,
    onSelectMode: (MatchMode?) -> Unit,
    onSelectFormat: (String?) -> Unit,
    onSearchChange: (String) -> Unit,
    onTournamentClick: (TournamentEntity) -> Unit,
    onClaimBonusClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val arenaColors = LocalArenaColors.current
    val availableFormats = when (filterState.selectedMode) {
        MatchMode.BATTLE_ROYALE, MatchMode.BR_SURVIVAL -> listOf("20 Players", "48 Players")
        MatchMode.CLASH_SQUAD -> listOf("1vs1", "2vs2", "3vs3", "4vs4")
        MatchMode.LONE_WOLF -> listOf("1vs1", "2vs2")
        null -> listOf("20 Players", "48 Players", "1vs1", "2vs2", "3vs3", "4vs4")
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 320.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Header with Player IGN + Wallet Balance Pill
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "BOOYAH ARENA",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SportsEsports,
                            contentDescription = "Player IGN",
                            tint = arenaColors.gold,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = player.freeFireGameName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = arenaColors.goldContainer,
                    border = BorderStroke(1.dp, arenaColors.gold.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onClaimBonusClick)
                        .testTag("wallet_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MonetizationOn,
                            contentDescription = "Arena Coins",
                            tint = arenaColors.gold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${player.coinBalance}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = arenaColors.gold
                        )
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Claim practice coins",
                            tint = arenaColors.gold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Search Field
        item(span = { GridItemSpan(maxLineSpan) }) {
            OutlinedTextField(
                value = filterState.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_tournaments_input"),
                singleLine = true,
                placeholder = { Text("Search match, map (Bermuda, Kalahari) or 4vs4...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = if (filterState.searchQuery.isNotEmpty()) {
                    {
                        IconButton(
                            onClick = { onSearchChange("") },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                } else null,
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )
        }

        // Horizontal Match Mode Selector (All, Battle Royale, Clash Squad, Lone Wolf, BR Survival)
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "MATCH TYPES",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        ModeSelectorCard(
                            label = "All Modes",
                            subtitle = "12 Lobbies",
                            selected = filterState.selectedMode == null,
                            accent = MaterialTheme.colorScheme.primary,
                            icon = Icons.Filled.GridView,
                            onClick = { onSelectMode(null) },
                            modifier = Modifier.testTag("mode_tab_all")
                        )
                    }
                    items(MatchMode.entries) { mode ->
                        val subtitle = when (mode) {
                            MatchMode.BATTLE_ROYALE -> "20 & 48 Slots"
                            MatchMode.CLASH_SQUAD -> "1v1 to 4v4"
                            MatchMode.LONE_WOLF -> "1v1 & 2v2"
                            MatchMode.BR_SURVIVAL -> "Survival 20/48"
                        }
                        ModeSelectorCard(
                            label = mode.shortName,
                            subtitle = subtitle,
                            selected = filterState.selectedMode == mode,
                            accent = modeAccentColor(mode),
                            icon = modeIcon(mode),
                            onClick = { onSelectMode(mode) },
                            modifier = Modifier.testTag("mode_tab_${mode.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // Selected Mode Hero Card (when a specific mode is focused)
        filterState.selectedMode?.let { activeMode ->
            item(span = { GridItemSpan(maxLineSpan) }) {
                val accent = modeAccentColor(activeMode)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                        .clip(MaterialTheme.shapes.large)
                ) {
                    Image(
                        painter = painterResource(id = modeBannerRes(activeMode)),
                        contentDescription = activeMode.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Black.copy(alpha = 0.88f),
                                        Color.Black.copy(alpha = 0.4f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = activeMode.displayName.uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            color = accent
                        )
                        Text(
                            text = activeMode.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // Format / Slot Filter Chips (20 Players, 48 Players, 1vs1, 2vs2, 3vs3, 4vs4)
        item(span = { GridItemSpan(maxLineSpan) }) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    Icon(
                        imageVector = Icons.Filled.FilterList,
                        contentDescription = "Format filters",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                items(availableFormats) { format ->
                    val selected = filterState.selectedFormat == format
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectFormat(format) },
                        label = {
                            Text(
                                text = format,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .testTag("format_chip_${format.replace(" ", "_")}")
                    )
                }
            }
        }

        if (tournaments.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "No matching lobbies found",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Try clearing your search or choosing another slot format.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(tournaments, key = { it.id }) { tournament ->
                TournamentCard(
                    tournament = tournament,
                    registration = registrationsByTournamentId[tournament.id],
                    onClick = { onTournamentClick(tournament) }
                )
            }
        }
    }
}

@Composable
private fun ModeSelectorCard(
    label: String,
    subtitle: String,
    selected: Boolean,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 66.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = if (selected) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accent else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) accent else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
