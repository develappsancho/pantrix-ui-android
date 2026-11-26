package com.pantrixui.android.components.chart.radar

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun RadarChartPreview() {
    RadarChartSample(dark = false)
}

@Preview
@Composable
private fun RadarChartDarkPreview() {
    RadarChartSample(dark = true)
}

/** Two filled webs on straight rings, over their legend. */
@Composable
private fun RadarChartSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixRadarChart(
            series = listOf(
                RadarSeries("ada", "Ada", SKILLS, x = { it.skill }, y = { it.ada }),
                RadarSeries("grace", "Grace", SKILLS, x = { it.skill }, y = { it.grace })
            ),
            modifier = Modifier.height(230.dp)
        )
    }
}

/** A skill: what two people have of it. */
private class Skill(
    val skill: String,
    val ada: Int,
    val grace: Int
)

private val SKILLS = listOf(
    Skill("Design", ada = 80, grace = 45),
    Skill("Code", ada = 95, grace = 60),
    Skill("Testing", ada = 55, grace = 90),
    Skill("Writing", ada = 40, grace = 75),
    Skill("Support", ada = 65, grace = 85),
    Skill("Planning", ada = 70, grace = 50)
)
