package com.example.algchymns.ui.components.util.buttons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.algchymns.ui.theme.colorHoly
import com.example.algchymns.ui.theme.colorIju
import com.example.algchymns.ui.theme.tsHush

@Composable
fun AppSnackBar(
    modifier: Modifier = Modifier,
    bgColor: Color? = null,
    textColor: Color? = null,
    fontWeight: FontWeight = FontWeight.Normal,
    text: String,
) {
    val height = 24
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(height.dp)
            .clip(RoundedCornerShape(50))
            .background(color = bgColor ?: colorHoly)
        ,
    ) {
        Text(
            text = text,
            color = textColor ?: colorIju,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = tsHush
                .copy(
                    fontWeight = fontWeight
                ),
            modifier = Modifier
                .widthIn(max = 300.dp)
                .padding(horizontal = 8.dp, vertical = 4.dp)
            ,
        )
    }
}

data class AppSnackBarVisuals(
    override val message: String,
    override val actionLabel: String? = null,
    override val withDismissAction: Boolean = false,
    override val duration: SnackbarDuration = SnackbarDuration.Short,
    val textColor: Color = colorIju,
    val bgColor: Color = colorHoly,
) : SnackbarVisuals