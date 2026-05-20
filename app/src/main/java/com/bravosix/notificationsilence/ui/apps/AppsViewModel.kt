package com.bravosix.notificationsilence.ui.apps

import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bravosix.notificationsilence.App
import com.bravosix.notificationsilence.data.model.BlockedApp
import com.bravosix.notificationsilence.data.model.BlockedCategory
import com.bravosix.notificationsilence.data.model.appCategoryToKey
import com.bravosix.notificationsilence.data.model.keyToCategoryLabel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class InstalledApp(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap,
    val categoryKey: String
)

class AppsViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as App).repository

    val blockedApps: StateFlow<List<BlockedApp>> = repo.blockedApps
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val blockedCategories: StateFlow<List<BlockedCategory>> = repo.blockedCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _installedApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    val installedApps: StateFlow<List<InstalledApp>> = _installedApps.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredApps: StateFlow<List<InstalledApp>> =
        combine(_installedApps, _searchQuery) { apps, query ->
            if (query.isBlank()) apps
            else apps.filter { it.label.contains(query, ignoreCase = true) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val availableCategoryKeys: StateFlow<List<String>> = _installedApps
        .map { apps -> apps.map { it.categoryKey }.distinct().sorted() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        loadInstalledApps()
    }

    private fun loadInstalledApps() {
        viewModelScope.launch(Dispatchers.IO) {
            val pm = getApplication<App>().packageManager
            val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }

            val apps = pm.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
                .mapNotNull { resolveInfo ->
                    val info = resolveInfo.activityInfo?.applicationInfo ?: return@mapNotNull null
                    if ((info.flags and ApplicationInfo.FLAG_SYSTEM) != 0) return@mapNotNull null

                    runCatching {
                        val drawable = pm.getApplicationIcon(info.packageName)
                        InstalledApp(
                            packageName = info.packageName,
                            label       = pm.getApplicationLabel(info).toString(),
                            icon        = drawable.toImageBitmap(),
                            categoryKey = appCategoryToKey(info.category)
                        )
                    }.getOrNull()
                }
                .distinctBy { it.packageName }
                .sortedBy { it.label }
            _installedApps.value = apps
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    /** Activa o desactiva el bloqueo de una app (toggle). */
    fun setBlocked(app: InstalledApp, blocked: Boolean) {
        viewModelScope.launch {
            if (blocked) {
                repo.setBlockedApp(
                    BlockedApp(packageName = app.packageName, label = app.label, isEnabled = true)
                )
            } else {
                repo.removeBlockedApp(app.packageName)
            }
        }
    }

    fun setBlockedCategory(key: String, blocked: Boolean) {
        viewModelScope.launch {
            if (blocked) {
                repo.setBlockedCategory(
                    BlockedCategory(key = key, label = keyToCategoryLabel(key), isEnabled = true)
                )
            } else {
                repo.removeBlockedCategory(key)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Utilidad: Drawable → ImageBitmap (tamaño normalizado 48 × 48 px)
// ---------------------------------------------------------------------------
private fun Drawable.toImageBitmap(): ImageBitmap {
    val size = 96  // px — resolución interna suficiente para la UI
    val bm = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bm)
    setBounds(0, 0, size, size)
    draw(canvas)
    return bm.asImageBitmap()
}
