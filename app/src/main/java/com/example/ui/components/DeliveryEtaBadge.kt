package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.QuickGreen
import com.example.ui.theme.QuickGreenContainer
import com.example.ui.theme.QuickGreenDark

/**
 * High-visibility 10-minute quick-commerce delivery time estimation badge
 * rendered consistently across product cards, shelves, basket items, and product details.
 */
@Composable
fun DeliveryEtaBadge(
    etaMinutes: Int = 10,
    compact: Boolean = false,
    labelOverride: String? = null,
    testTagKey: String? = null,
    modifier: Modifier = Modifier
) {
    val label = labelOverride ?: "$etaMinutes MINS"
    val baseModifier = if (testTagKey != null) {
        modifier.testTag("delivery_eta_badge_$testTagKey")
    } else {
        modifier
    }

    Surface(
        shape = RoundedCornerShape(if (compact) 6.dp else 8.dp),
        color = QuickGreenContainer,
        border = BorderStroke(0.8.dp, QuickGreen.copy(alpha = 0.35f)),
        modifier = baseModifier.semantics {
            contentDescription = "Estimated delivery in $etaMinutes minutes"
        }
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 5.dp else 7.dp,
                vertical = if (compact) 2.dp else 3.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                tint = Color(0xFFD97706),
                modifier = Modifier.size(if (compact) 11.dp else 13.dp)
            )
            Text(
                text = label,
                fontSize = if (compact) 9.sp else 10.sp,
                lineHeight = if (compact) 11.sp else 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = QuickGreenDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
