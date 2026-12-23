package com.snehmatic.mindloop

import android.app.Application
import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.Log
import mobile.Mobile
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class MindloopApp : Application() {

    override fun onCreate() {
        super.onCreate()
        try {
            val encKey = getOrCreateDatabaseSecretKey(this)
            Mobile.init(filesDir.absolutePath, encKey)
            Log.i("Mindloop", "Go core initialized at ${filesDir.absolutePath}")
        } catch (e: Exception) {
            Log.e("Mindloop", "Failed to initialize Go core", e)
        }
    }

    override fun onTerminate() {
        runCatching { Mobile.close() }
        super.onTerminate()
    }

    private fun getOrCreateDatabaseSecretKey(context: Context): String {
        val prefs = context.getSharedPreferences("mindloop_secure", Context.MODE_PRIVATE)
        val masterAlias = "mindloop_master_key"
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

        val masterKey: SecretKey = if (keyStore.containsAlias(masterAlias)) {
            (keyStore.getEntry(masterAlias, null) as KeyStore.SecretKeyEntry).secretKey
        } else {
            val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            gen.init(
                KeyGenParameterSpec.Builder(
                    masterAlias,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build()
            )
            gen.generateKey()
        }

        val encB64 = prefs.getString("enc_key", null)
        val ivB64 = prefs.getString("enc_iv", null)
        if (encB64 != null && ivB64 != null) {
            return runCatching {
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(
                    Cipher.DECRYPT_MODE,
                    masterKey,
                    GCMParameterSpec(128, Base64.decode(ivB64, Base64.NO_WRAP))
                )
                val plain = cipher.doFinal(Base64.decode(encB64, Base64.NO_WRAP))
                String(plain, Charsets.UTF_8)
            }.getOrElse { generateAndStoreKey(prefs, masterKey) }
        }

        return generateAndStoreKey(prefs, masterKey)
    }

    private fun generateAndStoreKey(
        prefs: android.content.SharedPreferences,
        masterKey: SecretKey
    ): String {
        val randomBytes = ByteArray(24)
        SecureRandom().nextBytes(randomBytes)
        val rawKey = Base64.encodeToString(randomBytes, Base64.NO_WRAP) // 32 ASCII chars

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, masterKey)
        val encrypted = cipher.doFinal(rawKey.toByteArray(Charsets.UTF_8))

        prefs.edit()
            .putString("enc_key", Base64.encodeToString(encrypted, Base64.NO_WRAP))
            .putString("enc_iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .apply()

        return rawKey
    }
}
