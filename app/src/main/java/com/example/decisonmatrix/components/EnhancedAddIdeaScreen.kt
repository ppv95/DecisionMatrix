package com.example.decisonmatrix.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.decisonmatrix.domain.model.Effort
import com.example.decisonmatrix.domain.model.Impact
import com.example.decisonmatrix.domain.model.Profitability
import com.example.decisonmatrix.ui.theme.DecisonMatrixTheme

data class IdeaFormState(
    val name: String = "",
    val description: String = "",
    val effort: Float = 3f,
    val impact: Float = 3f,
    val profitability: Float = 3f,
    val nameError: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnhancedAddIdeaScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onSaveClick: (IdeaFormState) -> Unit = {},
    onCancelClick: () -> Unit = {}
) {
    var formState by remember { mutableStateOf(IdeaFormState()) }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Top App Bar
        TopAppBar(
            title = { Text("Add New Idea") },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                TextButton(
                    onClick = { 
                        if (validateForm(formState)) {
                            onSaveClick(formState)
                        }
                    }
                ) {
                    Text("Save")
                }
                TextButton(onClick = onCancelClick) {
                    Text("Cancel")
                }
            }
        )
        
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Basic Info Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Basic Information",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    OutlinedTextField(
                        value = formState.name,
                        onValueChange = { 
                            formState = formState.copy(
                                name = it,
                                nameError = if (it.isBlank()) "Idea name is required" else null
                            )
                        },
                        label = { Text("Idea Name *") },
                        placeholder = { Text("Enter your idea name...") },
                        isError = formState.nameError != null,
                        supportingText = formState.nameError?.let { { Text(it) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    OutlinedTextField(
                        value = formState.description,
                        onValueChange = { formState = formState.copy(description = it) },
                        label = { Text("Description (Optional)") },
                        placeholder = { Text("Describe your idea...") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            
            // Evaluation Criteria Section
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Evaluation Criteria",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Effort Slider
                    EnhancedMetricSlider(
                        title = "Effort Required",
                        subtitle = "How much work is needed?",
                        value = formState.effort,
                        onValueChange = { formState = formState.copy(effort = it) },
                        valueLabels = listOf("Effortless", "Light", "Moderate", "Demanding", "Overwhelming"),
                        color = getEffortColor(formState.effort.toInt()),
                        icon = "⚡"
                    )
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    // Impact Slider
                    EnhancedMetricSlider(
                        title = "Expected Impact",
                        subtitle = "What value will this bring?",
                        value = formState.impact,
                        onValueChange = { formState = formState.copy(impact = it) },
                        valueLabels = listOf("Negligible", "Minor", "Moderate", "Significant", "Transformational"),
                        color = getImpactColor(formState.impact.toInt()),
                        icon = "🎯"
                    )
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    // Profitability Slider
                    EnhancedMetricSlider(
                        title = "Profitability Potential",
                        subtitle = "Revenue/cost benefit expected?",
                        value = formState.profitability,
                        onValueChange = { formState = formState.copy(profitability = it) },
                        valueLabels = listOf("Minimal", "Low", "Moderate", "High", "Exceptional"),
                        color = getProfitabilityColor(formState.profitability.toInt()),
                        icon = "💰"
                    )
                }
            }
            
            // Live Preview Section
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Live Preview",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    val score = calculateScore(formState.effort, formState.impact, formState.profitability)
                    val priority = getPriorityFromValues(formState.effort, formState.impact)
                    val recommendation = getRecommendation(priority, score)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "📊 Score: $score/10",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "🏷️ Priority: $priority",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        
                        Surface(
                            color = getPriorityColor(priority),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = priority.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "📈 $recommendation",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    // Validation Status
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    if (formState.nameError != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "⚠️",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = formState.nameError!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "✅",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "All criteria evaluated",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
            
            // Action Buttons
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCancelClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
                
                Button(
                    onClick = { 
                        if (validateForm(formState)) {
                            onSaveClick(formState)
                        }
                    },
                    enabled = formState.nameError == null && formState.name.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save Idea")
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun EnhancedMetricSlider(
    title: String,
    subtitle: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueLabels: List<String>,
    color: Color,
    icon: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = icon,
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                color = color.copy(alpha = 0.2f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = valueLabels[value.toInt() - 1],
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = color,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 1f..5f,
            steps = 3,
            colors = SliderDefaults.colors(
                thumbColor = color,
                activeTrackColor = color,
                inactiveTrackColor = color.copy(alpha = 0.3f)
            )
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            valueLabels.forEachIndexed { index, label ->
                Text(
                    text = "${index + 1}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (value.toInt() == index + 1) color else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (value.toInt() == index + 1) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// Helper functions
fun validateForm(formState: IdeaFormState): Boolean {
    return formState.name.isNotBlank()
}

fun getEffortColor(value: Int): Color {
    return when (value) {
        1 -> Color(0xFF4CAF50)  // Effortless - Green
        2 -> Color(0xFF8BC34A)  // Light - Light Green
        3 -> Color(0xFFFFC107)  // Moderate - Yellow
        4 -> Color(0xFFFF9800)  // Demanding - Orange
        else -> Color(0xFFE53935) // Overwhelming - Red
    }
}

fun getImpactColor(value: Int): Color {
    return when (value) {
        1 -> Color(0xFF9E9E9E)     // Negligible - Gray
        2 -> Color(0xFF90CAF9)     // Minor - Light Blue
        3 -> Color(0xFF42A5F5)     // Moderate - Blue
        4 -> Color(0xFF1E88E5)     // Significant - Dark Blue
        else -> Color(0xFF0D47A1)  // Transformational - Deep Blue
    }
}

fun getProfitabilityColor(value: Int): Color {
    return when (value) {
        1 -> Color(0xFF9E9E9E)     // Minimal - Gray
        2 -> Color(0xFFFFAB91)     // Low - Light Orange
        3 -> Color(0xFFFF9800)     // Moderate - Orange
        4 -> Color(0xFF4CAF50)     // High - Green
        else -> Color(0xFF2E7D32)  // Exceptional - Dark Green
    }
}

fun calculateScore(effort: Float, impact: Float, profitability: Float): Float {
    val effortScore = 6 - effort // Reverse effort (lower effort = higher score)
    val impactScore = impact
    val profitScore = profitability
    
    return ((effortScore * 0.3f + impactScore * 0.4f + profitScore * 0.3f) * 2).let {
        (it * 10).toInt() / 10f // Round to 1 decimal
    }
}

fun getPriorityFromValues(effort: Float, impact: Float): String {
    return when {
        impact >= 4 && effort <= 2 -> "Quick Win"
        impact >= 4 && effort >= 4 -> "Major Project"
        impact <= 2 && effort <= 2 -> "Fill-in"
        else -> "Avoid"
    }
}

fun getPriorityColor(priority: String): Color {
    return when (priority) {
        "Quick Win" -> Color(0xFF4CAF50)
        "Major Project" -> Color(0xFFFFC107)
        "Fill-in" -> Color(0xFF2196F3)
        else -> Color(0xFFE53935)
    }
}

fun getRecommendation(priority: String, score: Float): String {
    return when (priority) {
        "Quick Win" -> "High priority! Consider for immediate implementation."
        "Major Project" -> "Important but resource-intensive. Plan carefully."
        "Fill-in" -> "Good for when resources are available."
        else -> "Low priority. Consider alternatives or improvements."
    }
}

// Preview components
@Preview(showBackground = true)
@Composable
fun EnhancedAddIdeaScreenPreview() {
    DecisonMatrixTheme {
        EnhancedAddIdeaScreen()
    }
}

@Preview(showBackground = true, name = "Filled Form")
@Composable
fun EnhancedAddIdeaScreenFilledPreview() {
    DecisonMatrixTheme {
        EnhancedAddIdeaScreen()
    }
}

@Preview(showBackground = true, name = "Metric Slider")
@Composable
fun MetricSliderPreview() {
    DecisonMatrixTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            EnhancedMetricSlider(
                title = "Effort Required",
                subtitle = "How much work is needed?",
                value = 3f,
                onValueChange = {},
                valueLabels = listOf("Easy", "Light", "Moderate", "Demanding", "Overwhelming"),
                color = Color(0xFFFFC107),
                icon = "⚡"
            )
        }
    }
}