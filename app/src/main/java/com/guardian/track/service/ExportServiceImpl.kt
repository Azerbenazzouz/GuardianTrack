package com.guardian.track.service

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.documentfile.provider.DocumentFile
import com.guardian.track.data.local.entity.IncidentEntity
import com.guardian.track.data.remote.NetworkResult
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ExportServiceImpl(
    private val context: Context
) : ExportService {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    private val fileNameFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())

    override suspend fun exportIncidentsAsCSV(
        incidents: List<IncidentEntity>
    ): NetworkResult<String> {
        return try {
            val fileName = "GuardianTrack_${fileNameFormat.format(Date())}.csv"
            val content = buildCsvContent(incidents)

            val uri = saveFileToDocuments(fileName, content, "text/csv")
            if (uri != null) {
                Log.d("Export","CSV export saved: $uri")
                NetworkResult.Success(uri)
            } else {
                NetworkResult.Error("Failed to save CSV file")
            }
        } catch (e: Exception) {
            Log.e("export", "CSV export failed : " + e.message)
            NetworkResult.Error("Export error: ${e.message}")
        }
    }

    override suspend fun exportIncidentsAsTXT(
        incidents: List<IncidentEntity>
    ): NetworkResult<String> {
        return try {
            val fileName = "GuardianTrack_${fileNameFormat.format(Date())}.txt"
            val content = buildTxtContent(incidents)

            val uri = saveFileToDocuments(fileName, content, "text/plain")
            if (uri != null) {
                Log.d("export","TXT export saved: $uri")
                NetworkResult.Success(uri)
            } else {
                NetworkResult.Error("Failed to save TXT file")
            }
        } catch (e: Exception) {
            Log.e("export", "TXT export failed" + e.message)
            NetworkResult.Error("Export error: ${e.message}")
        }
    }

    private fun buildCsvContent(incidents: List<IncidentEntity>): String {
        val sb = StringBuilder()
        sb.append("Date,Heure,Type,Latitude,Longitude,Statut_Sync\n")
        
        incidents.forEach { incident ->
            val date = dateFormat.format(Date(incident.timestamp))
            val parts = date.split(" ")
            val syncStatus = if (incident.isSynced) "Synced" else "Pending"
            
            sb.append("${parts[0]},${parts[1]},${incident.type},${incident.latitude},${incident.longitude},$syncStatus\n")
        }
        
        return sb.toString()
    }

    private fun buildTxtContent(incidents: List<IncidentEntity>): String {
        val sb = StringBuilder()
        sb.append("=== GuardianTrack Incident Log ===\n")
        sb.append("Export Date: ${dateFormat.format(Date())}\n")
        sb.append("Total Incidents: ${incidents.size}\n")
        sb.append("=================================\n\n")

        incidents.forEach { incident ->
            val date = dateFormat.format(Date(incident.timestamp))
            val syncStatus = if (incident.isSynced) "Synced" else "Pending Sync"
            
            sb.append("Incident #${incident.id}\n")
            sb.append("  Date/Time: $date\n")
            sb.append("  Type: ${incident.type}\n")
            sb.append("  Location: Lat=${incident.latitude}, Lon=${incident.longitude}\n")
            sb.append("  Sync Status: $syncStatus\n")
            sb.append("\n")
        }

        return sb.toString()
    }

    private suspend fun saveFileToDocuments(
        fileName: String,
        content: String,
        mimeType: String
    ): String? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Use MediaStore for API 30+
            saveViaMediaStore(fileName, content, mimeType)
        } else {
            // Use legacy Documents folder for older APIs
            saveLegacy(fileName, content)
        }
    }

    private suspend fun saveViaMediaStore(
        fileName: String,
        content: String,
        mimeType: String
    ): String? {
        return try {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS)
            }

            val uri = context.contentResolver.insert(
                MediaStore.Files.getContentUri("external"),
                contentValues
            )

            if (uri != null) {
                context.contentResolver.openOutputStream(uri)?.use { output ->
                    output.write(content.toByteArray())
                    output.flush()
                }
                uri.toString()
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("export","MediaStore save failed" + e.message)
            null
        }
    }

    private suspend fun saveLegacy(fileName: String, content: String): String? {
        return try {
            val documentsDir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
                "GuardianTrack"
            )
            documentsDir.mkdirs()

            val file = File(documentsDir, fileName)
            file.writeText(content)
            file.absolutePath
        } catch (e: Exception) {
            Log.e("export", "Legacy save failed : " + e.message)
            null
        }
    }
}
