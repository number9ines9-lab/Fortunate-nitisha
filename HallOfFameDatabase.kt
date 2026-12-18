package com.halloffame.player.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [PlaylistEntity::class, PlaylistTrackEntity::class],
    version = 1,
    exportSchema = false
)
abstract class HallOfFameDatabase : RoomDatabase() {
    abstract fun playlistDao(): PlaylistDao
}
