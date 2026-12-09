package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CodeCategory
import com.example.ui.theme.BoletimThemeTokens
import com.example.ui.theme.MonoFontFamily

@Composable
fun categoryContainerColor(category: CodeCategory): Color {
    val tokens = BoletimThemeTokens.colors
    return when (category) {
        CodeCategory.PRODUCAO -> tokens.productionBg
        CodeCategory.PARADA -> tokens.stopBg
        CodeCategory.APOIO -> tokens.supportBg
    }
}

@Composable
fun categoryContentColor(category: CodeCategory): Color {
    val tokens = BoletimThemeTokens.colors
    return when (category) {
        CodeCategory.PRODUCAO -> tokens.productionFg
        CodeCategory.PARADA -> tokens.stopFg
        CodeCategory.APOIO -> tokens.supportFg
    }
}

@Composable
fun CodeBadge(
    code: String,
    category: CodeCategory,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val bg = categoryContainerColor(category)
    val fg = categoryContentColor(category)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(if (compact) 6.dp else 8.dp))
            .background(bg)
            .padding(
                horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 3.dp else 5.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = code,
            color = fg,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 12.sp else 14.sp,
                letterSpacing = 0.5.sp
            )
        )
    }
}

@Composable
fun categoryLabel(category: CodeCategory): String = when (category) {
    CodeCategory.PRODUCAO -> androidx.compose.ui.res.stringResource(com.example.R.string.category_production)
    CodeCategory.PARADA -> androidx.compose.ui.res.stringResource(com.example.R.string.category_stop)
    CodeCategory.APOIO -> androidx.compose.ui.res.stringResource(com.example.R.string.category_support)
}
