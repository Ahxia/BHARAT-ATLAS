package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.GeoSitePin
import com.example.data.model.HistoryEvent
import com.example.ui.theme.MapLandDark
import com.example.ui.theme.MapLandLight
import com.example.ui.theme.MapOceanDark
import com.example.ui.theme.MapOceanLight
import com.example.ui.theme.MapStrokeDark
import com.example.ui.theme.MapStrokeLight
import kotlin.math.hypot

private val eventIndiaOutline: List<Pair<Float, Float>> = listOf(
  0.34f to 0.04f, 0.39f to 0.06f, 0.44f to 0.11f, 0.42f to 0.15f,
  0.40f to 0.19f, 0.45f to 0.24f, 0.51f to 0.30f, 0.58f to 0.34f,
  0.65f to 0.34f, 0.69f to 0.31f, 0.72f to 0.34f, 0.77f to 0.31f,
  0.84f to 0.24f, 0.92f to 0.24f, 0.93f to 0.29f, 0.89f to 0.33f,
  0.86f to 0.39f, 0.83f to 0.45f, 0.79f to 0.50f, 0.75f to 0.48f,
  0.73f to 0.42f, 0.69f to 0.43f, 0.68f to 0.49f, 0.64f to 0.54f,
  0.58f to 0.58f, 0.52f to 0.64f, 0.47f to 0.69f, 0.44f to 0.74f,
  0.43f to 0.81f, 0.40f to 0.87f, 0.36f to 0.93f, 0.32f to 0.89f,
  0.29f to 0.82f, 0.26f to 0.75f, 0.22f to 0.66f, 0.20f to 0.58f,
  0.19f to 0.52f, 0.14f to 0.52f, 0.08f to 0.47f, 0.11f to 0.41f,
  0.16f to 0.41f, 0.14f to 0.35f, 0.17f to 0.28f, 0.23f to 0.21f,
  0.25f to 0.14f, 0.29f to 0.08f,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EventGeoMap(
  event: HistoryEvent,
  isDarkTheme: Boolean,
  modifier: Modifier = Modifier,
) {
  var zoomed by remember(event.id) { mutableStateOf(false) }
  val allPins = remember(event.id) {
    if (event.relatedSites.isNotEmpty()) event.relatedSites
    else listOf(GeoSitePin(event.location, event.mapX, event.mapY))
  }
  var selectedPin by remember(event.id) { mutableStateOf(allPins.firstOrNull()) }

  val accent = eraColor(event.era)
  val oceanColor = if (isDarkTheme) MapOceanDark else MapOceanLight
  val landColor = if (isDarkTheme) MapLandDark else MapLandLight
  val strokeColor = if (isDarkTheme) MapStrokeDark else MapStrokeLight
  val gridColor = strokeColor.copy(alpha = 0.20f)
  val secondaryTeal = MaterialTheme.colorScheme.secondary

  val infinite = rememberInfiniteTransition(label = "eventMapAnim")
  val pulse by infinite.animateFloat(
    initialValue = 0.75f,
    targetValue = 1.55f,
    animationSpec = infiniteRepeatable(tween(1300), RepeatMode.Reverse),
    label = "pinPulse",
  )
  val dashPhase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 36f,
    animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
    label = "routeDash",
  )

  val focusX = selectedPin?.mapX ?: event.mapX
  val focusY = selectedPin?.mapY ?: event.mapY

  Column(modifier = modifier.fillMaxWidth()) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(1.18f)
        .clip(RoundedCornerShape(18.dp))
        .background(oceanColor)
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
        .testTag("event_geo_map"),
    ) {
      Canvas(
        modifier = Modifier
          .fillMaxSize()
          .padding(6.dp)
          .pointerInput(allPins, zoomed, focusX, focusY) {
            detectTapGestures { tap ->
              val w = size.width.toFloat()
              val h = size.height.toFloat()
              val scale = if (zoomed) 1.85f else 1f
              val cx = if (zoomed) focusX * w else w / 2f
              val cy = if (zoomed) focusY * h else h / 2f
              // Inverse transform to map coordinates
              val mx = ((tap.x - w / 2f) / scale + cx) / w
              val my = ((tap.y - h / 2f) / scale + cy) / h
              val hit = allPins.minByOrNull { hypot(it.mapX - mx, it.mapY - my) }
              if (hit != null && hypot(hit.mapX - mx, hit.mapY - my) < 0.14f) {
                selectedPin = hit
              }
            }
          },
      ) {
        val w = size.width
        val h = size.height
        val scale = if (zoomed) 1.85f else 1f
        val pivotX = if (zoomed) focusX * w else w / 2f
        val pivotY = if (zoomed) focusY * h else h / 2f

        withTransform({
          translate(left = w / 2f - pivotX * scale, top = h / 2f - pivotY * scale)
          scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
        }) {
          // Graticule grid
          for (i in 1..4) {
            val gx = w * (i / 5f)
            val gy = h * (i / 5f)
            drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
            drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
          }

          // Tropic of Cancer dashed line
          drawLine(
            color = accent.copy(alpha = 0.35f),
            start = Offset(0f, h * 0.45f),
            end = Offset(w, h * 0.45f),
            strokeWidth = 1.6f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
          )

          // India Landmass
          val landPath = Path().apply {
            eventIndiaOutline.forEachIndexed { idx, (px, py) ->
              if (idx == 0) moveTo(px * w, py * h) else lineTo(px * w, py * h)
            }
            close()
          }
          drawPath(landPath, color = landColor)
          drawPath(landPath, color = strokeColor, style = Stroke(width = 2.2f / scale, join = StrokeJoin.Round))

          // Shaded historical influence radius
          val coreCenter = Offset(event.mapX * w, event.mapY * h)
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(accent.copy(alpha = 0.32f), accent.copy(alpha = 0.0f)),
              center = coreCenter,
              radius = w * 0.16f,
            ),
            radius = w * 0.16f,
            center = coreCenter,
          )

          // Animated Historical Route Path (trade route / march / campaign)
          if (event.routePoints.size >= 2) {
            val route = Path().apply {
              event.routePoints.forEachIndexed { idx, (rx, ry) ->
                if (idx == 0) moveTo(rx * w, ry * h) else lineTo(rx * w, ry * h)
              }
            }
            drawPath(
              path = route,
              color = secondaryTeal.copy(alpha = 0.85f),
              style = Stroke(
                width = 4.2f / scale,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), phase = -dashPhase),
              ),
            )
          }

          // Related Site Pins
          allPins.forEach { pin ->
            val pCenter = Offset(pin.mapX * w, pin.mapY * h)
            val isSel = selectedPin == pin
            if (isSel) {
              drawCircle(
                color = accent.copy(alpha = 0.28f),
                radius = (20f * pulse) / scale,
                center = pCenter,
              )
            }
            drawCircle(
              color = if (isSel) accent else secondaryTeal,
              radius = (if (isSel) 9.5f else 6.5f) / scale,
              center = pCenter,
            )
            drawCircle(
              color = Color.White,
              radius = (if (isSel) 4f else 2.5f) / scale,
              center = pCenter,
            )
          }
        }
      }

      // Top-left active location pill
      Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(10.dp),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            Icons.Outlined.LocationOn,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(14.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = selectedPin?.label ?: event.location,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      // Top-right Zoom Toggle button
      Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(10.dp)
          .clip(RoundedCornerShape(12.dp))
          .clickable { zoomed = !zoomed }
          .testTag("event_map_zoom_toggle"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = if (zoomed) Icons.Outlined.ZoomOut else Icons.Outlined.ZoomIn,
            contentDescription = if (zoomed) "Full India view" else "Zoom to region",
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = if (zoomed) "Full Map" else "Zoom",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      // Bottom-left route legend if applicable
      if (event.routePoints.size >= 2) {
        Surface(
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(10.dp),
        ) {
          Text(
            text = "— — Historical route / corridor",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }
    }

    // Tappable Related Site Chips below the map
    if (allPins.size > 1) {
      Spacer(modifier = Modifier.height(10.dp))
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        allPins.forEach { pin ->
          val isSel = selectedPin == pin
          Surface(
            color = if (isSel) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, if (isSel) accent else MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
              .clip(RoundedCornerShape(10.dp))
              .clickable { selectedPin = pin },
          ) {
            Text(
              text = pin.label,
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
              ),
              color = if (isSel) accent else MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            )
          }
        }
      }
    }
  }
}
