package com.google.android.youtube

import android.app.Activity
import android.os.Bundle
import android.widget.Toast

class BridgeActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val targetUri = BridgeRouter.extractYoutubeUri(intent)
        if (targetUri != null) {
            BridgeRouter.forwardToStreamTube(this, targetUri)
        } else {
            Toast.makeText(this, "No valid YouTube link found", Toast.LENGTH_SHORT).show()
        }

        finish()
    }
}
