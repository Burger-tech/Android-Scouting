package org.chatfieldrobotics.scouting

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

// 1. NEW IMPORTS FOR THE ROUTER
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow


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
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 48.dp, start = 6.dp, end = 6.dp) // Outer space
            ){
                Row(
                    modifier = Modifier
//                    .shadow(elevation = 8.dp, shape = CircleShape)
                        .clip(CircleShape)
                        .background(Color.Gray.copy(alpha = 0.6f))
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 0.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { navController.navigate("matchScoring") },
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
                        onClick = { navController.navigate("home") },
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
                        onClick = { navController.navigate("stats") },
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

        }
    ) { paddingValues ->

        NavHost(
            // 3. Pass your newly created engine into the NavHost
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("home") { Homepage(navController) }

            // FIX: Just pass the navController here!
            composable("stats") { Stats(navController) }

            composable("matchScoring") { MatchScoring(navController) }
            composable("settings") { Settings() }
            composable("pitScoring") { PitScouting() }
        }

    }
}