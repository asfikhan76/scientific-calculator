package com.example.scicalc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.scicalc.util.PreferencesManager
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class DebugSettingsActivity : ComponentActivity() {
    @Inject lateinit var prefs: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var gemini by remember { mutableStateOf(prefs.getString("GEMINI_API_KEY") ?: "") }
            var openai by remember { mutableStateOf(prefs.getString("OPENAI_API_KEY") ?: "") }
            var useGemini by remember { mutableStateOf(prefs.getBoolean("USE_GEMINI", true)) }

            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(value = gemini, onValueChange = { gemini = it }, label = { Text("Gemini API Key") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = openai, onValueChange = { openai = it }, label = { Text("OpenAI API Key") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Checkbox(checked = useGemini, onCheckedChange = { useGemini = it })
                    Text("Use Gemini")
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = {
                    prefs.putString("GEMINI_API_KEY", gemini)
                    prefs.putString("OPENAI_API_KEY", openai)
                    prefs.putBoolean("USE_GEMINI", useGemini)
                    finish()
                }, modifier = Modifier.fillMaxWidth()) {
                    Text("Save")
                }
            }
        }
    }
}