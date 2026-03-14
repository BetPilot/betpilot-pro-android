@file:Suppress("SameParameterValue")

package com.example.betpilot

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig
import kotlinx.coroutines.delay
import java.io.File
import java.net.URL

class UpdateActivity : ComponentActivity() {

    private var downloadId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Apply a Dark Color Scheme to match the rest of the app's theme
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    UpdateScreen()
                }
            }
        }
    }

    @Composable
    fun UpdateScreen() {
        val context = remember { this }
        var status by remember { mutableStateOf("Checking for updates...") }
        var isDownloading by remember { mutableStateOf(false) }
        var isRefreshing by remember { mutableStateOf(false) }
        var downloadedUri by remember { mutableStateOf<Uri?>(null) }
        var checkKey by remember { mutableStateOf(0) }

        var updateUrl by remember { mutableStateOf(FRC.latestApkUrl) }
        val currentVersion = BuildConfig.VERSION_NAME

        val latestVersion = remember(updateUrl) {
            val regex = "v\\d+\\.\\d+".toRegex()
            regex.find(updateUrl)?.value ?: "Unknown"
        }

        val fileName = remember(updateUrl) {
            try {
                URL(updateUrl).path.substringAfterLast("/")
            } catch (e: Exception) {
                ""
            }
        }

        LaunchedEffect(checkKey) {
            if (checkKey > 0) {
                isRefreshing = true
                status = "Fetching latest configuration..."
                Firebase.remoteConfig.fetchAndActivate().addOnCompleteListener {
                    updateUrl = FRC.latestApkUrl
                    isRefreshing = false
                    checkUpdate(updateUrl, currentVersion, latestVersion) { s, uri, downloading ->
                        status = s
                        downloadedUri = uri
                        isDownloading = downloading
                    }
                }
            } else {
                checkUpdate(updateUrl, currentVersion, latestVersion) { s, uri, downloading ->
                    status = s
                    downloadedUri = uri
                    isDownloading = downloading
                }
            }
        }

        LaunchedEffect(isDownloading) {
            if (isDownloading) {
                while (isDownloading) {
                    val progress = getDownloadProgress(downloadId)
                    if (progress >= 0) {
                        status = "Downloading... $progress%"
                    } else if (progress == -1 && (status == "New update found!" || status == "Checking for updates...")) {
                        status = "Downloading..."
                    }
                    delay(1000)
                }
            }
        }

        // Properly handle BroadcastReceiver registration/unregistration
        DisposableEffect(isDownloading) {
            if (isDownloading) {
                val onComplete = object : BroadcastReceiver() {
                    override fun onReceive(context: Context?, intent: Intent?) {
                        val id = intent?.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
                        if (id == downloadId) {
                            val finalStatus = getDownloadStatus(id)
                            if (finalStatus == DownloadManager.STATUS_SUCCESSFUL) {
                                status = "Download complete!"
                                isDownloading = false
                                val uri = getDownloadedFileUri(updateUrl)
                                if (uri != null) {
                                    downloadedUri = uri
                                    Toast.makeText(context, "Update downloaded. Ready to install.", Toast.LENGTH_SHORT).show()
                                } else {
                                    status = "Download failed: file not found"
                                    Toast.makeText(context, "Downloaded file not found.", Toast.LENGTH_SHORT).show()
                                }
                            } else if (finalStatus == DownloadManager.STATUS_FAILED) {
                                status = "Download failed."
                                isDownloading = false
                                downloadedUri = null
                                Toast.makeText(context, "Download failed. Please try again.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
                context.registerReceiver(onComplete, IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE))
                onDispose {
                    context.unregisterReceiver(onComplete)
                }
            } else {
                onDispose {}
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = if (downloadedUri != null) Icons.Default.SystemUpdate else Icons.Default.CloudDownload,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = status,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        VersionItem("Current", currentVersion)
                        VersionItem("Latest", latestVersion)
                    }

                    if (fileName.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = fileName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            if (isDownloading || isRefreshing) {
                CircularProgressIndicator(strokeWidth = 4.dp)
                if (isDownloading) {
                    Spacer(modifier = Modifier.height(24.dp))
                    OutlinedButton(
                        onClick = {
                            val downloadManager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
                            downloadManager.remove(downloadId)
                            isDownloading = false
                            status = "Download cancelled"
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "Cancel Download")
                    }
                }
            } else {
                if (downloadedUri != null) {
                    Button(
                        onClick = { installApk(downloadedUri!!) },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "Install Now", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = {
                            deleteDownloadedFile(updateUrl)
                            downloadedUri = null
                            checkKey++
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "Clear Cache & Redownload")
                    }
                } else {
                    Button(
                        onClick = { checkKey++ },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "Check for Update", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    @Composable
    fun VersionItem(label: String, version: String) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = version,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }

    private fun checkUpdate(url: String, currentVersion: String, latestVersion: String, onResult: (String, Uri?, Boolean) -> Unit) {
        if (isVersionLower(currentVersion, latestVersion)) {
            val (downloadStatus, id) = getDownloadStatus(url)
            when (downloadStatus) {
                DownloadManager.STATUS_SUCCESSFUL -> {
                    val uri = getDownloadedFileUri(url)
                    if (uri != null) {
                        onResult("Update ready to install!", uri, false)
                    } else {
                        // Stale entry in DownloadManager but file is missing
                        deleteDownloadedFile(url)
                        onResult("Downloading...", null, true)
                        downloadUpdate(url, onResult)
                    }
                }
                DownloadManager.STATUS_RUNNING, DownloadManager.STATUS_PENDING, DownloadManager.STATUS_PAUSED -> {
                    downloadId = id
                    onResult("Downloading...", null, true)
                }
                else -> {
                    onResult("Downloading...", null, true)
                    downloadUpdate(url, onResult)
                }
            }
        } else {
            onResult("You're already on latest version", null, false)
        }
    }

    private fun isVersionLower(current: String, latest: String): Boolean {
        if (latest == "Unknown") return false
        try {
            val c = current.removePrefix("v").split(".")
            val l = latest.removePrefix("v").split(".")
            
            for (i in 0 until maxOf(c.size, l.size)) {
                val currSeg = c.getOrNull(i)?.toIntOrNull() ?: 0
                val lateSeg = l.getOrNull(i)?.toIntOrNull() ?: 0
                
                if (lateSeg > currSeg) return true
                if (currSeg > lateSeg) return false
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return false
    }

    @SuppressLint("Range")
    private fun getDownloadStatus(url: String): Pair<Int, Long> {
        val downloadManager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
        val query = DownloadManager.Query()
        val cursor = downloadManager.query(query)
        var result = Pair(-1, -1L)
        if (cursor != null && cursor.moveToFirst()) {
            val uriIdx = cursor.getColumnIndex(DownloadManager.COLUMN_URI)
            val statusIdx = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
            val idIdx = cursor.getColumnIndex(DownloadManager.COLUMN_ID)
            do {
                if (cursor.getString(uriIdx) == url) {
                    val status = cursor.getInt(statusIdx)
                    val id = cursor.getLong(idIdx)
                    // Prefer successful ones, or the latest one (higher ID)
                    if (status == DownloadManager.STATUS_SUCCESSFUL) {
                        cursor.close()
                        return Pair(status, id)
                    }
                    if (id > result.second) {
                        result = Pair(status, id)
                    }
                }
            } while (cursor.moveToNext())
            cursor.close()
        }
        return result
    }

    @SuppressLint("Range")
    private fun getDownloadStatus(id: Long): Int {
        val downloadManager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
        val query = DownloadManager.Query().setFilterById(id)
        val cursor = downloadManager.query(query)
        var status = -1
        if (cursor != null && cursor.moveToFirst()) {
            status = cursor.getInt(cursor.getColumnIndex(DownloadManager.COLUMN_STATUS))
            cursor.close()
        }
        return status
    }

    @SuppressLint("Range")
    private fun getDownloadProgress(id: Long): Int {
        if (id == -1L) return -1
        val downloadManager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
        val query = DownloadManager.Query().setFilterById(id)
        val cursor = downloadManager.query(query)
        var progress = -1
        if (cursor != null && cursor.moveToFirst()) {
            val bytesDownloadedIdx = cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
            val bytesTotalIdx = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
            if (bytesDownloadedIdx != -1 && bytesTotalIdx != -1) {
                val bytesDownloaded = cursor.getInt(bytesDownloadedIdx)
                val bytesTotal = cursor.getInt(bytesTotalIdx)
                if (bytesTotal > 0) {
                    progress = (bytesDownloaded * 100L / bytesTotal).toInt()
                }
            }
        }
        cursor?.close()
        return progress
    }

    private fun deleteDownloadedFile(url: String) {
        try {
            val fileName = URL(url).path.substringAfterLast("/")
            val file = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName)
            if (file.exists()) {
                file.delete()
            }
            
            // Also remove from DownloadManager to clear DB entry
            val downloadManager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
            val query = DownloadManager.Query()
            val cursor = downloadManager.query(query)
            if (cursor != null && cursor.moveToFirst()) {
                val uriIdx = cursor.getColumnIndex(DownloadManager.COLUMN_URI)
                val idIdx = cursor.getColumnIndex(DownloadManager.COLUMN_ID)
                do {
                    if (cursor.getString(uriIdx) == url) {
                        downloadManager.remove(cursor.getLong(idIdx))
                    }
                } while (cursor.moveToNext())
                cursor.close()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun downloadUpdate(url: String, onResult: (String, Uri?, Boolean) -> Unit) {
        try {
            val fileName = URL(url).path.substringAfterLast("/")
            val request = DownloadManager.Request(Uri.parse(url))
                .setTitle(fileName)
                .setDescription("Downloading new version...")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)

            val downloadManager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
            downloadId = downloadManager.enqueue(request)
        } catch (e: Exception) {
            e.printStackTrace()
            onResult("Failed to start download: ${e.localizedMessage}", null, false)
        }
    }

    private fun getDownloadedFileUri(url: String): Uri? {
        return try {
            val fileName = URL(url).path.substringAfterLast("/")
            val file = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName)
            if (file.exists()) {
                FileProvider.getUriForFile(this, "${applicationContext.packageName}.fileprovider", file)
            } else null
        } catch (e: Exception) {
            null
        }
    }

    private fun installApk(apkUri: Uri) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(intent)
    }
}
