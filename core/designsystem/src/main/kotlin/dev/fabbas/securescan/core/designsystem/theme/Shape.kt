package dev.fabbas.securescan.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val SecureScanShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),   // chips, small badges
    small = RoundedCornerShape(8.dp),        // buttons, text fields
    medium = RoundedCornerShape(12.dp),      // cards, dialogs
    large = RoundedCornerShape(16.dp),       // bottom sheets, panels
    extraLarge = RoundedCornerShape(28.dp),  // large surfaces
)
