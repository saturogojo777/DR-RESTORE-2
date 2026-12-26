package com.drrestore.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.drrestore.app.nav.DrRestoreApp
import com.drrestore.app.ui.theme.DRRestoreTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.drrestore.app.data.ObservedStore.init(applicationContext)
        com.drrestore.app.restore.RestoreHistory.init(applicationContext)
        com.drrestore.app.sms.SmsStore.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            DRRestoreTheme {
                DrRestoreApp()
            }
        }
    }
}
