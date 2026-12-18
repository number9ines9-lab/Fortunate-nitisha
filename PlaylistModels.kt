package com.halloffame.player.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlist_tracks", primaryKeys = ["playlistId", "mediaUri"])
data class PlaylistTrackEntity(
    val playlistId: Long,
    val mediaUri: String,
    val title: String,
    val position: Int
)
