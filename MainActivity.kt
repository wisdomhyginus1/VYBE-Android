package com.vybe.player

import android.Manifest
import android.content.ComponentName
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture

data class Song(val title: String, val artist: String, val uri: Uri)

class MainActivity : ComponentActivity() {
    private val gold = Color.rgb(220, 190, 133)
    private val bg = Color.rgb(10, 11, 14)
    private val panel = Color.rgb(25, 25, 31)
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private val songs = mutableListOf<Song>()
    private lateinit var list: LinearLayout
    private lateinit var now: TextView
    private lateinit var play: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        connectPlayer()
        requestAudioPermission()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(22, 30, 22, 18)
        }
        val brand = TextView(this).apply {
            text = "V Y B E"
            textSize = 29f
            letterSpacing = .22f
            setTextColor(gold)
            gravity = Gravity.CENTER
        }
        root.addView(brand, LinearLayout.LayoutParams(-1, 64))
        val tagline = TextView(this).apply {
            text = "SOUND. REDEFINED."
            textSize = 10f
            letterSpacing = .25f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
        }
        root.addView(tagline)
        val heading = TextView(this).apply {
            text = "YOUR MUSIC"
            textSize = 19f
            setTextColor(Color.WHITE)
            setPadding(0, 28, 0, 12)
        }
        root.addView(heading)
        val scan = Button(this).apply {
            text = "SCAN PHONE FOR MUSIC"
            setTextColor(bg)
            setBackgroundColor(gold)
            setOnClickListener { loadSongs() }
        }
        root.addView(scan, LinearLayout.LayoutParams(-1, 52))
        now = TextView(this).apply {
            text = "Choose a track to begin listening"
            textSize = 14f
            setTextColor(gold)
            setPadding(0, 18, 0, 10)
        }
        root.addView(now)
        val controls = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            orientation = LinearLayout.HORIZONTAL
        }
        fun control(label: String, action: () -> Unit): Button =
            Button(this).apply {
                text = label
                textSize = 18f
                setTextColor(gold)
                setBackgroundColor(panel)
                setOnClickListener { action() }
            }
        controls.addView(control("|◀") { controller?.seekToPreviousMediaItem() })
        play = control("▶") { togglePlayback() }
        controls.addView(play)
        controls.addView(control("▶|") { controller?.seekToNextMediaItem() })
        root.addView(controls)
        val sub = TextView(this).apply {
            text = "ON THIS DEVICE"
            textSize = 11f
            letterSpacing = .15f
            setTextColor(gold)
            setPadding(0, 24, 0, 8)
        }
        root.addView(sub)
        val scroll = ScrollView(this)
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
    }

    private fun connectPlayer() {
        val token = SessionToken(this, ComponentName(this, PlaybackService::class.java))
        controllerFuture = MediaController.Builder(this, token).buildAsync()
        controllerFuture?.addListener({
            try {
                controller = controllerFuture?.get()
                updatePlayButton()
            } catch (_: Exception) { }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun requestAudioPermission() {
        val permission = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO
                         else Manifest.permission.READ_EXTERNAL_STORAGE
        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) loadSongs()
        else ActivityCompat.requestPermissions(this, arrayOf(permission), 100)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, results: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, results)
        if (requestCode == 100 && results.firstOrNull() == PackageManager.PERMISSION_GRANTED) loadSongs()
        else Toast.makeText(this, "Allow music access to show your local tracks.", Toast.LENGTH_LONG).show()
    }

    private fun loadSongs() {
        songs.clear()
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.ARTIST)
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sort = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
        val cursor: Cursor? = contentResolver.query(collection, projection, selection, null, sort)
        cursor?.use {
            val idCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            while (it.moveToNext()) {
                val id = it.getLong(idCol)
                val uri = Uri.withAppendedPath(collection, id.toString())
                songs.add(Song(it.getString(titleCol) ?: "Unknown title", it.getString(artistCol) ?: "Unknown artist", uri))
            }
        }
        renderSongs()
        Toast.makeText(this, "${songs.size} tracks found", Toast.LENGTH_SHORT).show()
    }

    private fun renderSongs() {
        list.removeAllViews()
        if (songs.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "No music found. Add audio files to your phone, then scan again."
                setTextColor(Color.LTGRAY); textSize = 14f; setPadding(8, 18, 8, 18)
            })
            return
        }
        songs.forEachIndexed { index, song ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(12, 10, 12, 10)
                setBackgroundColor(panel)
            }
            val info = TextView(this).apply {
                text = "${song.title}\n${song.artist}"
                textSize = 14f
                setTextColor(Color.WHITE)
                setPadding(8, 4, 4, 4)
            }
            row.addView(info, LinearLayout.LayoutParams(0, -2, 1f))
            val playSong = Button(this).apply {
                text = "▶"
                setTextColor(gold)
                setBackgroundColor(panel)
                setOnClickListener { startSong(index) }
            }
            row.addView(playSong)
            val lp = LinearLayout.LayoutParams(-1, -2)
            lp.bottomMargin = 5
            list.addView(row, lp)
        }
    }

    private fun startSong(index: Int) {
        val c = controller ?: run {
            Toast.makeText(this, "Player is starting. Try again.", Toast.LENGTH_SHORT).show()
            return
        }
        val items = songs.map { MediaItem.fromUri(it.uri) }
        c.setMediaItems(items, index, 0L)
        c.prepare()
        c.play()
        now.text = "NOW PLAYING  •  ${songs[index].title}"
        updatePlayButton()
    }

    private fun togglePlayback() {
        controller?.let { if (it.isPlaying) it.pause() else it.play() }
        updatePlayButton()
    }

    private fun updatePlayButton() {
        play.text = if (controller?.isPlaying == true) "Ⅱ" else "▶"
    }

    override fun onDestroy() {
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controller = null
        super.onDestroy()
    }
}
