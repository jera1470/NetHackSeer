package com.example.nethackseer.ui.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.nethackseer.data.model.ObjectFormula
import com.example.nethackseer.data.model.ObjectReferenceData
import com.example.nethackseer.data.model.ObjectTable
import com.example.nethackseer.ui.theme.Typography

@Composable
fun ObjectEffectsSection(
    effects: List<String>,
    referenceData: ObjectReferenceData?
) {
    // pair each table/formula with the first effect bullet matching its keyword
    val matchedTables = remember(effects, referenceData) {
        val byIndex = mutableMapOf<Int, MutableList<ObjectTable>>()
        val unmatched = mutableListOf<ObjectTable>()
        referenceData?.tables.orEmpty().forEach { table ->
            val keyword = table.matchEffect
            val idx = if (!keyword.isNullOrBlank()) {
                effects.indexOfFirst { it.contains(keyword, ignoreCase = true) }
            } else {
                -1
            }
            if (idx >= 0) {
                byIndex.getOrPut(idx) { mutableListOf() }.add(table)
            } else {
                unmatched.add(table)
            }
        }
        byIndex to unmatched
    }

    val matchedFormulas = remember(effects, referenceData) {
        val byIndex = mutableMapOf<Int, MutableList<ObjectFormula>>()
        val unmatched = mutableListOf<ObjectFormula>()
        referenceData?.formulas.orEmpty().forEach { formula ->
            val keyword = formula.matchEffect
            val idx = if (!keyword.isNullOrBlank()) {
                effects.indexOfFirst { it.contains(keyword, ignoreCase = true) }
            } else {
                -1
            }
            if (idx >= 0) {
                byIndex.getOrPut(idx) { mutableListOf() }.add(formula)
            } else {
                unmatched.add(formula)
            }
        }
        byIndex to unmatched
    }

    if (effects.isNotEmpty()) {
        Spacer(modifier = Modifier.height(16.dp))
        effects.forEachIndexed { index, effect ->
            Text(
                text = effect,
                style = Typography.bodyLarge,
                modifier = Modifier.padding(top = if (index == 0) 0.dp else 10.dp, bottom = 2.dp)
            )
            matchedTables.first[index]?.forEach { table ->
                InlineExpandableTable(table = table)
            }
            matchedFormulas.first[index]?.forEach { formula ->
                Column(modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)) {
                    ObjectFormulaView(formula = formula)
                }
            }
        }
    }

    val unmatchedTables = matchedTables.second
    val unmatchedFormulas = matchedFormulas.second
    if (unmatchedTables.isNotEmpty() || unmatchedFormulas.isNotEmpty()) {
        Spacer(modifier = Modifier.height(16.dp))
        CollapsibleReferenceSection(
            tables = unmatchedTables,
            formulas = unmatchedFormulas
        )
    }
}

@Composable
private fun InlineExpandableTable(table: ObjectTable) {
    var expanded by remember(table.title) { mutableStateOf(false) }

    Column(modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)) {
        ExpandPill(
            label = table.title,
            expanded = expanded,
            onClick = { expanded = !expanded }
        )
        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 6.dp)) {
                ObjectTableView(table = table)
            }
        }
    }
}

@Composable
private fun ExpandPill(
    label: String,
    expanded: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                style = Typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = if (expanded) "▴" else "▾",
                style = Typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun CollapsibleReferenceSection(
    tables: List<ObjectTable>,
    formulas: List<ObjectFormula>
) {
    var expanded by remember { mutableStateOf(false) }

    // Keep unmatched formulas always visible above the collapsible table card.
    if (formulas.isNotEmpty()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            formulas.forEach { formula ->
                ObjectFormulaView(formula = formula)
            }
        }
        if (tables.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (tables.isEmpty()) return

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tables",
                    style = Typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (expanded) "Hide ▴" else "Show ▾",
                    style = Typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    tables.forEach { table ->
                        Text(
                            text = table.title,
                            style = Typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        ObjectTableView(table = table)
                    }
                }
            }
        }
    }
}

