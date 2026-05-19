package com.yatrimitra.app.data.model

data class UserProfile(
    val uid: String = "",
    val name: String = "Yatri user",
    val phone: String = "",
    val email: String = "",
    val preferredRouteId: String = "blr_a1",
    val preferredStopId: String = "blr_majestic",
    val followedRouteIds: List<String> = listOf("blr_a1", "blr_b2", "blr_tech"),
    val mutedNotifications: Boolean = false,
    val darkMode: Boolean = false,
    val fcmToken: String = ""
)

data class StopInfo(
    val id: String = "",
    val name: String = "",
    val kilometer: Double = 0.0,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val status: String = "OPEN"
)
data class RouteInfo(
    val id: String = "",
    val name: String = "",
    val stops: List<StopInfo> = emptyList(),
    val color: Long = 0xFF0F6B4F,
    val cityId: String = "bengaluru",
    val cityName: String = "Bengaluru"
)

data class CityInfo(
    val id: String = "",
    val name: String = "",
    val centerLatitude: Double = 0.0,
    val centerLongitude: Double = 0.0
)
data class VehicleStatus(
    val vehicleId: String = "",
    val label: String = "",
    val routeId: String = "",
    val status: String = "ON_ROUTE",
    val currentStopId: String = "",
    val kilometer: Double = 0.0,
    val speedKmph: Double = 22.0,
    val updatedBy: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val delayMinutes: Int = 0,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0
)
data class AvailabilityReport(
    val id: String = "",
    val routeId: String = "",
    val vehicleId: String = "",
    val type: String = "AVAILABLE",
    val message: String = "",
    val reporterName: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
data class AppNotification(val id: String = "", val title: String = "", val body: String = "", val timestamp: Long = System.currentTimeMillis(), val read: Boolean = false)
data class AiSuggestion(val recommendation: String = "", val tips: List<String> = emptyList(), val generatedAt: Long = System.currentTimeMillis())
data class StopStatus(val stopId: String = "", val crowdLevel: String = "NORMAL", val note: String = "", val timestamp: Long = System.currentTimeMillis())
data class PumpTimerResult(val crop: String, val fieldSizeAcres: Double, val intensity: String, val totalMinutes: Int) {
    val hours: Int = totalMinutes / 60
    val minutes: Int = totalMinutes % 60
}

val sampleCities = listOf(
    CityInfo("bengaluru", "Bengaluru", 12.9716, 77.5946),
    CityInfo("mysuru", "Mysuru", 12.2958, 76.6394),
    CityInfo("chennai", "Chennai", 13.0827, 80.2707),
    CityInfo("hyderabad", "Hyderabad", 17.3850, 78.4867),
    CityInfo("pune", "Pune", 18.5204, 73.8567)
)

val sampleRoutes = listOf(
    cityRoute("blr_a1", "Route A1 - Majestic Tech Loop", "bengaluru", "Bengaluru", 0xFF0F6B4F, listOf(
        StopInfo("blr_majestic", "Majestic Bus Stand", 0.0, 12.9767, 77.5713),
        StopInfo("blr_kr_market", "KR Market", 2.2, 12.9609, 77.5761),
        StopInfo("blr_lalbagh", "Lalbagh Gate", 4.0, 12.9507, 77.5848),
        StopInfo("blr_jayanagar", "Jayanagar 4th Block", 6.4, 12.9250, 77.5938),
        StopInfo("blr_btm", "BTM Layout", 9.1, 12.9166, 77.6101),
        StopInfo("blr_silk", "Silk Board", 11.0, 12.9177, 77.6238),
        StopInfo("blr_ecity", "Electronic City", 20.8, 12.8452, 77.6602),
        StopInfo("blr_koramangala", "Koramangala", 28.0, 12.9352, 77.6245),
        StopInfo("blr_mg", "MG Road", 33.2, 12.9758, 77.6066)
    )),
    cityRoute("blr_b2", "Route B2 - East Connector", "bengaluru", "Bengaluru", 0xFF1177D7, listOf(
        StopInfo("blr_mg_b", "MG Road", 0.0, 12.9758, 77.6066),
        StopInfo("blr_indiranagar", "Indiranagar", 4.2, 12.9784, 77.6408),
        StopInfo("blr_baiyappanahalli", "Baiyappanahalli", 6.1, 12.9907, 77.6529),
        StopInfo("blr_kr_puram", "KR Puram", 10.2, 13.0075, 77.6950),
        StopInfo("blr_marathahalli", "Marathahalli", 15.0, 12.9569, 77.7011),
        StopInfo("blr_whitefield", "Whitefield", 22.6, 12.9698, 77.7500)
    )),
    cityRoute("blr_tech", "Route TechPark Express", "bengaluru", "Bengaluru", 0xFFF4B000, listOf(
        StopInfo("blr_yelahanka", "Yelahanka", 0.0, 13.1007, 77.5963),
        StopInfo("blr_hebbal", "Hebbal", 8.2, 13.0358, 77.5970),
        StopInfo("blr_manyata", "Manyata Tech Park", 11.0, 13.0420, 77.6200),
        StopInfo("blr_nagawara", "Nagawara", 13.3, 13.0436, 77.6245),
        StopInfo("blr_hennur", "Hennur Cross", 16.0, 13.0255, 77.6387),
        StopInfo("blr_indiranagar_tech", "Indiranagar", 22.0, 12.9784, 77.6408)
    )),
    cityRoute("mys_a1", "Route A1 - Palace Circle Loop", "mysuru", "Mysuru", 0xFF0F6B4F, listOf(
        StopInfo("mys_bus", "Mysuru Bus Stand", 0.0, 12.3101, 76.6574),
        StopInfo("mys_palace", "Mysore Palace", 2.0, 12.3052, 76.6552),
        StopInfo("mys_devaraja", "Devaraja Market", 3.3, 12.3120, 76.6543),
        StopInfo("mys_railway", "Mysuru Railway Station", 5.1, 12.3162, 76.6451),
        StopInfo("mys_university", "Mysore University", 7.6, 12.3051, 76.6387),
        StopInfo("mys_kuvempunagar", "Kuvempunagar", 10.4, 12.2847, 76.6247)
    )),
    cityRoute("mys_b2", "Route B2 - Chamundi Link", "mysuru", "Mysuru", 0xFF1177D7, listOf(
        StopInfo("mys_palace_b", "Mysore Palace", 0.0, 12.3052, 76.6552),
        StopInfo("mys_zoo", "Mysuru Zoo", 1.8, 12.3022, 76.6645),
        StopInfo("mys_lalitha", "Lalitha Mahal", 5.2, 12.2985, 76.6924),
        StopInfo("mys_chamundi", "Chamundi Hill Road", 9.4, 12.2725, 76.6704),
        StopInfo("mys_nazarbad", "Nazarbad", 13.0, 12.3081, 76.6682)
    )),
    cityRoute("chn_a1", "Route A1 - Central OMR", "chennai", "Chennai", 0xFF0F6B4F, listOf(
        StopInfo("chn_central", "Central Station", 0.0, 13.0827, 80.2755),
        StopInfo("chn_egmore", "Egmore", 2.4, 13.0732, 80.2609),
        StopInfo("chn_tnagar", "T Nagar", 8.2, 13.0418, 80.2341),
        StopInfo("chn_guindy", "Guindy", 13.0, 13.0067, 80.2206),
        StopInfo("chn_velachery", "Velachery", 18.2, 12.9756, 80.2207),
        StopInfo("chn_omr", "OMR Junction", 23.0, 12.9121, 80.2279)
    )),
    cityRoute("chn_b2", "Route B2 - Anna Nagar Loop", "chennai", "Chennai", 0xFF1177D7, listOf(
        StopInfo("chn_anna", "Anna Nagar", 0.0, 13.0878, 80.2107),
        StopInfo("chn_koyambedu", "Koyambedu", 3.0, 13.0694, 80.1948),
        StopInfo("chn_vadapalani", "Vadapalani", 6.0, 13.0524, 80.2121),
        StopInfo("chn_tnagar_b", "T Nagar", 9.5, 13.0418, 80.2341),
        StopInfo("chn_mylapore", "Mylapore", 14.0, 13.0339, 80.2697),
        StopInfo("chn_marina", "Marina Beach", 17.5, 13.0500, 80.2824)
    )),
    cityRoute("hyd_a1", "Route A1 - IT Corridor", "hyderabad", "Hyderabad", 0xFF0F6B4F, listOf(
        StopInfo("hyd_secunderabad", "Secunderabad", 0.0, 17.4399, 78.4983),
        StopInfo("hyd_ameerpet", "Ameerpet", 8.4, 17.4375, 78.4483),
        StopInfo("hyd_jubilee", "Jubilee Hills", 13.8, 17.4326, 78.4071),
        StopInfo("hyd_hitech", "HiTech City", 19.2, 17.4483, 78.3915),
        StopInfo("hyd_gachibowli", "Gachibowli", 24.0, 17.4401, 78.3489)
    )),
    cityRoute("hyd_b2", "Route B2 - Old City Link", "hyderabad", "Hyderabad", 0xFF1177D7, listOf(
        StopInfo("hyd_charminar", "Charminar", 0.0, 17.3616, 78.4747),
        StopInfo("hyd_afzalgunj", "Afzalgunj", 2.8, 17.3713, 78.4746),
        StopInfo("hyd_abids", "Abids", 5.3, 17.3897, 78.4767),
        StopInfo("hyd_lakdikapul", "Lakdikapul", 8.4, 17.4030, 78.4650),
        StopInfo("hyd_ameerpet_b", "Ameerpet", 13.1, 17.4375, 78.4483)
    )),
    cityRoute("pune_a1", "Route A1 - City Express", "pune", "Pune", 0xFF0F6B4F, listOf(
        StopInfo("pun_station", "Pune Station", 0.0, 18.5286, 73.8744),
        StopInfo("pun_swargate", "Swargate", 4.0, 18.5018, 73.8636),
        StopInfo("pun_deccan", "Deccan Gymkhana", 7.0, 18.5167, 73.8414),
        StopInfo("pun_kothrud", "Kothrud", 11.0, 18.5074, 73.8077),
        StopInfo("pun_warje", "Warje", 15.2, 18.4858, 73.7970)
    )),
    cityRoute("pune_b2", "Route B2 - Hinjewadi TechPark", "pune", "Pune", 0xFF1177D7, listOf(
        StopInfo("pun_shivajinagar", "Shivajinagar", 0.0, 18.5308, 73.8475),
        StopInfo("pun_aundh", "Aundh", 6.2, 18.5590, 73.8078),
        StopInfo("pun_baner", "Baner", 9.4, 18.5596, 73.7799),
        StopInfo("pun_wakad", "Wakad", 14.8, 18.5970, 73.7640),
        StopInfo("pun_hinjewadi", "Hinjewadi Phase 1", 19.0, 18.5913, 73.7389)
    ))
)

private fun cityRoute(id: String, name: String, cityId: String, cityName: String, color: Long, stops: List<StopInfo>) =
    RouteInfo(id, name, stops, color, cityId, cityName)
