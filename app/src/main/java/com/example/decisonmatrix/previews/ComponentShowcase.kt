package com.example.decisonmatrix.previews

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.decisonmatrix.components.*
import com.example.decisonmatrix.domain.model.Effort
import com.example.decisonmatrix.domain.model.Idea
import com.example.decisonmatrix.domain.model.Impact
import com.example.decisonmatrix.domain.model.Profitability
import com.example.decisonmatrix.ui.theme.DecisonMatrixTheme

/**
 * Comprehensive showcase of all enhanced UI components for the Decision Matrix app.
 * This file provides visual previews of all the improved components that can be 
 * viewed in Android Studio's design preview pane.
 */

// Sample data for consistent previews
object SampleData {
    val sampleIdeas = listOf(
        Idea(1, "Quick Database Fix", Effort.Light, Impact.Significant),
        Idea(2, "Complete Platform Migration", Effort.Overwhelming, Impact.Transformational),
        Idea(3, "Update Documentation", Effort.Light, Impact.Minor),
        Idea(4, "Implement New Payment System", Effort.Demanding, Impact.Significant),
        Idea(5, "Fix Login Button Color", Effort.Effortless, Impact.Minor),
        Idea(6, "Redesign Mobile App", Effort.Moderate, Impact.Significant),
        Idea(7, "Add Machine Learning Features", Effort.Overwhelming, Impact.Transformational)
    )
    
    val plottableIdeas = sampleIdeas.mapIndexed { index, idea ->
        val profitabilities = Profitability.entries
        PlottableIdea.fromIdea(
            idea, 
            profitabilities[index % profitabilities.size]
        )
    }
}

@Preview(showBackground = true, name = "📊 Complete App Dashboard")
@Composable
fun CompleteAppPreview() {
    DecisonMatrixTheme {
        EnhancedDashboard(
            ideas = SampleData.sampleIdeas,
            selectedTab = NavigationTab.DASHBOARD
        )
    }
}

@Preview(showBackground = true, name = "📈 Matrix Visualization")
@Composable
fun MatrixVisualizationPreview() {
    DecisonMatrixTheme {
        DecisionMatrixVisualization(
            ideas = SampleData.plottableIdeas,
            selectedIdea = SampleData.plottableIdeas.first()
        )
    }
}

@Preview(showBackground = true, name = "➕ Add Idea Screen")
@Composable
fun AddIdeaScreenPreview() {
    DecisonMatrixTheme {
        EnhancedAddIdeaScreen()
    }
}

