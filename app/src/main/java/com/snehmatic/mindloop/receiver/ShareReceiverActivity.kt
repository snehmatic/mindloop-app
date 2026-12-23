package com.snehmatic.mindloop.receiver

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.snehmatic.mindloop.core.MindloopBridge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Handles Android Share Sheet (ACTION_SEND text/plain) so any snippet or link
 * from another app lands straight into Mindloop Quick Dumps in one tap.
 */
class ShareReceiverActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val text = if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            intent.getStringExtra(Intent.EXTRA_TEXT)?.trim().orEmpty()
        } else {
            ""
        }

        if (text.isEmpty()) {
            finish()
            return
        }

        CoroutineScope(Dispatchers.Main).launch {
            MindloopBridge.createDump(text)
                .onSuccess {
                    Toast.makeText(this@ShareReceiverActivity, "Saved to Mindloop Quick Dump", Toast.LENGTH_SHORT).show()
                }
                .onFailure {
                    Toast.makeText(this@ShareReceiverActivity, "Could not save: ${it.message}", Toast.LENGTH_SHORT).show()
                }
            finish()
        }
    }
}
