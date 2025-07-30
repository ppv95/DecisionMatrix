package com.example.decisonmatrix.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.decisonmatrix.domain.model.Idea
import com.example.decisonmatrix.domain.model.Effort
import com.example.decisonmatrix.domain.model.Impact
import com.example.decisonmatrix.domain.model.Profitability
import com.example.decisonmatrix.ui.theme.DecisonMatrixTheme

@Composable
fun EnhancedIdeasCard(
    idea: Idea,
    modifier: Modifier = Modifier,
    onEditClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {},
    onViewClick: () -> Unit = {}
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header with title and priority badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = idea.ideaName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "ID: #${String.format("%03d", idea.id)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                PriorityBadge(
                    effort = idea.ideaEffort,
                    impact = idea.impact,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Metrics with visual progress bars
            MetricProgressRow(
                label = "Effort",
                value = idea.ideaEffort.ordinal + 1,
                maxValue = 5,
                description = idea.ideaEffort.name,
                color = getEffortColor(idea.ideaEffort)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            MetricProgressRow(
                label = "Impact",
                value = idea.impact.ordinal + 1,
                maxValue = 5,
                description = idea.impact.name,
                color = getImpactColor(idea.impact)
            )
            
            // Add profitability if it exists in the model
            Spacer(modifier = Modifier.height(8.dp))
            
            // For now, using a placeholder profitability
            val profitability = Profitability.High // This would come from the actual model
            MetricProgressRow(
                label = "Profitability",
                value = profitability.ordinal + 1,
                maxValue = 5,
                description = profitability.name,
                color = getProfitabilityColor(profitability)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Score and actions row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    val totalScore = calculateTotalScore(idea, profitability)
                    Text(
                        text = "Score: $totalScore/10",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = getScoreColor(totalScore)
                    )
                    Text(
                        text = getPriorityQuadrant(idea.ideaEffort, idea.impact),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onViewClick,
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("View")
                    }
                    
                    FilledTonalButton(
                        onClick = onEditClick,
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit")
                    }
                    
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = "More options",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MetricProgressRow(
    label: String,
    value: Int,
    maxValue: Int,
    description: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.width(80.dp)
        )
        
        LinearProgressIndicator(
            progress = value.toFloat() / maxValue.toFloat(),
            modifier = Modifier
                .weight(1f)
                .height(8.dp),
            color = color,
            trackColor = color.copy(alpha = 0.2f)
        )
        
        Spacer(modifier = Modifier.width(8.dp))
        
        Text(
            text = "$value/$maxValue",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.width(32.dp)
        )
        
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(80.dp)
        )
    }
}

