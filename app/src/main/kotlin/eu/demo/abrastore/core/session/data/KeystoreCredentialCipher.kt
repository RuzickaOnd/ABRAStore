package eu.demo.abrastore.core.session.data

import com.google.crypto.tink.Aead
import com.google.crypto.tink.integration.android.AndroidKeystore

/**
 * Tink AEAD (AES-256-GCM) backed by a single non-exportable Android Keystore key.
 * Used only for the API password; everything else in DataStore is non-sensitive.
 */
class KeystoreCredentialCipher : CredentialCipher {

    private val aead: Aead by lazy {
        if (!AndroidKeystore.hasKey(KEY_ALIAS)) {
            AndroidKeystore.generateNewAes256GcmKey(KEY_ALIAS)
        }
        AndroidKeystore.getAead(KEY_ALIAS)
    }

    override fun encrypt(plaintext: ByteArray, associatedData: ByteArray): ByteArray =
        aead.encrypt(plaintext, associatedData)

    override fun decrypt(ciphertext: ByteArray, associatedData: ByteArray): ByteArray =
        aead.decrypt(ciphertext, associatedData)

    private companion object {
        const val KEY_ALIAS = "abrastore_credentials_v1"
    }
}
