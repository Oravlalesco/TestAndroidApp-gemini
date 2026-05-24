package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "vas_tasks")
data class VasTask(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val cargoCode: String,
    val title: String,
    val category: String, // "Kitting (Ensamblaje)", "Etiquetado", "Control de Calidad", "Embalaje Especial"
    val description: String,
    val customerName: String,
    val quantity: Int,
    val priority: String, // "Baja", "Media", "Alta"
    val status: String,   // "Pendiente", "En Proceso", "Completado"
    val operatorEmail: String,
    val createdAt: Long = System.currentTimeMillis()
) : Serializable