@Composable
fun PriorityBadge(
    effort: Effort,
    impact: Impact,
    modifier: Modifier = Modifier
) {
    val quadrant = getPriorityQuadrant(effort, impact)
    val (color, textColor) = when (quadrant) {
        "Quick Win" -> Color(0xFF4CAF50) to Color.White
        "Major Project" -> Color(0xFFFFC107) to Color.Black
        "Fill-in" -> Color(0xFF2196F3) to Color.White
        else -> Color(0xFFE53935) to Color.White
    }
    
    Surface(
        color = color,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Text(
            text = quadrant.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

// Helper functions
fun getEffortColor(effort: Effort): Color {
    return when (effort) {
        Effort.Effortless -> Color(0xFF4CAF50)  // Green - Easy
        Effort.Light -> Color(0xFF8BC34A)      // Light Green
        Effort.Moderate -> Color(0xFFFFC107)    // Yellow
        Effort.Demanding -> Color(0xFFFF9800)   // Orange
        Effort.Overwhelming -> Color(0xFFE53935) // Red
    }
}

fun getImpactColor(impact: Impact): Color {
    return when (impact) {
        Impact.Negligible -> Color(0xFF9E9E9E)     // Gray
        Impact.Minor -> Color(0xFF90CAF9)          // Light Blue
        Impact.Moderate -> Color(0xFF42A5F5)       // Blue
        Impact.Significant -> Color(0xFF1E88E5)    // Dark Blue
        Impact.Transformational -> Color(0xFF0D47A1) // Deep Blue
    }
}

fun getProfitabilityColor(profitability: Profitability): Color {
    return when (profitability) {
        Profitability.Minimal -> Color(0xFF9E9E9E)    // Gray
        Profitability.Low -> Color(0xFFFFAB91)        // Light Orange
        Profitability.Moderate -> Color(0xFFFF9800)    // Orange
        Profitability.High -> Color(0xFF4CAF50)       // Green
        Profitability.Exceptional -> Color(0xFF2E7D32) // Dark Green
    }
}

fun calculateTotalScore(idea: Idea, profitability: Profitability): Float {
    val effortScore = 6 - (idea.ideaEffort.ordinal + 1) // Reverse effort (lower effort = higher score)
    val impactScore = idea.impact.ordinal + 1
    val profitScore = profitability.ordinal + 1
    
    return ((effortScore * 0.3f + impactScore * 0.4f + profitScore * 0.3f) * 2).let {
        (it * 10).toInt() / 10f // Round to 1 decimal
    }
}

fun getScoreColor(score: Float): Color {
    return when {
        score >= 8.0f -> Color(0xFF4CAF50)  // Green
        score >= 6.0f -> Color(0xFFFFC107)  // Yellow
        score >= 4.0f -> Color(0xFFFF9800)  // Orange
        else -> Color(0xFFE53935)           // Red
    }
}

fun getPriorityQuadrant(effort: Effort, impact: Impact): String {
    val effortValue = effort.ordinal + 1
    val impactValue = impact.ordinal + 1
    
    return when {
        impactValue >= 4 && effortValue <= 2 -> "Quick Win"
        impactValue >= 4 && effortValue >= 4 -> "Major Project"
        impactValue <= 2 && effortValue <= 2 -> "Fill-in"
        else -> "Avoid"
    }
}

// Preview components
@Preview(showBackground = true)
@Composable
fun EnhancedIdeasCardPreview() {
    DecisonMatrixTheme {
        val sampleIdea = Idea(
            id = 42,
            ideaName = "Mobile App Redesign",
            ideaEffort = Effort.Moderate,
            impact = Impact.Significant
        )
        
        EnhancedIdeasCard(
            idea = sampleIdea,
            onEditClick = {},
            onDeleteClick = {},
            onViewClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EnhancedIdeasCardQuickWinPreview() {
    DecisonMatrixTheme {
        val quickWinIdea = Idea(
            id = 1,
            ideaName = "Fix Login Button Color",
            ideaEffort = Effort.Light,
            impact = Impact.Transformational
        )
        
        EnhancedIdeasCard(idea = quickWinIdea)
    }
}

@Preview(showBackground = true)
@Composable
fun EnhancedIdeasCardAvoidPreview() {
    DecisonMatrixTheme {
        val avoidIdea = Idea(
            id = 99,
            ideaName = "Rewrite Entire Codebase in Assembly Language for Maximum Performance",
            ideaEffort = Effort.Overwhelming,
            impact = Impact.Minor
        )
        
        EnhancedIdeasCard(idea = avoidIdea)
    }
}

@Preview(showBackground = true, name = "Multiple Cards")
@Composable
fun MultipleEnhancedCardsPreview() {
    DecisonMatrixTheme {
        Column {
            val ideas = listOf(
                Idea(1, "Quick Database Fix", Effort.Light, Impact.Significant),
                Idea(2, "Complete Platform Migration", Effort.Overwhelming, Impact.Transformational),
                Idea(3, "Update Documentation", Effort.Light, Impact.Minor),
                Idea(4, "New Feature Implementation", Effort.Demanding, Impact.Significant)
            )
            
            ideas.forEach { idea ->
                EnhancedIdeasCard(idea = idea)
            }
        }
    }
}