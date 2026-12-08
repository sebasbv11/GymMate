package com.jsbv99.gymmate.ui.updates

import android.content.Intent
import android.net.Uri
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.URL
import javax.inject.Inject

internal fun updateCode(tag: String): Long? =
    Regex("gymmate-v([1-9][0-9]*)").matchEntire(tag)?.groupValues?.get(1)?.toLongOrNull()

@HiltViewModel
class UpdateViewModel @Inject constructor() : ViewModel() {
    private val mutableUpdate = MutableStateFlow<Long?>(null)
    val update = mutableUpdate.asStateFlow()

    fun check(currentCode: Long) {
        viewModelScope.launch {
            mutableUpdate.value = withContext(Dispatchers.IO) {
                runCatching {
                    val connection = URL("https://api.github.com/repos/sebasbv11/GymMate/releases?per_page=100")
                        .openConnection().apply { connectTimeout = 5000; readTimeout = 5000 }
                    val releases = JSONArray(connection.getInputStream().bufferedReader().use { it.readText() })
                    (0 until releases.length()).mapNotNull { index ->
                        val release = releases.getJSONObject(index)
                        val assets = release.getJSONArray("assets")
                        val hasApk = (0 until assets.length()).any { assets.getJSONObject(it).optString("name") == "GymMate-prueba.apk" }
                        updateCode(release.optString("tag_name"))?.takeIf { hasApk && !release.optBoolean("draft") && it > currentCode }
                    }.maxOrNull()
                }.getOrNull()
            }
        }
    }

    fun dismiss() { mutableUpdate.value = null }
}

@Composable
fun UpdateNotice(viewModel: UpdateViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val update by viewModel.update.collectAsStateWithLifecycle()
    androidx.compose.runtime.LaunchedEffect(Unit) {
        val code = context.packageManager.getPackageInfo(context.packageName, 0).longVersionCode
        viewModel.check(code)
    }
    update?.let { code ->
        AlertDialog(
            onDismissRequest = viewModel::dismiss,
            title = { Text("Actualización disponible") },
            text = { Text("Hay una nueva versión de GymMate. Puedes descargarla ahora o continuar usando la aplicación.") },
            confirmButton = {
                TextButton(onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/sebasbv11/GymMate/releases/tag/gymmate-v$code"))
                    runCatching { context.startActivity(intent) }
                    viewModel.dismiss()
                }) { Text("Ver actualización") }
            },
            dismissButton = { TextButton(onClick = viewModel::dismiss) { Text("Ahora no") } }
        )
    }
}
