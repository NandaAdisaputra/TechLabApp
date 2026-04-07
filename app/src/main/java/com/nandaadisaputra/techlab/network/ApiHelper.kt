package com.nandaadisaputra.techlab.network

import com.nandaadisaputra.techlab.model.Equipment
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Menggunakan 'object' agar ApiHelper menjadi Singleton.
 * Kita bisa memanggil fungsi di dalamnya tanpa perlu membuat objek baru (instansiasi).
 */
object ApiHelper {
    // 10.0.2.2 adalah IP khusus Android Emulator untuk mengakses 'localhost' di Laptop
    private const val BASE_URL = "http://10.0.2.2:5000/api/Equipments"

    /**
     * Fungsi untuk mengambil data mentah (JSON String) dari server.
     * @param q: kata kunci pencarian
     * @param status: filter status barang
     */
    fun getEquipments(q: String, status: String): String? {
        return try {
            // Jika status "Semua", kita kosongkan agar API mengirim seluruh data
            val filterStatus = if (status == "Semua") "" else status

            // Menyusun URL lengkap dengan Query Parameter (?q=...&status=...)
            val urlString = "$BASE_URL?q=$q&status=$filterStatus"

            // Membuka koneksi HTTP
            val conn = URL(urlString).openConnection() as HttpURLConnection
            conn.requestMethod = "GET" // Metode GET untuk mengambil data
            conn.connectTimeout = 5000 // Batas waktu tunggu koneksi (5 detik)

            // Cek apakah response dari server sukses (HTTP 200 OK)
            if (conn.responseCode == 200) {
                // Membaca aliran data (InputStream) dan mengubahnya menjadi teks String
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } catch (e: Exception) {
            // Jika ada masalah jaringan (rto, no internet), kembalikan null
            null
        }
    }

    /**
     * Fungsi untuk mengubah teks JSON mentah menjadi daftar objek (List<Equipment>).
     * Proses ini disebut dengan 'Parsing'.
     */
    fun parseResponse(json: String?): List<Equipment> {
        val list = mutableListOf<Equipment>()

        // Jika data kosong atau null, langsung kembalikan list kosong
        if (json.isNullOrEmpty()) return list

        try {
            // Mengubah String menjadi objek JSON
            val root = JSONObject(json)

            // Mengambil array "data" dari dalam JSON
            val dataArray = root.optJSONArray("data") ?: return list

            // Melakukan perulangan (looping) untuk setiap item di dalam array
            for (i in 0 until dataArray.length()) {
                val item = dataArray.getJSONObject(i)

                // Jika kategori ada dalam bentuk objek bersarang (nested object)
                val catObj = item.optJSONObject("category")

                // Memasukkan data ke dalam Model Equipment
                list.add(Equipment(
                    equipmentId = item.optInt("equipmentId"),
                    equipmentCode = item.optString("equipmentCode"),
                    equipmentName = item.optString("equipmentName"),
                    status = item.optString("status"),
                    stock = item.optInt("stock"),
                    // Mengambil nama kategori, jika null berikan nilai default "Umum"
                    categoryName = catObj?.optString("categoryName") ?: "Umum"
                ))
            }
        } catch (e: Exception) {
            // Log error jika format JSON tidak sesuai
            e.printStackTrace()
        }
        return list
    }
}