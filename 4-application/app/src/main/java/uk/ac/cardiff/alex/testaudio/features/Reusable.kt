package uk.ac.cardiff.alex.testaudio.features

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import uk.ac.cardiff.alex.testaudio.core.FormatedTemplateText
import uk.ac.cardiff.alex.testaudio.R

fun getAnnotatedString(formatedText: FormatedTemplateText): AnnotatedString {
    val annotated = buildAnnotatedString {
        var cursor = 0

        for ((start, end) in formatedText.rangesList) {
            if(start == -1){
                continue
            }
            if (start > cursor) {
                append(formatedText.outputText.substring(cursor, start))
            }

            val noteTextStart = maxOf(start, cursor)
            if (noteTextStart < end) {
                withStyle(SpanStyle(
                    fontFamily = FontFamily(Font(R.font.notomusic, FontWeight.Normal)),
                    color = Color(0xFFFF0000)
                )) {
                    append(formatedText.outputText.substring(noteTextStart, end))
                }
            }
            cursor = maxOf(cursor, end)
        }

        if (cursor < formatedText.outputText.length) {
            append(formatedText.outputText.substring(cursor))
        }
    }
    return annotated
}

@Composable
fun PopupScreen() {
    var showPopup by remember { mutableStateOf(false) }
    // Hint label above the icon
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Clickable info icon button
        InfoIconButton(onClick = { showPopup = true })
    }

    // Overlay + popup
    if (showPopup) {
        InfoPopup(onDismiss = { showPopup = false })
    }
}

// ─────────────────────────────────────────────────────────────
// Circular icon button
// ─────────────────────────────────────────────────────────────
@Composable
fun InfoIconButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(64.dp)
            .shadow(elevation = 6.dp, shape = CircleShape)
            .clip(CircleShape)
            //.background(Color(0xFF1565C0))
            .clickable(
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Info,
            contentDescription = "Show info",
            tint = Color.White,
            modifier = Modifier.size(30.dp)
        )
    }
}

// ─────────────────────────────────────────────────────────────
// Popup dialog
// ─────────────────────────────────────────────────────────────
@Composable
fun InfoPopup(onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .shadow(elevation = 16.dp, shape = RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(24.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    // Body text
                    Text(
                        text = "For the best results, you can use a digital interface or a good quality microphone. " +
                                "The app will work but might be less reliable on a poor quality microphone\n" +
                                "warning: note identification drains battery power",
                        fontSize = 15.sp,
                        lineHeight = 23.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Start
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Dismiss button
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Text(
                            text = "Dismiss",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }
    }
}