package io.github.octy1003.timekeeper

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateListOf
import java.time.ZoneId

private fun zone(
    std: String,
    dst: String?,
    stdName: String,
    dstName: String?,
    id: String,
    cities: List<String>,
    vararg aliases: String,
): ZoneDef? = try {
    ZoneDef(std, dst, stdName, dstName, ZoneId.of(id), cities, aliases.toList())
} catch (e: Exception) {
    null // this phone's timezone data doesn't know the zone: leave it out instead of crashing
}

/**
 * Every timezone code the picker offers. Add a zone by adding one zone(...) call:
 * standard code, daylight code (or null), their names, an IANA zone with the right rules,
 * example cities, and optional extra search words.
 */
val ZoneCatalog: List<ZoneDef> = listOfNotNull(
    // UTC itself, for anyone who wants it as a normal block instead of the big card
    zone(
        "UTC", null, "Coordinated Universal Time", null,
        "UTC",
        listOf("Reykjavik", "Accra", "Dakar", "Abidjan", "Monrovia"),
        "Zulu", "GMT+0",
    ),
    // Europe and Africa
    zone(
        "CET", "CEST", "Central European Time", "Central European Summer Time",
        "Europe/Berlin",
        listOf("Berlin", "Madrid", "Rome", "Paris", "Budapest", "Warsaw", "Vienna", "Belgrade"),
    ),
    zone(
        "GMT", "BST", "Greenwich Mean Time", "British Summer Time",
        "Europe/London",
        listOf("London", "Manchester", "Birmingham", "Edinburgh", "Cardiff", "Belfast", "Glasgow"),
        "UK",
    ),
    zone(
        "WET", "WEST", "Western European Time", "Western European Summer Time",
        "Europe/Lisbon",
        listOf("Lisbon", "Porto", "Faro", "Funchal", "Las Palmas", "Santa Cruz de Tenerife"),
    ),
    zone(
        "EET", "EEST", "Eastern European Time", "Eastern European Summer Time",
        "Europe/Athens",
        listOf("Athens", "Helsinki", "Kyiv", "Bucharest", "Sofia", "Riga", "Tallinn", "Vilnius"),
    ),
    zone(
        "MSK", null, "Moscow Standard Time", null,
        "Europe/Moscow",
        listOf("Moscow", "Saint Petersburg", "Kazan", "Nizhny Novgorod", "Rostov-on-Don", "Volgograd"),
    ),
    zone(
        "TRT", null, "Turkey Time", null,
        "Europe/Istanbul",
        listOf("Istanbul", "Ankara", "Izmir", "Bursa"),
    ),
    zone(
        "WAT", null, "West Africa Time", null,
        "Africa/Lagos",
        listOf("Lagos", "Abuja", "Kinshasa", "Luanda", "Douala", "Libreville"),
    ),
    zone(
        "CAT", null, "Central Africa Time", null,
        "Africa/Maputo",
        listOf("Maputo", "Lusaka", "Harare", "Lubumbashi", "Gaborone", "Windhoek", "Kigali"),
    ),
    zone(
        "SAST", null, "South Africa Standard Time", null,
        "Africa/Johannesburg",
        listOf("Johannesburg", "Cape Town", "Pretoria", "Durban"),
    ),
    zone(
        "EAT", null, "East Africa Time", null,
        "Africa/Nairobi",
        listOf("Nairobi", "Addis Ababa", "Dar es Salaam", "Kampala", "Mogadishu", "Djibouti"),
    ),

    // Americas
    zone(
        "NST", "NDT", "Newfoundland (Standard) Time", "Newfoundland (Daylight) Time",
        "America/St_Johns",
        listOf("St. John's, NL", "Mount Pearl, NL", "Corner Brook, NL"),
    ),
    zone(
        "AST", "ADT", "Atlantic (Standard) Time", "Atlantic (Daylight) Time",
        "America/Halifax",
        listOf("Halifax, NS", "Moncton, NB", "Charlottetown, PE", "Hamilton, Bermuda"),
    ),
    zone(
        "EST", "EDT", "Eastern (Standard) Time", "Eastern (Daylight) Time",
        "America/New_York",
        listOf(
            "New York, NY", "Washington, DC", "Boston, MA", "Philadelphia, PA",
            "Atlanta, GA", "Miami, FL", "Detroit, MI", "Toronto, ON",
        ),
        "ET",
    ),
    zone(
        "CST", "CDT", "Central (Standard) Time", "Central (Daylight) Time",
        "America/Chicago",
        listOf(
            "Chicago, IL", "Houston, TX", "Dallas, TX", "New Orleans, LA",
            "Minneapolis, MN", "Kansas City, MO", "Nashville, TN",
        ),
        "CT",
    ),
    zone(
        "MST", "MDT", "Mountain (Standard) Time", "Mountain (Daylight) Time",
        "America/Denver",
        listOf("Denver, CO", "Salt Lake City, UT", "Albuquerque, NM", "Boise, ID", "El Paso, TX"),
        "MT",
    ),
    zone(
        "PST", "PDT", "Pacific (Standard) Time", "Pacific (Daylight) Time",
        "America/Los_Angeles",
        listOf("Los Angeles, CA", "San Francisco, CA", "San Diego, CA", "Seattle, WA", "Portland, OR"),
        "PT",
    ),
    zone(
        "AKST", "AKDT", "Alaska (Standard) Time", "Alaska (Daylight) Time",
        "America/Anchorage",
        listOf("Anchorage, AK", "Fairbanks, AK", "Juneau, AK"),
        "AKT",
    ),
    zone(
        "HST", null, "Hawaii Standard Time", null,
        "Pacific/Honolulu",
        listOf("Honolulu, HI", "Hilo, HI", "Kailua, HI"),
    ),
    zone(
        "BRT", null, "Brasília Time", null,
        "America/Sao_Paulo",
        listOf("São Paulo", "Rio de Janeiro", "Brasília", "Salvador", "Belo Horizonte"),
    ),
    zone(
        "ART", null, "Argentina Time", null,
        "America/Argentina/Buenos_Aires",
        listOf("Buenos Aires", "Córdoba", "Rosario", "Mendoza", "La Plata"),
    ),

    // Asia
    zone(
        "GST", null, "Gulf Standard Time", null,
        "Asia/Dubai",
        listOf("Dubai", "Abu Dhabi", "Muscat"),
    ),
    zone(
        "PKT", null, "Pakistan Standard Time", null,
        "Asia/Karachi",
        listOf("Karachi", "Lahore", "Islamabad", "Faisalabad"),
    ),
    zone(
        "IST", null, "India Standard Time", null,
        "Asia/Kolkata",
        listOf("Mumbai", "Delhi", "Bengaluru", "Hyderabad", "Chennai", "Kolkata"),
    ),
    zone(
        "ICT", null, "Indochina Time", null,
        "Asia/Bangkok",
        listOf("Bangkok", "Hanoi", "Ho Chi Minh City", "Phnom Penh", "Vientiane"),
    ),
    zone(
        "CST", null, "China Standard Time", null,
        "Asia/Shanghai",
        listOf("Beijing", "Shanghai", "Shenzhen", "Guangzhou", "Chengdu", "Chongqing", "Wuhan", "Macau"),
    ),
    zone(
        "HKT", null, "Hong Kong Time", null,
        "Asia/Hong_Kong",
        listOf("Hong Kong"),
    ),
    zone(
        "SGT", null, "Singapore Standard Time", null,
        "Asia/Singapore",
        listOf("Singapore", "Kuala Lumpur", "Johor Bahru", "Penang"),
    ),
    zone(
        "JST", null, "Japan Standard Time", null,
        "Asia/Tokyo",
        listOf("Tokyo", "Osaka", "Yokohama", "Nagoya", "Sapporo", "Fukuoka"),
    ),
    zone(
        "KST", null, "Korea Standard Time", null,
        "Asia/Seoul",
        listOf("Seoul", "Busan", "Incheon", "Daegu"),
    ),

    // Oceania
    zone(
        "AWST", null, "Australian Western Standard Time", null,
        "Australia/Perth",
        listOf("Perth", "Fremantle", "Mandurah", "Bunbury"),
    ),
    zone(
        "ACST", "ACDT", "Australian Central Standard Time", "Australian Central Daylight Time",
        "Australia/Adelaide",
        listOf("Adelaide", "Mount Gambier", "Port Lincoln", "Port Augusta", "Broken Hill"),
    ),
    zone(
        "AEST", "AEDT", "Australian Eastern Standard Time", "Australian Eastern Daylight Time",
        "Australia/Sydney",
        listOf("Sydney", "Melbourne", "Canberra", "Hobart", "Newcastle", "Wollongong"),
    ),
    zone(
        "NZST", "NZDT", "New Zealand Standard Time", "New Zealand Daylight Time",
        "Pacific/Auckland",
        listOf("Auckland", "Wellington", "Christchurch", "Hamilton", "Dunedin"),
    ),
)

