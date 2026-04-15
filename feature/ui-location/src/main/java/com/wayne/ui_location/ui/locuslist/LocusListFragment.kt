package com.wayne.ui_location.ui.locuslist

import android.graphics.drawable.InsetDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.navGraphViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.wayne.ui_location.R
import com.wayne.ui_location.databinding.FragmentLocusListBinding
import com.wayne.ui_location.model.LocusListUiModel
import com.wayne.ui_location.model.toUiModel
import com.wayne.ui_location.ui.PageLocationHostFragment
import com.wayne.ui_location.ui.record.RecordViewModel
import com.wayne.ui_common.base.AlertSource
import com.wayne.ui_common.base.BaseAlertSource
import com.wayne.ui_common.base.BaseFragment
import com.wayne.ui_common.ext.dpToPx
import com.yanzhenjie.recyclerview.OnItemMenuClickListener
import com.yanzhenjie.recyclerview.SwipeMenuBridge
import com.yanzhenjie.recyclerview.SwipeMenuCreator
import com.yanzhenjie.recyclerview.SwipeMenuItem
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LocusListFragment : BaseFragment<FragmentLocusListBinding, LocusListViewModel>() {

    companion object {
        private const val TAG = "ListFragment"
    }

    private val viewModel: LocusListViewModel by viewModels()
    private val recordViewModel: RecordViewModel by navGraphViewModels(R.id.page_location_nav_graph) {
        defaultViewModelProviderFactory
    }

    private var locusListAdapter: LocusListAdapter? = null
    private var pendingMenuBridge: SwipeMenuBridge? = null
    private var pendingData: LocusListUiModel? = null

    override fun provideViewModel(): LocusListViewModel {
        return viewModel
    }

    override fun getViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentLocusListBinding {
        return FragmentLocusListBinding.inflate(inflater, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeUiState()
        setRecyclerView()
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(
                    viewModel.uiState,
                    recordViewModel.uiState
                ) { listState, recordState ->
                    listState.records.map { record ->
                        record.toUiModel(
                            isRecording = recordState.isRunning,
                            recordingLocusId = recordState.currentLocusId
                        )
                    }
                }.collect { items ->
                    locusListAdapter?.submitList(items)
                }
            }
        }
    }

    private fun setRecyclerView() {
        binding.locusListRv.layoutManager = LinearLayoutManager(requireContext())

        val originalBackground = ContextCompat.getDrawable(requireContext(), com.wayne.ui_common.R.drawable.ripple_background_r16_red)

        val marginVertical = 8.dpToPx(requireContext().resources)
        val marginHorizontal = 4.dpToPx(requireContext().resources)
        val insetDrawable = InsetDrawable(
            originalBackground,
            marginHorizontal,
            marginVertical,
            marginHorizontal,
            marginVertical
        )

        val swipeMenuCreator = SwipeMenuCreator { _, rightMenu, _ ->
            val deleteItem = SwipeMenuItem(requireContext()).apply {
                background = insetDrawable
                setImage(com.wayne.ui_common.R.drawable.icon_trash)
                setText(com.wayne.ui_common.R.string.delete)
                setTextColor(requireContext().getColor(com.wayne.ui_common.R.color.color_white))
                setTextSize(16)
                width = 80.dpToPx(requireContext().resources)
                height = ViewGroup.LayoutParams.MATCH_PARENT
            }
            rightMenu.addMenuItem(deleteItem)
        }
        binding.locusListRv.setSwipeMenuCreator(swipeMenuCreator)

        val locusItemClickListener = OnItemMenuClickListener { menuBridge, position ->
            val data =
                locusListAdapter?.currentList?.get(position) ?: return@OnItemMenuClickListener
            pendingMenuBridge = menuBridge
            pendingData = data
            viewModel.showDeleteNotify()
        }
        binding.locusListRv.setOnItemMenuClickListener(locusItemClickListener)

        locusListAdapter = LocusListAdapter(
            onItemClick = { model ->
                getPageLocationHostFragment()?.openLocusTab(model.locusId)
            }
        )
        binding.locusListRv.adapter = locusListAdapter
    }

    override fun resolveAlertSource(sourceKey: String): AlertSource? {
        return when (sourceKey) {
            LocusListAlertSource.Delete.key -> LocusListAlertSource.Delete
            else -> super.resolveAlertSource(sourceKey)
        }
    }

    override fun onDialogRightClicked(source: AlertSource) {
        when (source) {
            is BaseAlertSource -> super.onDialogRightClicked(source)
            is LocusListAlertSource.Delete -> { // 刪除->確定
                pendingData?.let {
                    viewModel.deleteLocus(it.locusId)
                }
                // 關閉 Swipe 列表的開啟狀態
                pendingMenuBridge?.closeMenu()
                // 清掉暫存
                pendingMenuBridge = null
                pendingData = null
            }
        }
    }

    private fun getPageLocationHostFragment(): PageLocationHostFragment? {
        return parentFragment?.parentFragment as? PageLocationHostFragment
    }

    override fun onDestroyView() {
        binding.locusListRv.setOnItemMenuClickListener(null)
        binding.locusListRv.setSwipeMenuCreator(null)
        binding.locusListRv.adapter = null
        locusListAdapter = null
        super.onDestroyView()
    }
}