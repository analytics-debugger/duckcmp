package com.analyticsdebugger.cmp.model

import androidx.compose.ui.graphics.Color

data class ConsentTheme(
    val primaryColor: Long = 0xFF1976D2,
    val backgroundColor: Long = 0xFFFFFFFF,
    val textColor: Long = 0xFF212121,
    val titleColor: Long = 0xFF212121,
    val buttonTextColor: Long = 0xFFFFFFFF,
    val secondaryButtonTextColor: Long = 0xFF1976D2,
    val cornerRadius: Float = 12f,
    val overlayColor: Long = 0x80000000
) {
    val primaryComposeColor: Color get() = Color(primaryColor)
    val backgroundComposeColor: Color get() = Color(backgroundColor)
    val textComposeColor: Color get() = Color(textColor)
    val titleComposeColor: Color get() = Color(titleColor)
    val buttonTextComposeColor: Color get() = Color(buttonTextColor)
    val secondaryButtonTextComposeColor: Color get() = Color(secondaryButtonTextColor)
    val overlayComposeColor: Color get() = Color(overlayColor)
}
