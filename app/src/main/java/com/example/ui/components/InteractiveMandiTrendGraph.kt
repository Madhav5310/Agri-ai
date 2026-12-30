package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CropTrendData30Days
import com.example.data.model.PricePoint30Days
import com.example.data.repository.CropAdvisoryDataProvider
import kotlin.math.roundToInt

@Composable
fun InteractiveMandiTrendGraph(
    isHindi: Boolean,
    modifier: Modifier = Modifier
) {
    val trendDataList = remember { CropAdvisoryDataProvider.get30DayPriceTrends() }
    var selectedCropKey by remember { mutableStateOf("soybean") }
    val currentTrendData = trendDataList.find { it.cropKey == selectedCropKey } ?: trendDataList.first()

    // Interactive inspection point on chart
    var selectedPointIndex by remember { mutableStateOf<Int?>(currentTrendData.points.size - 1) }
    val selectedPoint = selectedPointIndex?.let { idx -> currentTrendData.points.getOrNull(idx) } ?: currentTrendData.points.last()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mandi_30day_trend_graph_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Title & Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShowChart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (isHindi) "30-दिवसीय मंडी भाव ग्राफ" else "30-Day Mandi Price Trend",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isHindi) "डी3/चार्ट्स शैली लाइव मंडी विश्लेषण" else "Recharts-Style Interactive Trend Visualizer",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Trend percentage pill
                val isPositive = currentTrendData.percentChange >= 0
                val badgeBg = if (isPositive) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                val badgeContent = if (isPositive) Color(0xFF2E7D32) else Color(0xFFC62828)

                Surface(
                    shape = CircleShape,
                    color = badgeBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isPositive) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                            contentDescription = null,
                            tint = badgeContent,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = String.format("%.1f%%", currentTrendData.percentChange),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeContent
                        )
                    }
                }
            }

            // Crop selector horizontal tabs
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(trendDataList) { cropTrend ->
                    val isSelected = cropTrend.cropKey == selectedCropKey
                    Surface(
                        shape = CircleShape,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        border = if (!isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)) else null,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                selectedCropKey = cropTrend.cropKey
                                selectedPointIndex = cropTrend.points.size - 1
                            }
                    ) {
                        Text(
                            text = if (isHindi) cropTrend.cropNameHi else cropTrend.cropNameEn,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Summary Stats Metric Strip (Current, High, Low, Avg)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                TrendStatColumn(
                    label = if (isHindi) "वर्तमान भाव" else "Current",
                    value = "₹${currentTrendData.currentPrice.toInt()}",
                    isHighlight = true
                )
                TrendStatColumn(
                    label = if (isHindi) "30-दिन उच्चतम" else "30d High",
                    value = "₹${currentTrendData.highestPrice.toInt()}",
                    isHighlight = false
                )
                TrendStatColumn(
                    label = if (isHindi) "30-दिन न्यूनतम" else "30d Low",
                    value = "₹${currentTrendData.lowestPrice.toInt()}",
                    isHighlight = false
                )
                TrendStatColumn(
                    label = if (isHindi) "औसत भाव" else "30d Avg",
                    value = "₹${currentTrendData.avgPrice.toInt()}",
                    isHighlight = false
                )
            }

            // Active Inspected Tooltip Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val inspectionPoint = selectedPointIndex?.let { idx ->
                    if (idx < currentTrendData.points.size) currentTrendData.points[idx]
                    else currentTrendData.predictedPoints.getOrNull(idx - currentTrendData.points.size)
                } ?: currentTrendData.points.last()

                val isPrediction = selectedPointIndex != null && selectedPointIndex!! >= currentTrendData.points.size

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(
                        imageVector = if (isPrediction) Icons.Default.AutoAwesome else Icons.Default.Analytics,
                        contentDescription = null,
                        tint = if (isPrediction) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isPrediction) 
                            (if (isHindi) "अनुमानित (${inspectionPoint.dateLabel}): " else "Predicted (${inspectionPoint.dateLabel}): ")
                            else "${inspectionPoint.dateLabel}: ",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "₹${inspectionPoint.price.toInt()} / कुंतल",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isPrediction) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = if (isPrediction) 
                        (if (isHindi) "संभावित आवक" else "Est. Arrival")
                        else (if (isHindi) "आवक: ${inspectionPoint.volumeQuintals} Qtl" else "Mandi Arrival: ${inspectionPoint.volumeQuintals} Qtl"),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Smooth Canvas Line Chart Component
            MandiPriceLineCanvas(
                points = currentTrendData.points,
                predictedPoints = currentTrendData.predictedPoints,
                minPrice = minOf(currentTrendData.lowestPrice, currentTrendData.predictedPoints.minOfOrNull { it.price } ?: Double.MAX_VALUE) * 0.96,
                maxPrice = maxOf(currentTrendData.highestPrice, currentTrendData.predictedPoints.maxOfOrNull { it.price } ?: Double.MIN_VALUE) * 1.04,
                selectedIndex = selectedPointIndex,
                onSelectIndex = { selectedPointIndex = it },
                lineColor = MaterialTheme.colorScheme.primary
            )

            // AI Mandi Outlook Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isHindi) currentTrendData.aiOutlookHi else currentTrendData.aiOutlookEn,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@Composable
