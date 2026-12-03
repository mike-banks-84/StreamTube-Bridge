package com.google.android.youtube

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.color.DynamicColors
import com.google.android.youtube.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupThemeSelector()
        setupActions()
    }

    override fun onResume() {
        super.onResume()
        refreshBridgeStatus()
    }

    private fun refreshBridgeStatus() {
        val target = BridgeRouter.findStreamTubeTarget(this)
        if (target != null) {
            binding.statusTitle.text = "Bridge Active"
            binding.statusSubtitle.text = "Routing links to ${target.label} (${target.packageName})"
        } else {
            binding.statusTitle.text = "StreamTube Not Detected"
            binding.statusSubtitle.text = "Install StreamTube Beta so incoming YouTube links have a target player."
        }

        val dynamicAvailable = DynamicColors.isDynamicColorAvailable()
        binding.dynamicColorStatus.text = if (dynamicAvailable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            "Material You Wallpaper Palette: Active"
        } else {
            "Material You Wallpaper Palette: Fallback Theme"
        }
    }

    private fun setupThemeSelector() {
        val prefs = getSharedPreferences("bridge_prefs", MODE_PRIVATE)
        val savedMode = prefs.getInt("night_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        AppCompatDelegate.setDefaultNightMode(savedMode)

        when (savedMode) {
            AppCompatDelegate.MODE_NIGHT_NO -> binding.themeToggleGroup.check(R.id.btnThemeLight)
            AppCompatDelegate.MODE_NIGHT_YES -> binding.themeToggleGroup.check(R.id.btnThemeDark)
            else -> binding.themeToggleGroup.check(R.id.btnThemeSystem)
        }

        binding.themeToggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener
            val mode = when (checkedId) {
                R.id.btnThemeLight -> AppCompatDelegate.MODE_NIGHT_NO
                R.id.btnThemeDark -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
            prefs.edit().putInt("night_mode", mode).apply()
            AppCompatDelegate.setDefaultNightMode(mode)
        }
    }

    private fun setupActions() {
        binding.btnOpenDefaultLinks.setOnClickListener {
            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Intent(
                    Settings.ACTION_APP_OPEN_BY_DEFAULT_SETTINGS,
                    Uri.parse("package:$packageName")
                )
            } else {
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:$packageName")
                )
            }
            startActivity(intent)
        }

        binding.btnTestBridge.setOnClickListener {
            BridgeRouter.forwardToStreamTube(
                this,
                Uri.parse("https://www.youtube.com/watch?v=aqz-KE-bpKQ")
            )
        }
    }
}
