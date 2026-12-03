package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

object WsPalette {
    val ctaTop = Color(0xFFFFB84D)
    val ctaMid = Color(0xFFF59B27)
    val ctaBottom = Color(0xFFD97706)
    val ctaBorder = Color(0xFFFFE3AE)
    val ctaText = Color(0xFF3A1D04)
    val ribbonLeft = Color(0xFF8A5A16)
    val ribbonRight = Color(0xFF3A2A10)
}

@Composable
fun WsCtaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .heightIn(min = 50.dp)
            .shadow(if (enabled) 6.dp else 0.dp, shape, ambientColor = Color.Black, spotColor = Color(0x66000000))
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    if (enabled) listOf(WsPalette.ctaTop, WsPalette.ctaMid, WsPalette.ctaBottom)
                    else listOf(SlateElevated, SlateCard)
                )
            )
            .border(
                BorderStroke(1.6.dp, if (enabled) WsPalette.ctaBorder else SlateBorder),
                shape
            )
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .height(1.dp)
                .align(Alignment.TopCenter)
                .offset(y = 2.dp)
                .background(Color.White.copy(alpha = if (enabled) 0.55f else 0.15f))
        )
        Text(
            text = text,
            color = if (enabled) WsPalette.ctaText else MistText,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
fun WsSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    leading: String? = null
) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(WsPalette.ribbonLeft, WsPalette.ribbonRight)))
            .border(1.dp, WarmGold.copy(alpha = 0.65f), shape)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        if (leading != null) Text(leading, fontSize = 15.sp)
        Text(
            text = title,
            color = PapyrusCream,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(Brush.horizontalGradient(listOf(WarmGold.copy(alpha = 0.7f), Color.Transparent)))
        )
    }
}
