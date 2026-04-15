package com.wayne.ui_location.ui.locuslist

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.wayne.ui_location.databinding.LocusListRvStyleBinding
import com.wayne.ui_location.model.LocusListUiModel
import com.wayne.ui_common.R

class LocusListAdapter(
    private val onItemClick: (LocusListUiModel) -> Unit
) : ListAdapter<LocusListUiModel, LocusListAdapter.ViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = LocusListRvStyleBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) =
        holder.bind(getItem(position))

    override fun onViewRecycled(holder: ViewHolder) {
        holder.unbind()
        super.onViewRecycled(holder)
    }

    class ViewHolder(
        private val binding: LocusListRvStyleBinding,
        private val onItemClick: (LocusListUiModel) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: LocusListUiModel) {
            binding.locusItemUiModel = item
            binding.executePendingBindings()

            binding.root.setBackgroundResource(
                if (item.isInProgress) {
                    R.drawable.radius_16_white_red_border
                } else {
                    R.drawable.radius_16_white
                }
            )

            binding.locusShow.isEnabled = item.isShowEnabled
            binding.locusShow.setOnClickListener {
                // adapterPosition -> 最新位置，避免 Diff 更新後位置錯誤
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION && item.isShowEnabled) {
                    onItemClick(item)
                }
            }
        }

        fun unbind() {
            binding.locusShow.setOnClickListener(null)
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<LocusListUiModel>() {
            override fun areItemsTheSame(oldItem: LocusListUiModel, newItem: LocusListUiModel) =
                oldItem.locusId == newItem.locusId

            override fun areContentsTheSame(oldItem: LocusListUiModel, newItem: LocusListUiModel) =
                oldItem == newItem
        }
    }
}