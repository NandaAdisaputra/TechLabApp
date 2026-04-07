package com.nandaadisaputra.techlab.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nandaadisaputra.techlab.model.Equipment
import com.nandaadisaputra.techlab.network.ApiHelper
import kotlinx.coroutines.*

class EquipmentViewModel : ViewModel() {
    // State untuk menyimpan daftar peralatan (Equipment) yang akan ditampilkan di UI
    var items = mutableStateOf<List<Equipment>>(emptyList())

    // State untuk menampung teks pencarian dari user
    var searchQuery = mutableStateOf("")

    // State untuk filter status (contoh: Semua, Tersedia, Dipinjam)
    var selectedStatus = mutableStateOf("Semua")

    // State untuk indikator loading (ProgressBar) agar user tahu data sedang diproses
    var isLoading = mutableStateOf(false)

    // Variabel untuk mengontrol pembatalan tugas (Job) pencarian sebelumnya
    private var searchJob: Job? = null

    /**
     * Fungsi ini dipanggil setiap kali user mengetik di kolom pencarian.
     * Menggunakan teknik 'Debounce' agar aplikasi tidak melakukan request API
     * setiap kali satu huruf diketik, yang bisa menyebabkan aplikasi lambat (ANR).
     */
    fun onSearchQueryChanged(newQuery: String) {
        searchQuery.value = newQuery

        // Batalkan proses pencarian sebelumnya jika user masih mengetik
        searchJob?.cancel()

        // Mulai proses baru dalam scope ViewModel
        searchJob = viewModelScope.launch {
            // Beri jeda 500ms. Jika dalam 500ms user mengetik lagi, job ini akan dibatalkan
            delay(500)
            fetchData()
        }
    }

    /**
     * Fungsi utama untuk mengambil data dari server atau database.
     */
    fun fetchData() {
        viewModelScope.launch {
            // Tampilkan loading saat proses dimulai
            isLoading.value = true
            try {
                // withContext(Dispatchers.IO) digunakan untuk operasi berat seperti Jaringan/Database
                // agar tidak mengganggu (blocking) Main Thread (UI Thread).
                val jsonResult = withContext(Dispatchers.IO) {
                    ApiHelper.getEquipments(searchQuery.value, selectedStatus.value)
                }

                // withContext(Dispatchers.Default) digunakan untuk pemrosesan data (parsing JSON)
                // Ini memastikan CPU bekerja di background untuk mengolah list data yang besar.
                val parsedData = withContext(Dispatchers.Default) {
                    ApiHelper.parseResponse(jsonResult)
                }

                // Setelah data siap, update state 'items'. Compose akan otomatis memperbarui tampilan UI.
                items.value = parsedData
            } catch (e: Exception) {
                // Jika terjadi error (misal: tidak ada internet), kosongkan list
                items.value = emptyList()
            } finally {
                // Matikan loading baik proses berhasil maupun gagal
                isLoading.value = false
            }
        }
    }

    /**
     * Fungsi untuk menangani perubahan filter status (Dropdown/Chip).
     */
    fun onStatusFilterChanged(newStatus: String) {
        selectedStatus.value = newStatus
        // Langsung ambil data baru berdasarkan filter yang dipilih
        fetchData()
    }
}