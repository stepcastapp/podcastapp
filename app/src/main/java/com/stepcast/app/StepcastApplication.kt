package com.stepcast.app

import android.app.Application
import com.stepcast.app.data.ItunesSearch
import com.stepcast.app.data.PodcastRepository
import com.stepcast.app.data.StepcastDatabase
import com.stepcast.app.sync.RefreshWorker
import kotlinx.coroutines.launch

class StepcastApplication : Application(), coil.ImageLoaderFactory {

    // cap the artwork cache — with hundreds of podcasts the default (25%
    // of heap) crowds out refresh + download buffers
    override fun newImageLoader(): coil.ImageLoader =
        coil.ImageLoader.Builder(this)
            .memoryCache {
                coil.memory.MemoryCache.Builder(this).maxSizePercent(0.15).build()
            }
            // artwork must survive airplane mode: see ENGINEERING_NOTES
            // "Coil / artwork". Explicit, roomy disk cache (same directory
            // Coil's default used, so existing entries are kept)…
            .diskCache {
                coil.disk.DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(ARTWORK_DISK_CACHE_BYTES)
                    .build()
            }
            // …and read it WITHOUT consulting the image host's HTTP cache
            // headers. With them respected, any cached art the CDN marked
            // stale (no-cache, max-age=0, a short max-age — common) forces
            // a network revalidation first; offline that request fails and
            // Coil shows nothing even though the bytes are on disk.
            // Podcast art at a given URL effectively never changes.
            .respectCacheHeaders(false)
            // shared pool + the app's User-Agent (some art hosts 403 the
            // bare okhttp one)
            .okHttpClient { com.stepcast.app.data.Http.api }
            .crossfade(true)
            .build()


    lateinit var repository: PodcastRepository
        private set
    lateinit var search: ItunesSearch
        private set

    override fun onCreate() {
        super.onCreate()
        installCrashCapture()
        com.stepcast.app.data.PlaybackJournal.init(this)
        com.stepcast.app.data.AppSettings.init(this)
        com.stepcast.app.data.ListenStats.init(this)
        com.stepcast.app.ui.theme.ThemePrefs.init(this)
        val db = StepcastDatabase.get(this)
        repository = PodcastRepository(db, this)
        search = ItunesSearch()
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            runCatching { repository.repairLegacyNullStrings() }
            // force-stops can strand episodes in "downloading" with no
            // matching WorkManager job — flip those to FAILED so Retry works
            runCatching {
                com.stepcast.app.download.DownloadWorker
                    .reconcileOrphans(this@StepcastApplication)
            }
            // the v24 upgrade creates the show-notes search index empty;
            // fill it once, off the launch path (new rows index themselves)
            val flags = getSharedPreferences("stepcast_flags", MODE_PRIVATE)
            // the storage limit used to record its refusals as FAILED
            // downloads, which auto-download then skipped for good
            if (!flags.getBoolean("limitFailuresReset", false)) {
                runCatching { repository.resetSingleFailures() }
                    .onSuccess { flags.edit().putBoolean("limitFailuresReset", true).apply() }
            }
            if (!flags.getBoolean("ftsBuilt", false)) {
                runCatching { repository.rebuildSearchIndex() }
                    .onSuccess { flags.edit().putBoolean("ftsBuilt", true).apply() }
            }
        }
        RefreshWorker.schedulePeriodic(this)
        com.stepcast.app.sync.SyncWorker.schedule(this)
        if (com.stepcast.app.data.AppSettings.autoBackupFolder != null) {
            com.stepcast.app.sync.AutoBackupWorker.schedule(this)
        }
        // launcher shortcuts + the SmartPlays widget track the SmartPlay list
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Default).launch {
            repository.smartPlays.collect { plays ->
                SmartPlayShortcuts.publish(this@StepcastApplication, plays)
                // full publisher, not a bare updateAll(): widgets render from
                // their per-widget Glance state, which only the publisher
                // seeds — a bare poke re-composes from stale/empty state
                runCatching {
                    com.stepcast.app.widget.updateAllStepcastWidgets(
                        this@StepcastApplication
                    )
                }
            }
        }
    }

    /**
     * Writes any uncaught exception's stack to files/last_crash.txt before
     * the process dies, so Settings can share it — a crash loop stops being
     * a black box.
     */
    private fun installCrashCapture() {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                java.io.File(filesDir, "last_crash.txt").writeText(
                    "Stepcast crash at ${java.util.Date()}\n" +
                        "thread: ${thread.name}\n\n" +
                        android.util.Log.getStackTraceString(throwable)
                )
            }
            previous?.uncaughtException(thread, throwable)
        }
    }
}
