package com.veltix.tokoatk.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.veltix.tokoatk.model.Barang
import com.veltix.tokoatk.model.DetailTransaksi
import com.veltix.tokoatk.model.Kategori
import com.veltix.tokoatk.model.Transaksi
import com.veltix.tokoatk.model.User
import com.veltix.tokoatk.utils.Helper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "toko_atk.db"
        private const val DATABASE_VERSION = 1

        // Table Names
        const val TABLE_USERS = "users"
        const val TABLE_KATEGORI = "kategori"
        const val TABLE_BARANG = "barang"
        const val TABLE_TRANSAKSI = "transaksi"
        const val TABLE_DETAIL_TRANSAKSI = "detail_transaksi"

        // Column Names - Users
        const val KEY_USER_ID = "id"
        const val KEY_USER_USERNAME = "username"
        const val KEY_USER_PASSWORD = "password_hash"
        const val KEY_USER_NAMA = "nama"

        // Column Names - Kategori
        const val KEY_KAT_ID = "id"
        const val KEY_KAT_NAMA = "nama_kategori"

        // Column Names - Barang
        const val KEY_BARANG_ID = "id"
        const val KEY_BARANG_NAMA = "nama"
        const val KEY_BARANG_HARGA = "harga"
        const val KEY_BARANG_STOK = "stok"
        const val KEY_BARANG_KATEGORI_ID = "kategori_id"

        // Column Names - Transaksi
        const val KEY_TRX_ID = "id"
        const val KEY_TRX_TANGGAL = "tanggal"
        const val KEY_TRX_TOTAL = "total"
        const val KEY_TRX_USER_ID = "user_id"

        // Column Names - Detail Transaksi
        const val KEY_DETAIL_ID = "id"
        const val KEY_DETAIL_TRX_ID = "transaksi_id"
        const val KEY_DETAIL_BARANG_ID = "barang_id"
        const val KEY_DETAIL_JUMLAH = "jumlah"
        const val KEY_DETAIL_SUBTOTAL = "subtotal"
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        // Create Users Table
        val createUsersTable = """
            CREATE TABLE $TABLE_USERS (
                $KEY_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_USER_USERNAME TEXT UNIQUE NOT NULL,
                $KEY_USER_PASSWORD TEXT NOT NULL,
                $KEY_USER_NAMA TEXT NOT NULL
            )
        """.trimIndent()

        // Create Kategori Table
        val createKategoriTable = """
            CREATE TABLE $TABLE_KATEGORI (
                $KEY_KAT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_KAT_NAMA TEXT NOT NULL
            )
        """.trimIndent()

        // Create Barang Table
        val createBarangTable = """
            CREATE TABLE $TABLE_BARANG (
                $KEY_BARANG_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_BARANG_NAMA TEXT NOT NULL,
                $KEY_BARANG_HARGA REAL NOT NULL,
                $KEY_BARANG_STOK INTEGER NOT NULL,
                $KEY_BARANG_KATEGORI_ID INTEGER,
                FOREIGN KEY($KEY_BARANG_KATEGORI_ID) REFERENCES $TABLE_KATEGORI($KEY_KAT_ID) ON DELETE SET NULL
            )
        """.trimIndent()

        // Create Transaksi Table
        val createTransaksiTable = """
            CREATE TABLE $TABLE_TRANSAKSI (
                $KEY_TRX_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_TRX_TANGGAL TEXT NOT NULL,
                $KEY_TRX_TOTAL REAL NOT NULL,
                $KEY_TRX_USER_ID INTEGER,
                FOREIGN KEY($KEY_TRX_USER_ID) REFERENCES $TABLE_USERS($KEY_USER_ID)
            )
        """.trimIndent()

        // Create Detail Transaksi Table
        val createDetailTransaksiTable = """
            CREATE TABLE $TABLE_DETAIL_TRANSAKSI (
                $KEY_DETAIL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_DETAIL_TRX_ID INTEGER NOT NULL,
                $KEY_DETAIL_BARANG_ID INTEGER NOT NULL,
                $KEY_DETAIL_JUMLAH INTEGER NOT NULL,
                $KEY_DETAIL_SUBTOTAL REAL NOT NULL,
                FOREIGN KEY($KEY_DETAIL_TRX_ID) REFERENCES $TABLE_TRANSAKSI($KEY_TRX_ID) ON DELETE CASCADE,
                FOREIGN KEY($KEY_DETAIL_BARANG_ID) REFERENCES $TABLE_BARANG($KEY_BARANG_ID)
            )
        """.trimIndent()

        db.execSQL(createUsersTable)
        db.execSQL(createKategoriTable)
        db.execSQL(createBarangTable)
        db.execSQL(createTransaksiTable)
        db.execSQL(createDetailTransaksiTable)

        // Seed default data
        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_DETAIL_TRANSAKSI")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TRANSAKSI")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BARANG")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_KATEGORI")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        // Default Admin User
        val adminPasswordHash = Helper.hashPassword("admin123")
        val adminCv = ContentValues().apply {
            put(KEY_USER_USERNAME, "admin")
            put(KEY_USER_PASSWORD, adminPasswordHash)
            put(KEY_USER_NAMA, "Administrator ATK")
        }
        db.insert(TABLE_USERS, null, adminCv)

        // Default Categories
        val categories = listOf("Buku & Kertas", "Alat Tulis", "Alat Lukis & Mewarnai", "Perlengkapan Kantor")
        for (catName in categories) {
            val cv = ContentValues().apply {
                put(KEY_KAT_NAMA, catName)
            }
            db.insert(TABLE_KATEGORI, null, cv)
        }
    }

    // ==================== USER CRUD ====================

    fun registerUser(user: User): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_USER_USERNAME, user.username)
            put(KEY_USER_PASSWORD, user.passwordHash)
            put(KEY_USER_NAMA, user.nama)
        }
        return db.insert(TABLE_USERS, null, values)
    }

    fun loginUser(username: String, passwordHash: String): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "$KEY_USER_USERNAME = ? AND $KEY_USER_PASSWORD = ?",
            arrayOf(username, passwordHash),
            null,
            null,
            null,
        )
        var user: User? = null
        if (cursor.moveToFirst()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_USER_ID))
            val userUsername = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_USERNAME))
            val hash = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_PASSWORD))
            val nama = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_NAMA))
            user = User(id, userUsername, hash, nama)
        }
        cursor.close()
        return user
    }

    fun isUsernameExists(username: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(KEY_USER_ID),
            "$KEY_USER_USERNAME = ?",
            arrayOf(username),
            null, null, null
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun getUserById(id: Int): User? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            null,
            "$KEY_USER_ID = ?",
            arrayOf(id.toString()),
            null, null, null
        )
        var user: User? = null
        if (cursor.moveToFirst()) {
            val userUsername = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_USERNAME))
            val hash = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_PASSWORD))
            val nama = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_NAMA))
            user = User(id, userUsername, hash, nama)
        }
        cursor.close()
        return user
    }

    // ==================== KATEGORI CRUD ====================

    fun insertKategori(kategori: Kategori): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_KAT_NAMA, kategori.namaKategori)
        }
        return db.insert(TABLE_KATEGORI, null, values)
    }

    fun updateKategori(kategori: Kategori): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_KAT_NAMA, kategori.namaKategori)
        }
        return db.update(TABLE_KATEGORI, values, "$KEY_KAT_ID = ?", arrayOf(kategori.id.toString()))
    }

    fun deleteKategori(id: Int): Int {
        val db = writableDatabase
        return db.delete(TABLE_KATEGORI, "$KEY_KAT_ID = ?", arrayOf(id.toString()))
    }

    fun getAllKategori(): List<Kategori> {
        val list = mutableListOf<Kategori>()
        val db = readableDatabase
        val cursor = db.query(TABLE_KATEGORI, null, null, null, null, null, "$KEY_KAT_NAMA ASC")
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_KAT_ID))
                val nama = cursor.getString(cursor.getColumnIndexOrThrow(KEY_KAT_NAMA))
                list.add(Kategori(id, nama))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getKategoriById(id: Int): Kategori? {
        val db = readableDatabase
        val cursor = db.query(TABLE_KATEGORI, null, "$KEY_KAT_ID = ?", arrayOf(id.toString()), null, null, null)
        var kategori: Kategori? = null
        if (cursor.moveToFirst()) {
            val nama = cursor.getString(cursor.getColumnIndexOrThrow(KEY_KAT_NAMA))
            kategori = Kategori(id, nama)
        }
        cursor.close()
        return kategori
    }

    fun getKategoriCount(): Int {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_KATEGORI", null)
        var count = 0
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }
        cursor.close()
        return count
    }

    // ==================== BARANG CRUD ====================

    fun insertBarang(barang: Barang): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_BARANG_NAMA, barang.nama)
            put(KEY_BARANG_HARGA, barang.harga)
            put(KEY_BARANG_STOK, barang.stok)
            put(KEY_BARANG_KATEGORI_ID, barang.kategoriId)
        }
        return db.insert(TABLE_BARANG, null, values)
    }

    fun updateBarang(barang: Barang): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_BARANG_NAMA, barang.nama)
            put(KEY_BARANG_HARGA, barang.harga)
            put(KEY_BARANG_STOK, barang.stok)
            put(KEY_BARANG_KATEGORI_ID, barang.kategoriId)
        }
        return db.update(TABLE_BARANG, values, "$KEY_BARANG_ID = ?", arrayOf(barang.id.toString()))
    }

    fun deleteBarang(id: Int): Int {
        val db = writableDatabase
        return db.delete(TABLE_BARANG, "$KEY_BARANG_ID = ?", arrayOf(id.toString()))
    }

    fun getAllBarang(): List<Barang> {
        val list = mutableListOf<Barang>()
        val db = readableDatabase
        val query = """
            SELECT b.$KEY_BARANG_ID, b.$KEY_BARANG_NAMA, b.$KEY_BARANG_HARGA, b.$KEY_BARANG_STOK, 
                   b.$KEY_BARANG_KATEGORI_ID, k.$KEY_KAT_NAMA
            FROM $TABLE_BARANG b
            LEFT JOIN $TABLE_KATEGORI k ON b.$KEY_BARANG_KATEGORI_ID = k.$KEY_KAT_ID
            ORDER BY b.$KEY_BARANG_NAMA ASC
        """.trimIndent()
        val cursor = db.rawQuery(query, null)
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(0)
                val nama = cursor.getString(1)
                val harga = cursor.getDouble(2)
                val stok = cursor.getInt(3)
                val katId = cursor.getInt(4)
                val katNama = cursor.getString(5)
                list.add(Barang(id, nama, harga, stok, katId, katNama))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun searchBarang(queryStr: String): List<Barang> {
        val list = mutableListOf<Barang>()
        val db = readableDatabase
        val sql = """
            SELECT b.$KEY_BARANG_ID, b.$KEY_BARANG_NAMA, b.$KEY_BARANG_HARGA, b.$KEY_BARANG_STOK, 
                   b.$KEY_BARANG_KATEGORI_ID, k.$KEY_KAT_NAMA
            FROM $TABLE_BARANG b
            LEFT JOIN $TABLE_KATEGORI k ON b.$KEY_BARANG_KATEGORI_ID = k.$KEY_KAT_ID
            WHERE b.$KEY_BARANG_NAMA LIKE ? OR k.$KEY_KAT_NAMA LIKE ?
            ORDER BY b.$KEY_BARANG_NAMA ASC
        """.trimIndent()
        val param = "%$queryStr%"
        val cursor = db.rawQuery(sql, arrayOf(param, param))
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(0)
                val nama = cursor.getString(1)
                val harga = cursor.getDouble(2)
                val stok = cursor.getInt(3)
                val katId = cursor.getInt(4)
                val katNama = cursor.getString(5)
                list.add(Barang(id, nama, harga, stok, katId, katNama))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getBarangById(id: Int): Barang? {
        val db = readableDatabase
        val query = """
            SELECT b.$KEY_BARANG_ID, b.$KEY_BARANG_NAMA, b.$KEY_BARANG_HARGA, b.$KEY_BARANG_STOK, 
                   b.$KEY_BARANG_KATEGORI_ID, k.$KEY_KAT_NAMA
            FROM $TABLE_BARANG b
            LEFT JOIN $TABLE_KATEGORI k ON b.$KEY_BARANG_KATEGORI_ID = k.$KEY_KAT_ID
            WHERE b.$KEY_BARANG_ID = ?
        """.trimIndent()
        val cursor = db.rawQuery(query, arrayOf(id.toString()))
        var barang: Barang? = null
        if (cursor.moveToFirst()) {
            val nama = cursor.getString(1)
            val harga = cursor.getDouble(2)
            val stok = cursor.getInt(3)
            val katId = cursor.getInt(4)
            val katNama = cursor.getString(5)
            barang = Barang(id, nama, harga, stok, katId, katNama)
        }
        cursor.close()
        return barang
    }

    fun getBarangCount(): Int {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_BARANG", null)
        var count = 0
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }
        cursor.close()
        return count
    }

    fun updateStok(barangId: Int, newStok: Int): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(KEY_BARANG_STOK, newStok)
        }
        return db.update(TABLE_BARANG, values, "$KEY_BARANG_ID = ?", arrayOf(barangId.toString()))
    }

    // ==================== TRANSAKSI & DETAIL CRUD ====================

    fun insertTransaksiWithDetails(transaksi: Transaksi, details: List<DetailTransaksi>): Long {
        val db = writableDatabase
        var transaksiId: Long = -1
        db.beginTransaction()
        try {
            val trxValues = ContentValues().apply {
                put(KEY_TRX_TANGGAL, transaksi.tanggal)
                put(KEY_TRX_TOTAL, transaksi.total)
                put(KEY_TRX_USER_ID, transaksi.userId)
            }
            transaksiId = db.insert(TABLE_TRANSAKSI, null, trxValues)

            if (transaksiId != -1L) {
                for (detail in details) {
                    val detailValues = ContentValues().apply {
                        put(KEY_DETAIL_TRX_ID, transaksiId)
                        put(KEY_DETAIL_BARANG_ID, detail.barangId)
                        put(KEY_DETAIL_JUMLAH, detail.jumlah)
                        put(KEY_DETAIL_SUBTOTAL, detail.subtotal)
                    }
                    db.insert(TABLE_DETAIL_TRANSAKSI, null, detailValues)

                    // Update stock of barang
                    db.execSQL(
                        "UPDATE $TABLE_BARANG SET $KEY_BARANG_STOK = $KEY_BARANG_STOK - ? WHERE $KEY_BARANG_ID = ?",
                        arrayOf(detail.jumlah, detail.barangId)
                    )
                }
                db.setTransactionSuccessful()
            }
        } finally {
            db.endTransaction()
        }
        return transaksiId
    }

    fun getAllTransaksi(): List<Transaksi> {
        val list = mutableListOf<Transaksi>()
        val db = readableDatabase
        val query = """
            SELECT t.$KEY_TRX_ID, t.$KEY_TRX_TANGGAL, t.$KEY_TRX_TOTAL, t.$KEY_TRX_USER_ID, u.$KEY_USER_NAMA
            FROM $TABLE_TRANSAKSI t
            LEFT JOIN $TABLE_USERS u ON t.$KEY_TRX_USER_ID = u.$KEY_USER_ID
            ORDER BY t.$KEY_TRX_ID DESC
        """.trimIndent()
        val cursor = db.rawQuery(query, null)
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(0)
                val tanggal = cursor.getString(1)
                val total = cursor.getDouble(2)
                val userId = cursor.getInt(3)
                val namaUser = cursor.getString(4)
                list.add(Transaksi(id, tanggal, total, userId, namaUser))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getDetailTransaksiByTransaksiId(transaksiId: Int): List<DetailTransaksi> {
        val list = mutableListOf<DetailTransaksi>()
        val db = readableDatabase
        val query = """
            SELECT d.$KEY_DETAIL_ID, d.$KEY_DETAIL_TRX_ID, d.$KEY_DETAIL_BARANG_ID, d.$KEY_DETAIL_JUMLAH, 
                   d.$KEY_DETAIL_SUBTOTAL, b.$KEY_BARANG_NAMA, b.$KEY_BARANG_HARGA
            FROM $TABLE_DETAIL_TRANSAKSI d
            LEFT JOIN $TABLE_BARANG b ON d.$KEY_DETAIL_BARANG_ID = b.$KEY_BARANG_ID
            WHERE d.$KEY_DETAIL_TRX_ID = ?
        """.trimIndent()
        val cursor = db.rawQuery(query, arrayOf(transaksiId.toString()))
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(0)
                val trxId = cursor.getInt(1)
                val barangId = cursor.getInt(2)
                val jumlah = cursor.getInt(3)
                val subtotal = cursor.getDouble(4)
                val namaBarang = cursor.getString(5)
                val hargaBarang = cursor.getDouble(6)
                list.add(DetailTransaksi(id, trxId, barangId, jumlah, subtotal, namaBarang, hargaBarang))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun getTodayTotalSales(): Double {
        val db = readableDatabase
        val today = Helper.getCurrentDate() // yyyy-MM-dd
        val query = "SELECT SUM($KEY_TRX_TOTAL) FROM $TABLE_TRANSAKSI WHERE $KEY_TRX_TANGGAL LIKE ?"
        val cursor = db.rawQuery(query, arrayOf("$today%"))
        var total = 0.0
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0)
        }
        cursor.close()
        return total
    }

    fun getTodayTransaksiCount(): Int {
        val db = readableDatabase
        val today = Helper.getCurrentDate()
        val query = "SELECT COUNT(*) FROM $TABLE_TRANSAKSI WHERE $KEY_TRX_TANGGAL LIKE ?"
        val cursor = db.rawQuery(query, arrayOf("$today%"))
        var count = 0
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }
        cursor.close()
        return count
    }

    fun deleteTransaksi(id: Int): Int {
        val db = writableDatabase
        return db.delete(TABLE_TRANSAKSI, "$KEY_TRX_ID = ?", arrayOf(id.toString()))
    }
}
