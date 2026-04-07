package com.nandaadisaputra.techlab.model

// Data class murni tanpa dependensi
data class Equipment(
    val equipmentId: Int,
    val equipmentCode: String,
    val equipmentName: String,
    val status: String,
    val stock: Int,
    val categoryName: String
)