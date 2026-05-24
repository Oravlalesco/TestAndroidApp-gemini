package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.VasViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskScreen(
    vasViewModel: VasViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var cargoCode by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var customerName by remember { mutableStateOf("") }
    var quantityString by remember { mutableStateOf("100") }
    var description by remember { mutableStateOf("") }

    val categories = listOf("Kitting (Ensamblaje)", "Etiquetado", "Control de Calidad", "Embalaje Especial")
    var selectedCategory by remember { mutableStateOf(categories[0]) }
    var categoryExpanded by remember { mutableStateOf(false) }

    val priorities = listOf("Alta", "Media", "Baja")
    var selectedPriority by remember { mutableStateOf(priorities[1]) } // Media as default

    var showErrorMsg by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Nueva Orden de Servicio",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Error notice banner
            showErrorMsg?.let { error ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 1. Cargo Code Input
            Text(
                text = "Identificación de Carga",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            OutlinedTextField(
                value = cargoCode,
                onValueChange = { cargoCode = it },
                label = { Text("Código SKU / Lote (ej: SKU-9012)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cargo_code_input"),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters
                )
            )

            // 2. Title & Customer Name Row
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Nombre del servicio (ej: Reempaque de Juguetes)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_title_input"),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    label = { Text("Cliente / Importador") },
                    modifier = Modifier
                        .weight(1.5f)
                        .testTag("customer_name_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words
                    )
                )

                OutlinedTextField(
                    value = quantityString,
                    onValueChange = { quantityString = it.filter { char -> char.isDigit() } },
                    label = { Text("Cantidad") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quantity_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            // 3. Category Selection Dropdown
            Text(
                text = "Seleccione Tipo de Servicio",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = selectedCategory,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            modifier = Modifier.clickable { categoryExpanded = !categoryExpanded }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { categoryExpanded = !categoryExpanded }
                        .testTag("category_field"),
                    shape = RoundedCornerShape(8.dp)
                )

                DropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                selectedCategory = cat
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }

            // 4. Priority selection chips
            Text(
                text = "Grado de Prioridad",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                priorities.forEach { prio ->
                    val isSelected = selectedPriority == prio
                    val contentColor = when {
                        isSelected && prio == "Alta" -> Color.White
                        isSelected && prio == "Media" -> Color.White
                        isSelected && prio == "Baja" -> Color.White
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    val containerColor = when {
                        isSelected && prio == "Alta" -> Color(0xFFEF4444)
                        isSelected && prio == "Media" -> Color(0xFFF59E0B)
                        isSelected && prio == "Baja" -> Color(0xFF3B82F6)
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(containerColor)
                            .clickable { selectedPriority = prio }
                            .testTag("priority_chip_$prio"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = prio,
                            color = contentColor,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            // 5. Description Text
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Detalle de las instrucciones") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .testTag("description_input"),
                maxLines = 4,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Save Action button
            Button(
                onClick = {
                    val qty = quantityString.toIntOrNull() ?: 0
                    if (cargoCode.trim().isEmpty() || title.trim().isEmpty() || customerName.trim().isEmpty()) {
                        showErrorMsg = "Por favor, complete todos los campos obligatorios."
                    } else if (qty <= 0) {
                        showErrorMsg = "La cantidad debe ser mayor a cero."
                    } else {
                        showErrorMsg = null
                        vasViewModel.addTask(
                            cargoCode = cargoCode,
                            title = title,
                            category = selectedCategory,
                            description = description,
                            customerName = customerName,
                            quantity = qty,
                            priority = selectedPriority
                        )
                        onBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_task_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = "Registrar Orden en Bodega",
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp
                )
            }
        }
    }
}
