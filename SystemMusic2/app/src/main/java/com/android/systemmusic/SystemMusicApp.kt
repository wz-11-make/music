package com.android.systemmusic

import android.app.Application
import android.content.Intent
import android.util.Log
import com.android.systemmusic.voice.VoiceCommandReceiverService

class SystemMusicApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Log.i(TAG, "========== App onCreate: pid=${android.os.Process.myPid()}, starting VoiceCommandReceiverService ==========")
        startService(Intent(this, VoiceCommandReceiverService::class.java))
    }

    companion object {
        private const val TAG = "SystemMusicApp"
    }
}
