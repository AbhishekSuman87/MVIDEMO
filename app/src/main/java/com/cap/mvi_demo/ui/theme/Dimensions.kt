/**
 * UI dimension constants following Material Design principles
 * Single source of truth for all UI dimensions in the app
 */
package com.cap.mvi_demo.ui.theme

import androidx.compose.ui.unit.dp

object Dimensions {
    // Spacing
    val EXTRA_SMALL_SPACING = 4.dp
    val SMALL_SPACING = 8.dp
    val MEDIUM_SPACING = 16.dp
    val LARGE_SPACING = 24.dp
    val EXTRA_LARGE_SPACING = 32.dp

    // Padding
    val CONTENT_PADDING = 16.dp
    val CARD_PADDING = 12.dp
    val SCREEN_PADDING = 16.dp
    val BUTTON_PADDING = 16.dp

    // Sizes
    val BUTTON_HEIGHT = 48.dp
    val TEXT_FIELD_HEIGHT = 56.dp
    val ICON_SIZE_SMALL = 16.dp
    val ICON_SIZE_MEDIUM = 24.dp
    val ICON_SIZE_LARGE = 32.dp
    val PROGRESS_INDICATOR_SIZE = 20.dp
    val LOADING_INDICATOR_SIZE = 48.dp
    val EMPTY_STATE_ICON_SIZE = 72.dp
    val LOGO_SIZE = 80.dp

    // Spacing between elements
    val BUTTON_SPACING = 8.dp
    val LIST_ITEM_SPACING = 4.dp
    val FORM_FIELD_SPACING = 16.dp

    // Stroke and border widths
    val PROGRESS_STROKE_WIDTH = 2.dp
    val BORDER_WIDTH = 1.dp
    val DIVIDER_WIDTH = 0.5.dp
    val CARD_ELEVATION = 2.dp

    // Corner radius values
    val BUTTON_CORNER_RADIUS = 8.dp
    val CARD_CORNER_RADIUS = 12.dp
    val TEXT_FIELD_CORNER_RADIUS = 8.dp
}
