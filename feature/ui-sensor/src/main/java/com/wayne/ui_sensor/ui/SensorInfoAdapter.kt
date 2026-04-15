package com.wayne.ui_sensor.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.wayne.ui_sensor.databinding.ItemSensorInfoStyleBinding
import com.wayne.ui_sensor.databinding.ItemSensorSectionStyleBinding
import com.wayne.ui_sensor.model.SensorInfoCardUiModel
import com.wayne.ui_sensor.model.SensorInfoUiModel
import com.wayne.ui_sensor.model.SensorSectionUiModel

class SensorInfoAdapter :
    ListAdapter<SensorInfoUiModel, RecyclerView.ViewHolder>(DIFF) {

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is SensorSectionUiModel -> VIEW_TYPE_HEADER
            is SensorInfoCardUiModel -> VIEW_TYPE_CARD
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_HEADER -> {
                val binding = ItemSensorSectionStyleBinding.inflate(inflater, parent, false)
                HeaderViewHolder(binding)
            }
            else -> {
                val binding = ItemSensorInfoStyleBinding.inflate(inflater, parent, false)
                CardViewHolder(binding)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is SensorSectionUiModel -> (holder as HeaderViewHolder).bind(item)
            is SensorInfoCardUiModel -> (holder as CardViewHolder).bind(item)
        }
    }

    class HeaderViewHolder(
        private val binding: ItemSensorSectionStyleBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: SensorSectionUiModel) {
            binding.tvSectionTitle.text = item.title
        }
    }

    class CardViewHolder(
        private val binding: ItemSensorInfoStyleBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: SensorInfoCardUiModel) {
            binding.tvTitle.text = item.title
            binding.tvBadge.isVisible = !item.badgeText.isNullOrBlank()
            binding.tvBadge.text = item.badgeText.orEmpty()
            binding.tvValue.text = item.valueText
            binding.tvDetails.isVisible = item.detailText.isNotBlank()
            binding.tvDetails.text = item.detailText
        }
    }

    companion object {
        private const val VIEW_TYPE_HEADER = 0
        private const val VIEW_TYPE_CARD = 1
        private val DIFF = object : DiffUtil.ItemCallback<SensorInfoUiModel>() {
            override fun areItemsTheSame(oldItem: SensorInfoUiModel, newItem: SensorInfoUiModel) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: SensorInfoUiModel, newItem: SensorInfoUiModel) =
                oldItem == newItem
        }
    }
}
