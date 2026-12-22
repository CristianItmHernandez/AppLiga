package com.hograna.liga.data.catalog

import com.hograna.liga.data.local.entity.CatalogClubEntity
import kotlinx.serialization.Serializable

@Serializable
data class CatalogTeam(
    val name: String,
    val leagueOrigin: String,
    /** Public URL loaded by Coil, or a drawable resource name prefixed with "drawable://" */
    val crestUrl: String,
    val continent: String = continentForLeague(leagueOrigin)
) {
    fun toEntity(): CatalogClubEntity = CatalogClubEntity(
        name = name,
        leagueOrigin = leagueOrigin,
        continent = continent,
        crestUrl = crestUrl
    )
}

fun CatalogClubEntity.toCatalogTeam(): CatalogTeam = CatalogTeam(
    name = name,
    leagueOrigin = leagueOrigin,
    crestUrl = crestUrl,
    continent = continent
)

fun continentForLeague(leagueOrigin: String): String = when (leagueOrigin) {
    "UCL", "UEL", "EUROPE" -> "EUROPE"
    "LIBERTADORES", "COLOMBIA", "MEXICO", "AMERICA" -> "AMERICA"
    "ASIA" -> "ASIA"
    "AFRICA" -> "AFRICA"
    else -> "CUSTOM"
}

object PredefinedTeamsCatalog {

    private const val SHIELD_BASE = "https://media.api-sports.io/football/teams"

    val UCL: List<CatalogTeam> = listOf(
        CatalogTeam("Real Madrid", "UCL", "$SHIELD_BASE/541.png"),
        CatalogTeam("FC Barcelona", "UCL", "$SHIELD_BASE/529.png"),
        CatalogTeam("Manchester City", "UCL", "$SHIELD_BASE/50.png"),
        CatalogTeam("Bayern München", "UCL", "$SHIELD_BASE/157.png"),
        CatalogTeam("Paris Saint-Germain", "UCL", "$SHIELD_BASE/85.png"),
        CatalogTeam("Liverpool", "UCL", "$SHIELD_BASE/40.png"),
        CatalogTeam("Juventus", "UCL", "$SHIELD_BASE/496.png"),
        CatalogTeam("Chelsea", "UCL", "$SHIELD_BASE/49.png"),
        CatalogTeam("Inter Milan", "UCL", "$SHIELD_BASE/505.png"),
        CatalogTeam("Borussia Dortmund", "UCL", "$SHIELD_BASE/165.png"),
        CatalogTeam("FC Porto", "UCL", "$SHIELD_BASE/212.png"),
        CatalogTeam("Ajax", "UCL", "$SHIELD_BASE/194.png"),
        CatalogTeam("Benfica", "UCL", "$SHIELD_BASE/211.png"),
        CatalogTeam("Atlético de Madrid", "UCL", "$SHIELD_BASE/530.png"),
        CatalogTeam("Arsenal", "UCL", "$SHIELD_BASE/42.png"),
        CatalogTeam("AC Milan", "UCL", "$SHIELD_BASE/489.png"),
        CatalogTeam("Manchester United", "UCL", "$SHIELD_BASE/33.png"),
        CatalogTeam("Tottenham Hotspur", "UCL", "$SHIELD_BASE/47.png"),
        CatalogTeam("RB Leipzig", "UCL", "$SHIELD_BASE/173.png"),
        CatalogTeam("Napoli", "UCL", "$SHIELD_BASE/492.png"),
        CatalogTeam("Sevilla FC", "UCL", "$SHIELD_BASE/536.png"),
        CatalogTeam("Sporting CP", "UCL", "$SHIELD_BASE/228.png"),
        CatalogTeam("Celtic", "UCL", "$SHIELD_BASE/264.png"),
        CatalogTeam("Rangers", "UCL", "$SHIELD_BASE/257.png"),
        CatalogTeam("Aston Villa", "UCL", "$SHIELD_BASE/66.png"),
        CatalogTeam("AS Monaco", "UCL", "$SHIELD_BASE/91.png"),
        CatalogTeam("Club Brugge", "UCL", "$SHIELD_BASE/569.png"),
        CatalogTeam("Galatasaray", "UCL", "$SHIELD_BASE/645.png")
    )

