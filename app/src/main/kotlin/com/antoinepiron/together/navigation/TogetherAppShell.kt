package com.antoinepiron.together.navigation

import android.content.res.Configuration
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antoinepiron.together.R
import com.antoinepiron.together.core.designsystem.TogetherSubCard
import com.antoinepiron.together.core.designsystem.TogetherTheme
import com.antoinepiron.together.core.designsystem.TogetherThemeTokens
import com.antoinepiron.together.core.i18n.AppLanguage
import com.antoinepiron.together.feature.calendar.CalendarScreen
import com.antoinepiron.together.feature.finance.FinanceScreen
import com.antoinepiron.together.feature.home.HomeScreen
import com.antoinepiron.together.feature.ideas.IdeasScreen
import com.antoinepiron.together.feature.meals.MealsScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TogetherAppShell(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    var currentDestination by rememberSaveable { mutableStateOf(TogetherDestination.HOME) }
    var mealsSubTab by rememberSaveable { mutableIntStateOf(0) }
    var mealsStoreFilter by rememberSaveable { mutableIntStateOf(0) }
    var showQuickAddSheet by rememberSaveable { mutableStateOf(false) }

    val extended = TogetherThemeTokens.colors

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            when {
                currentDestination == TogetherDestination.HOME -> {
                    FloatingActionButton(
                        onClick = { showQuickAddSheet = true },
                        shape = RoundedCornerShape(18.dp),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.home_quick_add_desc),
                        )
                    }
                }

                currentDestination == TogetherDestination.IDEAS -> {
                    ExtendedFloatingActionButton(
                        onClick = {},
                        shape = RoundedCornerShape(18.dp),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                        text = { Text(stringResource(R.string.ideas_add_fab)) },
                    )
                }

                currentDestination == TogetherDestination.CALENDAR -> {
                    ExtendedFloatingActionButton(
                        onClick = {},
                        shape = RoundedCornerShape(18.dp),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                        text = { Text(stringResource(R.string.calendar_add_event_fab)) },
                    )
                }

                currentDestination == TogetherDestination.MEALS && mealsSubTab == 2 -> {
                    ExtendedFloatingActionButton(
                        onClick = {},
                        shape = RoundedCornerShape(18.dp),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                        text = { Text(stringResource(R.string.meals_add_dish_fab)) },
                    )
                }
            }
        },
        bottomBar = {
            Column {
                HorizontalDivider(color = extended.hairlineBorder)
                NavigationBar(
                    containerColor = extended.navBarContainer,
                    tonalElevation = 0.dp,
                ) {
                    TogetherDestination.entries.forEach { destination ->
                        val selected = currentDestination == destination
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentDestination = destination },
                            icon = {
                                Icon(
                                    imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                    contentDescription = stringResource(destination.labelRes),
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(destination.labelRes),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                indicatorColor = extended.activeNavPill,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Crossfade(
                targetState = currentDestination,
                label = "together_tab_transition",
            ) { destination ->
                when (destination) {
                    TogetherDestination.HOME -> HomeScreen(
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = onToggleTheme,
                        currentLanguage = currentLanguage,
                        onSelectLanguage = onSelectLanguage,
                        onOpenMeals = { currentDestination = TogetherDestination.MEALS },
                        onOpenFinance = { currentDestination = TogetherDestination.FINANCE },
                        onOpenIdeas = { currentDestination = TogetherDestination.IDEAS },
                    )

                    TogetherDestination.MEALS -> MealsScreen(
                        selectedSubTab = mealsSubTab,
                        onSelectSubTab = { mealsSubTab = it },
                        selectedStoreIndex = mealsStoreFilter,
                        onSelectStoreIndex = { mealsStoreFilter = it },
                    )

                    TogetherDestination.CALENDAR -> CalendarScreen()
                    TogetherDestination.IDEAS -> IdeasScreen()
                    TogetherDestination.FINANCE -> FinanceScreen()
                }
            }
        }
    }

    if (showQuickAddSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showQuickAddSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.quick_add_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.quick_add_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickActionTile(
                        title = stringResource(R.string.quick_add_expense),
                        subtitle = stringResource(R.string.quick_add_expense_desc),
                        onClick = {
                            showQuickAddSheet = false
                            currentDestination = TogetherDestination.FINANCE
                        },
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionTile(
                        title = stringResource(R.string.quick_add_grocery),
                        subtitle = stringResource(R.string.quick_add_grocery_desc),
                        onClick = {
                            showQuickAddSheet = false
                            mealsSubTab = 0
                            currentDestination = TogetherDestination.MEALS
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickActionTile(
                        title = stringResource(R.string.quick_add_idea),
                        subtitle = stringResource(R.string.quick_add_idea_desc),
                        onClick = {
                            showQuickAddSheet = false
                            currentDestination = TogetherDestination.IDEAS
                        },
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionTile(
                        title = stringResource(R.string.quick_add_event),
                        subtitle = stringResource(R.string.quick_add_event_desc),
                        onClick = {
                            showQuickAddSheet = false
                            currentDestination = TogetherDestination.CALENDAR
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TogetherSubCard(
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(name = "Light EN", showBackground = true, locale = "en")
@Preview(name = "Dark FR", showBackground = true, locale = "fr", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TogetherAppShellPreview() {
    TogetherTheme {
        TogetherAppShell(
            isDarkTheme = false,
            onToggleTheme = {},
            currentLanguage = AppLanguage.ENGLISH,
            onSelectLanguage = {},
        )
    }
}
