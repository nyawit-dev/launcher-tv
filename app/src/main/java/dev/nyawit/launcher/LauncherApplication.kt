package dev.nyawit.launcher

import android.app.Application
import android.content.ComponentCallbacks2
import dev.nyawit.launcher.di.AppGraph

/** Holds the process's single [AppGraph], created on first use. */
class LauncherApplication : Application() {

    @Volatile
    private var graphInitialized = false

    val graph: AppGraph by lazy {
        AppGraph(this).also { graphInitialized = true }
    }

    override fun onCreate() {
        super.onCreate()
        installLocalCrashLog()
    }

    private fun installLocalCrashLog() {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching {
                val dir = java.io.File(filesDir, "crash-logs").apply { mkdirs() }
                val stamp = java.text.SimpleDateFormat("yyyyMMdd-HHmmss", java.util.Locale.US)
                    .format(java.util.Date())
                java.io.File(dir, "crash-$stamp.txt").writeText(
                    android.util.Log.getStackTraceString(error),
                )
                dir.listFiles()?.sortedByDescending { it.lastModified() }
                    ?.drop(5)?.forEach { it.delete() }
            }
            previous?.uncaughtException(thread, error)
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (!graphInitialized) return
        @Suppress("DEPRECATION")
        when (level) {
            ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW,
            ComponentCallbacks2.TRIM_MEMORY_COMPLETE,
            ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN,
            -> {
                graph.appArtworks.clearCache()
                graph.wallpaperImages.clearCache()
            }
        }
    }
}
