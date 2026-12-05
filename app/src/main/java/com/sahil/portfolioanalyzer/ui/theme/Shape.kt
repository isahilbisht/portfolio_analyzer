package com.sahil.portfolioanalyzer.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Sharp NeoPOP geometry: 0dp buttons, 2dp cards and chips. Only avatars and the donut are
 * round.
 */
object NeoShapes {
    val button: Shape = RectangleShape
    val card: Shape = RoundedCornerShape(2.dp)
    val chip: Shape = RoundedCornerShape(2.dp)
    val input: Shape = RoundedCornerShape(2.dp)
    val avatar: Shape = CircleShape
}

/** Material shapes kept just as sharp, so stock components (bottom sheets, menus) fit in. */
val PortfolioMaterialShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(2.dp),
    medium = RoundedCornerShape(2.dp),
    large = RoundedCornerShape(4.dp),
    extraLarge = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp),
)
