package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalGlassTokens
import kotlin.random.Random

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SafetyNumberMatrixView(
    safetyNumber: String,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    val blocks = safetyNumber.split(" ").filter { it.isNotBlank() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(tokens.cardBackground)
            .border(1.dp, tokens.cardBorder, RoundedCornerShape(16.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = null,
                tint = tokens.primaryAccent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "60-DIGIT SAFETY NUMBER (E2EE)",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = tokens.primaryAccent,
                    letterSpacing = 1.sp
                )
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Display in a 3x4 grid matrix
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            maxItemsInEachRow = 3
        ) {
            blocks.forEach { block ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(tokens.primaryAccent.copy(alpha = 0.12f))
                        .border(1.dp, tokens.primaryAccent.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = block,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = tokens.textPrimary,
                            letterSpacing = 2.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun SimulatedQRCodeView(
    seedText: String,
    modifier: Modifier = Modifier,
    sizeDp: Int = 180
) {
    val tokens = LocalGlassTokens.current

    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(2.dp, tokens.primaryAccent, RoundedCornerShape(20.dp))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(sizeDp.dp)) {
            val gridSize = 21
            val cellSize = size.width / gridSize
            val rng = Random(seedText.hashCode())

            for (row in 0 until gridSize) {
                for (col in 0 until gridSize) {
                    // Position detection corners
                    val isCorner = (row < 7 && col < 7) ||
                            (row < 7 && col >= gridSize - 7) ||
                            (row >= gridSize - 7 && col < 7)

                    val isFilled = if (isCorner) {
                        val localRow = if (row >= gridSize - 7) row - (gridSize - 7) else row
                        val localCol = if (col >= gridSize - 7) col - (gridSize - 7) else col
                        localRow == 0 || localRow == 6 || localCol == 0 || localCol == 6 ||
                                (localRow in 2..4 && localCol in 2..4)
                    } else {
                        rng.nextBoolean()
                    }

                    if (isFilled) {
                        drawRect(
                            color = Color(0xFF0F172A),
                            topLeft = Offset(col * cellSize, row * cellSize),
                            size = Size(cellSize - 0.5f, cellSize - 0.5f)
                        )
                    }
                }
            }
        }

        // Center lock badge overlay
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(tokens.primaryAccent)
                .border(1.5.dp, Color.White, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
