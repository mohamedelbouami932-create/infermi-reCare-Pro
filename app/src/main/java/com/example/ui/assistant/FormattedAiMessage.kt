package com.example.ui.assistant

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily

private sealed interface MarkdownBlock {
    data class Heading(val level: Int, val text: String) : MarkdownBlock
    data class BulletItem(val text: String) : MarkdownBlock
    data class NumberedItem(val number: String, val text: String) : MarkdownBlock
    data class Callout(val text: String) : MarkdownBlock
    data class Paragraph(val text: String) : MarkdownBlock
    data object Divider : MarkdownBlock
}

private val NUMBERED_ITEM_REGEX = Regex("^(\\d+)[.)]\\s+(.+)$")
private val HEADING_REGEX = Regex("^(#{1,4})\\s+(.+)$")
private val DIVIDER_REGEX = Regex("^(-{3,}|\\*{3,}|_{3,})$")
private val INLINE_TOKEN_REGEX = Regex("(\\*\\*[^*]+\\*\\*|\\*[^*]+\\*|`[^`]+`)")

fun containsPredominantlyArabic(text: String): Boolean {
    var arabicCount = 0
    var latinCount = 0
    for (ch in text) {
        when {
            ch in '\u0600'..'\u06FF' || ch in '\u0750'..'\u077F' -> arabicCount++
            ch in 'A'..'Z' || ch in 'a'..'z' -> latinCount++
        }
    }
    return arabicCount > 0 && arabicCount >= latinCount / 2
}

fun stripMarkdownForSpeech(raw: String): String {
    return raw
        .replace(Regex("^#{1,4}\\s+", RegexOption.MULTILINE), "")
        .replace(Regex("^>\\s+", RegexOption.MULTILINE), "")
        .replace("**", "")
        .replace("*", "")
        .replace("`", "")
        .replace(Regex("^-{3,}$", RegexOption.MULTILINE), "")
        .trim()
}

private fun parseMarkdownBlocks(raw: String): List<MarkdownBlock> {
    val lines = raw.replace("\r\n", "\n").lines()
    val blocks = mutableListOf<MarkdownBlock>()
    val quoteBuffer = mutableListOf<String>()

    fun flushQuote() {
        if (quoteBuffer.isNotEmpty()) {
            blocks.add(MarkdownBlock.Callout(quoteBuffer.joinToString("\n")))
            quoteBuffer.clear()
        }
    }

    for (rawLine in lines) {
        val line = rawLine.trim()
        if (line.isEmpty()) {
            flushQuote()
            continue
        }
        if (line.startsWith(">")) {
            quoteBuffer.add(line.removePrefix(">").trim())
            continue
        }
        flushQuote()

        val headingMatch = HEADING_REGEX.matchEntire(line)
        if (headingMatch != null) {
            blocks.add(
                MarkdownBlock.Heading(
                    level = headingMatch.groupValues[1].length,
                    text = headingMatch.groupValues[2].trim()
                )
            )
            continue
        }

        if (DIVIDER_REGEX.matches(line)) {
            blocks.add(MarkdownBlock.Divider)
            continue
        }

        if (line.startsWith("- ") || line.startsWith("* ") || line.startsWith("• ")) {
            blocks.add(MarkdownBlock.BulletItem(line.substring(2).trim()))
            continue
        }

        val numberedMatch = NUMBERED_ITEM_REGEX.matchEntire(line)
        if (numberedMatch != null) {
            blocks.add(
                MarkdownBlock.NumberedItem(
                    number = numberedMatch.groupValues[1],
                    text = numberedMatch.groupValues[2].trim()
                )
            )
            continue
        }

        blocks.add(MarkdownBlock.Paragraph(line))
    }
    flushQuote()
    return blocks
}

