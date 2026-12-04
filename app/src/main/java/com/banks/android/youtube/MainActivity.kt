package com.banks.android.youtube

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.banks.android.youtube.databinding.ActivityMainBinding
package com.banks.android.youtube

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.banks.android.youtube.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        updateStatus()

        binding.btnTestBridge.setOnClickListener {
            BridgeRouter.openTestVideo(this)
        }
    }

    private fun updateStatus() {
        val targetApp = BridgeRouter.findStreamTubeTarget(this)
        if (targetApp != null) {
            binding.tvStatus.text = getString(R.string.status_connected, targetApp.packageName)
            binding.tvPackageInfo.text = getString(R.string.package_info_format, targetApp.packageName)
        } else {
            binding.tvStatus.text = getString(R.string.status_not_installed)
            binding.tvPackageInfo.text = ""
        }
    }
}
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                } else {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupUI()
    }

    private fun setupUI() {
        val targetApp = BridgeRouter.getTargetAppPackage(this)
        val targetName = BridgeRouter.getTargetAppName(this)
        val isInstalled = BridgeRouter.isTargetInstalled(this)

        binding.tvStatus.text = if (isInstalled) {
            getString(R.string.status_connected, targetName)
        } else {
            getString(R.string.status_not_installed, targetName)
        }

        binding.tvPackageInfo.text = getString(R.string.package_info_format, targetApp)

        binding.btnTestBridge.setOnClickListener {
            BridgeRouter.openTestVideo(this)
        }
    }
}
