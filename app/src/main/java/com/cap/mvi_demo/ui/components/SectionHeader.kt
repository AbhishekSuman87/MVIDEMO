/**
 * Reusable section header component following Clean Architecture principles
 * Used to separate logical sections in the UI with optional subtitle and action
 */
package com.cap.mvi_demo.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.cap.mvi_demo.ui.theme.Dimensions

/**
 * Section header component for consistent UI headings
 *
 * @param title The main title text
 * @param subtitle Optional subtitle text shown below the title
 * @param action Optional composable for actions (e.g., a button)
 * @param modifier Modifier for customizing the layout
 */
@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    action: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall
            )

            subtitle?.let {
                Spacer(modifier = Modifier.height(Dimensions.EXTRA_SMALL_SPACING))
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        action?.invoke()
    }
}