    val UEL: List<CatalogTeam> = listOf(
        CatalogTeam("Bayer Leverkusen", "UEL", "$SHIELD_BASE/168.png"),
        CatalogTeam("AS Roma", "UEL", "$SHIELD_BASE/497.png"),
        CatalogTeam("Villarreal CF", "UEL", "$SHIELD_BASE/533.png"),
        CatalogTeam("Feyenoord", "UEL", "$SHIELD_BASE/197.png"),
        CatalogTeam("West Ham United", "UEL", "$SHIELD_BASE/48.png"),
        CatalogTeam("Eintracht Frankfurt", "UEL", "$SHIELD_BASE/169.png"),
        CatalogTeam("Atalanta", "UEL", "$SHIELD_BASE/499.png"),
        CatalogTeam("Lazio", "UEL", "$SHIELD_BASE/487.png"),
        CatalogTeam("Real Betis", "UEL", "$SHIELD_BASE/543.png"),
        CatalogTeam("Olympique de Marseille", "UEL", "$SHIELD_BASE/81.png"),
        CatalogTeam("Olympique Lyonnais", "UEL", "$SHIELD_BASE/80.png"),
        CatalogTeam("PSV Eindhoven", "UEL", "$SHIELD_BASE/196.png"),
        CatalogTeam("Athletic Club", "UEL", "$SHIELD_BASE/531.png"),
        CatalogTeam("Real Sociedad", "UEL", "$SHIELD_BASE/548.png"),
        CatalogTeam("Fenerbahçe", "UEL", "$SHIELD_BASE/611.png"),
        CatalogTeam("Fiorentina", "UEL", "$SHIELD_BASE/502.png")
    )

    val LIBERTADORES: List<CatalogTeam> = listOf(
        CatalogTeam("River Plate", "LIBERTADORES", "$SHIELD_BASE/1098.png"),
        CatalogTeam("Boca Juniors", "LIBERTADORES", "$SHIELD_BASE/1101.png"),
        CatalogTeam("Flamengo", "LIBERTADORES", "$SHIELD_BASE/127.png"),
        CatalogTeam("Palmeiras", "LIBERTADORES", "$SHIELD_BASE/121.png"),
        CatalogTeam("Nacional (Uruguay)", "LIBERTADORES", "$SHIELD_BASE/1112.png"),
        CatalogTeam("Peñarol", "LIBERTADORES", "$SHIELD_BASE/1113.png"),
        CatalogTeam("Olimpia", "LIBERTADORES", "$SHIELD_BASE/1118.png"),
        CatalogTeam("LDU Quito", "LIBERTADORES", "$SHIELD_BASE/1122.png"),
        CatalogTeam("Colo-Colo", "LIBERTADORES", "$SHIELD_BASE/1134.png"),
        CatalogTeam("Universidad de Chile", "LIBERTADORES", "$SHIELD_BASE/1135.png"),
        CatalogTeam("Independiente", "LIBERTADORES", "$SHIELD_BASE/1103.png"),
        CatalogTeam("San Lorenzo", "LIBERTADORES", "$SHIELD_BASE/1104.png"),
        CatalogTeam("Fluminense", "LIBERTADORES", "$SHIELD_BASE/119.png"),
        CatalogTeam("Santos", "LIBERTADORES", "$SHIELD_BASE/131.png"),
        CatalogTeam("Athletico Paranaense", "LIBERTADORES", "$SHIELD_BASE/118.png"),
        CatalogTeam("Deportivo Táchira", "LIBERTADORES", "$SHIELD_BASE/1133.png"),
        CatalogTeam("Botafogo", "LIBERTADORES", "$SHIELD_BASE/120.png"),
        CatalogTeam("São Paulo", "LIBERTADORES", "$SHIELD_BASE/126.png"),
        CatalogTeam("Racing Club", "LIBERTADORES", "$SHIELD_BASE/1105.png"),
        CatalogTeam("Estudiantes de La Plata", "LIBERTADORES", "$SHIELD_BASE/1100.png")
    )

    val COLOMBIA: List<CatalogTeam> = listOf(
        CatalogTeam("Atlético Nacional", "COLOMBIA", "$SHIELD_BASE/1137.png"),
        CatalogTeam("Millonarios", "COLOMBIA", "$SHIELD_BASE/1138.png"),
        CatalogTeam("Junior", "COLOMBIA", "$SHIELD_BASE/1148.png"),
        CatalogTeam("América de Cali", "COLOMBIA", "$SHIELD_BASE/1150.png"),
        CatalogTeam("Independiente Medellín", "COLOMBIA", "$SHIELD_BASE/1140.png"),
        CatalogTeam("Deportivo Cali", "COLOMBIA", "$SHIELD_BASE/1139.png"),
        CatalogTeam("Independiente Santa Fe", "COLOMBIA", "$SHIELD_BASE/1141.png"),
        CatalogTeam("Deportes Tolima", "COLOMBIA", "$SHIELD_BASE/1142.png"),
        CatalogTeam("Once Caldas", "COLOMBIA", "$SHIELD_BASE/1143.png"),
        CatalogTeam("Atlético Bucaramanga", "COLOMBIA", "$SHIELD_BASE/1144.png"),
        CatalogTeam("Deportivo Pereira", "COLOMBIA", "$SHIELD_BASE/1145.png"),
        CatalogTeam("Águilas Doradas", "COLOMBIA", "$SHIELD_BASE/1146.png")
    )

