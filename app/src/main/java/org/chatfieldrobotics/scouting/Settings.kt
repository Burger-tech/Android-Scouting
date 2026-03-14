package org.chatfieldrobotics.scouting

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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

val OFFLINE_DB_URL = stringPreferencesKey("offline_db_url")

@Composable
fun Settings() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var offlineDBInput by remember { mutableStateOf("") }


    LaunchedEffect(Unit) {
        val preferences = context.dataStore.data.first()
        offlineDBInput = preferences[OFFLINE_DB_URL] ?: ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(bgColor))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(gray))
                .padding(16.dp)
        ) {
            Text(
                text = "Settings",
                color = Color.White,
                fontSize = 32.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Offline Database URL:",
                color = Color.White,
                fontSize = 22.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = offlineDBInput,
                onValueChange = { offlineDBInput = it },
                label = { Text("Database URL") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    scope.launch {
                        context.dataStore.edit { settings ->
                            settings[OFFLINE_DB_URL] = offlineDBInput
                        }
                    }
                },
                colors = buttonColors(containerColor = Color(buttonColor)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save")
            }
        }
    }
}