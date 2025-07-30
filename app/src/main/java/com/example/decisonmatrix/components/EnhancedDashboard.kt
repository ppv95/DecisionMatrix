package com.example.decisonmatrix.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.decisonmatrix.domain.model.Effort
import com.example.decisonmatrix.domain.model.Idea
import com.example.decisonmatrix.domain.model.Impact
import com.example.decisonmatrix.domain.model.Profitability
import com.example.decisonmatrix.ui.theme.DecisonMatrixTheme

enum class NavigationTab {
    DASHBOARD, MATRIX, IDEAS, SETTINGS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnhancedDashboard(
    ideas: List<Idea> = emptyList(),
    selectedTab: NavigationTab = NavigationTab.DASHBOARD,
    onTabSelected: (NavigationTab) -> Unit = {},
    onAddIdeaClick: () -> Unit = {},
    onIdeaClick: (Idea) -> Unit = {},
    onEditIdeaClick: (Idea) -> Unit = {},
    onDeleteIdeaClick: (Idea) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = when (selectedTab) {
                            NavigationTab.DASHBOARD -> "Decision Matrix"
                            NavigationTab.MATRIX -> "Matrix View"
                            NavigationTab.IDEAS -> "All Ideas"
                            NavigationTab.SETTINGS -> "Settings"
                        }
                    )
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                    label = { Text("Home") },
                    selected = selectedTab == NavigationTab.DASHBOARD,
                    onClick = { onTabSelected(NavigationTab.DASHBOARD) }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = "Matrix") },
                    label = { Text("Matrix") },
                    selected = selectedTab == NavigationTab.MATRIX,
                    onClick = { onTabSelected(NavigationTab.MATRIX) }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = "Ideas") },
                    label = { Text("Ideas") },
                    selected = selectedTab == NavigationTab.IDEAS,
                    onClick = { onTabSelected(NavigationTab.IDEAS) }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                    selected = selectedTab == NavigationTab.SETTINGS,
                    onClick = { onTabSelected(NavigationTab.SETTINGS) }
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddIdeaClick,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Idea")
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedTab) {
                NavigationTab.DASHBOARD -> {
                    DashboardContent(
                        ideas = ideas,
                        onIdeaClick = onIdeaClick,
                        onEditIdeaClick = onEditIdeaClick,
                        onDeleteIdeaClick = onDeleteIdeaClick
                    )
                }
                NavigationTab.MATRIX -> {
                    val plottableIdeas = ideas.map { idea ->
                        PlottableIdea.fromIdea(idea, Profitability.High) // Default profitability
                    }
                    DecisionMatrixVisualization(
                        ideas = plottableIdeas
                    )
                }
                NavigationTab.IDEAS -> {
                    IdeasListContent(
                        ideas = ideas,
                        onIdeaClick = onIdeaClick,
                        onEditIdeaClick = onEditIdeaClick,
                        onDeleteIdeaClick = onDeleteIdeaClick
                    )
                }
                NavigationTab.SETTINGS -> {
                    SettingsContent()
                }
            }
        }
    }
}

@Composable
fun DashboardContent(
    ideas: List<Idea>,
    onIdeaClick: (Idea) -> Unit,
    onEditIdeaClick: (Idea) -> Unit,
    onDeleteIdeaClick: (Idea) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 0.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // Dashboard Summary
        item {
            DashboardSummary(ideas = ideas)
        }
        
        // Recent Ideas Header
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Recent Ideas",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        
        // Ideas List
        if (ideas.isEmpty()) {
            item {
                EmptyStateCard()
            }
        } else {
            items(ideas.take(5)) { idea -> // Show only first 5 on dashboard
                EnhancedIdeasCard(
                    idea = idea,
                    onViewClick = { onIdeaClick(idea) },
                    onEditClick = { onEditIdeaClick(idea) },
                    onDeleteClick = { onDeleteIdeaClick(idea) }
                )
            }
            
            if (ideas.size > 5) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+${ideas.size - 5} more ideas",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        
        // Bottom spacing for FAB
        item {
            Spacer(modifier = Modifier.height(88.dp))
        }
    }
}

