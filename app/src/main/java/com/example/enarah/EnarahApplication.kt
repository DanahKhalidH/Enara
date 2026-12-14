package com.example.enarah

import android.app.Application
import com.example.enarah.data.EnarahRepository
import com.example.enarah.data.local.EnarahDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

// Creates the Room database and the repository once for the whole app.
class EnarahApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: EnarahDatabase by lazy { EnarahDatabase.getDatabase(this) }

    val repository: EnarahRepository by lazy { EnarahRepository(database) }

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            repository.seedIfEmpty()
        }
    }
}
