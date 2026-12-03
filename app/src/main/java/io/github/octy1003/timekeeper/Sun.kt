package io.github.octy1003.timekeeper

import java.time.Instant
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/** Where the sun is straight overhead, in degrees. */
data class SubSolarPoint(val latitude: Double, val longitude: Double)

private const val RAD = Math.PI / 180.0

/**
 * Sub-solar point for an instant, from the standard low-precision solar formulas
 * (Astronomical Almanac): good to about 0.01 degrees, far finer than a phone screen.
 */
fun subSolarPoint(instant: Instant): SubSolarPoint {
    val jd = instant.toEpochMilli() / 86_400_000.0 + 2440587.5
    val n = jd - 2451545.0
    val meanLongitude = (280.460 + 0.9856474 * n) % 360.0
    val meanAnomaly = ((357.528 + 0.9856003 * n) % 360.0) * RAD
    val eclipticLongitude = (meanLongitude + 1.915 * sin(meanAnomaly) + 0.020 * sin(2 * meanAnomaly)) * RAD
    val obliquity = (23.439 - 0.0000004 * n) * RAD
    val declination = asin(sin(obliquity) * sin(eclipticLongitude))
    val rightAscension = atan2(cos(obliquity) * sin(eclipticLongitude), cos(eclipticLongitude))
    val gmst = (280.46061837 + 360.98564736629 * n) % 360.0
    var lon = rightAscension / RAD - gmst
    lon = ((lon + 180.0) % 360.0 + 360.0) % 360.0 - 180.0
    return SubSolarPoint(declination / RAD, lon)
}

/**
 * The night-side outline as points (longitude, latitude), left to right. The curve is where the sun's
 * centre is on the horizon; the night side is the area between it and the far pole [nightPoleLat].
 */
class Terminator(val points: List<Pair<Double, Double>>, val nightPoleLat: Double)

fun terminator(sun: SubSolarPoint, stepDegrees: Int = 2): Terminator {
    // keep the declination away from exactly 0, where the line becomes a straight meridian
    var d = sun.latitude * RAD
    if (kotlin.math.abs(d) < 1e-6) d = 1e-6
    val pts = ArrayList<Pair<Double, Double>>()
    var lon = -180
    while (lon <= 180) {
        val h = (lon - sun.longitude) * RAD
        val lat = atan(-cos(h) / tan(d)) / RAD
        pts.add(lon.toDouble() to lat)
        lon += stepDegrees
    }
    return Terminator(pts, if (d > 0) -90.0 else 90.0)
}
