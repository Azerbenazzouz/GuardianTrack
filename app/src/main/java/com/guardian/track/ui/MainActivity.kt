package com.guardian.track.ui

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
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

    private val locationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                Log.d("permission","Location permission granted")
            } else {
                handlePermissionDenied("Location")
            }
        }

    private val smsPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                Log.d("permission","SMS permission granted")
            } else {
                handlePermissionDenied("SMS")
            }
        }

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                Log.d("permission","Notification permission granted")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        requestRequiredPermissions()
        setupBottomNavigation()

        if (savedInstanceState == null) {
            openDashboard()
        }
    }

    private fun requestRequiredPermissions() {
        // Request location permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
            ) {
                showPermissionRationale(
                    "Location Permission",
                    "GuardianTrack needs access to your location to record where incidents occur.",
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    locationPermissionLauncher
                )
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
            ) {
                locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }

        // Request SMS permission (API 31+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                showPermissionRationale(
                    "SMS Permission",
                    "GuardianTrack needs permission to send emergency SMS alerts when incidents are detected.",
                    Manifest.permission.SEND_SMS,
                    smsPermissionLauncher
                )
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
            }
        }

        // Request notification permission (API 33+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun showPermissionRationale(
        title: String,
        message: String,
        permission: String,
        launcher: androidx.activity.result.ActivityResultLauncher<String>
    ) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK") { _, _ ->
                launcher.launch(permission)
            }
            .setNegativeButton("Cancel") { _, _ ->
                Log.d("permission","Permission request cancelled: $title")
            }
            .show()
    }

    private fun handlePermissionDenied(permissionName: String) {
        // Check if permission is permanently denied
        val shouldShowRationale = when (permissionName) {
            "Location" -> shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION)
            "SMS" -> shouldShowRequestPermissionRationale(Manifest.permission.SEND_SMS)
            else -> false
        }

        if (!shouldShowRationale) {
            // Permission permanently denied
            AlertDialog.Builder(this)
                .setTitle("$permissionName Permission Disabled")
                .setMessage("$permissionName permission is permanently disabled. Please enable it in app settings to use this feature.")
                .setPositiveButton("Go to Settings") { _, _ ->
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    intent.data = Uri.fromParts("package", packageName, null)
                    startActivity(intent)
                }
                .setNegativeButton("Cancel") { _, _ ->
                    Log.w("permission","$permissionName permission permanently denied, using fallback behavior")
                }
                .show()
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
}
