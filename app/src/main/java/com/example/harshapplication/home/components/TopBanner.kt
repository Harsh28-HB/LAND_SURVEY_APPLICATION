package com.example.harshapplication.home.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * An immersive banner for the top of the home screen.
 */
@Composable
fun TopBanner(modifier: Modifier = Modifier) { // Added modifier parameter
    val dustyBlue = Color(0xFF6B8D9E)
    val slateGrey = Color(0xFF708090)

    Box(
        modifier = modifier // Applied modifier here
            .fillMaxWidth()
            .height(200.dp)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(dustyBlue.copy(alpha = 0.8f), slateGrey.copy(alpha = 0.9f))
                )
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        ContourLines()
        Text(
            text = "WELCOME TO\nKSRSAC PORTAL",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.9f),
            lineHeight = 32.sp,
            modifier = Modifier.padding(start = 24.dp)
        )
    }
}

@Composable
private fun ContourLines() {
    Canvas(modifier = Modifier.fillMaxWidth().height(200.dp)) {
        val path = Path()
        val strokeColor = Color.White.copy(alpha = 0.1f)

        // Abstract line 1
        path.moveTo(0f, size.height * 0.5f)
        path.cubicTo(
            size.width * 0.2f, size.height * 0.3f,
            size.width * 0.4f, size.height * 0.8f,
            size.width * 0.7f, size.height * 0.6f
        )
        path.lineTo(size.width, size.height * 0.5f)
        drawPath(path, color = strokeColor, style = Stroke(width = 3f))

        // Abstract line 2
        path.reset()
        path.moveTo(0f, size.height * 0.8f)
        path.cubicTo(
            size.width * 0.3f, size.height * 0.9f,
            size.width * 0.6f, size.height * 0.5f,
            size.width, size.height * 0.4f
        )
        drawPath(path, color = strokeColor, style = Stroke(width = 2f))
    }
}
