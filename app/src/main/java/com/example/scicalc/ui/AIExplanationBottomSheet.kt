package com.example.scicalc.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AIExplanationBottomSheet(response: com.example.scicalc.data.AiExplainResponse?, onClose: ()->Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Explanation", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))
        if (response == null) {
            Text("No explanation available.", style = MaterialTheme.typography.bodyMedium)
        } else {
            Text(response.summary, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f)) {
                items(response.steps) { step ->
                    Text(step.desc, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(8.dp))
                    step.value?.let { Text("= $it", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 12.dp)) }
                }
            }
        }
        Button(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
            Text("Close")
        }
    }
}