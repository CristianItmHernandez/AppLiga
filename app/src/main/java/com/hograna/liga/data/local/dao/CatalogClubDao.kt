package com.hograna.liga.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.hograna.liga.data.local.entity.CatalogClubEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CatalogClubDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(clubs: List<CatalogClubEntity>)

    @Query("SELECT COUNT(*) FROM catalog_clubs")
    suspend fun count(): Int

    @Query(
        """SELECT * FROM catalog_clubs
           WHERE (:league IS NULL OR leagueOrigin = :league)
             AND (:continent IS NULL OR continent = :continent)
             AND (:query = '' OR name LIKE '%' || :query || '%')
           ORDER BY name ASC
           LIMIT :limit OFFSET :offset"""
    )
    fun observeCatalog(
        league: String?,
        continent: String?,
        query: String,
        limit: Int = 200,
        offset: Int = 0
    ): Flow<List<CatalogClubEntity>>

    @Query("SELECT * FROM catalog_clubs ORDER BY name ASC")
    suspend fun getAllSuspend(): List<CatalogClubEntity>
}
