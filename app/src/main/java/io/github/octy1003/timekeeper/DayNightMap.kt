package io.github.octy1003.timekeeper

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.time.Instant

/**
 * Land outlines (Natural Earth 110m, via the world-daylight-map project) as a path in unit space:
 * x = 0..1 left to right (longitude -180..180), y = 0..1 top to bottom (latitude 90..-90).
 */
private fun loadLand(context: Context): Path {
    val path = Path().apply { fillType = PathFillType.EvenOdd }
    try {
        context.assets.open("land.txt").bufferedReader().useLines { lines ->
            for (line in lines) {
                val n = line.trim().split(' ')
                if (n.size < 6) continue
                var i = 0
                while (i + 1 < n.size) {
                    val x = ((n[i].toInt() / 10f) + 180f) / 360f
                    val y = (90f - n[i + 1].toInt() / 10f) / 180f
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    i += 2
                }
                path.close()
            }
        }
    } catch (e: Exception) {
        // no land file: the map still shows day and night
    }
    return path
}

private fun nightPath(t: Terminator): Path {
    val p = Path()
    val poleY = if (t.nightPoleLat < 0) 1f else 0f
    p.moveTo(0f, poleY)
    for ((lon, lat) in t.points) p.lineTo(((lon + 180) / 360).toFloat(), ((90 - lat) / 180).toFloat())
    p.lineTo(1f, poleY)
    p.close()
    return p
}

/** World map with the night side shaded, following the (calibrated) time. */
@Composable
fun DayNightMap(
    now: Instant,
    modifier: Modifier = Modifier,
    places: List<Place> = LocationStore.places,
    corner: Dp = 24.dp,
    /** When set, tapping the map reports (latitude, longitude). */
    onTap: ((Double, Double) -> Unit)? = null,
) {
    val context = LocalContext.current
    val land = remember { loadLand(context) }
    // the shadow crawls (15 degrees an hour), so it is recomputed every 20 seconds
    val bucket = now.epochSecond / 20
    val sun = remember(bucket) { subSolarPoint(now) }
    val night = remember(bucket) { nightPath(terminator(sun)) }

    val cs = MaterialTheme.colorScheme
    val ocean = cs.surfaceContainerHigh
    val landColor = cs.primary
    val sunColor = cs.onSurface

    Canvas(
        modifier
            .fillMaxWidth()
            .aspectRatio(2f)
            .clip(RoundedCornerShape(corner))
            .then(
                if (onTap == null) Modifier else Modifier.pointerInput(onTap) {
                    detectTapGestures { p ->
                        onTap(
                            (90.0 - p.y / size.height * 180.0).coerceIn(-90.0, 90.0),
                            (p.x / size.width * 360.0 - 180.0).coerceIn(-180.0, 180.0),
                        )
                    }
                },
            ),
    ) {
        drawRect(ocean)
        withTransform({ scale(size.width, size.height, pivot = Offset.Zero) }) {
            // land rings are unwrapped across the date line, so draw them once shifted each way as well
            for (shift in floatArrayOf(-1f, 0f, 1f)) {
                withTransform({ translate(left = shift) }) { drawPath(land, landColor.copy(alpha = 0.85f)) }
            }
            drawPath(night, Color.Black.copy(alpha = 0.55f))
        }
        // the sun, straight overhead
        val cx = ((sun.longitude + 180) / 360).toFloat() * size.width
        val cy = ((90 - sun.latitude) / 180).toFloat() * size.height
        drawCircle(sunColor.copy(alpha = 0.25f), radius = 14.dp.toPx(), center = Offset(cx, cy))
        drawCircle(sunColor, radius = 4.dp.toPx(), center = Offset(cx, cy))
        drawCircle(Color.Black.copy(alpha = 0.5f), radius = 4.dp.toPx(), center = Offset(cx, cy), style = Stroke(1.dp.toPx()))

        // the user's places: a white dot with a dark rim, visible on land, sea and night
        for (place in places) {
            val px = ((place.lon + 180) / 360).toFloat() * size.width
            val py = ((90 - place.lat) / 180).toFloat() * size.height
            drawCircle(Color.Black, radius = 6.dp.toPx(), center = Offset(px, py))
            drawCircle(Color.White, radius = 4.5.dp.toPx(), center = Offset(px, py))
            drawCircle(landColor, radius = 2.dp.toPx(), center = Offset(px, py))
        }
    }
}
