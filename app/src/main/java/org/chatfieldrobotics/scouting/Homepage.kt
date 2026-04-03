package org.chatfieldrobotics.scouting

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.navigation.NavController
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

val Context.dataStore by preferencesDataStore(name = "settings")
val SCOUTER_NAME = stringPreferencesKey("scouter_name")
val TEAM_NUMBER = stringPreferencesKey("team_number")

@Composable
fun Homepage(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var teamInput by remember { mutableStateOf("") }
    var scoutInput by remember { mutableStateOf("") }

    // FIXED: Combined the DataStore loading into one block
    LaunchedEffect(Unit) {
        val preferences = context.dataStore.data.first()

        // 1. Update the local text boxes
        teamInput = preferences[TEAM_NUMBER] ?: ""
        scoutInput = preferences[SCOUTER_NAME] ?: ""

        // 2. CRITICAL: Immediately update global AppState so the
        // MatchScoring page knows who is logged in without them needing to click 'Save'
        if (teamInput.isNotEmpty()) AppState.teamNumber = teamInput
        if (scoutInput.isNotEmpty()) AppState.scouterName = scoutInput
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(bgColor))
    ) {

        Box(
            modifier = Modifier
                .background(Color(gray))
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "9068 Scouting",
                color = Color.White,
                fontSize = 32.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center)
            )

            Button(
                onClick = { navController.navigate("settings") },
                colors = buttonColors(containerColor = Color(buttonColor)),
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Text("Settings")
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {

            // --- TEAM NUMBER SECTION ---
            OutlinedTextField(
                value = teamInput,
                onValueChange = { teamInput = it },
                label = { Text("Team Number") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    scope.launch {
                        context.dataStore.edit { settings ->
                            settings[TEAM_NUMBER] = teamInput
                        }
                    }
                    // FIXED: Update the global team state, NOT the scouter name!
                    AppState.teamNumber = teamInput
                },
                colors = buttonColors(containerColor = Color(buttonColor)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Team")
            }

            // --- SCOUTER NAME SECTION ---
            OutlinedTextField(
                value = scoutInput,
                onValueChange = { scoutInput = it },
                label = { Text("Scout Name") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    scope.launch {
                        context.dataStore.edit { settings ->
                            settings[SCOUTER_NAME] = scoutInput
                        }
                    }
                    // FIXED: Tell AppState the new scouter name!
                    AppState.scouterName = scoutInput
                },
                colors = buttonColors(containerColor = Color(buttonColor)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Name")
            }
        }
    }
}