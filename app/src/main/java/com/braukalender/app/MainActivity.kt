package com.braukalender.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.braukalender.app.ui.beers.BeerDetailScreen
import com.braukalender.app.ui.beers.BeerListScreen
import com.braukalender.app.ui.calendar.CalendarScreen
import com.braukalender.app.ui.recipe.RecipeScreen
import com.braukalender.app.ui.shopping.ShoppingListScreen
import com.braukalender.app.ui.theme.BraukalenderTheme

class MainActivity : ComponentActivity() {

    private val viewModel: BrauViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BraukalenderTheme {
                val navController = rememberNavController()
                Scaffold(
                    bottomBar = { BottomBar(navController) }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "sude",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("sude") {
                            BeerListScreen(
                                viewModel = viewModel,
                                onBeerClick = { id -> navController.navigate("sud/$id") },
                                onAddBeer = { navController.navigate("sud/new") }
                            )
                        }
                        composable(
                            route = "sud/{beerId}",
                            arguments = listOf(navArgument("beerId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val beerId = backStackEntry.arguments?.getString("beerId")
                            BeerDetailScreen(
                                viewModel = viewModel,
                                beerIdArg = beerId,
                                onNavigateBack = { navController.popBackStack() },
                                onBeerCreated = { id ->
                                    navController.navigate("sud/$id") {
                                        popUpTo("sud/new") { inclusive = true }
                                    }
                                },
                                onOpenRecipe = { id -> navController.navigate("rezept/$id") }
                            )
                        }
                        composable(
                            route = "rezept/{beerId}",
                            arguments = listOf(navArgument("beerId") { type = NavType.LongType })
                        ) { backStackEntry ->
                            RecipeScreen(
                                viewModel = viewModel,
                                beerId = backStackEntry.arguments!!.getLong("beerId"),
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable("einkaufsliste") {
                            ShoppingListScreen(viewModel = viewModel)
                        }
                        composable("kalender") {
                            CalendarScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

private sealed class Tab(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    data object Sude : Tab("sude", "Sude", Icons.Filled.ListAlt)
    data object Einkaufsliste : Tab("einkaufsliste", "Einkaufsliste", Icons.Filled.ShoppingCart)
    data object Kalender : Tab("kalender", "Kalender", Icons.Filled.CalendarMonth)
}

@Composable
private fun BottomBar(navController: NavHostController) {
    val tabs = listOf(Tab.Sude, Tab.Einkaufsliste, Tab.Kalender)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.hierarchy?.firstOrNull()?.route
    NavigationBar {
        tabs.forEach { tab ->
            NavigationBarItem(
                selected = currentRoute == tab.route,
                onClick = {
                    navController.navigate(tab.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label) }
            )
        }
    }
}
