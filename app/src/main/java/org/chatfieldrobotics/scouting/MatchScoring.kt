package org.chatfieldrobotics.scouting

import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.flow.first
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.os.Environment
import java.io.File

// -------------------------------------------------------------------------
// NOTE: We do NOT declare the DataStore or preference keys here because
// they are already declared at the top of your Homepage.kt file!
// -------------------------------------------------------------------------

data class MatchData(
    val matchNumber: String,
    val scouterName: String,
    val scoutingTeam: String,
    val robotNumber: String,
    val autoPerformance: String,
    val pointScoring: String,
    val special: String,
    val text: String,
) {
    fun toJsonString(): String {
        val json = JSONObject()
        json.put("matchNumber", matchNumber)
        json.put("scouterName", scouterName)
        json.put("scoutingTeam", scoutingTeam)
        json.put("robotNumber", robotNumber)
        json.put("autoPerformance", autoPerformance)
        json.put("pointScoring", pointScoring)
        json.put("special", special)
        json.put("text", text)
        json.put("timestamp", System.currentTimeMillis())
        return json.toString()
    }
}

fun saveMatchLocally(context: Context, match: MatchData) {
    try {
        val jsonString = match.toJsonString()

        val dateFormat = SimpleDateFormat("yyyy-MM-dd_HH-mm", Locale.US)
        val dateString = dateFormat.format(Date())
        val filename = "${match.matchNumber}_${dateString}_${AppState.scouterName.replace(" ", "")}.json"

        // --- NEW WAY: Save to External App Directory ---
        val directory = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)

        if (directory != null) {
            // Create the file in that directory
            val file = File(directory, filename)

            // Write the JSON string to the file
            file.writeText(jsonString)

            Log.d("ScoutingApp", "Saved $filename successfully to External Storage!")
        } else {
            Log.e("ScoutingApp", "External storage is not available.")
        }

    } catch (e: Exception) {
        Log.e("ScoutingApp", "Failed to save match: ${e.message}")
    }
}

@Composable
fun MatchScoring(navController: NavController) {
    val context = LocalContext.current

    // UI States
    var matchNumberTemp by remember { mutableStateOf("") }
    var robotNumberTemp by remember { mutableStateOf("") }
    var autoPerformanceTemp by remember { mutableStateOf(1f) }
    var pointScoringTemp by remember { mutableStateOf(1f) }
    var textTemp by remember { mutableStateOf("") }

    // Dropdown State
    var expanded by remember { mutableStateOf(false) }
    var specialTemp by remember { mutableStateOf("None / Normal Operation") }
    val specialOptions = listOf(
        "None / Normal Operation",
        "Broke Down (Mechanical)",
        "Lost Connection / Died",
        "Tipped Over",
        "Played Heavy Defense"
    )

    // REMOVED: The DataStore LaunchedEffect block. We don't need it anymore!

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(bgColor))
    ) {

        // 1. HEADER
        Box(
            modifier = Modifier
                .background(Color(gray))
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Match Scouting",
                color = Color.White,
                fontSize = 32.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center)
            )

            Button(
                onClick = { navController.navigate("pitScoring") },
                colors = buttonColors(containerColor = Color(buttonColor)),
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Text("Pit")
            }
        }

        val scrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 32.dp)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, start = 16.dp, end = 16.dp)
            ) {
                OutlinedTextField(
                    value = matchNumberTemp,
                    onValueChange = { matchNumberTemp = it },
                    label = { Text("Match Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 4.dp)
                )
                OutlinedTextField(
                    value = robotNumberTemp,
                    onValueChange = { robotNumberTemp = it },
                    label = { Text("Robot Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Autonomous Performance",
                    color = Color.White,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Rate the robot's pre-programmed routine (1 = Did nothing/Broke, 5 = Flawless execution)",
                    color = Color.LightGray,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp)
                )
                Text(
                    text = "Rating: ${autoPerformanceTemp.toInt()}",
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Slider(
                    value = autoPerformanceTemp,
                    onValueChange = { autoPerformanceTemp = it },
                    valueRange = 1f..5f,
                    steps = 3
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Teleop Performance (Point Scoring)",
                    color = Color.White,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Rate the robot's scoring ability during driver control (1 = Bad Scoring, 5 = Insanely high point scoring)",
                    color = Color.LightGray,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp)
                )
                Text(
                    text = "Rating: ${pointScoringTemp.toInt()}",
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Slider(
                    value = pointScoringTemp,
                    onValueChange = { pointScoringTemp = it },
                    valueRange = 1f..5f,
                    steps = 3
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // SECTION 4: ROBOT STATUS (DROPDOWN)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                // The visible text field (Read Only)
                OutlinedTextField(
                    value = specialTemp,
                    onValueChange = { },
                    readOnly = true,
                    label = { Text("Robot Status / Issues") },
                    modifier = Modifier.fillMaxWidth()
                )

                // An invisible box overlaid on the text field to catch the click
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Color.Transparent)
                        .clickable { expanded = true }
                )

                // The actual dropdown menu
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    specialOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                specialTemp = option
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // SECTION 5: GENERAL NOTES
            OutlinedTextField(
                value = textTemp,
                onValueChange = { textTemp = it },
                label = { Text("General Notes / Comments") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(120.dp),
                maxLines = 5
            )

            Spacer(modifier = Modifier.height(32.dp))

            // 3. THE SUBMIT BUTTON
            Button(
                onClick = {
                    val matchData = MatchData(
                        matchNumber = matchNumberTemp,
                        // CHANGE IS HERE: Pull directly from your global AppState!
                        scouterName = AppState.scouterName,
                        scoutingTeam = AppState.teamNumber,
                        robotNumber = robotNumberTemp,
                        autoPerformance = autoPerformanceTemp.toInt().toString(),
                        pointScoring = pointScoringTemp.toInt().toString(),
                        special = specialTemp,
                        text = textTemp
                    )

                    // Save the file
                    saveMatchLocally(context, matchData)

                    // Clear the form for the next match
                    matchNumberTemp = ""
                    robotNumberTemp = ""
                    autoPerformanceTemp = 1f
                    pointScoringTemp = 1f
                    specialTemp = specialOptions[0]
                    textTemp = ""
                },
                colors = buttonColors(containerColor = Color(buttonColor)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(60.dp)
            ) {
                Text("Submit Match", fontSize = 20.sp, color = Color.White)
            }
        }
    }
}