package kz.aitu.bookly.util

import android.util.Log
import kz.aitu.bookly.BuildConfig

object AppLogger {
    private const val TAG = "BooklyApp"

    fun d(message: String, tag: String = TAG) {
        if (BuildConfig.ENABLE_LOGS) {
            Log.d(tag, message)
        }
    }

    fun e(message: String, throwable: Throwable? = null, tag: String = TAG) {
        if (BuildConfig.ENABLE_LOGS) {
            Log.e(tag, message, throwable)
        }
    }

    fun i(message: String, tag: String = TAG) {
        if (BuildConfig.ENABLE_LOGS) {
            Log.i(tag, message)
        }
    }
}
