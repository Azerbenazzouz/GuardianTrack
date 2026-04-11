package com.guardian.track.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.commit
import com.guardian.track.R
import com.guardian.track.databinding.ActivityMainBinding
import com.guardian.track.service.SurveillanceService
import com.guardian.track.ui.dashboard.DashboardFragment
import com.guardian.track.ui.history.HistoryFragment
import com.guardian.track.ui.settings.SettingsFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        requestNotificationPermissionIfNeeded()
        setupBottomNavigation()

        if (savedInstanceState == null) {
            openDashboard()
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_dashboard -> {
                    openDashboard()
                    true
                }

                R.id.navigation_history -> {
                    supportFragmentManager.commit {
                        replace(R.id.fragment_container, HistoryFragment())
                    }
                    true
                }

                R.id.navigation_settings -> {
                    supportFragmentManager.commit {
                        replace(R.id.fragment_container, SettingsFragment())
                    }
                    true
                }

                else -> false
            }
        }
    }

    private fun openDashboard() {
        supportFragmentManager.commit {
            replace(R.id.fragment_container, DashboardFragment())
        }
        startMonitoringService()
    }

    private fun startMonitoringService() {
        val serviceIntent = Intent(this, SurveillanceService::class.java)
        ContextCompat.startForegroundService(this, serviceIntent)
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
