package com.temmahadi.amarquran.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.temmahadi.amarquran.R
import com.temmahadi.amarquran.data.model.CombinedAyah
import com.temmahadi.amarquran.databinding.ItemAyahBinding

/**
 * RecyclerView Adapter for displaying Ayahs Shows Arabic text, Bangla translation, and play button
 */
class AyahAdapter(
        private val onAyahClick: (CombinedAyah) -> Unit,
        private val onPlayClick: (CombinedAyah) -> Unit,
        private val onCreateCardClick: (CombinedAyah) -> Unit = {}
) : ListAdapter<CombinedAyah, AyahAdapter.AyahViewHolder>(AyahDiffCallback()) {

    // Currently playing ayah number (-1 means none)
    private var currentlyPlayingAyah: Int = -1

    // Track last animated position
    private var lastAnimatedPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AyahViewHolder {
        val binding = ItemAyahBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AyahViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AyahViewHolder, position: Int) {
        val ayah = getItem(position)
        holder.bind(ayah)

        // Apply animation
        setAnimation(holder.itemView, position)
    }

    /** Apply fade-in animation */
    private fun setAnimation(view: View, position: Int) {
        if (position > lastAnimatedPosition) {
            val animation = AnimationUtils.loadAnimation(view.context, R.anim.item_fade_in)
            view.startAnimation(animation)
            lastAnimatedPosition = position
        }
    }

    /** Update currently playing ayah for visual feedback */
    fun setCurrentlyPlayingAyah(ayahNumber: Int) {
        val previousPlaying = currentlyPlayingAyah
        currentlyPlayingAyah = ayahNumber

        // Refresh affected items
        if (previousPlaying > 0) {
            notifyItemChanged(previousPlaying - 1)
        }
        if (ayahNumber > 0 && ayahNumber <= itemCount) {
            notifyItemChanged(ayahNumber - 1)
        }
    }

    /** Reset animations for fresh loading */
    fun resetAnimations() {
        lastAnimatedPosition = -1
    }

    override fun onViewDetachedFromWindow(holder: AyahViewHolder) {
        super.onViewDetachedFromWindow(holder)
        holder.itemView.clearAnimation()
    }

    /** ViewHolder for Ayah items */
    inner class AyahViewHolder(private val binding: ItemAyahBinding) :
            RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onAyahClick(getItem(position))
                }
            }

            binding.btnPlayAyah.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onPlayClick(getItem(position))
                }
            }

            binding.btnCreateCard.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onCreateCardClick(getItem(position))
                }
            }
        }

        fun bind(ayah: CombinedAyah) {
            val context = binding.root.context

            binding.apply {
                // Ayah number in Bengali
                tvAyahNumber.text = ayah.getNumberBangla()

                // Arabic text
                tvArabicText.text = ayah.arabicText

                // Bangla translation
                tvBanglaTranslation.text = ayah.banglaTranslation

                // Highlight currently playing ayah
                val isPlaying = ayah.numberInSurah == currentlyPlayingAyah

                if (isPlaying) {
                    cardAyah.setCardBackgroundColor(
                            ContextCompat.getColor(context, R.color.playing_highlight)
                    )
                    btnPlayAyah.setImageResource(R.drawable.ic_pause)
                } else {
                    cardAyah.setCardBackgroundColor(
                            ContextCompat.getColor(context, R.color.card_background)
                    )
                    btnPlayAyah.setImageResource(R.drawable.ic_play)
                }

                // Show/hide play button based on audio availability
                btnPlayAyah.visibility = if (ayah.audioUrl != null) View.VISIBLE else View.GONE
            }
        }
    }

    /** DiffUtil callback for efficient updates */
    class AyahDiffCallback : DiffUtil.ItemCallback<CombinedAyah>() {
        override fun areItemsTheSame(oldItem: CombinedAyah, newItem: CombinedAyah): Boolean {
            return oldItem.numberInSurah == newItem.numberInSurah
        }

        override fun areContentsTheSame(oldItem: CombinedAyah, newItem: CombinedAyah): Boolean {
            return oldItem == newItem
        }
    }
}
