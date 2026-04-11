package com.guardian.track.provider

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import com.guardian.track.data.local.database.GuardianDatabase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.runBlocking

class EmergencyContactProvider : ContentProvider() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface EmergencyContactProviderEntryPoint {
        fun database(): GuardianDatabase
    }

    private lateinit var database: GuardianDatabase

    companion object {
        const val AUTHORITY = "com.guardian.track.provider"
        const val PATH_CONTACTS = "emergency_contacts"

        private const val CODE_CONTACTS = 1

        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, PATH_CONTACTS, CODE_CONTACTS)
        }
    }

    override fun onCreate(): Boolean {
        context?.let { ctx ->
            val entryPoint = EntryPointAccessors.fromApplication(
                ctx.applicationContext,
                EmergencyContactProviderEntryPoint::class.java
            )
            database = entryPoint.database()
        }
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        return when (uriMatcher.match(uri)) {
            CODE_CONTACTS -> {
                runBlocking {
                    val contacts = database.emergencyContactDao().getAllContactsOnce()
                    val cursor = MatrixCursor(arrayOf("_id", "name", "phone_number"))
                    contacts.forEach { contact ->
                        cursor.addRow(arrayOf(contact.id, contact.name, contact.phoneNumber))
                    }
                    cursor
                }
            }

            else -> null
        }
    }

    override fun getType(uri: Uri): String? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = 0
}
