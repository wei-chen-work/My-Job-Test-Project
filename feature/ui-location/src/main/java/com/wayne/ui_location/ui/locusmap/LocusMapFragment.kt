package com.wayne.ui_location.ui.locusmap

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.wayne.common.log.Logger
import com.wayne.ui_location.R as LocationR
import com.wayne.ui_location.databinding.FragmentLocusMapBinding
import com.wayne.ui_location.navigation.LocationNavArgs
import com.wayne.map.model.MapTileType
import com.wayne.map.model.MapTrackPoint
import com.wayne.map.osmdroid.OsmdroidMapController
import com.wayne.map.osmdroid.overlay.CurrentLocationRenderer
import com.wayne.map.osmdroid.overlay.TrackOverlayRenderer
import com.wayne.ui_common.R
import com.wayne.ui_common.base.BaseFragment
import com.wayne.ui_common.dialog.SelectMapTileDialogFragment
import com.wayne.ui_common.dialog.showSelectMapTileDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.osmdroid.util.GeoPoint

@AndroidEntryPoint
class LocusMapFragment : BaseFragment<FragmentLocusMapBinding, LocusMapViewModel>() {

    companion object {
        private const val TAG = "LocusMapFragment"
    }

    private val viewModel: LocusMapViewModel by viewModels()

    private var mapController: OsmdroidMapController? = null
    private var trackRenderer: TrackOverlayRenderer? = null // 軌跡圖案
    private var currentLocationRenderer: CurrentLocationRenderer? = null //當前位置
    private var hasZoomedForCurrentTrack = false

    override fun provideViewModel(): LocusMapViewModel {
        return viewModel
    }

    override fun getViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentLocusMapBinding {
        return FragmentLocusMapBinding.inflate(inflater, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Logger.d(TAG,"LocusFragment-onViewCreated")
        setupDataBinding()
        initMap()
        observeTrackSource()
        observeUiState()
        observeEffect()
        setupDialogResult()
    }

    private fun setupDataBinding() {
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner
    }

    private fun initMap() {
        mapController = OsmdroidMapController(
            context = requireContext(),
            mapView = binding.locusMapView
        ).also { it.init() }

        trackRenderer = TrackOverlayRenderer(
            context = requireContext(),
            mapView = binding.locusMapView,
            overlay = mapController!!.trackLayer,
            options = TrackOverlayRenderer.Options(
                lineColor = ContextCompat.getColor(
                    requireContext(),
                    R.color.color_black
                ),
                lineWidth = 6f
            )
        )

        currentLocationRenderer = CurrentLocationRenderer(
            mapView = binding.locusMapView,
            overlay = mapController!!.currentLocationLayer
        )
    }

    private fun observeTrackSource() {
        val argLocusId = arguments?.getString(LocationNavArgs.ARG_LOCUS_ID)
        Logger.d(TAG,"argLocusId:$argLocusId")
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                findNavController()
                    .getBackStackEntry(LocationR.id.page_location_nav_graph)
                    .savedStateHandle
                    .getStateFlow<String?>(LocationNavArgs.ARG_LOCUS_ID, null)
                    .collect { locusId ->
                        Logger.d(TAG, "selected locusId: $locusId")
                        if (!locusId.isNullOrBlank()) {
                            viewModel.trackByLocusId(locusId)
                        }
                    }
            }
        }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState
                        .map { it.mapTileType }
                        .distinctUntilChanged()
                        .collect { type ->
                            mapController?.setTileType(type)
                        }
                }

                launch {
                    viewModel.uiState
                        .map { it.trackPoints }
                        .distinctUntilChanged()
                        .collect { points ->
                            renderTrack(points)
                        }
                }

                launch {
                    viewModel.uiState
                        .map { it.currentLocation }
                        .distinctUntilChanged()
                        .collect { location ->
                            location?.let { (lat, lng) ->
                                currentLocationRenderer?.render(lat, lng)
                            }
                        }
                }
            }
        }
    }

    private fun observeEffect() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                baseViewModel.uiEvent.collect { effect ->
                    when (effect) {
                        LocusUiEvent.ShowSelectMapDialog -> {
                            showSelectMapTileDialog()
                        }
                    }
                }
            }
        }
    }

    private fun setupDialogResult() {
        childFragmentManager.setFragmentResultListener(
            SelectMapTileDialogFragment.REQUEST_KEY,
            viewLifecycleOwner
        ) { _, bundle ->
            val typeName = bundle.getString(SelectMapTileDialogFragment.RESULT_KEY_MAP_TYPE) ?: return@setFragmentResultListener
            val type = MapTileType.valueOf(typeName)
            viewModel.onMapTileTypeSelected(type)
        }
    }

    private fun renderTrack(points: List<MapTrackPoint>) {
        trackRenderer?.render(points)

        if (points.isNotEmpty() && !hasZoomedForCurrentTrack) {
            binding.locusMapView.post {
                val geoPoints = points.map { GeoPoint(it.latitude, it.longitude) }
                mapController?.zoomToPoints(geoPoints)
                hasZoomedForCurrentTrack = true
            }
        }
    }

    override fun onResume() {
        super.onResume()
        mapController?.onResume()
    }

    override fun onPause() {
        mapController?.onPause()
        super.onPause()
    }

    override fun onDestroyView() {
        mapController?.clearAllLayers()
        mapController?.onPause()

        trackRenderer = null
        currentLocationRenderer = null

        super.onDestroyView()
    }

    override fun onDestroy() {
        mapController?.release()
        mapController = null
        super.onDestroy()
    }
}