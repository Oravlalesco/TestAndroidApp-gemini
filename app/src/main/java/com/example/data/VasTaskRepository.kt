package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

class VasTaskRepository(private val vasTaskDao: VasTaskDao) {

    fun getAllTasks(): Flow<List<VasTask>> = vasTaskDao.getAllTasks()

    fun getTasksByOperator(email: String): Flow<List<VasTask>> = vasTaskDao.getTasksByOperator(email)

    suspend fun insertTask(task: VasTask) = withContext(Dispatchers.IO) {
        vasTaskDao.insertTask(task)
    }

    suspend fun updateTask(task: VasTask) = withContext(Dispatchers.IO) {
        vasTaskDao.updateTask(task)
    }

    suspend fun updateTaskStatus(taskId: Int, newStatus: String) = withContext(Dispatchers.IO) {
        vasTaskDao.updateTaskStatus(taskId, newStatus)
    }

    suspend fun deleteTask(task: VasTask) = withContext(Dispatchers.IO) {
        vasTaskDao.deleteTask(task)
    }

    suspend fun deleteTaskById(taskId: Int) = withContext(Dispatchers.IO) {
        vasTaskDao.deleteTaskById(taskId)
    }

    suspend fun prepopulateIfEmpty(email: String) = withContext(Dispatchers.IO) {
        val currentTasks = vasTaskDao.getAllTasks().first()
        if (currentTasks.isEmpty()) {
            val defaults = listOf(
                VasTask(
                    cargoCode = "SKU-9021",
                    title = "Etiquetado de Laptops Lenovo",
                    category = "Etiquetado",
                    description = "Pegar etiquetas de advertencia en español antes del despacho de aduanas.",
                    customerName = "TecnoDistribuidora S.A.",
                    quantity = 150,
                    priority = "Alta",
                    status = "En Proceso",
                    operatorEmail = email
                ),
                VasTask(
                    cargoCode = "SKU-4402",
                    title = "Kitting Combo Escolar Premium",
                    category = "Kitting (Ensamblaje)",
                    description = "Ensamblar mochilas conteniendo cuadernos, estuches y lápices de colores.",
                    customerName = "Cervantes Distribuidora",
                    quantity = 320,
                    priority = "Alta",
                    status = "Pendiente",
                    operatorEmail = email
                ),
                VasTask(
                    cargoCode = "SKU-7751",
                    title = "Control de Calidad: Smartphones G15",
                    category = "Control de Calidad",
                    description = "Prueba de encendido, revisión externa contra fisuras de envase y sellado de seguridad.",
                    customerName = "MobilNexus Latam",
                    quantity = 85,
                    priority = "Alta",
                    status = "Pendiente",
                    operatorEmail = email
                ),
                VasTask(
                    cargoCode = "SKU-1120",
                    title = "Embalaje Especial: Líquidos Reactivos",
                    category = "Embalaje Especial",
                    description = "Tratamiento térmico amortiguado con aserrín de absorción en cajas de madera.",
                    customerName = "Química Universal",
                    quantity = 24,
                    priority = "Media",
                    status = "Completado",
                    operatorEmail = email
                ),
                VasTask(
                    cargoCode = "SKU-3112",
                    title = "Desembalaje de Contenedor C-09",
                    category = "Embalaje Especial",
                    description = "Clasificación preliminar e inventariado físico inicial de palets refrigerados.",
                    customerName = "Fresco Frutas del Sur",
                    quantity = 500,
                    priority = "Baja",
                    status = "Completado",
                    operatorEmail = email
                )
            )
            for (task in defaults) {
                vasTaskDao.insertTask(task)
            }
        }
    }
}