@Preview(showBackground = true, name = "📋 Idea Cards Showcase")
@Composable
fun IdeaCardsShowcasePreview() {
    DecisonMatrixTheme {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    )
                ) {
                    Text(
                        text = "Enhanced Idea Cards",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            
            items(SampleData.sampleIdeas.size) { index ->
                val idea = SampleData.sampleIdeas[index]
                EnhancedIdeasCard(
                    idea = idea,
                    onEditClick = {},
                    onDeleteClick = {},
                    onViewClick = {}
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "🎯 Priority Examples")
@Composable
fun PriorityExamplesPreview() {
    DecisonMatrixTheme {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Priority Quadrant Examples",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Each card shows a different priority category",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            // Quick Win Example
            item {
                EnhancedIdeasCard(
                    idea = Idea(1, "🟢 Quick Win: Fix Critical Bug", Effort.Light, Impact.Transformational)
                )
            }
            
            // Major Project Example
            item {
                EnhancedIdeasCard(
                    idea = Idea(2, "🟡 Major Project: Platform Rewrite", Effort.Overwhelming, Impact.Transformational)
                )
            }
            
            // Fill-in Example
            item {
                EnhancedIdeasCard(
                    idea = Idea(3, "🔵 Fill-in: Update README", Effort.Light, Impact.Minor)
                )
            }
            
            // Avoid Example
            item {
                EnhancedIdeasCard(
                    idea = Idea(4, "🔴 Avoid: Complex Low-Impact Feature", Effort.Overwhelming, Impact.Negligible)
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "📱 Mobile Layout")
@Composable
fun MobileLayoutPreview() {
    DecisonMatrixTheme {
        EnhancedDashboard(
            ideas = SampleData.sampleIdeas.take(3),
            selectedTab = NavigationTab.DASHBOARD
        )
    }
}

@Preview(showBackground = true, name = "📊 Matrix Plot Only")
@Composable
fun MatrixPlotOnlyPreview() {
    DecisonMatrixTheme {
        MatrixPlot(
            ideas = SampleData.plottableIdeas,
            selectedIdea = SampleData.plottableIdeas[1],
            onIdeaSelected = {}
        )
    }
}

@Preview(showBackground = true, name = "🎨 Slider Components")
@Composable
fun SliderComponentsPreview() {
    DecisonMatrixTheme {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Enhanced Slider Components",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            
            item {
                EnhancedMetricSlider(
                    title = "Effort Required",
                    subtitle = "How much work is needed?",
                    value = 2f,
                    onValueChange = {},
                    valueLabels = listOf("Effortless", "Light", "Moderate", "Demanding", "Overwhelming"),
                    color = getEffortColor(2),
                    icon = "⚡"
                )
            }
            
            item {
                EnhancedMetricSlider(
                    title = "Expected Impact",
                    subtitle = "What value will this bring?",
                    value = 4f,
                    onValueChange = {},
                    valueLabels = listOf("Negligible", "Minor", "Moderate", "Significant", "Transformational"),
                    color = getImpactColor(4),
                    icon = "🎯"
                )
            }
            
            item {
                EnhancedMetricSlider(
                    title = "Profitability Potential",
                    subtitle = "Revenue/cost benefit expected?",
                    value = 5f,
                    onValueChange = {},
                    valueLabels = listOf("Minimal", "Low", "Moderate", "High", "Exceptional"),
                    color = getProfitabilityColor(5),
                    icon = "💰"
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "📈 Empty State")
@Composable
fun EmptyStatePreview() {
    DecisonMatrixTheme {
        EnhancedDashboard(
            ideas = emptyList(),
            selectedTab = NavigationTab.DASHBOARD
        )
    }
}

@Preview(showBackground = true, name = "⚙️ Settings Screen")
@Composable
fun SettingsScreenPreview() {
    DecisonMatrixTheme {
        EnhancedDashboard(
            ideas = SampleData.sampleIdeas,
            selectedTab = NavigationTab.SETTINGS
        )
    }
}

@Preview(showBackground = true, name = "📊 Dashboard Summary")
@Composable
fun DashboardSummaryPreview() {
    DecisonMatrixTheme {
        DashboardSummary(
            ideas = SampleData.sampleIdeas,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, name = "🔍 List View Mode")
@Composable
fun ListViewModePreview() {
    DecisonMatrixTheme {
        IdeaListView(
            ideas = SampleData.plottableIdeas,
            selectedIdea = SampleData.plottableIdeas.first(),
            onIdeaSelected = {}
        )
    }
}

@Preview(showBackground = true, name = "📋 All Tabs Navigation")
@Composable
fun AllTabsNavigationPreview() {
    DecisonMatrixTheme {
        Column {
            // Dashboard Tab
            Text(
                text = "Dashboard Tab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(16.dp)
            )
            Box(modifier = Modifier.height(200.dp)) {
                EnhancedDashboard(
                    ideas = SampleData.sampleIdeas.take(2),
                    selectedTab = NavigationTab.DASHBOARD
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Matrix Tab Preview
            Text(
                text = "Matrix Tab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(16.dp)
            )
            Box(modifier = Modifier.height(200.dp)) {
                EnhancedDashboard(
                    ideas = SampleData.sampleIdeas.take(3),
                    selectedTab = NavigationTab.MATRIX
                )
            }
        }
    }
}

/**
 * Interactive preview that demonstrates the form with filled values
 */
@Preview(showBackground = true, name = "📝 Form with Data")
@Composable
fun FormWithDataPreview() {
    DecisonMatrixTheme {
        var formState by remember { 
            mutableStateOf(
                IdeaFormState(
                    name = "Mobile App Redesign",
                    description = "Complete redesign of our mobile application with modern UI/UX patterns and improved performance.",
                    effort = 3f,
                    impact = 4f,
                    profitability = 4f
                )
            )
        }
        
        EnhancedAddIdeaScreen(
            onSaveClick = { formState = it }
        )
    }
}

/**
 * Preview showing different screen orientations and sizes
 */
@Preview(showBackground = true, name = "💻 Responsive Design", widthDp = 800, heightDp = 480)
@Composable
fun ResponsiveDesignPreview() {
    DecisonMatrixTheme {
        EnhancedDashboard(
            ideas = SampleData.sampleIdeas,
            selectedTab = NavigationTab.MATRIX
        )
    }
}