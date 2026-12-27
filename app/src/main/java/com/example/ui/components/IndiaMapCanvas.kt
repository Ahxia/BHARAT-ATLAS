package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AtlasDetailItem
import com.example.data.model.IndiaRegion
import com.example.data.model.LandformFeature
import com.example.data.model.MonumentFeature
import com.example.data.model.RiverFeature
import com.example.data.model.StateUt
import com.example.ui.MapLayer
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.MapLandDark
import com.example.ui.theme.MapLandLight
import com.example.ui.theme.MapOceanDark
import com.example.ui.theme.MapOceanLight
import com.example.ui.theme.MapStrokeDark
import com.example.ui.theme.MapStrokeLight
import com.example.ui.theme.PeacockTeal
import com.example.ui.theme.TerracottaSaffron
import kotlin.math.hypot

// Stylized recognizable outline of India in normalized 0..1 coordinates
private val indiaOutline: List<Pair<Float, Float>> = listOf(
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

private val regionAnchors: List<Triple<IndiaRegion, Float, Float>> = listOf(
  Triple(IndiaRegion.NORTH, 0.36f, 0.23f),
  Triple(IndiaRegion.WEST, 0.21f, 0.47f),
  Triple(IndiaRegion.CENTRAL, 0.41f, 0.47f),
  Triple(IndiaRegion.EAST, 0.59f, 0.47f),
  Triple(IndiaRegion.SOUTH, 0.36f, 0.74f),
  Triple(IndiaRegion.NORTHEAST, 0.80f, 0.37f),
)

@Composable
fun IndiaMapCanvas(
  isDarkTheme: Boolean,
  activeLayer: MapLayer,
  selectedRegion: IndiaRegion?,
  selectedFeature: AtlasDetailItem?,
  states: List<StateUt>,
  rivers: List<RiverFeature>,
  landforms: List<LandformFeature>,
  monuments: List<MonumentFeature>,
  onRegionSelected: (IndiaRegion) -> Unit,
  onFeatureSelected: (AtlasDetailItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  val oceanColor = if (isDarkTheme) MapOceanDark else MapOceanLight
  val landColor = if (isDarkTheme) MapLandDark else MapLandLight
  val strokeColor = if (isDarkTheme) MapStrokeDark else MapStrokeLight
  val gridColor = strokeColor.copy(alpha = 0.20f)
  val tropicColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
  val riverColor = if (isDarkTheme) Color(0xFF5AD0D6) else PeacockTeal
  val mountainColor = if (isDarkTheme) Color(0xFFEB9861) else TerracottaSaffron
  val goldColor = if (isDarkTheme) Color(0xFFE7C469) else AntiqueGold
  val primaryColor = MaterialTheme.colorScheme.primary
  val cd = stringResource(R.string.cd_india_map)

  val infinite = rememberInfiniteTransition(label = "mapPulse")
  val pulse by infinite.animateFloat(
    initialValue = 0.7f,
    targetValue = 1.45f,
    animationSpec = infiniteRepeatable(
      animation = tween(1400),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "pulseRadius",
  )

  Box(
    modifier = modifier
      .fillMaxWidth()
      .aspectRatio(0.95f)
      .clip(RoundedCornerShape(20.dp))
      .background(oceanColor)
      .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
      .semantics { contentDescription = cd }
      .testTag("india_map_canvas")
  ) {
    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .padding(8.dp)
        .pointerInput(activeLayer, states, rivers, landforms, monuments) {
          detectTapGestures { tap ->
            val nx = tap.x / size.width
            val ny = tap.y / size.height

            when (activeLayer) {
              MapLayer.REGIONS -> {
                val nearest = regionAnchors.minByOrNull { hypot(it.second - nx, it.third - ny) }
                if (nearest != null && hypot(nearest.second - nx, nearest.third - ny) < 0.16f) {
                  onRegionSelected(nearest.first)
                }
              }
              MapLayer.RIVERS -> {
                val hit = rivers.minByOrNull { r ->
                  r.pathPoints.minOf { pt -> hypot(pt.first - nx, pt.second - ny) }
                }
                val dist = hit?.pathPoints?.minOf { pt -> hypot(pt.first - nx, pt.second - ny) } ?: 1f
                if (hit != null && dist < 0.12f) {
                  onFeatureSelected(AtlasDetailItem.River(hit))
                }
              }
              MapLayer.LANDFORMS -> {
                val hit = landforms.minByOrNull { hypot(it.mapX - nx, it.mapY - ny) }
                if (hit != null && hypot(hit.mapX - nx, hit.mapY - ny) < 0.12f) {
                  onFeatureSelected(AtlasDetailItem.Landform(hit))
                }
              }
              MapLayer.MONUMENTS -> {
                val hit = monuments.minByOrNull { hypot(it.mapX - nx, it.mapY - ny) }
                if (hit != null && hypot(hit.mapX - nx, hit.mapY - ny) < 0.12f) {
                  onFeatureSelected(AtlasDetailItem.Monument(hit))
                }
              }
            }
          }
        }
    ) {
      val w = size.width
      val h = size.height

      // Cartographic graticule grid
      for (i in 1..4) {
        val gx = w * (i / 5f)
        val gy = h * (i / 5f)
        drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
        drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
      }

      // Tropic of Cancer (approx 23.5°N)
      val tropicY = h * 0.45f
      drawLine(
        color = tropicColor,
        start = Offset(0f, tropicY),
        end = Offset(w, tropicY),
        strokeWidth = 2f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)),
      )

      // India landmass polygon
      val landPath = Path().apply {
        indiaOutline.forEachIndexed { idx, (px, py) ->
          val x = px * w
          val y = py * h
          if (idx == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
      }
      // Subtle shadow behind landmass
      drawPath(
        path = landPath,
        color = Color.Black.copy(alpha = if (isDarkTheme) 0.25f else 0.08f),
        style = Stroke(width = 10f, join = StrokeJoin.Round),
      )
      drawPath(path = landPath, color = landColor)
      drawPath(
        path = landPath,
        color = strokeColor,
        style = Stroke(width = 2.6f, join = StrokeJoin.Round),
      )

      // Lakshadweep & Andaman-Nicobar island dots
      listOf(0.18f to 0.84f, 0.20f to 0.86f, 0.19f to 0.89f).forEach { (ix, iy) ->
        drawCircle(landColor, radius = 5f, center = Offset(ix * w, iy * h))
        drawCircle(strokeColor, radius = 5f, center = Offset(ix * w, iy * h), style = Stroke(1.5f))
      }
      listOf(0.79f to 0.78f, 0.80f to 0.82f, 0.80f to 0.86f, 0.81f to 0.90f).forEach { (ix, iy) ->
        drawCircle(landColor, radius = 6f, center = Offset(ix * w, iy * h))
        drawCircle(strokeColor, radius = 6f, center = Offset(ix * w, iy * h), style = Stroke(1.5f))
      }

      // Layer overlays
      when (activeLayer) {
        MapLayer.REGIONS -> drawRegionsLayer(
          w = w,
          h = h,
          selectedRegion = selectedRegion,
          states = states,
          primaryColor = primaryColor,
          tealColor = riverColor,
          pulse = pulse,
        )
        MapLayer.RIVERS -> drawRiversLayer(
          w = w,
          h = h,
          rivers = rivers,
          selectedId = selectedFeature?.itemId,
          riverColor = riverColor,
          pulse = pulse,
        )
        MapLayer.LANDFORMS -> drawLandformsLayer(
          w = w,
          h = h,
          landforms = landforms,
          selectedId = selectedFeature?.itemId,
          mountainColor = mountainColor,
          pulse = pulse,
        )
        MapLayer.MONUMENTS -> drawMonumentsLayer(
          w = w,
          h = h,
          monuments = monuments,
          selectedId = selectedFeature?.itemId,
          goldColor = goldColor,
          pulse = pulse,
        )
      }

      // Compass rose in bottom-left Arabian Sea corner
      drawCompassRose(Offset(w * 0.11f, h * 0.77f), radius = w * 0.055f, color = strokeColor.copy(alpha = 0.7f))
    }

    // Minimalist map legend chip top-left
    Surface(
      color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
      shape = RoundedCornerShape(10.dp),
      modifier = Modifier
        .align(Alignment.TopStart)
        .padding(12.dp),
    ) {
      Text(
        text = when (activeLayer) {
          MapLayer.REGIONS -> selectedRegion?.label ?: "Tap a zone on map"
          MapLayer.RIVERS -> "Tap a river path"
          MapLayer.LANDFORMS -> "Tap a landform pin"
          MapLayer.MONUMENTS -> "Tap a UNESCO pin"
        },
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      )
    }

    // Tropic of Cancer micro-tag top-right near line
    Surface(
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
      shape = RoundedCornerShape(6.dp),
      modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(12.dp),
    ) {
      Text(
        text = "23.5°N Tropic",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      )
    }
  }
}

private fun DrawScope.drawRegionsLayer(
  w: Float,
  h: Float,
  selectedRegion: IndiaRegion?,
  states: List<StateUt>,
  primaryColor: Color,
  tealColor: Color,
  pulse: Float,
) {
  // Subtle dots for every state/UT
  states.forEach { st ->
    val isInSelected = selectedRegion == null || st.region == selectedRegion
    drawCircle(
      color = if (isInSelected) tealColor.copy(alpha = 0.45f) else Color.Gray.copy(alpha = 0.18f),
      radius = if (st.region == selectedRegion) 7f else 4f,
      center = Offset(st.mapX * w, st.mapY * h),
    )
  }

  regionAnchors.forEach { (region, rx, ry) ->
    val center = Offset(rx * w, ry * h)
    val isSelected = selectedRegion == region
    val haloRadius = if (isSelected) 28f * pulse else 20f
    drawCircle(
      color = if (isSelected) primaryColor.copy(alpha = 0.28f) else tealColor.copy(alpha = 0.16f),
      radius = haloRadius,
      center = center,
    )
    drawCircle(
      color = if (isSelected) primaryColor else tealColor,
      radius = if (isSelected) 13f else 9f,
      center = center,
    )
    drawCircle(
      color = Color.White,
      radius = if (isSelected) 5f else 3.5f,
      center = center,
    )
  }
}

private fun DrawScope.drawRiversLayer(
  w: Float,
  h: Float,
  rivers: List<RiverFeature>,
  selectedId: String?,
  riverColor: Color,
  pulse: Float,
) {
  rivers.forEach { river ->
    if (river.pathPoints.size < 2) return@forEach
    val isSelected = river.id == selectedId
    val path = Path().apply {
      river.pathPoints.forEachIndexed { i, (px, py) ->
        if (i == 0) moveTo(px * w, py * h) else lineTo(px * w, py * h)
      }
    }
    drawPath(
      path = path,
      color = if (isSelected) riverColor else riverColor.copy(alpha = 0.65f),
      style = Stroke(
        width = if (isSelected) 9f else 4.5f,
        cap = StrokeCap.Round,
        join = StrokeJoin.Round,
      ),
    )
    val mid = river.pathPoints[river.pathPoints.size / 2]
    val center = Offset(mid.first * w, mid.second * h)
    if (isSelected) {
      drawCircle(riverColor.copy(alpha = 0.28f), radius = 22f * pulse, center = center)
    }
    drawCircle(if (isSelected) riverColor else Color.White, radius = if (isSelected) 9f else 5.5f, center = center)
    drawCircle(riverColor, radius = if (isSelected) 4f else 5.5f, center = center, style = Stroke(2f))
  }
}

private fun DrawScope.drawLandformsLayer(
  w: Float,
  h: Float,
  landforms: List<LandformFeature>,
  selectedId: String?,
  mountainColor: Color,
  pulse: Float,
) {
  landforms.forEach { lf ->
    val center = Offset(lf.mapX * w, lf.mapY * h)
    val isSelected = lf.id == selectedId
    if (isSelected) {
      drawCircle(mountainColor.copy(alpha = 0.28f), radius = 24f * pulse, center = center)
    }
    val triSize = if (isSelected) 16f else 11f
    val tri = Path().apply {
      moveTo(center.x, center.y - triSize)
      lineTo(center.x - triSize, center.y + triSize * 0.75f)
      lineTo(center.x + triSize, center.y + triSize * 0.75f)
      close()
    }
    drawPath(tri, color = if (isSelected) mountainColor else mountainColor.copy(alpha = 0.85f))
    drawPath(tri, color = Color.White, style = Stroke(1.8f, join = StrokeJoin.Round))
  }
}

private fun DrawScope.drawMonumentsLayer(
  w: Float,
  h: Float,
  monuments: List<MonumentFeature>,
  selectedId: String?,
  goldColor: Color,
  pulse: Float,
) {
  monuments.forEach { m ->
    val center = Offset(m.mapX * w, m.mapY * h)
    val isSelected = m.id == selectedId
    if (isSelected) {
      drawCircle(goldColor.copy(alpha = 0.32f), radius = 24f * pulse, center = center)
    }
    val diamond = Path().apply {
      val s = if (isSelected) 14f else 10f
      moveTo(center.x, center.y - s)
      lineTo(center.x + s, center.y)
      lineTo(center.x, center.y + s)
      lineTo(center.x - s, center.y)
      close()
    }
    drawPath(diamond, color = goldColor)
    drawPath(diamond, color = Color.White, style = Stroke(1.8f))
  }
}

private fun DrawScope.drawCompassRose(center: Offset, radius: Float, color: Color) {
  drawCircle(color = color.copy(alpha = 0.5f), radius = radius, center = center, style = Stroke(1.6f))
  val nPath = Path().apply {
    moveTo(center.x, center.y - radius * 0.85f)
    lineTo(center.x + radius * 0.22f, center.y)
    lineTo(center.x, center.y + radius * 0.85f)
    lineTo(center.x - radius * 0.22f, center.y)
    close()
  }
  drawPath(nPath, color = color.copy(alpha = 0.7f))
  drawLine(
    color = color.copy(alpha = 0.7f),
    start = Offset(center.x - radius * 0.7f, center.y),
    end = Offset(center.x + radius * 0.7f, center.y),
    strokeWidth = 1.6f,
  )
}
