package com.thomaskuenneth.tkweek.procesal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

private val stageLabels = linkedMapOf(
    ProcessStage.PRELIMINARY to "Preliminar",
    ProcessStage.PREPARATORY to "Preparatoria"
)
internal val calculatorStages: Set<ProcessStage> = stageLabels.keys

@Composable
fun StageSection(stage: ProcessStage, onSelect: (ProcessStage) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val labelStyle = MaterialTheme.typography.labelLarge
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val segmentWidth = stageLabels.values.maxOf { label ->
        val width = measurer.measure(label, labelStyle.copy(fontWeight = FontWeight.Bold)).size.width
        with(density) { width.toDp() } + 16.dp
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Etapa de investigación:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        BoxWithConstraints(
            Modifier.fillMaxWidth().background(colors.surfaceVariant, RoundedCornerShape(14.dp))
                .selectableGroup().padding(4.dp)
        ) {
            val gap = 2.dp
            val rowWidth = segmentWidth * stageLabels.size + gap * (stageLabels.size - 1)
            if (rowWidth <= maxWidth) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                    stageLabels.forEach { (option, label) ->
                        StageSegment(option, label, option == stage, onSelect, Modifier.weight(1f))
                    }
                }
            } else {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(gap)) {
                    stageLabels.forEach { (option, label) ->
                        StageSegment(option, label, option == stage, onSelect, Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Composable
private fun StageSegment(option: ProcessStage, label: String, active: Boolean,
    onSelect: (ProcessStage) -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(10.dp))
            .background(if (active) colors.secondary else Color.Transparent)
            .testTag("stage_${option.name}")
            .selectable(active, role = Role.RadioButton, onClick = { if (!active) onSelect(option) })
            .padding(horizontal = 6.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            color = if (active) colors.onSecondary else colors.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun RulePicker(rule: ProcessRule, onSelect: (ProcessRule) -> Unit) {
    var expanded by remember(rule.stage) { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Tipo de investigación", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val anchorWidth = maxWidth
            Surface(
                shape = RoundedCornerShape(12.dp), color = colors.surface,
                border = BorderStroke(1.dp, if (expanded) colors.primary else colors.outlineVariant)
            ) {
                Row(
                    Modifier.fillMaxWidth().testTag("rule_picker")
                        .clickable(role = Role.Button, onClickLabel = "Elegir tipo de investigación") { expanded = true }
                        .heightIn(min = 56.dp).padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(rule.shortTitle, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text(rule.termHint, style = MaterialTheme.typography.bodySmall.copy(fontFamily = BrandIdentity.data), color = colors.primary)
                    }
                    Icon(if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = null, tint = colors.primary)
                }
            }
            DropdownMenu(
                expanded = expanded, onDismissRequest = { expanded = false },
                modifier = Modifier.width(anchorWidth),
                offset = DpOffset(0.dp, 6.dp),
                containerColor = colors.surfaceContainerHighest,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, colors.outline)
            ) {
                ProcessRule.entries.filter { it.stage == rule.stage }.forEachIndexed { index, option ->
                    val active = option == rule
                    val textColor = if (active) colors.onPrimary else colors.onSurface
                    DropdownMenuItem(
                        text = {
                            Text(option.shortTitle, color = textColor, modifier = Modifier.padding(vertical = 4.dp),
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
                        },
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) colors.primary else Color.Transparent)
                            .testTag("type_$index").semantics { selected = active },
                        trailingIcon = if (active) {
                            { Icon(Icons.Outlined.Check, null, Modifier.size(20.dp), tint = textColor) }
                        } else null,
                        onClick = {
                            expanded = false
                            if (!active) onSelect(option)
                        }
                    )
                }
            }
        }
    }
}
