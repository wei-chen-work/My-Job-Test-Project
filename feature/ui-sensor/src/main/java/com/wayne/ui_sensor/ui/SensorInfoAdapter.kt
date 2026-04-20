package com.wayne.ui_sensor.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.wayne.ui_sensor.databinding.ItemSensorInfoStyleBinding
import com.wayne.ui_sensor.databinding.ItemSensorSectionStyleBinding
import com.wayne.ui_sensor.model.SensorInfoCardUiModel
import com.wayne.ui_sensor.model.SensorInfoUiModel
import com.wayne.ui_sensor.model.SensorSectionUiModel

// 因骨架不會變更，只刷新 Item textValue 因此不用 ListAdapter(DIFF)
class SensorInfoAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<SensorInfoUiModel>()
    private val sensorTypeToPosition = mutableMapOf<Int, Int>()

    override fun getItemCount(): Int = items.size

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is SensorSectionUiModel -> VIEW_TYPE_HEADER
            is SensorInfoCardUiModel -> VIEW_TYPE_CARD
        }
    }

    fun submitStaticItems(newItems: List<SensorInfoUiModel>) {
        val oldItems = items.toList()

        val diffResult = DiffUtil.calculateDiff(
            object : DiffUtil.Callback() {
                override fun getOldListSize(): Int = oldItems.size
                override fun getNewListSize(): Int = newItems.size

                override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                    return oldItems[oldItemPosition].id == newItems[newItemPosition].id
                }

                override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                    return oldItems[oldItemPosition] == newItems[newItemPosition]
                }
            }
        )

        items.clear()
        items.addAll(newItems)
        rebuildSensorIndex()
        diffResult.dispatchUpdatesTo(this)
    }

    fun updateSensorReading(sensorType: Int, valueText: String) {
        val position = sensorTypeToPosition[sensorType] ?: return
        val currentItem = items[position] as? SensorInfoCardUiModel ?: return
        if (currentItem.valueText == valueText) return

        items[position] = currentItem.copy(valueText = valueText)
        notifyItemChanged(position, ValuePayload(valueText))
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
        when (val item = items[position]) {
            is SensorSectionUiModel -> (holder as HeaderViewHolder).bind(item)
            is SensorInfoCardUiModel -> (holder as CardViewHolder).bind(item)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int, payloads: MutableList<Any>) {
        val valuePayload = payloads.lastOrNull() as? ValuePayload
        if (valuePayload != null && holder is CardViewHolder) {
            holder.bindValue(valuePayload.valueText)
            return
        }
        super.onBindViewHolder(holder, position, payloads)
    }

    private fun rebuildSensorIndex() {
        sensorTypeToPosition.clear()
        items.forEachIndexed { index, item ->
            val sensorType = item.extractSensorType()
            if (sensorType != null) {
                sensorTypeToPosition[sensorType] = index
            }
        }
    }

    private fun SensorInfoUiModel.extractSensorType(): Int? {
        if (!id.startsWith("sensor_")) return null
        return id.removePrefix("sensor_").toIntOrNull()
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

        fun bindValue(valueText: String) {
            binding.tvValue.text = valueText
        }
    }

    private data class ValuePayload(
        val valueText: String
    )

    companion object {
        private const val VIEW_TYPE_HEADER = 0
        private const val VIEW_TYPE_CARD = 1
    }
}