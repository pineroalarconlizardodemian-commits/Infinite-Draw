package com.pineroalarconlizardodemian.infinitedraw

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.pineroalarconlizardodemian.infinitedraw.data.HojaRepository
import com.pineroalarconlizardodemian.infinitedraw.ui.LienzoScreen
import com.pineroalarconlizardodemian.infinitedraw.ui.MenuScreen
import com.pineroalarconlizardodemian.infinitedraw.theme.InfiniteDrawTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = HojaRepository(this)
        setContent {
            InfiniteDrawTheme {
                AppNav(repo)
            }
        }
    }
}

@Composable
fun AppNav(repo: HojaRepository) {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "menu") {
        composable("menu") {
            MenuScreen(
                repo = repo,
                onAbrirHoja = { id -> nav.navigate("lienzo/$id") },
                onNuevaHoja = { id -> nav.navigate("lienzo/$id") }
            )
        }
        composable(
            route = "lienzo/{id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { back ->
            val id = back.arguments?.getString("id") ?: return@composable
            LienzoScreen(
                repo = repo,
                hojaId = id,
                onSalir = { nav.popBackStack() }
            )
        }
    }
}
