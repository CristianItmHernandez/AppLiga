package com.hograna.liga.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "catalog_clubs",
    indices = [
        Index(value = ["name", "leagueOrigin"], unique = true),
        Index(value = ["leagueOrigin"]),
        Index(value = ["continent"])
    ]
)
data class CatalogClubEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    /** UCL | UEL | LIBERTADORES | COLOMBIA | MEXICO | ASIA | AFRICA */
    val leagueOrigin: String,
    /** EUROPE | AMERICA | ASIA | AFRICA */
    val continent: String,
    val crestUrl: String
)
