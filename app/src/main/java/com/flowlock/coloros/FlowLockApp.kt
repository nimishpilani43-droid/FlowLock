package com.flowlock.coloros

import android.app.Application
import com.flowlock.coloros.core.SettingsEngine
import com.flowlock.coloros.core.ShizukuManager
import com.flowlock.coloros.core.SnapshotStore

class FlowLockApp : Application() {

    lateinit var snapshotStore: SnapshotStore
        private set

    lateinit var shizukuManager: ShizukuManager
        private set

    lateinit var settingsEngine: SettingsEngine
        private set

    override fun onCreate() {
        super.onCreate()
        snapshotStore = SnapshotStore(this)
        shizukuManager = ShizukuManager(this)
        shizukuManager.register()
        settingsEngine = SettingsEngine(this, shizukuManager, snapshotStore)
    }

    override fun onTerminate() {
        shizukuManager.unregister()
        super.onTerminate()
    }
}
