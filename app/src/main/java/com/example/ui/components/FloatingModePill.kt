package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R

/**
 * Floating bottom segmented navigation pill with live swipe-tracking highlight
 * for switching between Normal mode (page 0) and God Mode (page 1).
 */
@Composable
fun FloatingModePill(
  pagerProgress: Float,
  onSelectPage: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val clampedProgress = pagerProgress.coerceIn(0f, 1f)

  Surface(
    modifier = modifier.fillMaxWidth().widthIn(max = 320.dp).height(56.dp),
    shape = CircleShape,
    color = MaterialTheme.colorScheme.surfaceContainerHigh,
    tonalElevation = 6.dp,
    shadowElevation = 8.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize().padding(4.dp),
    ) {
      val segmentWidth = maxWidth / 2f
      val indicatorOffset = segmentWidth * clampedProgress

      // Sliding active capsule indicator
      Box(
        modifier =
          Modifier.offset(x = indicatorOffset)
            .width(segmentWidth)
            .fillMaxHeight()
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
      )

      Row(modifier = Modifier.fillMaxSize()) {
        val activeColor = MaterialTheme.colorScheme.onPrimary
        val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant

        PillSegment(
          label = stringResource(R.string.nav_normal),
          icon = Icons.Default.Bolt,
          contentColor = lerp(activeColor, inactiveColor, clampedProgress),
          isSelected = clampedProgress < 0.5f,
          onClick = { onSelectPage(0) },
          modifier = Modifier.weight(1f).fillMaxHeight().testTag("nav_pill_normal"),
        )
        PillSegment(
          label = stringResource(R.string.nav_god_mode),
          icon = Icons.Default.Tune,
          contentColor = lerp(inactiveColor, activeColor, clampedProgress),
          isSelected = clampedProgress >= 0.5f,
          onClick = { onSelectPage(1) },
          modifier = Modifier.weight(1f).fillMaxHeight().testTag("nav_pill_god_mode"),
        )
      }
    }
  }
}

@Composable
private fun PillSegment(
  label: String,
  icon: ImageVector,
  contentColor: androidx.compose.ui.graphics.Color,
  isSelected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  Row(
    modifier =
      modifier
        .clip(CircleShape)
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(bounded = true),
          onClick = onClick,
        )
        .padding(horizontal = 12.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = contentColor,
      modifier = Modifier.size(18.dp),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
      color = contentColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
