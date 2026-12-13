package com.android.systemmusic.voice

import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.RemoteException
import android.util.Log
import com.myServer.ISystemController
import com.myServer.IVoiceCommandCallback

class VoiceCommandReceiverService : Service() {

    private lateinit var dispatcher: VoiceCommandDispatcher
    private var controller: ISystemController? = null
    private var registered = false
    private val mainHandler = Handler(Looper.getMainLooper())
    private var retryCount = 0

    private val callback = object : IVoiceCommandCallback.Stub() {
        override fun onVoiceCommand(jsonCommand: String) {
            Log.i(TAG, ">>> onVoiceCommand from system_server: $jsonCommand")
            val result = dispatcher.execute(jsonCommand)
            Log.i(TAG, "<<< dispatch result: $result")
        }
    }

    override fun onCreate() {
        super.onCreate()
        Log.i(TAG, "========== onCreate: process=${android.os.Process.myPid()} ==========")
        dispatcher = VoiceCommandDispatcher(this)
        tryConnect()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.i(TAG, "onStartCommand: action=${intent?.action}, flags=$flags, startId=$startId, registered=$registered")
        if (!registered) {
            retryCount = 0
            mainHandler.removeCallbacksAndMessages(null)
            tryConnect()
        }
        return START_STICKY
    }

    private fun tryConnect() {
        Log.i(TAG, "tryConnect #${retryCount + 1}: looking up $CONTROLLER_SERVICE_NAME")
        try {
            val smClass = Class.forName("android.os.ServiceManager")
            val getService = smClass.getMethod("getService", String::class.java)
            val binder = getService.invoke(null, CONTROLLER_SERVICE_NAME)

            Log.i(TAG, "tryConnect: binder=$binder, binderType=${binder?.javaClass?.name ?: "null"}")

            if (binder == null) {
                Log.w(TAG, "tryConnect: $CONTROLLER_SERVICE_NAME not found in ServiceManager (system_server not ready yet)")
                scheduleRetry()
                return
            }

            controller = ISystemController.Stub.asInterface(binder as IBinder)
            if (controller == null) {
                Log.e(TAG, "tryConnect: asInterface returned null")
                scheduleRetry()
                return
            }

            Log.i(TAG, "tryConnect: got ISystemController, registering callback...")
            controller!!.registerCallback(callback)
            registered = true
            retryCount = 0
            Log.i(TAG, "========== CONNECTED: callback registered with system_server ==========")
        } catch (e: RemoteException) {
            Log.w(TAG, "tryConnect: registerCallback RemoteException: ${e.message}", e)
            scheduleRetry()
        } catch (e: ClassNotFoundException) {
            Log.e(TAG, "tryConnect: ServiceManager class not found: ${e.message}", e)
            scheduleRetry()
        } catch (e: NoSuchMethodException) {
            Log.e(TAG, "tryConnect: getService method not found: ${e.message}", e)
            scheduleRetry()
        } catch (e: Exception) {
            Log.e(TAG, "tryConnect: unexpected error: ${e.javaClass.name} - ${e.message}", e)
            scheduleRetry()
        }
    }

    private fun scheduleRetry() {
        val delay = RETRY_INTERVAL * (retryCount.coerceAtMost(MAX_RETRY_INTERVAL_STEPS) + 1)
        retryCount++
        Log.i(TAG, "scheduleRetry: attempt=$retryCount, delay=${delay}ms, maxRetries=$MAX_RETRIES")
        if (retryCount > MAX_RETRIES) {
            Log.w(TAG, "scheduleRetry: exceeded $MAX_RETRIES retries, continuing at max interval")
        }
        mainHandler.postDelayed({ tryConnect() }, delay.toLong())
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        Log.i(TAG, "onDestroy")
        mainHandler.removeCallbacksAndMessages(null)
        dispatcher.destroy()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "VoiceCmdReceiver"
        private const val CONTROLLER_SERVICE_NAME = "com.myServer.ISystemController/default"
        private const val RETRY_INTERVAL = 3000L
        private const val MAX_RETRY_INTERVAL_STEPS = 10   // max delay = 10 * 3 = 30s
        private const val MAX_RETRIES = 20                 // keep retrying at max interval
    }
}
