package com.efe.alarm.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efe.alarm.domain.missions.MissionDifficulty
import com.efe.alarm.domain.missions.MissionType
import com.efe.alarm.ui.AlarmViewModel
import com.efe.alarm.ui.MissionPreviewRequest
import com.efe.alarm.ui.theme.CoquetteCard
import com.efe.alarm.ui.theme.DockMetrics
import com.efe.alarm.ui.theme.Motion
import com.efe.alarm.ui.theme.LaceDivider
import com.efe.alarm.ui.theme.LocalCoquettePalette
import com.efe.alarm.ui.theme.MiniBowBadge
import com.efe.alarm.ui.theme.PrimaryPinkButton
import com.efe.alarm.ui.theme.RibbonBanner
import com.efe.alarm.ui.theme.StitchTextStyles
import com.efe.alarm.ui.theme.bowSuffix

private data class MissionSelectionState(
    val difficulty: MissionDifficulty = MissionDifficulty.MEDIUM,
    val rounds: Int = 3
)

/**
 * 7-mission interactive hub for previewing and configuring morning tasks.
 */
@Composable
fun MissionsHubScreen(viewModel: AlarmViewModel) {
    val palette = LocalCoquettePalette.current
    val missionStates = remember { mutableStateMapOf<MissionType, MissionSelectionState>() }
    // One card open at a time keeps the hub scannable: seven fully expanded cards were a wall.
    var expandedKey by rememberSaveable { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = DockMetrics.BottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "missions_header") {
            Column(modifier = Modifier.fillMaxWidth()) {
                RibbonBanner(
                    title = "Tatlı Görev Testi",
                    leadingIcon = Icons.Rounded.AutoAwesome
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Sabah Görevleri",
                    color = palette.textPrimary,
                    style = StitchTextStyles.H1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Alarm çalmadan önce 7 bilişsel ve refleks görevini test et; zorluk ve tur sayısını kendine göre ayarla.",
                    color = palette.textSecondary,
                    style = StitchTextStyles.Body
                )
            }
        }

        items(
            items = MissionType.entries,
            key = { it.storageKey }
        ) { mission ->
            val currentState = missionStates[mission] ?: MissionSelectionState()
            MissionHubCard(
                mission = mission,
                selectedDifficulty = currentState.difficulty,
                selectedRounds = currentState.rounds,
                expanded = expandedKey == mission.storageKey,
                onToggleExpanded = {
                    expandedKey = if (expandedKey == mission.storageKey) null else mission.storageKey
                },
                onSelectDifficulty = { difficulty ->
                    missionStates[mission] = currentState.copy(difficulty = difficulty)
                },
                onSelectRounds = { rounds ->
                    missionStates[mission] = currentState.copy(rounds = rounds)
                },
                onTestMission = {
                    viewModel.startMissionPreview(
                        MissionPreviewRequest(
                            missionType = mission,
                            difficulty = currentState.difficulty,
                            rounds = currentState.rounds
                        )
                    )
                }
            )
        }
    }
}

@Composable
private fun MissionHubCard(
    mission: MissionType,
    selectedDifficulty: MissionDifficulty,
    selectedRounds: Int,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onSelectDifficulty: (MissionDifficulty) -> Unit,
    onSelectRounds: (Int) -> Unit,
    onTestMission: () -> Unit
) {
    val palette = LocalCoquettePalette.current
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = Motion.settle(),
        label = "hubChevron_${mission.storageKey}"
    )

    CoquetteCard(
        modifier = Modifier.fillMaxWidth(),
        isActive = expanded,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onToggleExpanded),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.surfaceSecondary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = missionTypeIcon(mission),
                    contentDescription = null,
                    tint = palette.primaryDeep,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mission.displayTitleTr,
                    color = palette.textPrimary,
                    style = StitchTextStyles.H2,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = mission.subtitleTr,
                    color = palette.textSecondary,
                    style = StitchTextStyles.Caption,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))
            MiniBowBadge(text = "$selectedRounds Tur")
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = if (expanded) "Görev ayarlarını kapat" else "Görev ayarlarını aç",
                tint = palette.textSecondary,
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer { rotationZ = chevronRotation }
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(
                animationSpec = tween(Motion.Base, easing = Motion.Decelerate)
            ) + fadeIn(tween(Motion.Base)),
            exit = shrinkVertically(
                animationSpec = tween(Motion.Fast, easing = Motion.Accelerate)
            ) + fadeOut(tween(Motion.Fast))
        ) {
            Column {
                Spacer(modifier = Modifier.height(12.dp))
                LaceDivider()
                Spacer(modifier = Modifier.height(12.dp))

                Text(
            text = "Zorluk Seviyesi",
            color = palette.textSecondary,
            style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DifficultyPill(
                label = "Kolay",
                selected = selectedDifficulty == MissionDifficulty.EASY,
                onClick = { onSelectDifficulty(MissionDifficulty.EASY) },
                modifier = Modifier.weight(1f)
            )
            DifficultyPill(
                label = "Orta" + palette.bowSuffix,
                selected = selectedDifficulty == MissionDifficulty.MEDIUM,
                onClick = { onSelectDifficulty(MissionDifficulty.MEDIUM) },
                modifier = Modifier.weight(1f)
            )
            DifficultyPill(
                label = "Zor 🔥",
                selected = selectedDifficulty == MissionDifficulty.HARD,
                onClick = { onSelectDifficulty(MissionDifficulty.HARD) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Tur Sayısı",
            color = palette.textSecondary,
            style = StitchTextStyles.Caption.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (1..5).forEach { roundCount ->
                RoundChip(
                    round = roundCount,
                    selected = selectedRounds == roundCount,
                    onClick = { onSelectRounds(roundCount) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

                PrimaryPinkButton(
                    text = "Görevi Dene",
                    leadingIcon = Icons.Rounded.PlayArrow,
                    onClick = onTestMission,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun DifficultyPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCoquettePalette.current
    val shape = RoundedCornerShape(14.dp)

    Surface(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(shape)
            .clickable(role = Role.RadioButton, onClick = onClick),
        shape = shape,
        color = if (selected) palette.surfaceSecondary else palette.surfaceTint,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) palette.borderActive else palette.borderSubtle
        )
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = if (selected) palette.primaryDeep else palette.textSecondary,
                style = StitchTextStyles.Caption.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RoundChip(
    round: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCoquettePalette.current
    val shape = RoundedCornerShape(12.dp)

    Surface(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(shape)
            .clickable(role = Role.RadioButton, onClick = onClick),
        shape = shape,
        color = if (selected) palette.primary else palette.surfaceTint,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) palette.primaryDeep else palette.borderSubtle
        )
    ) {
        Box(
            modifier = Modifier.padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = round.toString(),
                color = if (selected) palette.textInverse else palette.textSecondary,
                style = StitchTextStyles.BodyBold.copy(
                    fontSize = 14.sp,
                    fontFeatureSettings = "tnum"
                ),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
