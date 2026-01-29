package com.example.scicalc.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scicalc.viewmodel.CalculatorViewModel
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.scicalc.ui.AIExplanationBottomSheet
import com.example.scicalc.ui.ConsentDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(viewModel: CalculatorViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val explanation by viewModel.explanation.collectAsState()
    val isExplaining by viewModel.isExplaining.collectAsState()
    val needsConsent by viewModel.needsConsent.collectAsState()
    val ctx = LocalContext.current

    var showSheet by remember { mutableStateOf(false) }
    var showConsent by remember { mutableStateOf(false) }

    fun viewModelNeedsConsentLaunch(vm: CalculatorViewModel) {
        showConsent = true
    }

    Scaffold(topBar = {
        TopAppBar(title = { Text("Scientific Calculator") })
    }) { padding ->
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp)) {

            // Display
            Text(text = uiState.expression, fontSize = 28.sp, modifier = Modifier.fillMaxWidth())
            Text(text = uiState.result ?: "", fontSize = 20.sp, modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(12.dp))

            // Mode and memory row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { viewModel.toggleDegree() }, modifier = Modifier.weight(1f)) {
                    Text(if (uiState.isDegree) "DEG" else "RAD")
                }
                Button(onClick = { viewModel.memoryAdd() }) { Text("M+") }
                Button(onClick = { viewModel.memoryRecall() }) { Text("MR") }
                Button(onClick = { viewModel.memoryClear() }) { Text("MC") }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Button grid (extended)
            val rows = listOf(
                listOf("sin(","cos(","tan(","sqrt("),
                listOf("7","8","9","/"),
                listOf("4","5","6","*"),
                listOf("1","2","3","-"),
                listOf("0",".","=","+"),
                listOf("(",")","pi","e")
            )

            rows.forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { label ->
                        Button(onClick = { viewModel.onButtonPressed(label) }, modifier = Modifier.weight(1f)) {
                            Text(label)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { viewModel.clearEntry() }, modifier = Modifier.weight(1f)) { Text("CE") }
                Button(onClick = { viewModel.undo() }, modifier = Modifier.weight(1f)) { Text("Undo") }
                Button(onClick = { viewModel.redo() }, modifier = Modifier.weight(1f)) { Text("Redo") }
                Button(onClick = {
                    if (uiState.expression.isBlank()) return@Button
                    if (needsConsent) viewModelNeedsConsentLaunch(viewModel)
                    else { viewModel.requestExplanation(); showSheet = true }
                }, modifier = Modifier.weight(1f)) {
                    if (isExplaining) CircularProgressIndicator(modifier = Modifier.size(18.dp))
                    else Text("Explain")
                }
                Button(onClick = {
                    // Launch GraphActivity
                    val intent = android.content.Intent(ctx, com.example.scicalc.GraphActivity::class.java)
                    intent.putExtra(com.example.scicalc.GraphActivity.EXTRA_EXPR, uiState.expression)
                    ctx.startActivity(intent)
                }, modifier = Modifier.weight(1f)) { Text("Graph") }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // History
            Text("History", style = MaterialTheme.typography.titleMedium)
            LazyColumn { items(uiState.history) { item ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { viewModel.onHistoryItemClicked(item) }, verticalAlignment = Alignment.CenterVertically) {
                    Text(item, modifier = Modifier.weight(1f))
                }
            } }
        }
    }

    if (showSheet) {
        ModalBottomSheet(onDismissRequest = { showSheet = false }) {
            AIExplanationBottomSheet(response = explanation, onClose = { showSheet = false })
        }
    }

    if (showConsent) {
        ConsentDialog(onAgree = { viewModel.giveConsent(); showConsent = false; viewModel.requestExplanation(); showSheet = true }, onCancel = { showConsent = false })
    }
}
