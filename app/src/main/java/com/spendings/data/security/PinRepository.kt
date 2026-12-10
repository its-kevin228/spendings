package com.spendings.data.security

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import com.spendings.domain.security.PinHasher
import com.spendings.domain.security.PinRules
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Base64
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@Singleton
class PinRepository @Inject constructor(
    @ApplicationContext context: Context,
    private val hasher: PinHasher,
) {
    private val store = PreferenceDataStoreFactory.create(
        produceFile = { context.preferencesDataStoreFile("spendings_pin") },
    )

    val configured: Flow<Boolean> = store.data
        .map { prefs -> !prefs[KEY_HASH].isNullOrBlank() && !prefs[KEY_SALT].isNullOrBlank() }
        .distinctUntilChanged()

    suspend fun hasPin(): Boolean = configured.first()

    suspend fun save(pin: String) {
        require(PinRules.isValid(pin))
        val salt = hasher.newSalt()
        val hash = withContext(Dispatchers.Default) { hasher.hash(pin, salt) }
        store.edit { prefs ->
            prefs[KEY_SALT] = salt.encodeBase64()
            prefs[KEY_HASH] = hash.encodeBase64()
        }
    }

    suspend fun verify(pin: String): Boolean {
        if (!PinRules.isValid(pin)) return false
        val prefs = store.data.first()
        val salt = prefs[KEY_SALT]?.decodeBase64() ?: return false
        val expected = prefs[KEY_HASH]?.decodeBase64() ?: return false
        return withContext(Dispatchers.Default) { hasher.matches(pin, salt, expected) }
    }

    private fun ByteArray.encodeBase64(): String = Base64.getEncoder().withoutPadding().encodeToString(this)

    private fun String.decodeBase64(): ByteArray? = runCatching { Base64.getDecoder().decode(this) }.getOrNull()

    private companion object {
        val KEY_SALT = stringPreferencesKey("pin_salt")
        val KEY_HASH = stringPreferencesKey("pin_hash")
    }
}
