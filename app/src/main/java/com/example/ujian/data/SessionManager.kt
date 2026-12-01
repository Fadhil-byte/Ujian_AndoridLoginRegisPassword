package com.example.ujian.data

import android.content.Context

/**
 * Mengelola sesi login user menggunakan SharedPreferences
 * agar user tidak perlu login ulang setiap kali aplikasi dibuka.
 */
class SessionManager(context: Context) {

    // Membuka penyimpanan SharedPreferences khusus aplikasi ini
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "ujian_session"
        private const val KEY_USER_ID = "user_id"
    }

    /**
     * Menyimpan ID user yang sedang login.
     */
    fun saveUserId(userId: Long) {
        prefs.edit().putLong(KEY_USER_ID, userId).apply()
    }

    /**
     * Mengambil ID user yang sedang login, atau -1 jika belum ada yang login.
     */
    fun getUserId(): Long = prefs.getLong(KEY_USER_ID, -1L)

    /**
     * Mengecek apakah saat ini sudah ada user yang login.
     */
    fun isLoggedIn(): Boolean = getUserId() != -1L

    /**
     * Menghapus seluruh data sesi saat user menekan tombol Logout.
     */
    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
