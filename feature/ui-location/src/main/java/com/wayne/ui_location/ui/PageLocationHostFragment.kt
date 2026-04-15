package com.wayne.ui_location.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.setupWithNavController
import com.wayne.ui_location.R
import com.wayne.ui_location.databinding.FragmentPageLocationHostBinding
import com.wayne.ui_location.navigation.LocationNavArgs
import com.wayne.ui_common.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PageLocationHostFragment : BaseFragment<FragmentPageLocationHostBinding, PageLocationHostViewModel>() {

    companion object {
        private const val TAG = "PageLocationHostFragment"
    }

    private val viewModel: PageLocationHostViewModel by viewModels()

    private lateinit var innerNavController: NavController

    override fun provideViewModel(): PageLocationHostViewModel {
        return viewModel
    }

    override fun getViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentPageLocationHostBinding {
        return FragmentPageLocationHostBinding.inflate(inflater, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val navHostFragment =
            childFragmentManager.findFragmentById(R.id.page_location_nav_host) as NavHostFragment
        innerNavController = navHostFragment.navController

        binding.pageLocationBottomNav.setupWithNavController(innerNavController)
    }

    fun openLocusTab(locusId: String) {
        innerNavController
            .getBackStackEntry(R.id.page_location_nav_graph)
            .savedStateHandle[LocationNavArgs.ARG_LOCUS_ID] = locusId

        NavigationUI.onNavDestinationSelected(
            binding.pageLocationBottomNav.menu.findItem(R.id.locusMapFragment),
            innerNavController
        )
    }
}