package com.pachkhede.musicplayer


import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.util.Log
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.bumptech.glide.request.target.Target

class AudioPlayActivity : AppCompatActivity() {


    private var exoPlayer: ExoPlayer? = null
    private lateinit var seekBar: SeekBar
    private lateinit var playPauseButton: ImageView
    private var isPlaying = false
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var durationPassedText: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_audio_play)

        val titleText: TextView = findViewById(R.id.titleText)
        val artistText: TextView = findViewById(R.id.artistText)
        val durationTotalText: TextView = findViewById(R.id.durationTotalText)
        durationPassedText = findViewById(R.id.durationPassedText)
        val albumImageView: ImageView = findViewById<ImageView>(R.id.albumImageView)
        playPauseButton = findViewById(R.id.playPauseButton)
        seekBar = findViewById(R.id.seekBar)

        addSeekBarListener()
        val intent = intent

        var path: String? = null
        var title: String? = null
        var artist: String? = null
        var duration: Long = 0L
        var albumId: Long = 0L

        if (intent?.action == Intent.ACTION_VIEW) {
            path = intent.data.toString()
            title = intent.data?.lastPathSegment
            intent.data?.let { uri ->
                val (a, d, alArt) = getAudioInfo(uri)
                artist = a
                duration = d
                Glide.with(this)
                    .load(alArt) // Bitmap? is fine
                    .apply(RequestOptions().override(Target.SIZE_ORIGINAL).transform(RoundedCorners(16)))
                    .placeholder(R.drawable.default_audio_ic)
                    .error(R.drawable.default_audio_ic)
                    .into(albumImageView)
            }
        } else {
            title = intent.getStringExtra("AUDIO_TITLE")
            path = intent.getStringExtra("AUDIO_PATH")
            artist = intent.getStringExtra("AUDIO_ARTIST")
            duration = intent.getLongExtra("AUDIO_DURATION", 0L)
            albumId = intent.getLongExtra("AUDIO_ALBUM_ID", 0L)
        }






        titleText.text = title
        artistText.text = artist
        durationTotalText.text = formatDuration(duration)

        if(albumId != 0L){
            val albumArtUri = getAlbumArtUri(albumId)
            Glide.with(this)
                .load(albumArtUri) // Album art URI
                .apply(RequestOptions().transform(RoundedCorners(16)))
                .placeholder(R.drawable.default_audio_ic) // Shown if no album art exists
                .error(R.drawable.default_audio_ic) // Fallback on error
                .into(albumImageView)
        }


        playPauseButton.setOnClickListener {
            exoPlayer?.let {
                if (isPlaying) {
                    pauseMusic()
                } else {
                    playMusic()
                }
            }
        }



        path?.let { initializePlayer(it.toUri()) }
    }

    private fun initializePlayer(uri: Uri) {
        exoPlayer = ExoPlayer.Builder(this).build()

        exoPlayer?.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY) {
                    seekBar.max = exoPlayer?.duration?.toInt() ?: 0
                    updateSeekBar()
                } else if (state == Player.STATE_ENDED) {
                    seekBar.progress = 0
                    exoPlayer?.seekTo(0)
                    pauseMusic()
                }
            }
        })

        val mediaItem = MediaItem.fromUri(uri)
        exoPlayer?.setMediaItem(mediaItem)
        exoPlayer?.prepare()
        playMusic()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
        exoPlayer?.release()
        exoPlayer = null
    }

    private fun playMusic() {
        exoPlayer?.play()
        playPauseButton.setImageResource(R.drawable.pause_ic)
        isPlaying = true
    }

    private fun pauseMusic() {
        exoPlayer?.pause()
        playPauseButton.setImageResource(R.drawable.play_ic)
        isPlaying = false
    }

    private fun addSeekBarListener() {
        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) exoPlayer?.seekTo(progress.toLong())
                durationPassedText.text = formatDuration(progress.toLong())
            }

            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
    }

    private fun updateSeekBar() {
        exoPlayer?.let {
            val position = it.currentPosition.toInt()
            seekBar.progress = position
            durationPassedText.text = formatDuration(position.toLong())
            handler.postDelayed({ updateSeekBar() }, 500)
        }
    }

    private fun getAudioInfo(uri: Uri): Triple<String?, Long, Bitmap?> {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(this, uri)
            val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L

            val artBytes = retriever.embeddedPicture
            val albumArt: Bitmap? = if (artBytes != null) {
                BitmapFactory.decodeByteArray(artBytes, 0, artBytes.size)
            } else null

            Triple(artist, duration, albumArt)
        } finally {
            retriever.release()
        }
    }





}