@Composable
fun ObjectTableView(table: ObjectTable) {
    val isWide = table.headers.size >= 4
    val tableModifier = if (isWide) {
        Modifier.horizontalScroll(rememberScrollState())
    } else {
        Modifier.fillMaxWidth()
    }

    // use fixed column widths for scrollable tables so long messages stay readable
    val columnWidths = remember(table.headers, table.rows) {
        table.headers.mapIndexed { colIdx, header ->
            val maxLen = maxOf(
                header.length,
                table.rows.maxOfOrNull { it.getOrNull(colIdx)?.length ?: 0 } ?: 0
            )
            when {
                maxLen > 20 -> 180.dp
                maxLen > 12 -> 128.dp
                else -> 80.dp
            }
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = tableModifier) {
                TableRow(
                    cells = table.headers,
                    isHeader = true,
                    isWide = isWide,
                    columnWidths = columnWidths,
                    background = MaterialTheme.colorScheme.surfaceVariant
                )
                table.rows.forEachIndexed { rowIdx, row ->
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    val rowBg = if (rowIdx % 2 == 1) {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                    TableRow(
                        cells = row,
                        isHeader = false,
                        isWide = isWide,
                        columnWidths = columnWidths,
                        background = rowBg
                    )
                }
            }
        }

        if (!table.note.isNullOrBlank()) {
            Text(
                text = table.note,
                style = Typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun TableRow(
    cells: List<String>,
    isHeader: Boolean,
    isWide: Boolean,
    columnWidths: List<Dp>,
    background: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier
            .background(background)
            .then(if (isWide) Modifier else Modifier.fillMaxWidth())
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        cells.forEachIndexed { colIdx, text ->
            val cellModifier = if (isWide) {
                Modifier
                    .width(columnWidths.getOrElse(colIdx) { 96.dp })
                    .padding(horizontal = 4.dp)
            } else {
                Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
            }
            Text(
                text = text,
                modifier = cellModifier,
                style = (if (isHeader) Typography.labelMedium else Typography.bodySmall).copy(
                    fontFeatureSettings = "tnum"
                ),
                fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
                textAlign = if (colIdx == 0) TextAlign.Start else TextAlign.End
            )
        }
    }
}

@Composable
fun ObjectFormulaView(formula: ObjectFormula) {
    val chipBackground = MaterialTheme.colorScheme.surfaceVariant
    val chipColor = MaterialTheme.colorScheme.onSurface
    val formatted = remember(formula.expression, chipBackground, chipColor) {
        buildInlineMathText(
            text = formula.expression,
            chipBackground = chipBackground,
            chipColor = chipColor
        )
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = formula.label,
            style = Typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 2.dp)
        )
        Text(
            text = formatted,
            style = Typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (!formula.note.isNullOrBlank()) {
            Text(
                text = formula.note,
                style = Typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

// Style backtick-wrapped segments as subtle inline math highlights.
private fun buildInlineMathText(
    text: String,
    chipBackground: androidx.compose.ui.graphics.Color,
    chipColor: androidx.compose.ui.graphics.Color
): AnnotatedString = buildAnnotatedString {
    var cursor = 0
    while (cursor < text.length) {
        val start = text.indexOf('`', cursor)
        if (start == -1) {
            append(text.substring(cursor))
            break
        }
        append(text.substring(cursor, start))
        val end = text.indexOf('`', start + 1)
        if (end == -1) {
            append(text.substring(start))
            break
        }
        val token = text.substring(start + 1, end)
        val spanStart = length
        append(" $token ")
        addStyle(
            style = SpanStyle(
                fontFamily = FontFamily.Monospace,
                fontFeatureSettings = "tnum",
                background = chipBackground,
                color = chipColor,
                fontWeight = FontWeight.Medium
            ),
            start = spanStart,
            end = length
        )
        cursor = end + 1
    }
}
