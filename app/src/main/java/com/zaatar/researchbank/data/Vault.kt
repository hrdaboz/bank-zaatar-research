package com.zaatar.researchbank.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.zaatar.researchbank.BuildConfig
import org.json.JSONObject
import java.io.File
import java.security.KeyStore
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class UserSession(
    val username: String,
    val token: String,
    val issuedAt: Long
)

interface SessionVault {
    fun saveLogin(username: String, password: String)
    fun loadSession(): UserSession?
    fun clear()
}

object VaultFactory {
    fun create(context: Context): SessionVault =
        if (BuildConfig.SECURITY_MODE == "vulnerable") {
            LegacyVault(context.applicationContext)
        } else {
            SecureVault(context.applicationContext)
        }
}

/**
 * RESEARCH-ONLY deliberately insecure storage for the `vulnerable` flavor.
 *
 * Credentials are written in clear text to SharedPreferences so they can be recovered with
 * `adb shell run-as`. The session is also written as a readable JSON file.
 */
class LegacyVault(context: Context) : SessionVault {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val sessionFile = File(appContext.filesDir, "session.json")

    override fun saveLogin(username: String, password: String) {
        val issuedAt = System.currentTimeMillis()
        val token = "zrt_" + UUID.randomUUID().toString().replace("-", "")

        // Intentionally stored as plain text for the lab exercise.
        prefs.edit()
            .putString("username", username)
            .putString("password", password)
            .putLong("last_login", issuedAt)
            .putString("session_token", token)
            .commit()

        val json = JSONObject()
            .put("username", username)
            .put("token", token)
            .put("token_type", "Bearer")
            .put("issued_at", issuedAt)
            .put("expires_in_seconds", 43_200)
            .toString(2)
        sessionFile.writeText(json, Charsets.UTF_8)
    }

    override fun loadSession(): UserSession? {
        if (!sessionFile.exists()) return null
        return runCatching {
            val json = JSONObject(sessionFile.readText(Charsets.UTF_8))
            UserSession(
                username = json.getString("username"),
                token = json.getString("token"),
                issuedAt = json.getLong("issued_at")
            )
        }.getOrNull()
    }

    override fun clear() {
        prefs.edit().clear().commit()
        if (sessionFile.exists()) sessionFile.delete()
    }

    private companion object {
        const val PREFS_NAME = "zaatar_auth"
    }
}

/**
 * Hardened research baseline. The password is never persisted. The short-lived session is
 * sealed with AES-256-GCM using a non-exportable Android Keystore key.
 */
class SecureVault(context: Context) : SessionVault {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun saveLogin(username: String, password: String) {
        // Deliberately discard the password: only a derived, short-lived session is kept.
        val issuedAt = System.currentTimeMillis()
        val token = "zrt_" + UUID.randomUUID().toString().replace("-", "")
        val payload = JSONObject()
            .put("username", username)
            .put("token", token)
            .put("issued_at", issuedAt)
            .toString()
        val sealed = encrypt(payload)
        prefs.edit()
            .putString("sealed_session", sealed)
            .putBoolean("password_persisted", false)
            .commit()
    }

    override fun loadSession(): UserSession? {
        val sealed = prefs.getString("sealed_session", null) ?: return null
        return runCatching {
            val json = JSONObject(decrypt(sealed))
            UserSession(
                username = json.getString("username"),
                token = json.getString("token"),
                issuedAt = json.getLong("issued_at")
            )
        }.getOrNull()
    }

    override fun clear() {
        prefs.edit().clear().commit()
        runCatching {
            val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
            if (keyStore.containsAlias(KEY_ALIAS)) keyStore.deleteEntry(KEY_ALIAS)
        }
    }

    private fun secretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setKeySize(256)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    private fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val iv = cipher.iv
        val ciphertext = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(iv + ciphertext, Base64.NO_WRAP)
    }

    private fun decrypt(encoded: String): String {
        val bytes = Base64.decode(encoded, Base64.NO_WRAP)
        require(bytes.size > IV_BYTES) { "Invalid sealed session" }
        val iv = bytes.copyOfRange(0, IV_BYTES)
        val ciphertext = bytes.copyOfRange(IV_BYTES, bytes.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(ciphertext), Charsets.UTF_8)
    }

    private companion object {
        const val PREFS_NAME = "zaatar_secure_session"
        const val KEYSTORE = "AndroidKeyStore"
        const val KEY_ALIAS = "zaatar_secure_session_key_v1"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val IV_BYTES = 12
    }
}
