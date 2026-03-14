package org.chatfieldrobotics.scouting

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize // Added this!
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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



//suspend fun saveName(context: Context, name: String) {
//    context.dataStore.edit { settings ->
//        settings[SCOUTER_NAME] = name
//    }
//}
//
//suspend fun saveNumber(context: Context, name: String) {
//    context.dataStore.edit { settings ->
//        settings[TEAM_NUMBER] = name
//    }
//}

@Composable
fun Homepage(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var teamInput by remember { mutableStateOf("") }
    var scoutInput by remember { mutableStateOf("") }


    LaunchedEffect(Unit) {
        // We go to the dataStore, grab the first value we find,
        // and set our text box to that value!
        val preferences = context.dataStore.data.first()
        teamInput = preferences[TEAM_NUMBER] ?: ""
    }
    LaunchedEffect(Unit) {
        // We go to the dataStore, grab the first value we find,
        // and set our text box to that value!
        val preferences = context.dataStore.data.first()
        scoutInput = preferences[SCOUTER_NAME] ?: ""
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
                colors = buttonColors(
                    containerColor = Color(buttonColor)
                ),
                // Pins it vertically centered, but on the far right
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

            OutlinedTextField(
                value = teamInput,
                onValueChange = { teamInput = it }, // Updates the screen as you type
                label = { Text("Team Number") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    // Launch a coroutine to save in the background
                    scope.launch {
                        context.dataStore.edit { settings ->
                            settings[TEAM_NUMBER] = teamInput
                        }
                    }
                },
                colors = buttonColors(
                    containerColor = Color(buttonColor)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Team")
            }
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
                },
                colors = buttonColors(
                    containerColor = Color(buttonColor)
                ),
                modifier = Modifier
                    .fillMaxWidth()

            ) {
                Text("Save Name")
            }
        }
    }
}

