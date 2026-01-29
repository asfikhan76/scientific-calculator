package com.example.scicalc.ui

import android.widget.FrameLayout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import androidx.compose.ui.viewinterop.AndroidView
import com.example.scicalc.util.ExpressionParser

@Composable
fun GraphScreen(expression: String) {
    val ctx = LocalContext.current
    val parser = ExpressionParser()

    AndroidView(factory = { context ->
        val chart = LineChart(context)
        chart.layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        chart.xAxis.position = XAxis.XAxisPosition.BOTTOM
        chart.description.isEnabled = false
        chart
    }, modifier = Modifier.fillMaxSize().padding(8.dp)) { chart ->
        // Sample x between -10 and 10
        val entries = mutableListOf<Entry>()
        var x = -10f
        while (x <= 10f) {
            val y = try { parser.evaluateWithX(expression, x.toDouble()).toFloat() } catch (e: Exception) { Float.NaN }
            if (!y.isNaN()) entries.add(Entry(x, y))
            x += 0.5f
        }
        val ds = LineDataSet(entries, "y = $expression").apply { lineWidth = 2f; setDrawValues(false) }
        chart.data = LineData(ds)
        chart.invalidate()
    }
} 