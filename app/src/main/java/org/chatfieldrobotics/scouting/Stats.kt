package org.chatfieldrobotics.scouting

import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import android.os.Environment
import java.io.File

data class RobotStats(
    val robotNumber: String,
    val matches: List<MatchData>,
    val avgAuto: Float,
    val avgTeleop: Float,
    val totalPerformance: Float
)

// -------------------------------------------------------------------------
// FILE LOADING & MATH LOGIC
// -------------------------------------------------------------------------
fun loadAllMatchesLocally(context: Context): List<MatchData> {
    val matches = mutableListOf<MatchData>()
    try {
        // --- NEW WAY: Read from External App Directory ---
        val directory = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)

        // Find all files in this external directory ending with .json
        val files = directory?.listFiles { _, name -> name.endsWith(".json") }

        files?.forEach { file ->
            try {
                val jsonString = file.readText()
                val jsonObject = JSONObject(jsonString)

                val match = MatchData(
                    matchNumber = jsonObject.optString("matchNumber", "N/A"),
                    scouterName = jsonObject.optString("scouterName", "Unknown"),
                    scoutingTeam = jsonObject.optString("scoutingTeam", "Unknown"),
                    robotNumber = jsonObject.optString("robotNumber", "Unknown"),
                    autoPerformance = jsonObject.optString("autoPerformance", "0"),
                    pointScoring = jsonObject.optString("pointScoring", "0"),
                    special = jsonObject.optString("special", "None"),
                    text = jsonObject.optString("text", "")
                )
                matches.add(match)
            } catch (e: Exception) {
                Log.e("ScoutingApp", "Error parsing file: ${file.name}", e)
            }
        }
    } catch (e: Exception) {
        Log.e("ScoutingApp", "Failed to load matches: ${e.message}")
    }

    // Sort matches by match number so they display in numerical order
    return matches.sortedBy { it.matchNumber.toIntOrNull() ?: 0 }
}

/**
 * Groups matches by robot, calculates averages, applies your formula, and sorts them.
 */
fun processRobotStats(matches: List<MatchData>): List<RobotStats> {
    val grouped = matches.groupBy { it.robotNumber }

    return grouped.map { (robotNum, robotMatches) ->
        // Calculate averages, defaulting to 0 if parsing fails
        val avgAuto = robotMatches.mapNotNull { it.autoPerformance.toFloatOrNull() }.average().toFloat().takeIf { !it.isNaN() } ?: 0f
        val avgTeleop = robotMatches.mapNotNull { it.pointScoring.toFloatOrNull() }.average().toFloat().takeIf { !it.isNaN() } ?: 0f

        // YOUR CUSTOM FORMULA
        val totalPerformance = (avgAuto * 0.75f + avgTeleop) / 2f

        RobotStats(
            robotNumber = robotNum,
            matches = robotMatches.sortedBy { it.matchNumber.toIntOrNull() ?: 0 },
            avgAuto = avgAuto,
            avgTeleop = avgTeleop,
            totalPerformance = totalPerformance
        )
    }.sortedByDescending { it.totalPerformance } // Best robots at the top!
}

// -------------------------------------------------------------------------
// 1. MAIN SCREEN (Handles both the Leaderboard and the Detail View)
// -------------------------------------------------------------------------
@Composable
fun Stats(navController: NavController) {
    val context = LocalContext.current
    var leaderboardStats by remember { mutableStateOf<List<RobotStats>>(emptyList()) }

    // State to track if we are looking at the main list or a specific robot
    var selectedRobot by remember { mutableStateOf<RobotStats?>(null) }

    LaunchedEffect(Unit) {
        val rawMatches = withContext(Dispatchers.IO) { loadAllMatchesLocally(context) }
        leaderboardStats = processRobotStats(rawMatches)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(bgColor))
    ) {
        // HEADER
        Box(
            modifier = Modifier
                .background(Color(gray))
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Button(
                onClick = {
                    if (selectedRobot != null) {
                        selectedRobot = null // Go back to leaderboard
                    } else {
                        navController.popBackStack() // Go back to home
                    }
                },
                colors = buttonColors(containerColor = Color(buttonColor)),
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Text("Back", color = Color.White)
            }

            Text(
                text = if (selectedRobot == null) "Leaderboard" else "Team ${selectedRobot!!.robotNumber}",
                color = Color.White,
                fontSize = 32.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // CONTENT ROUTER
        if (leaderboardStats.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No match data saved yet.", color = Color(gray), fontSize = 18.sp)
            }
        } else if (selectedRobot == null) {
            // SHOW LEADERBOARD
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(leaderboardStats) { stats ->
                    RobotStatCard(stats) { clickedStats ->
                        selectedRobot = clickedStats
                    }
                }
                item { Spacer(modifier = Modifier.height(80.dp)) } // Nav bar buffer
            }
        } else {
            // SHOW ROBOT DETAIL VIEW
            RobotDetailView(selectedRobot!!)
        }
    }
}

