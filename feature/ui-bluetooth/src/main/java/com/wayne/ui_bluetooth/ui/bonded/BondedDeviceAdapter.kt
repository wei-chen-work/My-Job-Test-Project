package com.wayne.ui_bluetooth.ui.bonded

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.wayne.ui_bluetooth.model.BondedDeviceUiModel
import com.wayne.ui_bluetooth.databinding.ItemBondedDeviceStyleBinding

class BondedDeviceAdapter : ListAdapter<BondedDeviceUiModel, BondedDeviceAdapter.ViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemBondedDeviceStyleBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(
        private val binding: ItemBondedDeviceStyleBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: BondedDeviceUiModel) {
            binding.tvDeviceName.text = item.name
            binding.tvDeviceAddress.text = item.address
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<BondedDeviceUiModel>() {
            override fun areItemsTheSame(oldItem: BondedDeviceUiModel, newItem: BondedDeviceUiModel) =
                oldItem.address == newItem.address

            override fun areContentsTheSame(oldItem: BondedDeviceUiModel, newItem: BondedDeviceUiModel) =
                oldItem == newItem
        }
    }
}