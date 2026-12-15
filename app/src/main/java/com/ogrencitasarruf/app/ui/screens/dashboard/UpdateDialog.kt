package com.ogrencitasarruf.app.ui.screens.dashboard

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.ogrencitasarruf.app.data.remote.UpdateCheckState
import ogrencitasarruf.kinderlinux.com.github.BuildConfig
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateDialog(
    updateState: UpdateCheckState,
    onDismiss: () -> Unit,
    onOpenBrowser: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    var isDownloading by remember { mutableStateOf(false) }
    var showNotes by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CloudDownload,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Güncelleme Mevcut",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            }

            when (updateState) {
                is UpdateCheckState.UpdateAvailable -> {
                    Text(
                        text = "Yeni sürüm var (v${updateState.latestVersion}). Güncelleyin.",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedButton(
                        onClick = { showNotes = !showNotes },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.Info, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (showNotes) "Sürüm Notlarını Gizle" else "Sürüm Notlarını Gör")
                    }

                    if (showNotes) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Neler Yeni:",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = updateState.releaseNotes,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            val apkUrl = updateState.apkDownloadUrl
                            if (apkUrl.startsWith("https://github.com/kinderlinux/ogrencitasarruf/")) {
                                isDownloading = true
                                Toast.makeText(context, "Güncelleme APK indiriliyor...", Toast.LENGTH_SHORT).show()
                                downloadAndInstallApk(context, apkUrl, updateState.latestVersion) {
                                    isDownloading = false
                                }
                            } else {
                                Toast.makeText(context, "Geçersiz indirme bağlantısı.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        enabled = !isDownloading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(if (isDownloading) "İndiriliyor..." else "Güncelle (İndir ve Kur)")
                    }

                    OutlinedButton(
                        onClick = { onOpenBrowser(updateState.releaseUrl) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Outlined.OpenInBrowser, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("GitHub Sürüm Sayfasını Aç")
                    }
                }
                is UpdateCheckState.UpToDate -> {
                    Text(
                        text = "Uygulamanız güncel (v${updateState.currentVersion}).",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                is UpdateCheckState.Error -> {
                    Text(
                        text = updateState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                else -> {
                    Text("Kontrol ediliyor...", style = MaterialTheme.typography.bodyMedium)
                }
            }

            TextButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Kapat")
            }
        }
    }
}

private fun downloadAndInstallApk(context: Context, downloadUrl: String, version: String, onFinished: () -> Unit) {
    try {
        val request = DownloadManager.Request(Uri.parse(downloadUrl)).apply {
            setTitle("Öğrenci Tasarruf v$version")
            setDescription("Güncelleme APK indiriliyor...")
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, "OgrenciTasarruf-v$version-debug.apk")
            allowScanningByMediaScanner()
        }

        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val downloadId = dm.enqueue(request)

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1)
                if (id == downloadId) {
                    try {
                        val downloadedUri = dm.getUriForDownloadedFile(downloadId)
                        val fileUri = downloadedUri ?: run {
                            val file = File(ctx.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "OgrenciTasarruf-v$version-debug.apk")
                            if (!file.exists()) null else FileProvider.getUriForFile(ctx, "${BuildConfig.APPLICATION_ID}.fileprovider", file)
                        }
                        if (fileUri != null) {
                            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                                setDataAndType(fileUri, "application/vnd.android.package-archive")
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            ctx.startActivity(installIntent)
                        }
                    } catch (e: Exception) {
                        Toast.makeText(ctx, "Kurulum başlatılamadı: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                    } finally {
                        try {
                            ctx.unregisterReceiver(this)
                        } catch (_: Exception) {}
                        // Kurulum işlemi tamamlandıktan sonra temizlik bir sonraki açılışta yapılır.
                        // Paket yükleyici dosyayı okurken silmemek için burada silme yapılmaz.
                        onFinished()
                    }
                }
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE), Context.RECEIVER_EXPORTED)
        } else {
            context.registerReceiver(receiver, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE))
        }
    } catch (e: Exception) {
        Toast.makeText(context, "İndirme başlatılamadı: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        onFinished()
    }
}