private fun buildInlineStyledText(
    raw: String,
    boldColor: Color,
    codeBgColor: Color
): AnnotatedString = buildAnnotatedString {
    var cursor = 0
    for (match in INLINE_TOKEN_REGEX.findAll(raw)) {
        if (match.range.first > cursor) {
            append(raw.substring(cursor, match.range.first))
        }
        val token = match.value
        when {
            token.startsWith("**") && token.endsWith("**") && token.length > 4 -> {
                val inner = token.substring(2, token.length - 2)
                pushStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = boldColor))
                append(inner)
                pop()
            }
            token.startsWith("*") && token.endsWith("*") && token.length > 2 -> {
                val inner = token.substring(1, token.length - 1)
                pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                append(inner)
                pop()
            }
            token.startsWith("`") && token.endsWith("`") && token.length > 2 -> {
                val inner = token.substring(1, token.length - 1)
                pushStyle(
                    SpanStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        background = codeBgColor,
                        fontSize = 13.sp
                    )
                )
                append(" $inner ")
                pop()
            }
            else -> append(token)
        }
        cursor = match.range.last + 1
    }
    if (cursor < raw.length) {
        append(raw.substring(cursor))
    }
}

@Composable
fun FormattedAiMessageContent(
    text: String,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    val isRtl = remember(text) { containsPredominantlyArabic(text) }
    val direction = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val align = if (isRtl) TextAlign.Right else TextAlign.Left
    val blocks = remember(text) { parseMarkdownBlocks(text) }
    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val onPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer
    val codeBg = MaterialTheme.colorScheme.surfaceVariant
    val dividerColor = MaterialTheme.colorScheme.outlineVariant

    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            blocks.forEachIndexed { index, block ->
                when (block) {
                    is MarkdownBlock.Heading -> {
                        if (index > 0) Spacer(modifier = Modifier.height(4.dp))
                        val styledHeading = buildInlineStyledText(
                            raw = block.text,
                            boldColor = primaryColor,
                            codeBgColor = codeBg
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(primaryColor)
                            )
                            Text(
                                text = styledHeading,
                                style = if (block.level <= 2) {
                                    MaterialTheme.typography.titleMedium
                                } else {
                                    MaterialTheme.typography.titleSmall
                                },
                                fontWeight = FontWeight.SemiBold,
                                color = primaryColor,
                                textAlign = align,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    is MarkdownBlock.BulletItem -> {
                        val styled = buildInlineStyledText(
                            raw = block.text,
                            boldColor = textColor,
                            codeBgColor = codeBg
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 8.dp)
                                    .size(6.dp)
                                    .background(primaryColor.copy(alpha = 0.8f), CircleShape)
                            )
                            Text(
                                text = styled,
                                style = MaterialTheme.typography.bodyMedium,
                                color = textColor,
                                textAlign = align,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    is MarkdownBlock.NumberedItem -> {
                        val styled = buildInlineStyledText(
                            raw = block.text,
                            boldColor = textColor,
                            codeBgColor = codeBg
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .padding(top = 1.dp)
                                    .size(22.dp)
                                    .background(primaryContainer, CircleShape)
                            ) {
                                Text(
                                    text = block.number,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = onPrimaryContainer
                                )
                            }
                            Text(
                                text = styled,
                                style = MaterialTheme.typography.bodyMedium,
                                color = textColor,
                                textAlign = align,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    is MarkdownBlock.Callout -> {
                        val styled = buildInlineStyledText(
                            raw = block.text,
                            boldColor = onPrimaryContainer,
                            codeBgColor = codeBg
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = primaryContainer.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                        ) {
                            Text(
                                text = styled,
                                style = MaterialTheme.typography.bodySmall,
                                color = onPrimaryContainer,
                                textAlign = align,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    is MarkdownBlock.Divider -> {
                        HorizontalDivider(
                            color = dividerColor,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    is MarkdownBlock.Paragraph -> {
                        val styled = buildInlineStyledText(
                            raw = block.text,
                            boldColor = textColor,
                            codeBgColor = codeBg
                        )
                        Text(
                            text = styled,
                            style = MaterialTheme.typography.bodyMedium,
                            color = textColor,
                            textAlign = align,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
