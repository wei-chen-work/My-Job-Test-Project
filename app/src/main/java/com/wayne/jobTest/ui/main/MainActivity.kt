package com.wayne.jobTest.ui.main

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import com.wayne.jobTest.R
import com.wayne.jobTest.databinding.ActivityMainBinding
import com.wayne.ui_common.base.BaseActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlin.getValue

@AndroidEntryPoint
class MainActivity : BaseActivity<ActivityMainBinding, MainViewModel>() {

    private val viewModel: MainViewModel by viewModels()

    private lateinit var navController: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration

    // drawer layout 主頁
    private val topLevelDestinationIds = setOf(
        R.id.location_nav_graph,
        R.id.bluetooth_nav_graph,
        R.id.sensor_nav_graph,
    )

    override fun provideViewModel(): MainViewModel {
        return viewModel
    }

    override fun getViewBinding(): ActivityMainBinding {
        return ActivityMainBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupNavigation()
    }

    private fun setupNavigation() {
        setSupportActionBar(binding.mainToolbar)

        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.main_nav_host) as NavHostFragment
        navController = navHostFragment.navController

        appBarConfiguration = AppBarConfiguration(
            topLevelDestinationIds,
            binding.drawerLayout,
        )

        setupActionBarWithNavController(navController, appBarConfiguration)

        binding.mainNavigationView.setNavigationItemSelectedListener { item ->
            when {
                viewModel.shouldBlockDrawerNavigation(item.itemId) -> {
                    viewModel.showRecordingBlockMessage()
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                    false
                }

                else -> {
                    val handled = NavigationUI.onNavDestinationSelected(item, navController)
                    if (handled) {
                        binding.drawerLayout.closeDrawer(GravityCompat.START)
                    }
                    handled
                }
            }
        }

        // 在 launcherFragment / loginFragment 時 隱藏 toolbar，鎖住 drawer
        navController.addOnDestinationChangedListener { _, destination, _ ->
            val isMainDestination = destination.hierarchy.any { it.id in topLevelDestinationIds }
            binding.mainToolbar.visibility =
                if (isMainDestination) View.VISIBLE else View.GONE

            binding.mainNavigationView.visibility =
                if (isMainDestination) View.VISIBLE else View.GONE

            binding.drawerLayout.setDrawerLockMode(
                if (isMainDestination) {
                    DrawerLayout.LOCK_MODE_UNLOCKED
                } else {
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                    DrawerLayout.LOCK_MODE_LOCKED_CLOSED
                }
            )
            syncDrawerCheckedItem(destination)
        }
    }

    private fun syncDrawerCheckedItem(destination: NavDestination) {
        val checkedItemId = when {
            destination.hierarchy.any { it.id == R.id.location_nav_graph } -> R.id.location_nav_graph
            destination.hierarchy.any { it.id == R.id.bluetooth_nav_graph } -> R.id.bluetooth_nav_graph
            destination.hierarchy.any { it.id == R.id.sensor_nav_graph } -> R.id.sensor_nav_graph
            else -> null
        }

        checkedItemId?.let { binding.mainNavigationView.setCheckedItem(it) }
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }
}