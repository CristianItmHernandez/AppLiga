package com.hograna.liga.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.hograna.liga.data.local.dao.BackupDao
import com.hograna.liga.data.local.dao.CatalogClubDao
import com.hograna.liga.data.local.dao.KnockoutTieDao
import com.hograna.liga.data.local.dao.MatchDao
import com.hograna.liga.data.local.dao.StandingsDao
import com.hograna.liga.data.local.dao.StatsDao
import com.hograna.liga.data.local.dao.TeamDao
import com.hograna.liga.data.local.dao.VideoHistoryDao
import com.hograna.liga.data.local.entity.CatalogClubEntity
import com.hograna.liga.data.local.entity.KnockoutTieEntity
import com.hograna.liga.data.local.entity.MatchEntity
import com.hograna.liga.data.local.entity.MatchPlayerEventEntity
import com.hograna.liga.data.local.entity.TeamEntity
import com.hograna.liga.data.local.entity.VideoHighlightEntity

@Database(
    entities = [
        CatalogClubEntity::class,
        TeamEntity::class,
        MatchEntity::class,
        MatchPlayerEventEntity::class,
        KnockoutTieEntity::class,
        VideoHighlightEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun catalogClubDao(): CatalogClubDao
    abstract fun teamDao(): TeamDao
    abstract fun matchDao(): MatchDao
    abstract fun standingsDao(): StandingsDao
    abstract fun statsDao(): StatsDao
    abstract fun knockoutTieDao(): KnockoutTieDao
    abstract fun videoHistoryDao(): VideoHistoryDao
    abstract fun backupDao(): BackupDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE video_highlights RENAME TO video_highlights_legacy")
                db.execSQL(
                    """CREATE TABLE video_highlights (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        matchId INTEGER,
                        scoringTeamId INTEGER,
                        scorerName TEXT NOT NULL DEFAULT '',
                        homeTeamName TEXT NOT NULL,
                        awayTeamName TEXT NOT NULL,
                        scoreSummary TEXT NOT NULL,
                        scorersList TEXT NOT NULL,
                        videoSourceType TEXT NOT NULL,
                        videoUrlOrUri TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        FOREIGN KEY(matchId) REFERENCES matches(id) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(scoringTeamId) REFERENCES teams(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )""".trimIndent()
                )
                db.execSQL(
                    """INSERT INTO video_highlights (
                        id, matchId, scoringTeamId, scorerName, homeTeamName, awayTeamName,
                        scoreSummary, scorersList, videoSourceType, videoUrlOrUri, createdAt
                    )
                    SELECT id, NULL, NULL, '', homeTeamName, awayTeamName, scoreSummary,
                        scorersList, videoSourceType, videoUrlOrUri, createdAt
                    FROM video_highlights_legacy""".trimIndent()
                )
                db.execSQL("DROP TABLE video_highlights_legacy")
                db.execSQL(
                    "CREATE INDEX index_video_highlights_matchId ON video_highlights(matchId)"
                )
                db.execSQL(
                    "CREATE INDEX index_video_highlights_scoringTeamId ON video_highlights(scoringTeamId)"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE matches ADD COLUMN creationMode TEXT NOT NULL DEFAULT 'AUTO'"
                )
                db.execSQL("ALTER TABLE matches ADD COLUMN homeGoalkeeperName TEXT")
                db.execSQL(
                    "ALTER TABLE matches ADD COLUMN homeGoalkeeperSaves INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL("ALTER TABLE matches ADD COLUMN awayGoalkeeperName TEXT")
                db.execSQL(
                    "ALTER TABLE matches ADD COLUMN awayGoalkeeperSaves INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL("ALTER TABLE matches ADD COLUMN customPosterBgUri TEXT")

                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS catalog_clubs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        leagueOrigin TEXT NOT NULL,
                        continent TEXT NOT NULL,
                        crestUrl TEXT NOT NULL
                    )""".trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_catalog_clubs_name_leagueOrigin ON catalog_clubs(name, leagueOrigin)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_catalog_clubs_leagueOrigin ON catalog_clubs(leagueOrigin)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_catalog_clubs_continent ON catalog_clubs(continent)"
                )
            }
        }
    }
}
