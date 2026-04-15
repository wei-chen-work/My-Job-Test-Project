package com.wayne.ui_bluetooth.ui.connect

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.wayne.ui_bluetooth.databinding.ItemScannedDeviceStyleBinding
import com.wayne.ui_bluetooth.model.ScannedDeviceUiModel

class ScannedDeviceAdapter(
    private val onItemClick: (ScannedDeviceUiModel) -> Unit
) : ListAdapter<ScannedDeviceUiModel, ScannedDeviceAdapter.ViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemScannedDeviceStyleBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    override fun onViewRecycled(holder: ViewHolder) {
        holder.unbind()
        super.onViewRecycled(holder)
    }

    class ViewHolder(
        private val binding: ItemScannedDeviceStyleBinding,
        private val onItemClick: (ScannedDeviceUiModel) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ScannedDeviceUiModel) {
            binding.tvDeviceName.text = item.name
            binding.tvDeviceAddress.text = item.address
            binding.tvDeviceType.text = item.deviceTypeText
            binding.tvBondState.text = item.bondStateText
            binding.tvRssi.text = item.rssiText ?: "RSSI: --"

            binding.root.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    onItemClick(item)
                }
            }
        }

        fun unbind() {
            binding.root.setOnClickListener(null)
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<ScannedDeviceUiModel>() {
            override fun areItemsTheSame(oldItem: ScannedDeviceUiModel, newItem: ScannedDeviceUiModel) =
                oldItem.address == newItem.address

            override fun areContentsTheSame(oldItem: ScannedDeviceUiModel, newItem: ScannedDeviceUiModel) =
                oldItem == newItem
        }
    }
}