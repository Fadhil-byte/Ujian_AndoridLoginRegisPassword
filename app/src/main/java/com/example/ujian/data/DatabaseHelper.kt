package com.example.ujian.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Model data untuk menyimpan informasi akun user.
 */
data class User(
    val id: Long,
    val username: String,
    val nama: String,
    val nomorTelepon: String
)

/**
 * Model data untuk menyimpan satu baris riwayat login user.
 */
data class LoginRecord(
    val id: Long,
    val userId: Long,
    val username: String,
    val loginTime: String
)

/**
 * Helper SQLite untuk mengelola database lokal (tabel users dan login_history).
 */
class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "ujian_mobile.db"
        private const val DATABASE_VERSION = 1

        // Nama tabel dan kolom untuk data akun user
        private const val TABLE_USERS = "users"
        private const val COL_ID = "id"
        private const val COL_USERNAME = "username"
        private const val COL_NAMA = "nama"
        private const val COL_PASSWORD = "password"
        private const val COL_TELEPON = "nomor_telepon"

        // Nama tabel dan kolom untuk mencatat riwayat login
        private const val TABLE_LOGIN_HISTORY = "login_history"
        private const val COL_HISTORY_ID = "id"
        private const val COL_HISTORY_USER_ID = "user_id"
        private const val COL_HISTORY_USERNAME = "username"
        private const val COL_HISTORY_TIME = "login_time"
    }

    /**
     * Dipanggil otomatis saat database pertama kali dibuat untuk membuat tabel-tabel.
     */
    override fun onCreate(db: SQLiteDatabase) {
        // Buat tabel users dengan id otomatis (AUTOINCREMENT) dan username unik
        db.execSQL(
            """
            CREATE TABLE $TABLE_USERS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USERNAME TEXT UNIQUE NOT NULL,
                $COL_NAMA TEXT NOT NULL,
                $COL_PASSWORD TEXT NOT NULL,
                $COL_TELEPON TEXT NOT NULL
            )
            """.trimIndent()
        )

        // Buat tabel login_history dengan id otomatis untuk mencatat setiap aktivitas login
        db.execSQL(
            """
            CREATE TABLE $TABLE_LOGIN_HISTORY (
                $COL_HISTORY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_HISTORY_USER_ID INTEGER NOT NULL,
                $COL_HISTORY_USERNAME TEXT NOT NULL,
                $COL_HISTORY_TIME TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    /**
     * Dipanggil jika versi database dinaikkan (DATABASE_VERSION berubah).
     */
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_LOGIN_HISTORY")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    /**
     * Mendaftarkan user baru ke tabel users dengan password yang sudah di-hash.
     * Mengembalikan true jika berhasil, atau false jika username sudah terdaftar.
     */
    fun registerUser(
        username: String,
        nama: String,
        plainPassword: String,
        nomorTelepon: String
    ): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_USERNAME, username.trim())
            put(COL_NAMA, nama.trim())
            put(COL_PASSWORD, SecurityHelper.hashPassword(plainPassword)) // Enkripsi password sebelum disimpan
            put(COL_TELEPON, nomorTelepon.trim())
        }
        val rowId = db.insert(TABLE_USERS, null, values)
        return rowId != -1L
    }

    /**
     * Memeriksa username & password saat login.
     * Jika cocok, mencatat riwayat login ke tabel login_history dan mengembalikan data User.
     * Jika tidak cocok, mengembalikan null.
     */
    fun loginUser(username: String, plainPassword: String): User? {
        val db = writableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(COL_ID, COL_USERNAME, COL_NAMA, COL_PASSWORD, COL_TELEPON),
            "$COL_USERNAME = ?",
            arrayOf(username.trim()),
            null,
            null,
            null
        )

        cursor.use {
            if (!it.moveToFirst()) return null // Username tidak ditemukan

            val storedPassword = it.getString(it.getColumnIndexOrThrow(COL_PASSWORD))
            if (!SecurityHelper.verifyPassword(plainPassword, storedPassword)) {
                return null // Password salah
            }

            val user = User(
                id = it.getLong(it.getColumnIndexOrThrow(COL_ID)),
                username = it.getString(it.getColumnIndexOrThrow(COL_USERNAME)),
                nama = it.getString(it.getColumnIndexOrThrow(COL_NAMA)),
                nomorTelepon = it.getString(it.getColumnIndexOrThrow(COL_TELEPON))
            )
            recordLogin(db, user) // Simpan catatan login ke database
            return user
        }
    }

    /**
     * Menyimpan satu baris riwayat login (user_id, username, waktu login) ke tabel login_history.
     */
    private fun recordLogin(db: SQLiteDatabase, user: User) {
        val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault())
        val values = ContentValues().apply {
            put(COL_HISTORY_USER_ID, user.id)
            put(COL_HISTORY_USERNAME, user.username)
            put(COL_HISTORY_TIME, formatter.format(Date()))
        }
        db.insert(TABLE_LOGIN_HISTORY, null, values)
    }

    /**
     * Mengambil data profil user berdasarkan ID-nya. Digunakan di halaman Home & Profile.
     */
    fun getUserById(userId: Long): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(COL_ID, COL_USERNAME, COL_NAMA, COL_TELEPON),
            "$COL_ID = ?",
            arrayOf(userId.toString()),
            null,
            null,
            null
        )
        cursor.use {
            if (!it.moveToFirst()) return null
            return User(
                id = it.getLong(it.getColumnIndexOrThrow(COL_ID)),
                username = it.getString(it.getColumnIndexOrThrow(COL_USERNAME)),
                nama = it.getString(it.getColumnIndexOrThrow(COL_NAMA)),
                nomorTelepon = it.getString(it.getColumnIndexOrThrow(COL_TELEPON))
            )
        }
    }

    /**
     * Memperbarui nama, nomor telepon, dan (opsional) password user di halaman Edit Profil.
     * Jika newPlainPassword kosong/null, password lama tetap dipertahankan.
     */
    fun updateUser(
        userId: Long,
        nama: String,
        nomorTelepon: String,
        newPlainPassword: String? = null
    ): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_NAMA, nama.trim())
            put(COL_TELEPON, nomorTelepon.trim())
            if (!newPlainPassword.isNullOrBlank()) {
                put(COL_PASSWORD, SecurityHelper.hashPassword(newPlainPassword))
            }
        }
        val rows = db.update(TABLE_USERS, values, "$COL_ID = ?", arrayOf(userId.toString()))
        return rows > 0
    }

    /**
     * Mengambil daftar riwayat login terbaru milik user tertentu (urut dari yang paling baru).
     */
    fun getRecentLoginHistory(userId: Long, limit: Int = 5): List<LoginRecord> {
        val db = readableDatabase
        val list = mutableListOf<LoginRecord>()
        val cursor = db.query(
            TABLE_LOGIN_HISTORY,
            arrayOf(COL_HISTORY_ID, COL_HISTORY_USER_ID, COL_HISTORY_USERNAME, COL_HISTORY_TIME),
            "$COL_HISTORY_USER_ID = ?",
            arrayOf(userId.toString()),
            null,
            null,
            "$COL_HISTORY_ID DESC",
            limit.toString()
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    LoginRecord(
                        id = it.getLong(it.getColumnIndexOrThrow(COL_HISTORY_ID)),
                        userId = it.getLong(it.getColumnIndexOrThrow(COL_HISTORY_USER_ID)),
                        username = it.getString(it.getColumnIndexOrThrow(COL_HISTORY_USERNAME)),
                        loginTime = it.getString(it.getColumnIndexOrThrow(COL_HISTORY_TIME))
                    )
                )
            }
        }
        return list
    }
}
