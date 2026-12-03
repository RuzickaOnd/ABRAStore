package eu.demo.abrastore.core.util

import android.util.Log
import eu.demo.abrastore.BuildConfig

/** The only logging entry point. Silent in release builds; never pass PII, passwords or tokens. */
object AppLogger {
    fun d(tag: String, message: String) {
        if (BuildConfig.DEBUG) Log.d(tag, message)
    }

    fun w(tag: String, message: String, throwable: Throwable? = null) {
        if (BuildConfig.DEBUG) Log.w(tag, message, throwable)
    }
}
