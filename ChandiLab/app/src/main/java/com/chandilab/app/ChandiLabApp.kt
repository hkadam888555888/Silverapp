package com.chandilab.app

import android.app.Application
import com.chandilab.app.data.db.ChandiLabDatabase
import com.chandilab.app.data.prefs.SettingsStore
import com.chandilab.app.data.repository.ChandiLabRepository
import com.chandilab.app.util.BackupManager
import com.chandilab.app.util.CsvExporter
import com.chandilab.app.util.ImageStorageManager
import com.chandilab.app.util.PdfReportGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(app: Application) {
    val database: ChandiLabDatabase = ChandiLabDatabase.getInstance(app)
    val settingsStore: SettingsStore = SettingsStore(app)
    val imageStorage: ImageStorageManager = ImageStorageManager(app)
    val pdfGenerator: PdfReportGenerator = PdfReportGenerator(app)
    val csvExporter: CsvExporter = CsvExporter()
    val repository: ChandiLabRepository = ChandiLabRepository(database, settingsStore, imageStorage)
    val backupManager: BackupManager = BackupManager(app, database, settingsStore, imageStorage)
}

class ChandiLabApp : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            container.repository.ensureSeedDataIfFirstLaunch()
        }
    }
}
