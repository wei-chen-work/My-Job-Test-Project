package com.wayne.ui_common.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.wayne.map.model.MapTileType
import com.wayne.ui_common.base.dialog.BaseAnimationDialogFragment
import com.wayne.ui_common.databinding.DialogSelectMapTileStyleBinding

class SelectMapTileDialogFragment : BaseAnimationDialogFragment<DialogSelectMapTileStyleBinding>() {

    companion object {
        const val REQUEST_KEY = "select_map_request"
        const val RESULT_KEY_MAP_TYPE = "result_key_map_type"
    }

    override fun getViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): DialogSelectMapTileStyleBinding {
        return DialogSelectMapTileStyleBinding.inflate(inflater, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.layerNormal.setOnClickListener {
            dispatchResult(MapTileType.NORMAL)
        }

        binding.layerSatellite.setOnClickListener {
            dispatchResult(MapTileType.PHOTO)
        }
    }

    private fun dispatchResult(mapTile: MapTileType) {
        parentFragmentManager.setFragmentResult(
            REQUEST_KEY,
            Bundle().apply {
                putString(RESULT_KEY_MAP_TYPE, mapTile.name)
            }
        )
        dismiss()
    }
}