@Composable
fun DashboardSummary(
    ideas: List<Idea>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Dashboard Overview",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            val quickWins = ideas.count { 
                val effort = it.ideaEffort.ordinal + 1
                val impact = it.impact.ordinal + 1
                impact >= 4 && effort <= 2
            }
            val majorProjects = ideas.count { 
                val effort = it.ideaEffort.ordinal + 1
                val impact = it.impact.ordinal + 1
                impact >= 4 && effort >= 4
            }
            val totalIdeas = ideas.size
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SummaryStatCard(
                    icon = "📊",
                    value = totalIdeas.toString(),
                    label = "Total Ideas",
                    color = MaterialTheme.colorScheme.primary
                )
                SummaryStatCard(
                    icon = "🎯",
                    value = quickWins.toString(),
                    label = "Quick Wins",
                    color = MaterialTheme.colorScheme.secondary
                )
                SummaryStatCard(
                    icon = "⚡",
                    value = majorProjects.toString(),
                    label = "Major Projects",
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            
            if (ideas.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                
                // Top scoring idea
                val topIdea = ideas.maxByOrNull { idea ->
                    val effort = 6 - (idea.ideaEffort.ordinal + 1) // Reverse effort
                    val impact = idea.impact.ordinal + 1
                    effort * 0.4f + impact * 0.6f
                }
                
                topIdea?.let { idea ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🏆 Top Idea: ",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = idea.ideaName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryStatCard(
    icon: String,
    value: String,
    label: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = icon,
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun IdeasListContent(
    ideas: List<Idea>,
    onIdeaClick: (Idea) -> Unit,
    onEditIdeaClick: (Idea) -> Unit,
    onDeleteIdeaClick: (Idea) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 0.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        if (ideas.isEmpty()) {
            item {
                EmptyStateCard()
            }
        } else {
            items(ideas) { idea ->
                EnhancedIdeasCard(
                    idea = idea,
                    onViewClick = { onIdeaClick(idea) },
                    onEditClick = { onEditIdeaClick(idea) },
                    onDeleteClick = { onDeleteIdeaClick(idea) }
                )
            }
        }
        
        // Bottom spacing for FAB
        item {
            Spacer(modifier = Modifier.height(88.dp))
        }
    }
}

@Composable
fun EmptyStateCard(
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "💡",
                style = MaterialTheme.typography.displayMedium
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "No Ideas Yet",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Start building your decision matrix by adding your first idea. Tap the + button to get started!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SettingsContent(
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Card {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "About Decision Matrix",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "This app helps you evaluate and prioritize your ideas using a systematic decision matrix approach. Ideas are plotted based on effort required and expected impact, helping you identify quick wins and major projects.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        
        item {
            Card {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Scoring System",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "• Effort: Lower effort scores higher (1=Overwhelming, 5=Easy)\n" +
                              "• Impact: Higher impact scores higher (1=Negligible, 5=Transformational)\n" +
                              "• Profitability: Higher profitability scores higher\n" +
                              "• Total Score: Weighted combination (30% Effort, 40% Impact, 30% Profitability)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        
        item {
            Card {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Priority Quadrants",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "🟢 Quick Win: High Impact, Low Effort - Do first!\n" +
                              "🟡 Major Project: High Impact, High Effort - Plan carefully\n" +
                              "🔵 Fill-in: Low Impact, Low Effort - Do when time allows\n" +
                              "🔴 Avoid: Low Impact, High Effort - Consider alternatives",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// Sample data for previews
fun getSampleIdeas(): List<Idea> {
    return listOf(
        Idea(1, "Quick Database Optimization", Effort.Light, Impact.Significant),
        Idea(2, "Complete Platform Migration", Effort.Overwhelming, Impact.Transformational),
        Idea(3, "Update User Documentation", Effort.Light, Impact.Minor),
        Idea(4, "Implement Dark Mode", Effort.Moderate, Impact.Moderate),
        Idea(5, "Add Advanced Analytics", Effort.Demanding, Impact.Significant),
        Idea(6, "Fix Minor UI Bugs", Effort.Effortless, Impact.Minor),
        Idea(7, "Redesign Login Flow", Effort.Moderate, Impact.Significant)
    )
}

// Preview components
@Preview(showBackground = true)
@Composable
fun EnhancedDashboardPreview() {
    DecisonMatrixTheme {
        EnhancedDashboard(
            ideas = getSampleIdeas(),
            selectedTab = NavigationTab.DASHBOARD
        )
    }
}

@Preview(showBackground = true, name = "Matrix Tab")
@Composable
fun EnhancedDashboardMatrixPreview() {
    DecisonMatrixTheme {
        EnhancedDashboard(
            ideas = getSampleIdeas(),
            selectedTab = NavigationTab.MATRIX
        )
    }
}

@Preview(showBackground = true, name = "Empty State")
@Composable
fun EnhancedDashboardEmptyPreview() {
    DecisonMatrixTheme {
        EnhancedDashboard(
            ideas = emptyList(),
            selectedTab = NavigationTab.DASHBOARD
        )
    }
}

@Preview(showBackground = true, name = "Settings")
@Composable
fun SettingsContentPreview() {
    DecisonMatrixTheme {
        SettingsContent()
    }
}