package eu.demo.abrastore.core.session.data

/** Encrypts small secrets (the API password) at rest. */
interface CredentialCipher {
    fun encrypt(plaintext: ByteArray, associatedData: ByteArray): ByteArray
    fun decrypt(ciphertext: ByteArray, associatedData: ByteArray): ByteArray
}