    val MEXICO: List<CatalogTeam> = listOf(
        CatalogTeam("Club América", "MEXICO", "$SHIELD_BASE/2282.png"),
        CatalogTeam("Chivas", "MEXICO", "$SHIELD_BASE/2281.png"),
        CatalogTeam("Tigres UANL", "MEXICO", "$SHIELD_BASE/2283.png"),
        CatalogTeam("Monterrey", "MEXICO", "$SHIELD_BASE/2285.png"),
        CatalogTeam("Cruz Azul", "MEXICO", "$SHIELD_BASE/2284.png"),
        CatalogTeam("Pumas UNAM", "MEXICO", "$SHIELD_BASE/2286.png"),
        CatalogTeam("Toluca", "MEXICO", "$SHIELD_BASE/2287.png"),
        CatalogTeam("Pachuca", "MEXICO", "$SHIELD_BASE/2288.png"),
        CatalogTeam("Club León", "MEXICO", "$SHIELD_BASE/2289.png"),
        CatalogTeam("Santos Laguna", "MEXICO", "$SHIELD_BASE/2290.png"),
        CatalogTeam("Atlas", "MEXICO", "$SHIELD_BASE/2291.png"),
        CatalogTeam("Club Tijuana", "MEXICO", "$SHIELD_BASE/2292.png")
    )

    val ASIA: List<CatalogTeam> = listOf(
        CatalogTeam("Al Hilal", "ASIA", "$SHIELD_BASE/2932.png"),
        CatalogTeam("Al Nassr", "ASIA", "$SHIELD_BASE/2930.png"),
        CatalogTeam("Al Ittihad", "ASIA", "$SHIELD_BASE/2938.png"),
        CatalogTeam("Al Ahli Saudi", "ASIA", "$SHIELD_BASE/2929.png"),
        CatalogTeam("Urawa Red Diamonds", "ASIA", "$SHIELD_BASE/2962.png"),
        CatalogTeam("Kashima Antlers", "ASIA", "$SHIELD_BASE/2928.png"),
        CatalogTeam("Yokohama F. Marinos", "ASIA", "$SHIELD_BASE/2964.png"),
        CatalogTeam("Jeonbuk Hyundai Motors", "ASIA", "$SHIELD_BASE/2762.png"),
        CatalogTeam("Ulsan HD", "ASIA", "$SHIELD_BASE/2767.png"),
        CatalogTeam("Al Ain", "ASIA", "$SHIELD_BASE/2863.png")
    )

    val AFRICA: List<CatalogTeam> = listOf(
        CatalogTeam("Al Ahly", "AFRICA", "$SHIELD_BASE/1077.png"),
        CatalogTeam("Zamalek", "AFRICA", "$SHIELD_BASE/1078.png"),
        CatalogTeam("Mamelodi Sundowns", "AFRICA", "$SHIELD_BASE/1102.png"),
        CatalogTeam("Wydad AC", "AFRICA", "$SHIELD_BASE/1073.png"),
        CatalogTeam("Raja CA", "AFRICA", "$SHIELD_BASE/1074.png"),
        CatalogTeam("Espérance de Tunis", "AFRICA", "$SHIELD_BASE/988.png"),
        CatalogTeam("TP Mazembe", "AFRICA", "$SHIELD_BASE/1080.png"),
        CatalogTeam("Orlando Pirates", "AFRICA", "$SHIELD_BASE/1106.png"),
        CatalogTeam("Kaizer Chiefs", "AFRICA", "$SHIELD_BASE/1107.png"),
        CatalogTeam("Pyramids FC", "AFRICA", "$SHIELD_BASE/1040.png")
    )

    val AMERICA: List<CatalogTeam> = LIBERTADORES + COLOMBIA + MEXICO
    val EUROPE: List<CatalogTeam> = UCL + UEL
    val ALL: List<CatalogTeam> = EUROPE + AMERICA + ASIA + AFRICA
}