// -------------------------------------------------------------------------
// 2. LEADERBOARD CARD (Shows aggregated data for one robot)
// -------------------------------------------------------------------------
@Composable
fun RobotStatCard(stats: RobotStats, onClick: (RobotStats) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(stats) }, // Makes the whole card tappable
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(beige))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Robot: ${stats.robotNumber}",
                    color = Color(buttonColor),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                // Formats the float to 2 decimal places
                Text(
                    text = "Score: %.2f".format(stats.totalPerformance),
                    color = Color(gray),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Matches Played: ${stats.matches.size}",
                color = Color.DarkGray,
                fontSize = 14.sp
            )
            Text(
                text = "Avg Auto: %.1f  |  Avg Teleop: %.1f".format(stats.avgAuto, stats.avgTeleop),
                color = Color.DarkGray,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tap to view details & graphs",
                color = Color(gray).copy(alpha = 0.6f),
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )
        }
    }
}

// -------------------------------------------------------------------------
// 3. DETAILED VIEW & GRAPH
// -------------------------------------------------------------------------
@Composable
fun RobotDetailView(stats: RobotStats) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // PERFORMANCE GRAPH SECTION
        item {
            Text(
                text = "Performance Over Time",
                color = Color(gray),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Legend
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.width(12.dp).height(12.dp).background(Color(buttonColor)))
                    Text(" Auto", color = Color.DarkGray, fontSize = 14.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.width(12.dp).height(12.dp).background(Color(gray)))
                    Text(" Teleop", color = Color.DarkGray, fontSize = 14.sp)
                }
            }

            // The actual Bar Chart
            Card(
                modifier = Modifier.fillMaxWidth().height(200.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    stats.matches.forEach { match ->
                        val auto = (match.autoPerformance.toFloatOrNull() ?: 0f).coerceIn(0f, 5f)
                        val teleop = (match.pointScoring.toFloatOrNull() ?: 0f).coerceIn(0f, 5f)

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                // Auto Bar (Max height based on 5)
                                Box(modifier = Modifier.width(14.dp).fillMaxHeight(auto / 5f).clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)).background(Color(buttonColor)))
                                // Teleop Bar
                                Box(modifier = Modifier.width(14.dp).fillMaxHeight(teleop / 5f).clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)).background(Color(gray)))
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("M${match.matchNumber}", color = Color.DarkGray, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        // INDIVIDUAL MATCH HISTORY
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Match History",
                color = Color(gray),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        items(stats.matches) { match ->
            MatchStatCard(match)
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

// -------------------------------------------------------------------------
// 4. INDIVIDUAL MATCH CARD (Used inside the Detail View)
// -------------------------------------------------------------------------
@Composable
fun MatchStatCard(match: MatchData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(beige))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Text(
                text = "Match: ${match.matchNumber}",
                color = Color(gray),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Auto: ${match.autoPerformance}/5", color = Color.DarkGray)
                Text(text = "Teleop: ${match.pointScoring}/5", color = Color.DarkGray)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Status: ${match.special}",
                color = if (match.special == "None / Normal Operation") Color(gray) else Color.Red,
                fontWeight = FontWeight.Bold
            )

            if (match.text.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Notes: ${match.text}", color = Color.DarkGray, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Scouted by ${match.scouterName}",
                color = Color.Gray,
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )
        }
    }
}