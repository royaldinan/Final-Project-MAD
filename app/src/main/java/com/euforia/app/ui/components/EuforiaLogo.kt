package com.euforia.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.euforia.app.R
import com.euforia.app.ui.theme.EuforiaText

@Composable
fun EuforiaMark(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    Image(
        painter = painterResource(id = R.drawable.ic_euforia_mark),
        contentDescription = "EUFORIA Logo",
        modifier = modifier.size(size)
    )
}

@Composable
fun EuforiaWordmark(
    modifier: Modifier = Modifier,
    iconSize: Dp = 30.dp,
    fontSize: TextUnit = 16.sp,
    textColor: Color = EuforiaText
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        EuforiaMark(size = iconSize)
        Text(
            text = "EUFORIA",
            color = textColor,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            letterSpacing = 3.sp
        )
    }
}
