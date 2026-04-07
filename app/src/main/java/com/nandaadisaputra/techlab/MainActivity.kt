package com.nandaadisaputra.techlab

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import com.nandaadisaputra.techlab.model.Equipment
import com.nandaadisaputra.techlab.viewmodel.EquipmentViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        /**
         * Inisialisasi ViewModel menggunakan ViewModelProvider.
         * Cara ini memastikan instance ViewModel tetap hidup meskipun layar berotasi.
         */
        val viewModel = ViewModelProvider(this).get(EquipmentViewModel::class.java)

        // Mengaktifkan tampilan layar penuh (edge-to-edge)
        enableEdgeToEdge()

        setContent {
            // Scaffold menyediakan struktur dasar material design (seperti slot untuk TopBar/BottomBar)
            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                // Surface berfungsi sebagai canvas latar belakang aplikasi
                Surface(modifier = Modifier.padding(innerPadding)) {
                    // Mengirimkan instance viewModel ke fungsi utama layar
                    TechLabScreen(viewModel)
                }
            }
        }
    }
}

@Composable
fun TechLabScreen(vm: EquipmentViewModel) {
    // Mengambil context lokal untuk keperluan navigasi atau membuka browser (Intent)
    val context = LocalContext.current

    /**
     * LaunchedEffect dengan kunci 'Unit' akan dijalankan tepat satu kali
     * saat layar pertama kali dibuka (komposisi pertama).
     */
    LaunchedEffect(Unit) {
        vm.fetchData()
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Judul Aplikasi
        Text("TechLab Inventory", style = MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(16.dp))

        /**
         * Input Pencarian:
         * Setiap kali teks berubah, fungsi onSearchQueryChanged di ViewModel dipanggil (dengan Debounce).
         */
        OutlinedTextField(
            value = vm.searchQuery.value,
            onValueChange = { vm.onSearchQueryChanged(it) },
            label = { Text("Cari Alat...") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        /**
         * Filter Chips:
         * Baris tombol untuk menyaring data berdasarkan status.
         */
        Row(Modifier.padding(vertical = 8.dp)) {
            val filters = listOf("Semua", "Tersedia", "Rusak")
            filters.forEach { status ->
                FilterChip(
                    selected = vm.selectedStatus.value == status,
                    onClick = { vm.onStatusFilterChanged(status) },
                    label = { Text(status) },
                    modifier = Modifier.padding(end = 4.dp)
                )
            }
        }

        /**
         * Tombol Download:
         * Menggunakan Intent ACTION_VIEW untuk membuka link API export di browser HP.
         * '10.0.2.2' adalah alamat IP khusus untuk mengakses localhost dari emulator Android.
         */
        Button(
            onClick = {
                val url = "http://10.0.2.2:5000/api/Equipments/export?q=${vm.searchQuery.value}"
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)) // Warna Hijau Tua
        ) {
            Text("Download CSV Laporan")
        }

        Spacer(Modifier.height(16.dp))

        /**
         * Logika Tampilan:
         * Jika loading aktif, tampilkan garis loading.
         * Jika selesai, tampilkan daftar data menggunakan LazyColumn (seperti RecyclerView).
         */
        if (vm.isLoading.value) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        } else {
            LazyColumn {
                // Menampilkan item satu per satu dari list yang ada di ViewModel
                items(vm.items.value) { item ->
                    EquipmentItem(item)
                }
            }
        }
    }
}

@Composable
fun EquipmentItem(item: Equipment) {
    /**
     * Card sebagai wadah setiap item barang.
     */
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            // Bagian Kiri: Informasi Detail Barang
            Column(Modifier.weight(1f)) {
                Text(item.equipmentName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Kode: ${item.equipmentCode}", style = MaterialTheme.typography.bodySmall)
                Text("Kategori: ${item.categoryName}", style = MaterialTheme.typography.bodySmall)
                Text("Stok: ${item.stock}", style = MaterialTheme.typography.bodyMedium)
            }

            // Bagian Kanan: Label Status dengan warna dinamis (Hijau jika Tersedia, Merah jika Rusak)
            val statusColor = if (item.status == "Tersedia") Color(0xFF4CAF50) else Color.Red
            Surface(
                color = statusColor.copy(alpha = 0.1f), // Warna latar belakang transparan
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    item.status,
                    color = statusColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}