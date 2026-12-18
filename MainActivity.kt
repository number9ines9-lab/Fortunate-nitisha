package com.halloffame.player

import android.Manifest
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import com.halloffame.player.playback.PlaybackService

class MainActivity : AppCompatActivity() {
    private lateinit var controllerFuture: com.google.common.util.concurrent.ListenableFuture<MediaController>
    private var controller: MediaController? = null
    private lateinit var status: TextView
    private lateinit var trackList: LinearLayout
    private val tracks = mutableListOf<MediaItem>()

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) loadLibrary() else status.text = "Audio permission is needed to scan your music."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        connectController()
        requestAudioPermissionIfNeeded()
    }

    private fun buildScreen() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(0xFF101014.toInt())
        }
        val title = TextView(this).apply {
            text = "HALL OF FAME"
            textSize = 25f
            setTextColor(0xFFD9B76C.toInt())
        }
        status = TextView(this).apply {
            text = "Your music. Your sound."
            textSize = 14f
            setTextColor(0xFFEAE6DE.toInt())
            setPadding(0, 12, 0, 18)
        }
        val scan = Button(this).apply {
            text = "SCAN MUSIC"
            setOnClickListener { loadLibrary() }
        }
        val play = Button(this).apply {
            text = "PLAY"
            setOnClickListener { controller?.play() }
        }
        val pause = Button(this).apply {
            text = "PAUSE"
            setOnClickListener { controller?.pause() }
        }
        val next = Button(this).apply {
            text = "NEXT"
            setOnClickListener { controller?.seekToNextMediaItem() }
        }
        trackList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        page.addView(title)
        page.addView(status)
        page.addView(scan)
        page.addView(play)
        page.addView(pause)
        page.addView(next)
        page.addView(trackList)
        setContentView(page)
    }

    private fun connectController() {
        val token = SessionToken(this, ComponentName(this, PlaybackService::class.java))
        controllerFuture = MediaController.Builder(this, token).buildAsync()
        controllerFuture.addListener({
            controller = controllerFuture.get()
            if (tracks.isNotEmpty()) controller?.setMediaItems(tracks)
        }, MoreExecutors.directExecutor())
    }

    private fun requestAudioPermissionIfNeeded() {
        val permission = if (Build.VERSION.SDK_INT >= 33) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            loadLibrary()
        } else {
            permissionLauncher.launch(permission)
        }
    }

    private fun loadLibrary() {
        val permission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO
            else Manifest.permission.READ_EXTERNAL_STORAGE
        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(permission)
            return
        }
        tracks.clear()
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        contentResolver.query(collection, projection, selection, null, "${MediaStore.Audio.Media.TITLE} ASC")?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            trackList.removeAllViews()
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val title = cursor.getString(titleCol) ?: "Unknown title"
                val artist = cursor.getString(artistCol) ?: "Unknown artist"
                val uri = android.content.ContentUris.withAppendedId(collection, id)
                tracks.add(MediaItem.fromUri(uri))
                val row = TextView(this).apply {
                    text = "$title\n$artist"
                    textSize = 15f
                    setTextColor(0xFFEAE6DE.toInt())
                    setPadding(0, 14, 0, 14)
                    setOnClickListener {
                        val index = tracks.indexOfFirst { it.localConfiguration?.uri == uri }
                        controller?.setMediaItems(tracks, index.coerceAtLeast(0), 0L)
                        controller?.prepare()
                        controller?.play()
                        status.text = "Playing: $title"
                    }
                }
                trackList.addView(row)
            }
        }
        controller?.setMediaItems(tracks)
        status.text = "${tracks.size} tracks found. Tap a track to play."
    }

    override fun onStart() {
        super.onStart()
        if (!::status.isInitialized) return
    }

    override fun onDestroy() {
        MediaController.releaseFuture(controllerFuture)
        controller = null
        super.onDestroy()
    }
}
