package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.pointerInput
import com.example.data.MapData
import com.example.data.model.StateCropData

@Composable
fun IndiaMapComponent(
    statesData: List<StateCropData>,
    selectedCrops: Set<String>,
    onStateClick: (StateCropData) -> Unit,
    modifier: Modifier = Modifier
) {
    val statePaths = remember {
        MapData.STATE_PATHS.mapValues { (_, pathData) ->
            PathParser().parsePathString(pathData).toPath()
        }
    }

    BoxWithConstraints(modifier = modifier.aspectRatio(400f / 500f)) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        
        val scaleX = width / MapData.VIEWPORT_WIDTH
        val scaleY = height / MapData.VIEWPORT_HEIGHT
        val scale = minOf(scaleX, scaleY)

        val primaryColor = MaterialTheme.colorScheme.primary
        val secondaryContainerColor = MaterialTheme.colorScheme.secondaryContainer
        val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant
        val outlineColor = MaterialTheme.colorScheme.outline

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(statesData) {
                    detectTapGestures { offset ->
                        // Reverse transform the click offset to viewport space
                        val viewportX = offset.x / scale
                        val viewportY = offset.y / scale
                        
                        // Check which state was clicked
                        statePaths.forEach { (code, path) ->
                            if (path.getBounds().contains(Offset(viewportX, viewportY))) {
                                statesData.find { it.stateCode == code }?.let {
                                    onStateClick(it)
                                }
                            }
                        }
                    }
                }
        ) {
            scale(scale, pivot = Offset.Zero) {
                statePaths.forEach { (code, path) ->
                    val data = statesData.find { it.stateCode == code }
                    val isRelevantToUser = data != null && 
                        (selectedCrops.any { it.contains(data.primaryCrop, ignoreCase = true) } || 
                         selectedCrops.any { it.contains(data.secondaryCrop, ignoreCase = true) })

                    val fillColor = if (isRelevantToUser) {
                        primaryColor.copy(alpha = 0.6f)
                    } else if (data != null) {
                        secondaryContainerColor.copy(alpha = 0.4f)
                    } else {
                        surfaceVariantColor.copy(alpha = 0.2f)
                    }

                    val strokeColor = if (isRelevantToUser) {
                        primaryColor
                    } else {
                        outlineColor.copy(alpha = 0.5f)
                    }

                    drawPath(
                        path = path,
                        color = fillColor
                    )
                    
                    drawPath(
                        path = path,
                        color = strokeColor,
                        style = Stroke(width = 1f / scale)
                    )
                }
            }
        }
    }
}

// Extension to check if a Rect contains an Offset (simplified check for bounding box)
private fun Rect.contains(offset: Offset): Boolean {
    return offset.x >= left && offset.x <= right && offset.y >= top && offset.y <= bottom
}
