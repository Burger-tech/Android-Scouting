package org.chatfieldrobotics.scouting

import android.content.Context
import android.os.Bundle
import android.text.Layout
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color

// 1. NEW IMPORTS FOR THE ROUTER
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.stringPreferencesKey


// Color Variables ------------------------------------

const val bgColor = 0xFFFDFDFF
const val buttonColor = 0xFF62929E
const val beige = 0xFFC6C5B9
const val gray = 0xFF393D3F


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Shell()
        }
    }
}

@Composable
fun Shell() {
    // 2. BUILD THE ENGINE!
    // This creates the controller that handles switching pages
    val navController = rememberNavController()

    Scaffold(
        // Leaving this blank for now is totally fine!
        bottomBar = {
            Row(
                modifier = Modifier
                    .background(Color(bgColor))
                    .fillMaxWidth()
                    .padding(
                        bottom = 60.dp,
                        start = 20.dp,
                        end = 20.dp,
                    ),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = {navController.navigate("scoring")},
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(buttonColor)
                    ),
                    modifier = Modifier
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Scoring",
                        fontSize = 24.sp,
                    )
                }
                Button(
                    onClick = {navController.navigate("home")},
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(buttonColor)
                    ),
                    modifier = Modifier
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Home",
                        fontSize = 24.sp,
                    )
                }
                Button(
                    onClick = {navController.navigate("stats")},
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(buttonColor)
                    ),
                    modifier = Modifier
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Stats",
                        fontSize = 24.sp,
                    )
                }
            }

        }
    ) { paddingValues ->

        NavHost(
            // 3. Pass your newly created engine into the NavHost
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("home") { Homepage(navController) }
            composable("stats") { Stats() }
            composable("scoring") { Scoring() }
            composable("settings") { Settings() }
        }
    }
}