package kz.example.mid_pm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import kz.example.mid_pm.presentation.navigation.AppNavGraph
import kz.example.mid_pm.ui.theme.MidPMTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as BudgetTrackerApp
        setContent {
            MidPMTheme {
                AppNavGraph(app = app)
            }
        }
    }
}
