package io.github.kotplat.reusebench.compose.c

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.github.kotplat.reusebench.compose.c.screens.CardDetailsScreen
import io.github.kotplat.reusebench.compose.c.screens.HomeScreen
import io.github.kotplat.reusebench.compose.c.screens.ReceiptsScreen
import io.github.kotplat.reusebench.compose.c.screens.SettingsScreen
import io.github.kotplat.reusebench.compose.c.screens.TransferScreen
import io.github.kotplat.reusebench.compose.common.CardDetailsRoute
import io.github.kotplat.reusebench.compose.common.HomeRoute
import io.github.kotplat.reusebench.compose.common.ReceiptsRoute
import io.github.kotplat.reusebench.compose.common.SettingsRoute
import io.github.kotplat.reusebench.compose.common.TransferRoute

@Composable
fun BenchNavHost() {
    val nav = rememberNavController()
    NavHost(nav, startDestination = HomeRoute) {
        composable<HomeRoute> {
            HomeScreen(
                onOpenCard = { nav.navigate(CardDetailsRoute(it.id)) },
                onTransfer = { nav.navigate(TransferRoute) },
                onSettings = { nav.navigate(SettingsRoute) },
                onReceipts = { nav.navigate(ReceiptsRoute) },
            )
        }
        composable<CardDetailsRoute> { CardDetailsScreen(onBack = nav::popBackStack) }
        composable<TransferRoute> { TransferScreen(onBack = nav::popBackStack) }
        composable<ReceiptsRoute> { ReceiptsScreen(onBack = nav::popBackStack) }
        composable<SettingsRoute> { SettingsScreen(onBack = nav::popBackStack) }
    }
}