private fun TrendStatColumn(
    label: String,
    value: String,
    isHighlight: Boolean
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Normal
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = if (isHighlight) FontWeight.ExtraBold else FontWeight.Bold,
            color = if (isHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun MandiPriceLineCanvas(
    points: List<PricePoint30Days>,
    predictedPoints: List<PricePoint30Days>,
    minPrice: Double,
    maxPrice: Double,
    selectedIndex: Int?,
    onSelectIndex: (Int) -> Unit,
    lineColor: Color
) {
    val primaryColor = lineColor
    val predictionColor = MaterialTheme.colorScheme.secondary
    val gradientBottom = primaryColor.copy(alpha = 0.05f)
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
    val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
    
    val allPoints = points + predictedPoints

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .pointerInput(allPoints) {
                detectTapGestures { offset ->
                    val width = size.width
                    if (width > 0 && allPoints.isNotEmpty()) {
                        val stepX = width / (allPoints.size - 1)
                        val touchedIdx = (offset.x / stepX).roundToInt().coerceIn(0, allPoints.size - 1)
                        onSelectIndex(touchedIdx)
                    }
                }
            }
            .pointerInput(allPoints) {
                detectTransformGestures { _, pan, _, _ ->
                    val width = size.width
                    if (width > 0 && allPoints.isNotEmpty()) {
                        val stepX = width / (allPoints.size - 1)
                        val touchedIdx = (pan.x / stepX).roundToInt().coerceIn(0, allPoints.size - 1)
                        onSelectIndex(touchedIdx)
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val width = size.width
            val height = size.height
            if (allPoints.size < 2 || width <= 0 || height <= 0) return@Canvas

            val priceRange = (maxPrice - minPrice).coerceAtLeast(10.0)
            val stepX = width / (allPoints.size - 1)

            // Draw 3 Horizontal Grid Lines
            val gridY1 = height * 0.1f
            val gridY2 = height * 0.5f
            val gridY3 = height * 0.9f

            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            drawLine(gridColor, Offset(0f, gridY1), Offset(width, gridY1), pathEffect = dashEffect)
            drawLine(gridColor, Offset(0f, gridY2), Offset(width, gridY2), pathEffect = dashEffect)
            drawLine(gridColor, Offset(0f, gridY3), Offset(width, gridY3), pathEffect = dashEffect)

            // Compute Canvas Offset Points
            val canvasPoints = allPoints.mapIndexed { i, pt ->
                val x = i * stepX
                val normalizedY = (pt.price - minPrice) / priceRange
                val y = height - (normalizedY * height * 0.8f + height * 0.1f)
                Offset(x.toFloat(), y.toFloat())
            }

            // Split into historical and predicted canvas points
            val historicalCanvasPoints = canvasPoints.take(points.size)
            val predictionCanvasPoints = canvasPoints.takeLast(predictedPoints.size + 1) // +1 to connect with last historical

            // 1. Draw Historical Area Fill & Line
            val historyLinePath = Path()
            val historyFillPath = Path()

            historyLinePath.moveTo(historicalCanvasPoints.first().x, historicalCanvasPoints.first().y)
            historyFillPath.moveTo(historicalCanvasPoints.first().x, height)
            historyFillPath.lineTo(historicalCanvasPoints.first().x, historicalCanvasPoints.first().y)

            for (i in 0 until historicalCanvasPoints.size - 1) {
                val p1 = historicalCanvasPoints[i]
                val p2 = historicalCanvasPoints[i + 1]
                val controlX1 = p1.x + (p2.x - p1.x) / 2f
                val controlY1 = p1.y
                val controlX2 = p1.x + (p2.x - p1.x) / 2f
                val controlY2 = p2.y

                historyLinePath.cubicTo(controlX1, controlY1, controlX2, controlY2, p2.x, p2.y)
                historyFillPath.cubicTo(controlX1, controlY1, controlX2, controlY2, p2.x, p2.y)
            }

            historyFillPath.lineTo(historicalCanvasPoints.last().x, height)
            historyFillPath.close()

            drawPath(
                path = historyFillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(primaryColor.copy(alpha = 0.35f), gradientBottom)
                )
            )
            drawPath(
                path = historyLinePath,
                color = primaryColor,
                style = Stroke(width = 3.dp.toPx())
            )

            // 2. Draw Prediction Line (Dashed)
            if (predictionCanvasPoints.size >= 2) {
                val predictionLinePath = Path()
                predictionLinePath.moveTo(predictionCanvasPoints.first().x, predictionCanvasPoints.first().y)
                
                for (i in 0 until predictionCanvasPoints.size - 1) {
                    val p1 = predictionCanvasPoints[i]
                    val p2 = predictionCanvasPoints[i + 1]
                    val controlX1 = p1.x + (p2.x - p1.x) / 2f
                    val controlY1 = p1.y
                    val controlX2 = p1.x + (p2.x - p1.x) / 2f
                    val controlY2 = p2.y
                    predictionLinePath.cubicTo(controlX1, controlY1, controlX2, controlY2, p2.x, p2.y)
                }

                drawPath(
                    path = predictionLinePath,
                    color = predictionColor,
                    style = Stroke(
                        width = 3.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 10f), 0f)
                    )
                )
                
                // Vertical divider line between history and prediction
                val dividerX = historicalCanvasPoints.last().x
                drawLine(
                    color = dividerColor,
                    start = Offset(dividerX, 0f),
                    end = Offset(dividerX, height),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // 3. Draw Selected Highlight Point & Vertical Indicator Bar
            selectedIndex?.let { idx ->
                if (idx in canvasPoints.indices) {
                    val highlightPt = canvasPoints[idx]
                    val isPred = idx >= points.size
                    val activeColor = if (isPred) predictionColor else primaryColor

                    // Vertical guideline
                    drawLine(
                        color = activeColor.copy(alpha = 0.5f),
                        start = Offset(highlightPt.x, 0f),
                        end = Offset(highlightPt.x, height),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = dashEffect
                    )

                    // Outer halo ring
                    drawCircle(
                        color = activeColor.copy(alpha = 0.25f),
                        radius = 12.dp.toPx(),
                        center = highlightPt
                    )

                    // Solid center dot
                    drawCircle(
                        color = activeColor,
                        radius = 6.dp.toPx(),
                        center = highlightPt
                    )

                    drawCircle(
                        color = Color.White,
                        radius = 2.5.dp.toPx(),
                        center = highlightPt
                    )
                }
            }
        }
    }
}