/** What a fresh install shows, in this order (the three zones from the mockup). */
private val DefaultZoneIds = listOf("Europe/Berlin", "Australia/Adelaide", "America/Los_Angeles")

/** The zones the user has added, in their order. Saved on the phone. */
object ZoneStore {
    val zones = mutableStateListOf<ZoneDef>()

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences("timekeeper", Context.MODE_PRIVATE)
        prefs = p
        // null = never saved (use the defaults). An empty string means the user removed everything.
        val saved = p.getString("zones", null)
        val ids = if (saved == null) DefaultZoneIds else saved.split(",").filter { it.isNotBlank() }
        zones.clear()
        ids.mapNotNull { id -> ZoneCatalog.firstOrNull { it.zoneId.id == id } }
            .distinct()
            .forEach { zones.add(it) }
    }

    /** Replaces the whole list at once (the editor's Done button). */
    fun replaceAll(list: List<ZoneDef>) {
        zones.clear()
        zones.addAll(list.distinctBy { it.zoneId })
        save()
    }

    fun add(def: ZoneDef) {
        if (zones.any { it.zoneId == def.zoneId }) return
        zones.add(def)
        save()
    }

    fun remove(def: ZoneDef) {
        zones.remove(def)
        save()
    }

    /** [delta] = -1 moves a zone up, +1 moves it down. False if it can't move that way. */
    fun move(def: ZoneDef, delta: Int): Boolean {
        val from = zones.indexOf(def)
        val to = from + delta
        if (from < 0 || to !in zones.indices) return false
        zones.removeAt(from)
        zones.add(to, def)
        save()
        return true
    }

    private fun save() {
        prefs?.edit()?.putString("zones", zones.joinToString(",") { it.zoneId.id })?.apply()
    }
}
