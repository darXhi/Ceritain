package com.ceritain.app

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import androidx.navigation.navOptions
import com.ceritain.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        val theme = getSharedPreferences("ceritain_ui", MODE_PRIVATE).getString("theme", "system")
        AppCompatDelegate.setDefaultNightMode(when (theme) {
            "light" -> AppCompatDelegate.MODE_NIGHT_NO
            "dark" -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        })
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        binding.bottomNavigation.setupWithNavController(navController)
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            if (item.itemId != navController.currentDestination?.id) {
                if (item.itemId == R.id.homeFragment) {
                    navController.popBackStack(R.id.homeFragment, false)
                } else {
                    navController.navigate(item.itemId, null, navOptions {
                        launchSingleTop = true
                        popUpTo(R.id.homeFragment) { inclusive = false }
                    })
                }
            }
            true
        }

        // The booking reference also shows the main navigation.
        val mainDestinations = setOf(
            R.id.homeFragment,
            R.id.consultationFragment,
            R.id.communityFragment,
            R.id.scheduleFragment,
            R.id.appointmentDetailFragment,
            R.id.bookingFragment
        )

        navController.addOnDestinationChangedListener { _, destination, _ ->
            if (destination.id in mainDestinations) {
                binding.bottomNavigation.visibility = View.VISIBLE
                if (destination.id == R.id.bookingFragment || destination.id == R.id.appointmentDetailFragment) {
                    binding.bottomNavigation.menu.findItem(R.id.scheduleFragment).isChecked = true
                }
            } else {
                binding.bottomNavigation.visibility = View.GONE
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}
