
package com.example.gridtrack

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class CredentialStore(context: Context) {

    private val prefs = context.getSharedPreferences(
        "login_prefs",
        Context.MODE_PRIVATE
    )

    private fun getKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore")
        keyStore.load(null)

        val existing = keyStore.getKey("GridTrackKey", null)
        if (existing is SecretKey) return existing

        val generator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )

        val spec = KeyGenParameterSpec.Builder(
            "GridTrackKey",
            KeyProperties.PURPOSE_ENCRYPT or
                    KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(
                KeyProperties.ENCRYPTION_PADDING_NONE
            )
            .build()

        generator.init(spec)
        return generator.generateKey()
    }

    fun save(email: String, password: String) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getKey())

        val encrypted = cipher.doFinal(
            password.toByteArray(Charsets.UTF_8)
        )

        prefs.edit()
            .putString("email", email)
            .putString(
                "password",
                Base64.encodeToString(encrypted, Base64.NO_WRAP)
            )
            .putString(
                "iv",
                Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
            )
            .apply()
    }

    fun load(): Pair<String, String>? {
        val email = prefs.getString("email", null)
            ?: return null
        val password = prefs.getString("password", null)
            ?: return null
        val iv = prefs.getString("iv", null)
            ?: return null

        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")

            cipher.init(
                Cipher.DECRYPT_MODE,
                getKey(),
                GCMParameterSpec(
                    128,
                    Base64.decode(iv, Base64.NO_WRAP)
                )
            )

            val decrypted = cipher.doFinal(
                Base64.decode(password, Base64.NO_WRAP)
            )

            Pair(email, String(decrypted, Charsets.UTF_8))
        } catch (e: Exception) {
            clear()
            null
        }
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
