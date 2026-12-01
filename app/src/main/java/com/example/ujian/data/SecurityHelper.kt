package com.example.ujian.data

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Helper untuk enkripsi (hashing) dan verifikasi password menggunakan SHA-256 + salt acak.
 */
object SecurityHelper {

    // Panjang salt acak: 16 byte (128 bit)
    private const val SALT_BYTES = 16

    /**
     * Mengenkripsi password asli (plainPassword) dengan menambahkan salt acak.
     * Hasilnya berformat "<hexSalt>:<hexHash>" agar siap disimpan di database.
     */
    fun hashPassword(plainPassword: String): String {
        val salt = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(salt) // Membuat byte acak yang aman untuk salt
        val saltHex = salt.toHex()
        val hashHex = sha256(saltHex + plainPassword) // Gabungkan salt + password lalu hash
        return "$saltHex:$hashHex"
    }

    /**
     * Memeriksa apakah password yang diketik user saat login cocok dengan hash di database.
     */
    fun verifyPassword(plainPassword: String, storedValue: String): Boolean {
        val parts = storedValue.split(":")
        if (parts.size != 2) return false

        val saltHex = parts[0]      // Ambil salt yang tersimpan
        val expectedHash = parts[1] // Ambil hash yang tersimpan
        val actualHash = sha256(saltHex + plainPassword) // Hitung ulang hash dari input user

        // Bandingkan kedua hash secara aman (constant-time)
        return MessageDigest.isEqual(
            expectedHash.toByteArray(Charsets.UTF_8),
            actualHash.toByteArray(Charsets.UTF_8)
        )
    }

    /**
     * Menghitung nilai hash SHA-256 dari sebuah teks dan mengembalikannya sebagai string hex.
     */
    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(input.toByteArray(Charsets.UTF_8))
        return bytes.toHex()
    }

    /**
     * Mengubah array byte menjadi string heksadesimal (contoh: "0a1f...").
     */
    private fun ByteArray.toHex(): String =
        joinToString("") { "%02x".format(it) }
}
