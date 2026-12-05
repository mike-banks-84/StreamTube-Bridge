package com.banks.android.youtube

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.banks.android.youtube.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        updateStatus()

        binding.btnTestBridge.setOnClickListener {
            val testIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
            BridgeRouter.handleIntent(this, testIntent)
        }

        binding.btnOpenByDefault.setOnClickListener {
            openByDefaultSettings()
        }

        binding.btnCopyAdbCommand.setOnClickListener {
            copyAdbCommands()
        }
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
    }

    private fun updateStatus() {
        val targetPackage = BridgeRouter.getTargetPackage(this)
        if (targetPackage != null) {
            binding.tvStatus.text = getString(R.string.status_connected, "SmartTube")
            binding.tvPackageInfo.text = getString(R.string.package_info_format, targetPackage)
        } else {
            binding.tvStatus.text = getString(R.string.status_not_installed)
            binding.tvPackageInfo.text = getString(R.string.package_info_format, "None")
        }
    }

    private fun openByDefaultSettings() {
        val packageName = packageName
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent(Settings.ACTION_APP_OPEN_BY_DEFAULT_SETTINGS, Uri.parse("package:$packageName"))
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            try {
                startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
            } catch (_: Exception) {
                Toast.makeText(this, R.string.error_opening_settings, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun copyAdbCommands() {
        val commands = """
            adb shell pm set-app-links --package com.banks.android.youtube 1 all
            adb shell pm set-app-links-user-selection --user 0 --package com.banks.android.youtube true youtube.com www.youtube.com m.youtube.com youtu.be music.youtube.com
        """.trimIndent()

        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("ADB Link Verification Commands", commands)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(this, R.string.adb_commands_copied, Toast.LENGTH_SHORT).show()
    }
}
