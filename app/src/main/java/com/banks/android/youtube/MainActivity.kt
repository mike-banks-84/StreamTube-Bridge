package com.banks.android.youtube

import android.content.Intent
import android.net.Uri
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

        setupButtons()
    }

    private fun setupButtons() {
        binding.btnOpenDefaultLinks.setOnClickListener {
            val intent = Intent(Settings.ACTION_APP_OPEN_BY_DEFAULT_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
            }
            startActivity(intent)
        }

        binding.btnTestBridge.setOnClickListener {
            val launched = BridgeRouter.routeIntent(
                this,
                Intent(Intent.ACTION_VIEW, Uri.parse("https://youtube.com"))
            )
            if (!launched) {
                Toast.makeText(this, "StreamTube is not installed", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
