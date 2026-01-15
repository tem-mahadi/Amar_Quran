package com.temmahadi.amarquran.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.temmahadi.amarquran.R
import com.temmahadi.amarquran.data.model.Surah
import com.temmahadi.amarquran.databinding.ItemSurahBinding

/**
 * RecyclerView Adapter for displaying Surah list
 * Uses ListAdapter with DiffUtil for efficient updates
 */
class SurahAdapter(
    private val onSurahClick: (Surah) -> Unit
) : ListAdapter<Surah, SurahAdapter.SurahViewHolder>(SurahDiffCallback()) {
    
    // Track last animated position for smooth animations
    private var lastAnimatedPosition = -1
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SurahViewHolder {
        val binding = ItemSurahBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SurahViewHolder(binding)
    }
    
    override fun onBindViewHolder(holder: SurahViewHolder, position: Int) {
        val surah = getItem(position)
        holder.bind(surah)
        
        // Apply subtle animation
        setAnimation(holder.itemView, position)
    }
    
    /**
     * Apply fade-in animation to items
     */
    private fun setAnimation(view: View, position: Int) {
        if (position > lastAnimatedPosition) {
            val animation = AnimationUtils.loadAnimation(view.context, R.anim.item_fade_in)
            view.startAnimation(animation)
            lastAnimatedPosition = position
        }
    }
    
    /**
     * Reset animation tracking on data change
     */
    fun resetAnimations() {
        lastAnimatedPosition = -1
    }
    
    override fun onViewDetachedFromWindow(holder: SurahViewHolder) {
        super.onViewDetachedFromWindow(holder)
        holder.itemView.clearAnimation()
    }
    
    /**
     * ViewHolder for Surah items
     */
    inner class SurahViewHolder(
        private val binding: ItemSurahBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        
        init {
            binding.root.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onSurahClick(getItem(position))
                }
            }
        }
        
        fun bind(surah: Surah) {
            binding.apply {
                // Surah number in Bengali
                tvSurahNumber.text = surah.getNumberBangla()
                
                // Arabic name
                tvSurahNameArabic.text = surah.name
                
                // English name
                tvSurahNameEnglish.text = surah.englishName
                
                // Translation meaning
                tvSurahMeaning.text = surah.englishNameTranslation
                
                // Ayah count and revelation type in Bengali
                tvSurahInfo.text = "${surah.getRevelationTypeBangla()} • ${surah.getAyahCountBangla()}"
            }
        }
    }
    
    /**
     * DiffUtil callback for efficient list updates
     */
    class SurahDiffCallback : DiffUtil.ItemCallback<Surah>() {
        override fun areItemsTheSame(oldItem: Surah, newItem: Surah): Boolean {
            return oldItem.number == newItem.number
        }
        
        override fun areContentsTheSame(oldItem: Surah, newItem: Surah): Boolean {
            return oldItem == newItem
        }
    }
}
