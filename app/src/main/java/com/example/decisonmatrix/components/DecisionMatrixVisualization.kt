package com.example.decisonmatrix.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.decisonmatrix.domain.model.Effort
import com.example.decisonmatrix.domain.model.Idea
import com.example.decisonmatrix.domain.model.Impact
import com.example.decisonmatrix.domain.model.Profitability
import com.example.decisonmatrix.ui.theme.DecisonMatrixTheme
import kotlin.math.max
import kotlin.math.min

data class PlottableIdea(
    val idea: Idea,
    val profitability: Profitability = Profitability.Moderate,
    val x: Float = 0f, // Effort (1-5)
    val y: Float = 0f, // Impact (1-5)
    val size: Float = 0f, // Profitability-based size
    val color: Color = Color.Blue
) {
    companion object {
        fun fromIdea(idea: Idea, profitability: Profitability = Profitability.Moderate): PlottableIdea {
            val effortValue = idea.ideaEffort.ordinal + 1f
            val impactValue = idea.impact.ordinal + 1f
            val profitabilityValue = profitability.ordinal + 1f
            
            return PlottableIdea(
                idea = idea,
                profitability = profitability,
                x = effortValue,
                y = impactValue,
                size = 20f + (profitabilityValue * 10f), // Size from 30-70dp
                color = getQuadrantColor(effortValue, impactValue)
            )
        }
        
        private fun getQuadrantColor(effort: Float, impact: Float): Color {
            return when {
                impact >= 4 && effort <= 2 -> Color(0xFF4CAF50)  // Quick Win - Green
                impact >= 4 && effort >= 4 -> Color(0xFFFFC107)  // Major Project - Yellow
                impact <= 2 && effort <= 2 -> Color(0xFF2196F3) // Fill-in - Blue
                else -> Color(0xFFE53935)                        // Avoid - Red
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DecisionMatrixVisualization(
    ideas: List<PlottableIdea>,
    selectedIdea: PlottableIdea? = null,
    onIdeaSelected: (PlottableIdea) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var viewMode by remember { mutableStateOf("Matrix") }
    var searchQuery by remember { mutableStateOf("") }
    
    val filteredIdeas = remember(ideas, searchQuery) {
        if (searchQuery.isBlank()) {
            ideas
        } else {
            ideas.filter { 
                it.idea.ideaName.contains(searchQuery, ignoreCase = true) 
            }
        }
    }
    
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Controls
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                // View Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Matrix", "List").forEach { mode ->
                        FilterChip(
                            onClick = { viewMode = mode },
                            label = { Text(mode) },
                            selected = viewMode == mode
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Search
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search ideas...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        
        when (viewMode) {
            "Matrix" -> {
                MatrixPlot(
                    ideas = filteredIdeas,
                    selectedIdea = selectedIdea,
                    onIdeaSelected = onIdeaSelected,
                    modifier = Modifier.weight(1f)
                )
            }
            "List" -> {
                IdeaListView(
                    ideas = filteredIdeas,
                    selectedIdea = selectedIdea,
                    onIdeaSelected = onIdeaSelected,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        
        // Selected Idea Details
        selectedIdea?.let { idea ->
            SelectedIdeaDetails(
                idea = idea,
                modifier = Modifier.padding(16.dp)
            )
        }
        
        // Quick Stats
        QuickStats(
            ideas = filteredIdeas,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
fun MatrixPlot(
    ideas: List<PlottableIdea>,
    selectedIdea: PlottableIdea?,
    onIdeaSelected: (PlottableIdea) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Matrix Legend
            MatrixLegend()
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Matrix Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .clickable { /* Handle canvas clicks */ }
            ) {
                drawMatrix(
                    ideas = ideas,
                    selectedIdea = selectedIdea,
                    canvasSize = size,
                    density = density,
                    onIdeaSelected = onIdeaSelected
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Axis Labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Effort →",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun MatrixLegend() {
    Column {
        Text(
            text = "Decision Matrix Legend",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LegendItem("🟢 Quick Win", "High Impact, Low Effort")
            LegendItem("🟡 Major Project", "High Impact, High Effort")
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LegendItem("🔵 Fill-in", "Low Impact, Low Effort")
            LegendItem("🔴 Avoid", "Low Impact, High Effort")
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Bubble size = Profitability potential",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun RowScope.LegendItem(title: String, description: String) {
    Column(modifier = Modifier.weight(1f)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

fun DrawScope.drawMatrix(
    ideas: List<PlottableIdea>,
    selectedIdea: PlottableIdea?,
    canvasSize: androidx.compose.ui.geometry.Size,
    density: androidx.compose.ui.unit.Density,
    onIdeaSelected: (PlottableIdea) -> Unit
) {
    val padding = with(density) { 40.dp.toPx() }
    val plotWidth = canvasSize.width - 2 * padding
    val plotHeight = canvasSize.height - 2 * padding
    
    // Draw quadrant backgrounds
    val halfWidth = plotWidth / 2
    val halfHeight = plotHeight / 2
    
    // Quick Win (top-left)
    drawRect(
        color = Color(0xFF4CAF50).copy(alpha = 0.1f),
        topLeft = Offset(padding, padding),
        size = androidx.compose.ui.geometry.Size(halfWidth, halfHeight)
    )
    
    // Major Project (top-right)
    drawRect(
        color = Color(0xFFFFC107).copy(alpha = 0.1f),
        topLeft = Offset(padding + halfWidth, padding),
        size = androidx.compose.ui.geometry.Size(halfWidth, halfHeight)
    )
    
    // Fill-in (bottom-left)
    drawRect(
        color = Color(0xFF2196F3).copy(alpha = 0.1f),
        topLeft = Offset(padding, padding + halfHeight),
        size = androidx.compose.ui.geometry.Size(halfWidth, halfHeight)
    )
    
    // Avoid (bottom-right)
    drawRect(
        color = Color(0xFFE53935).copy(alpha = 0.1f),
        topLeft = Offset(padding + halfWidth, padding + halfHeight),
        size = androidx.compose.ui.geometry.Size(halfWidth, halfHeight)
    )
    
    // Draw grid lines
    drawLine(
        color = Color.Gray.copy(alpha = 0.3f),
        start = Offset(padding + halfWidth, padding),
        end = Offset(padding + halfWidth, canvasSize.height - padding),
        strokeWidth = 2f
    )
    drawLine(
        color = Color.Gray.copy(alpha = 0.3f),
        start = Offset(padding, padding + halfHeight),
        end = Offset(canvasSize.width - padding, padding + halfHeight),
        strokeWidth = 2f
    )
    
    // Draw axes
    drawLine(
        color = Color.Black,
        start = Offset(padding, canvasSize.height - padding),
        end = Offset(canvasSize.width - padding, canvasSize.height - padding),
        strokeWidth = 3f
    )
    drawLine(
        color = Color.Black,
        start = Offset(padding, padding),
        end = Offset(padding, canvasSize.height - padding),
        strokeWidth = 3f
    )
    
    // Draw ideas as circles
    ideas.forEach { plotIdea ->
        val x = padding + (plotIdea.x - 1) * (plotWidth / 4)
        val y = canvasSize.height - padding - (plotIdea.y - 1) * (plotHeight / 4)
        val radius = with(density) { plotIdea.size.dp.toPx() / 2 }
        
        val isSelected = selectedIdea?.idea?.id == plotIdea.idea.id
        val alpha = if (isSelected) 1f else 0.8f
        val strokeWidth = if (isSelected) 4f else 2f
        
        // Draw circle
        drawCircle(
            color = plotIdea.color.copy(alpha = alpha),
            radius = radius,
            center = Offset(x, y)
        )
        
        // Draw border
        drawCircle(
            color = Color.White,
            radius = radius,
            center = Offset(x, y),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth)
        )
    }
}

@Composable
fun IdeaListView(
    ideas: List<PlottableIdea>,
    selectedIdea: PlottableIdea?,
    onIdeaSelected: (PlottableIdea) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(ideas) { plotIdea ->
            IdeaListItem(
                plotIdea = plotIdea,
                isSelected = selectedIdea?.idea?.id == plotIdea.idea.id,
                onClick = { onIdeaSelected(plotIdea) }
            )
        }
    }
}

@Composable
fun IdeaListItem(
    plotIdea: PlottableIdea,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) 
                MaterialTheme.colorScheme.primaryContainer 
            else 
                MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(plotIdea.color),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = plotIdea.idea.id.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = plotIdea.idea.ideaName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Effort: ${plotIdea.x.toInt()}/5 • Impact: ${plotIdea.y.toInt()}/5 • Profit: ${plotIdea.profitability.ordinal + 1}/5",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            val score = calculateScore(plotIdea.x, plotIdea.y, plotIdea.profitability.ordinal + 1f)
            Text(
                text = "$score",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = plotIdea.color
            )
        }
    }
}

@Composable
fun SelectedIdeaDetails(
    idea: PlottableIdea,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Selected Idea",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(idea.color),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = idea.idea.id.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = idea.idea.ideaName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    val priority = getPriorityFromValues(idea.x, idea.y)
                    val score = calculateScore(idea.x, idea.y, idea.profitability.ordinal + 1f)
                    Text(
                        text = "Score: $score/10 • Priority: $priority",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun QuickStats(
    ideas: List<PlottableIdea>,
    modifier: Modifier = Modifier
) {
    val quickWins = ideas.count { getPriorityFromValues(it.x, it.y) == "Quick Win" }
    val majorProjects = ideas.count { getPriorityFromValues(it.x, it.y) == "Major Project" }
    val totalIdeas = ideas.size
    
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem("📊", "$totalIdeas", "Total Ideas")
            StatItem("🎯", "$quickWins", "Quick Wins")
            StatItem("⚡", "$majorProjects", "Major Projects")
        }
    }
}

@Composable
fun StatItem(icon: String, value: String, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = icon,
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

// Preview data
@Preview(showBackground = true)
@Composable
fun DecisionMatrixVisualizationPreview() {
    DecisonMatrixTheme {
        val sampleIdeas = listOf(
            PlottableIdea.fromIdea(
                Idea(1, "Quick Database Fix", Effort.Light, Impact.Significant),
                Profitability.High
            ),
            PlottableIdea.fromIdea(
                Idea(2, "Complete Platform Migration", Effort.Overwhelming, Impact.Transformational),
                Profitability.Exceptional
            ),
            PlottableIdea.fromIdea(
                Idea(3, "Update Documentation", Effort.Light, Impact.Minor),
                Profitability.Low
            ),
            PlottableIdea.fromIdea(
                Idea(4, "New Feature Implementation", Effort.Demanding, Impact.Significant),
                Profitability.High
            )
        )
        
        DecisionMatrixVisualization(
            ideas = sampleIdeas
        )
    }
}

@Preview(showBackground = true, name = "Matrix Only")
@Composable
fun MatrixPlotPreview() {
    DecisonMatrixTheme {
        val sampleIdeas = listOf(
            PlottableIdea.fromIdea(
                Idea(1, "Quick Fix", Effort.Light, Impact.Significant),
                Profitability.High
            ),
            PlottableIdea.fromIdea(
                Idea(2, "Big Project", Effort.Overwhelming, Impact.Transformational),
                Profitability.Exceptional
            )
        )
        
        MatrixPlot(
            ideas = sampleIdeas,
            selectedIdea = sampleIdeas.first(),
            onIdeaSelected = {}
        )
    }
}