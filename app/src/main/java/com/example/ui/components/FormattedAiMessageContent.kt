package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Rich AI Message Formatter & Actionable Card Renderer
 * 
 * 1. Parses raw markdown (**, *, #, bullet points, numbers) cleanly into beautiful typography.
 * 2. Identifies actionable categories (Chemical Spray, Organic Remedy, Fertilizer Dose, Precautions).
 * 3. Highlights numbers, dosages (ml/L, kg/acre, ₹ rates) with high readability and contrast.
 * 4. Embeds visual Actionable Cards directly inside the AI response.
 */
@Composable
fun FormattedAiMessageContent(
    rawText: String,
    modifier: Modifier = Modifier,
    isUser: Boolean = false,
    textColor: Color = MaterialTheme.colorScheme.onSurface
) {
    if (isUser) {
        Text(
            text = rawText,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 16.sp,
                lineHeight = 23.sp
            ),
            color = textColor,
            modifier = modifier
        )
        return
    }

    val sections = parseAiMessageSections(rawText)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        sections.forEach { section ->
            when (section) {
                is MessageSection.ActionCard -> {
                    ActionableRecommendationCard(
                        title = section.title,
                        items = section.items,
                        icon = section.icon,
                        accentColor = section.accentColor
                    )
                }
                is MessageSection.TextParagraph -> {
                    Text(
                        text = buildFormattedAnnotatedString(section.text, textColor),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 15.5.sp,
                            lineHeight = 23.sp
                        )
                    )
                }
            }
        }
    }
}

sealed class MessageSection {
    data class TextParagraph(val text: String) : MessageSection()
    data class ActionCard(
        val title: String,
        val items: List<String>,
        val icon: ImageVector,
        val accentColor: Color
    ) : MessageSection()
}

/**
 * Parses raw text into structured Actionable Recommendation Cards and text paragraphs.
 */
fun parseAiMessageSections(rawText: String): List<MessageSection> {
    val sections = mutableListOf<MessageSection>()
    val lines = rawText.lines()
    
    var currentCardTitle: String? = null
    var currentCardItems = mutableListOf<String>()
    var currentCardIcon: ImageVector = Icons.Default.Agriculture
    var currentCardColor: Color = Color(0xFF2E7D32)
    var currentParagraph = StringBuilder()

    fun flushParagraph() {
        if (currentParagraph.isNotBlank()) {
            sections.add(MessageSection.TextParagraph(currentParagraph.toString().trim()))
            currentParagraph = StringBuilder()
        }
    }

    fun flushCard() {
        if (currentCardTitle != null && currentCardItems.isNotEmpty()) {
            sections.add(
                MessageSection.ActionCard(
                    title = currentCardTitle!!,
                    items = currentCardItems.toList(),
                    icon = currentCardIcon,
                    accentColor = currentCardColor
                )
            )
            currentCardTitle = null
            currentCardItems = mutableListOf()
        }
    }

    for (line in lines) {
        val trimmed = line.trim()
        if (trimmed.isEmpty()) {
            if (currentParagraph.isNotEmpty()) currentParagraph.append("\n\n")
            continue
        }

        val cleanLine = trimmed.replace(Regex("^#+\\s*"), "").replace("**", "")

        // Detect Card Header Triggers
        val isCardHeader = when {
            cleanLine.contains("दवा") || cleanLine.contains("रासायनिक") || cleanLine.contains("Chemical") || cleanLine.contains("उपचार") || cleanLine.contains("नियंत्रण") -> {
                flushParagraph()
                flushCard()
                currentCardTitle = cleanLine
                currentCardIcon = Icons.Default.Medication
                currentCardColor = Color(0xFFC62828) // Rich Crimson for Chemical/Pesticide
                true
            }
            cleanLine.contains("जैविक") || cleanLine.contains("Organic") || cleanLine.contains("घरेलू") || cleanLine.contains("नीम") || cleanLine.contains("भौतिक") -> {
                flushParagraph()
                flushCard()
                currentCardTitle = cleanLine
                currentCardIcon = Icons.Default.Spa
                currentCardColor = Color(0xFF2E7D32) // Forest Green for Organic
                true
            }
            cleanLine.contains("खाद") || cleanLine.contains("उर्वरक") || cleanLine.contains("Fertilizer") || cleanLine.contains("NPK") || cleanLine.contains("यूरिया") || cleanLine.contains("पोषण") || cleanLine.contains("फुटाव") || cleanLine.contains("कंद") -> {
                flushParagraph()
                flushCard()
                currentCardTitle = cleanLine
                currentCardIcon = Icons.Default.Science
                currentCardColor = Color(0xFFD97706) // Harvest Amber for Nutrition & Fertilizer
                true
            }
            cleanLine.contains("सावधानी") || cleanLine.contains("स्प्रे") || cleanLine.contains("सिंचाई") || cleanLine.contains("Precaution") || cleanLine.contains("Safety") || cleanLine.contains("टाइमिंग") || cleanLine.contains("समय") -> {
                flushParagraph()
                flushCard()
                currentCardTitle = cleanLine
                currentCardIcon = Icons.Default.WaterDrop
                currentCardColor = Color(0xFF0288D1) // Soothing Water Blue for Irrigation & Spray Timing
                true
            }
            cleanLine.contains("मंडी") || cleanLine.contains("भाव") || cleanLine.contains("Mandi") || cleanLine.contains("मुनाफा") || cleanLine.contains("किराया") || cleanLine.contains("योजना") || cleanLine.contains("मिट्टी") -> {
                flushParagraph()
                flushCard()
                currentCardTitle = cleanLine
                currentCardIcon = Icons.Default.TrendingUp
                currentCardColor = Color(0xFF0F766E) // Deep Sage-Teal for Mandi, Soil & Schemes
                true
            }
            else -> false
        }

        if (isCardHeader) {
            continue
        }

        // Check if item belongs to current card (bullet or number item)
        val isBulletOrNumber = trimmed.startsWith("•") || 
                trimmed.startsWith("-") || 
                trimmed.startsWith("*") || 
                Regex("^\\d+[.)]\\s+").containsMatchIn(trimmed)

        if (currentCardTitle != null && isBulletOrNumber) {
            val itemContent = trimmed.replace(Regex("^[•\\-*\\d.)]+\\s*"), "").trim()
            if (itemContent.isNotBlank()) {
                currentCardItems.add(itemContent)
            }
        } else {
            if (currentCardTitle != null && !isBulletOrNumber) {
                flushCard()
            }
            if (currentParagraph.isNotEmpty() && !currentParagraph.endsWith("\n")) {
                currentParagraph.append("\n")
            }
            currentParagraph.append(trimmed)
        }
    }

    flushParagraph()
    flushCard()

    if (sections.isEmpty() && rawText.isNotBlank()) {
        sections.add(MessageSection.TextParagraph(rawText))
    }

    return sections
}

