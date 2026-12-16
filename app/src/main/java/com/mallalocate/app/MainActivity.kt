package com.mallalocate.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mallalocate.app.design.theme.MallaLocateTheme
import com.mallalocate.app.design.theme.ElectricCyan
import com.mallalocate.app.design.theme.SecureGreen
import com.mallalocate.app.design.theme.NightBlue
import com.mallalocate.app.design.theme.Graphite
import com.mallalocate.app.feature.parent.ParentScreen
import com.mallalocate.app.feature.child.ChildScreen
import com.mallalocate.app.data.Prefs

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MallaLocateTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val savedRole = remember { Prefs.getRole(context) }
    
    // Si ya hay un rol guardado, iniciamos ahí. Si no, en la bienvenida.
    val startDest = if (savedRole == "parent") "parent" else if (savedRole == "child") "child" else "welcome"

    NavHost(navController = navController, startDestination = startDest) {
        composable("welcome") { WelcomeScreen(navController) }
        composable("parent") { ParentScreen(onBack = { 
            Prefs.clearRole(context)
            navController.navigate("welcome") { popUpTo(0) } 
        }) }
        composable("child") { ChildScreen(onBack = { 
            Prefs.clearRole(context)
            navController.navigate("welcome") { popUpTo(0) } 
        }) }
    }
}

@Composable
fun WelcomeScreen(navController: androidx.navigation.NavController) {
    val context = LocalContext.current
    val gradient = Brush.verticalGradient(colors = listOf(NightBlue, Graphite))

    Column(
        modifier = Modifier.fillMaxSize().background(gradient).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("MALLA LOCATE", color = ElectricCyan, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Selecciona el modo para este dispositivo", color = MaterialTheme.colorScheme.onBackground, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = { 
                Prefs.saveRole(context, "parent")
                navController.navigate("parent") { popUpTo("welcome") { inclusive = true } }
            },
            modifier = Modifier.fillMaxWidth().height(64.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan)
        ) {
            Text("CONFIGURAR COMO PADRE", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NightBlue)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { 
                Prefs.saveRole(context, "child")
                navController.navigate("child") { popUpTo("welcome") { inclusive = true } }
            },
            modifier = Modifier.fillMaxWidth().height(64.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SecureGreen)
        ) {
            Text("CONFIGURAR COMO HIJO", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NightBlue)
        }
    }
}
