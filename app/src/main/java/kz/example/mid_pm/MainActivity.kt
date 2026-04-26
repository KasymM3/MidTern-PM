package kz.example.mid_pm

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        // Google Sign-In callback
        if (requestCode == 9001) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)
                // Handle Google login success
                val idToken = account?.idToken
                if (idToken != null) {
                    // Pass idToken to AuthViewModel
                }
            } catch (e: ApiException) {
                // Handle error
            }
        }
    }
}

