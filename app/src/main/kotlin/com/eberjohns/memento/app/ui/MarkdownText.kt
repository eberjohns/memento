package com.eberjohns.memento.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp

private val numberedListRegex = Regex("""^(\s*)(\d+)\.\s*(.*)$""")
private val checkboxRegex = Regex("""^(\s*)-\s\[([ xX])\]\s*(.*)$""")
private val inlineTokenRegex = Regex("""\[([^\]]+)\]\((https?://[^\s)]+)\)|(https?://[^\s]+)|\*\*([^*]+)\*\*|\*([^*]+)\*|`([^`]+)`""")

/**
 * Continues bullets (`- `), checkboxes (`- [ ] `), and numbered lists (`1. `) on Enter,
 * and exits the list when pressing Enter on an empty item.
 */
fun applyMarkdownAutoFormat(prev: TextFieldValue, incoming: TextFieldValue): TextFieldValue {
    val prevText = prev.text
    val nextText = incoming.text
    val cursor = incoming.selection.start
    if (nextText.length != prevText.length + 1 || cursor <= 0 || nextText[cursor - 1] != '\n') {
        return incoming
    }

    val lineStart = prevText.lastIndexOf('\n', (cursor - 2).coerceAtLeast(0))
        .let { if (it < 0) 0 else it + 1 }
    val prevLine = prevText.substring(lineStart, (cursor - 1).coerceAtLeast(lineStart))

    val cbMatch = checkboxRegex.matchEntire(prevLine)
    if (cbMatch != null) {
        val indent = cbMatch.groupValues[1]
        val content = cbMatch.groupValues[3].trim()
        return if (content.isEmpty()) {
            val cleared = prevText.substring(0, lineStart) + "\n" + nextText.substring(cursor)
            TextFieldValue(cleared, TextRange(lineStart + 1))
        } else {
            val prefix = "$indent- [ ] "
            val inserted = nextText.substring(0, cursor) + prefix + nextText.substring(cursor)
            TextFieldValue(inserted, TextRange(cursor + prefix.length))
        }
    }

    val numMatch = numberedListRegex.matchEntire(prevLine)
    if (numMatch != null) {
        val indent = numMatch.groupValues[1]
        val num = numMatch.groupValues[2].toIntOrNull() ?: 1
        val content = numMatch.groupValues[3].trim()
        return if (content.isEmpty()) {
            val cleared = prevText.substring(0, lineStart) + "\n" + nextText.substring(cursor)
            TextFieldValue(cleared, TextRange(lineStart + 1))
        } else {
            val prefix = "$indent${num + 1}. "
            val inserted = nextText.substring(0, cursor) + prefix + nextText.substring(cursor)
            TextFieldValue(inserted, TextRange(cursor + prefix.length))
        }
    }

    val trimmedStart = prevLine.trimStart()
    val leadingSpaces = prevLine.take(prevLine.length - trimmedStart.length)
    if (trimmedStart.startsWith("- ") || trimmedStart.startsWith("* ")) {
        val marker = trimmedStart.take(2)
        val content = trimmedStart.drop(2).trim()
        return if (content.isEmpty()) {
            val cleared = prevText.substring(0, lineStart) + "\n" + nextText.substring(cursor)
            TextFieldValue(cleared, TextRange(lineStart + 1))
        } else {
            val prefix = "$leadingSpaces$marker"
            val inserted = nextText.substring(0, cursor) + prefix + nextText.substring(cursor)
            TextFieldValue(inserted, TextRange(cursor + prefix.length))
        }
    }

    return incoming
}

@Composable
fun MementoMarkdownText(
    text: String,
    modifier: Modifier = Modifier,
    baseStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    onToggleCheckboxLine: ((Int) -> Unit)? = null,
) {
    val linkColor = MaterialTheme.colorScheme.primary
    val lines = text.lines()

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        lines.forEachIndexed { lineIndex, rawLine ->
            val trimmed = rawLine.trimStart()
            val cbMatch = checkboxRegex.matchEntire(rawLine)
            when {
                cbMatch != null -> {
                    val checked = cbMatch.groupValues[2].equals("x", ignoreCase = true)
                    val content = cbMatch.groupValues[3]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (onToggleCheckboxLine != null) {
                                    Modifier.clickable { onToggleCheckboxLine(lineIndex) }
                                } else {
                                    Modifier
                                }
                            )
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(if (checked) linkColor else Color.Transparent)
                                .border(
                                    width = 1.5.dp,
                                    color = if (checked) linkColor else MaterialTheme.colorScheme.outlineVariant,
                                    shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (checked) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(11.dp),
                                )
                            }
                        }
                        Text(
                            text = parseInlineMarkdown(content, linkColor),
                            style = baseStyle.copy(
                                textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None,
                            ),
                            color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                trimmed.startsWith("### ") -> {
                    Text(
                        text = parseInlineMarkdown(trimmed.removePrefix("### "), linkColor),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
                trimmed.startsWith("## ") -> {
                    Text(
                        text = parseInlineMarkdown(trimmed.removePrefix("## "), linkColor),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
                trimmed.startsWith("# ") -> {
                    Text(
                        text = parseInlineMarkdown(trimmed.removePrefix("# "), linkColor),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
                trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                    Row(
                        modifier = Modifier.padding(start = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text("•", style = baseStyle)
                        Text(
                            text = parseInlineMarkdown(trimmed.drop(2), linkColor),
                            style = baseStyle,
                        )
                    }
                }
                else -> {
                    Text(
                        text = parseInlineMarkdown(rawLine, linkColor),
                        style = baseStyle,
                    )
                }
            }
        }
    }
}

fun toggleMarkdownCheckboxAtLine(text: String, lineIndex: Int): String {
    val lines = text.lines().toMutableList()
    if (lineIndex !in lines.indices) return text
    val line = lines[lineIndex]
    val match = checkboxRegex.matchEntire(line) ?: return text
    val indent = match.groupValues[1]
    val nextMark = if (match.groupValues[2].equals("x", ignoreCase = true)) " " else "x"
    lines[lineIndex] = "$indent- [$nextMark] ${match.groupValues[3]}"
    return lines.joinToString("\n")
}

private fun parseInlineMarkdown(input: String, linkColor: Color): AnnotatedString = buildAnnotatedString {
    var lastIndex = 0
    for (match in inlineTokenRegex.findAll(input)) {
        if (match.range.first > lastIndex) {
            append(input.substring(lastIndex, match.range.first))
        }
        val mdLabel = match.groups[1]?.value
        val mdUrl = match.groups[2]?.value
        val bareUrl = match.groups[3]?.value
        val bold = match.groups[4]?.value
        val italic = match.groups[5]?.value
        val code = match.groups[6]?.value

        when {
            mdLabel != null && mdUrl != null -> {
                withLink(LinkAnnotation.Url(mdUrl)) {
                    withStyle(SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline)) {
                        append(mdLabel)
                    }
                }
            }
            bareUrl != null -> {
                withLink(LinkAnnotation.Url(bareUrl)) {
                    withStyle(SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline)) {
                        append(bareUrl)
                    }
                }
            }
            bold != null -> {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(bold) }
            }
            italic != null -> {
                withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(italic) }
            }
            code != null -> {
                withStyle(SpanStyle(fontFamily = FontFamily.Monospace)) { append(code) }
            }
        }
        lastIndex = match.range.last + 1
    }
    if (lastIndex < input.length) {
        append(input.substring(lastIndex))
    }
}
