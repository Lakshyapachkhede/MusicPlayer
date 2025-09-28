package com.pachkhede.musicplayer

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.core.net.toUri
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions

class AudioAdapter(private val audioList: List<AudioFile>, val onClick : (file:AudioFile) -> Unit) :
    RecyclerView.Adapter<AudioAdapter.AudioViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AudioViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.audio_item, parent, false)
        return AudioViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: AudioViewHolder,
        position: Int
    ) {
        val audio = audioList[position]
        holder.titleText.text = audio.title
        holder.artistText.text = audio.artist
        holder.durationText.text = formatDuration(audio.duration)
        val albumArtUri = getAlbumArtUri(audio.albumId)
        Glide.with(holder.itemView.context)
            .load(albumArtUri) // Album art URI
            .apply(RequestOptions().transform(RoundedCorners(16)))
            .placeholder(R.drawable.default_audio_ic) // Shown if no album art exists
            .error(R.drawable.default_audio_ic) // Fallback on error
            .into(holder.albumImageView)


        holder.itemView.setOnClickListener {
            onClick(audio)
        }

    }

    override fun getItemCount(): Int {
        return audioList.size
    }

    inner class AudioViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleText: TextView = itemView.findViewById(R.id.titleText)
        val artistText: TextView = itemView.findViewById(R.id.artistText)
        val durationText: TextView = itemView.findViewById(R.id.durationText)
        val albumImageView: ImageView = itemView.findViewById<ImageView>(R.id.albumImageView)
    }





}