/**
 * Beautiful Actionable Card Composable with crisp icons, high contrast dosages, and copy action.
 */
@Composable
fun ActionableRecommendationCard(
    title: String,
    items: List<String>,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        ),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = accentColor.copy(alpha = 0.15f),
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(thickness = 0.6.dp, color = accentColor.copy(alpha = 0.2f))

            // Action Items
            items.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        shape = CircleShape,
                        color = accentColor.copy(alpha = 0.2f),
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .size(18.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${index + 1}",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = accentColor
                            )
                        }
                    }

                    Text(
                        text = buildFormattedAnnotatedString(item, MaterialTheme.colorScheme.onSurface),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.5.sp,
                            lineHeight = 21.sp
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * Builds an AnnotatedString parsing bold markdown (**text**), numbers, and dosages (ml, kg, g, acre, ₹)
 * giving them bold weights and clear visual emphasis for Indian farmers.
 */
fun buildFormattedAnnotatedString(rawText: String, defaultColor: Color): AnnotatedString {
    val clean = rawText
        .replace(Regex("^#+\\s*"), "")
        .replace(Regex("`"), "")

    return buildAnnotatedString {
        var cursor = 0
        val boldRegex = Regex("\\*\\*(.*?)\\*\\*")
        val matches = boldRegex.findAll(clean).toList()

        if (matches.isEmpty()) {
            appendHighlightedContent(clean, defaultColor)
            return@buildAnnotatedString
        }

        for (match in matches) {
            // Text before the bold match
            if (match.range.first > cursor) {
                val preText = clean.substring(cursor, match.range.first)
                appendHighlightedContent(preText, defaultColor)
            }

            // Bold group
            val boldContent = match.groupValues[1]
            withStyle(
                SpanStyle(
                    fontWeight = FontWeight.Bold,
                    color = defaultColor
                )
            ) {
                appendHighlightedContent(boldContent, defaultColor, isBold = true)
            }

            cursor = match.range.last + 1
        }

        // Remaining text
        if (cursor < clean.length) {
            val postText = clean.substring(cursor)
            appendHighlightedContent(postText, defaultColor)
        }
    }
}

private fun AnnotatedString.Builder.appendHighlightedContent(
    text: String,
    defaultColor: Color,
    isBold: Boolean = false
) {
    // Highlight numbers, doses, and currency (e.g., "150 ml/एकड़", "5g/L", "₹2450/क्विंटल", "1800-180-1551")
    val dosePattern = Regex("(?i)(₹?\\s*\\d+(?:[.,]\\d+)?(?:\\s*(?:ml|l|g|kg|gm|क्विंटल|बोरी|एकड़|लीटर|ग्राम|किग्रा|ppm|%|दिन|घंटे|-|/|\\+))+)")
    var cur = 0
    val matches = dosePattern.findAll(text).toList()

    if (matches.isEmpty()) {
        withStyle(
            SpanStyle(
                color = defaultColor,
                fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal
            )
        ) {
            append(text)
        }
        return
    }

    for (m in matches) {
        if (m.range.first > cur) {
            val normal = text.substring(cur, m.range.first)
            withStyle(
                SpanStyle(
                    color = defaultColor,
                    fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal
                )
            ) {
                append(normal)
            }
        }

        // Highlight dose / numbers with high readability font weight & crisp styling
        val doseMatch = m.value
        withStyle(
            SpanStyle(
                fontWeight = FontWeight.ExtraBold,
                color = defaultColor
            )
        ) {
            append(doseMatch)
        }

        cur = m.range.last + 1
    }

    if (cur < text.length) {
        val remaining = text.substring(cur)
        withStyle(
            SpanStyle(
                color = defaultColor,
                fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal
            )
        ) {
            append(remaining)
        }
    }
}
