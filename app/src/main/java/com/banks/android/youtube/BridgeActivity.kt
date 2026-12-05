package com.banks.android.youtube

import android.app.Activity
import android.os.Bundle
import android.widget.Toast

class BridgeActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val routeHandled = BridgeRouter.handleIntent(this, intent)
        if (!routeHandled) {
            Toast.makeText(this, "Unable to route YouTube link", Toast.LENGTH_SHORT).show()
        }
        finish()
    }
}
