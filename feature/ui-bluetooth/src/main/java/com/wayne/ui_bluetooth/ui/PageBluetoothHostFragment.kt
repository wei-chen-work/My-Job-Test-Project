package com.wayne.ui_bluetooth.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import com.google.android.material.tabs.TabLayout
import com.wayne.ui_bluetooth.R
import com.wayne.ui_bluetooth.databinding.FragmentPageBluetoothHostBinding
import com.wayne.ui_common.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PageBluetoothHostFragment : BaseFragment<FragmentPageBluetoothHostBinding, PageBluetoothHostViewModel>() {

    companion object {
        private const val TAG = "PageBluetoothHostFragment"
    }

    private val viewModel: PageBluetoothHostViewModel by viewModels()

    override fun provideViewModel(): PageBluetoothHostViewModel {
        return viewModel
    }

    override fun getViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentPageBluetoothHostBinding {
        return FragmentPageBluetoothHostBinding.inflate(inflater, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setTabs()
    }

    private fun setTabs() {
        val navHostFragment = childFragmentManager.findFragmentById(R.id.page_bluetooth_nav_host) as NavHostFragment
        val navController = navHostFragment.navController

        // 設定 Tab
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText(R.string.tab_bluetooth_connect))
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText(R.string.tab_bluetooth_bonded_device))

        // TabLayout 切換時導航
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                val destinationId = when (tab.position) {
                    0 -> R.id.connectFragment
                    1 -> R.id.bondedDeviceFragment
                    else -> return
                }
                // 避免重複導航到目前頁面
                if (navController.currentDestination?.id != destinationId) {
                    navController.navigate(
                        destinationId,
                        null,
                        NavOptions.Builder()
                            .setPopUpTo(R.id.page_bluetooth_nav_graph, inclusive = false)
                            .setLaunchSingleTop(true)
                            .build()
                    )
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        // 同步 Navigation 狀態到 TabLayout
        navController.addOnDestinationChangedListener { _, destination, _ ->
            val tabIndex = when (destination.id) {
                R.id.connectFragment -> 0
                R.id.bondedDeviceFragment -> 1
                else -> return@addOnDestinationChangedListener
            }
            if (binding.tabLayout.selectedTabPosition != tabIndex) {
                binding.tabLayout.getTabAt(tabIndex)?.select()
            }
        }
    }
}