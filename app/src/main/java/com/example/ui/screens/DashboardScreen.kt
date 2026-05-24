package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserSession
import com.example.data.VasTask
import com.example.ui.VasViewModel
import com.example.ui.theme.*

@Composable
fun DashboardScreen(
    userSession: UserSession,
    vasViewModel: VasViewModel,
    onLogout: () -> Unit,
    onAddTaskRequested: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDeleteDialogForTask by remember { mutableStateOf<VasTask?>(null) }
    val tasks by vasViewModel.tasks.collectAsState()

    val totalCount by vasViewModel.totalTaskCount.collectAsState()
    val completedCount by vasViewModel.completedCount.collectAsState()
    val inProgressCount by vasViewModel.inProgressCount.collectAsState()
    val pendingCount by vasViewModel.pendingCount.collectAsState()
    val distribution by vasViewModel.categoryDistribution.collectAsState()

    val selectedCategory by vasViewModel.selectedCategory.collectAsState()
    val selectedPriority by vasViewModel.selectedPriority.collectAsState()
    val searchQuery by vasViewModel.searchQuery.collectAsState()

    // Active bottom navigation state simulation
    var activeTab by remember { mutableStateOf("Dashboard") }

    // Bind operator details to trigger DB load/pre-population
    LaunchedEffect(userSession.email) {
        vasViewModel.setOperator(userSession.email)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            // Elegant Polish Bottom Navigation Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = if (MaterialTheme.colorScheme.primary == LogiPurplePrimary) Color(0xFFF3F0F4) else Color(0xFF252429),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val tabs = listOf(
                        Triple("Dashboard", Icons.Default.Home, "Dashboard"),
                        Triple("Workflow", Icons.Default.TaskAlt, "Workflow"),
                        Triple("Scan", Icons.Default.QrCodeScanner, "Scan"),
                        Triple("Reports", Icons.Default.Analytics, "Reports")
                    )

                    tabs.forEach { (tabId, icon, label) ->
                        val isSelected = activeTab == tabId
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { activeTab = tabId }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                                    )
                                    .padding(horizontal = 20.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            // Elegant large FAB matching the theme's aesthetic (rounded-2xl style)
            FloatingActionButton(
                onClick = onAddTaskRequested,
                containerColor = LogiPurplePrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .shadow(elevation = 6.dp, shape = RoundedCornerShape(16.dp))
                    .testTag("add_task_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar Tarea VAS",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            // 1. Sleek Top Header Matching HTML layout
            OperatorHeaderView(
                session = userSession,
                onLogout = onLogout
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 2. Summary Section - Styled beautifully in 2 rounded-3xl colored cards
                item {
                    AnalyticsGridView(
                        total = totalCount,
                        pending = pendingCount,
                        inProgress = inProgressCount,
                        completed = completedCount
                    )
                }

                // 3. Category Distribution Custom Canvas Chart - Polish card version
                item {
                    CategoryDistributionChartView(distribution)
                }

                // 4. Searching and Quick Filters Block
                item {
                    FiltersBlockView(
                        searchQuery = searchQuery,
                        onSearchChange = { vasViewModel.setSearchQuery(it) },
                        selectedCategory = selectedCategory,
                        onCategorySelect = { vasViewModel.selectCategory(it) },
                        selectedPriority = selectedPriority,
                        onPrioritySelect = { vasViewModel.selectPriority(it) }
                    )
                }

                // 5. Section Title: "Procesos Activos" (or "Active Process" from Design Theme)
                item {
                    Text(
                        text = "PROCESOS ACTIVOS",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                    )
                }

                // 6. Active Operations Task List using Rounded-2rem (RoundedCornerShape(24.dp)) Cards
                if (tasks.isEmpty()) {
                    item {
                        EmptyStateView(
                            hasFilters = selectedCategory != null || selectedPriority != null || searchQuery.isNotEmpty()
                        )
                    }
                } else {
                    items(items = tasks, key = { it.id }) { task ->
                        VasTaskRowCard(
                            task = task,
                            onAdvanceStatus = {
                                val nextStatus = when (task.status) {
                                    "Pendiente" -> "En Proceso"
                                    "En Proceso" -> "Completado"
                                    else -> "Completado"
                                }
                                vasViewModel.updateTaskStatus(task.id, nextStatus)
                            },
                            onDeleteRequested = {
                                showDeleteDialogForTask = task
                            }
                        )
                    }
                }

                // 7. Recent Operations / Quick Insights list (From custom Design HTML mock details)
                item {
                    RecentOperationsSection()
                }
            }
        }

        // Delete Confirm Dialog
        showDeleteDialogForTask?.let { task ->
            AlertDialog(
                onDismissRequest = { showDeleteDialogForTask = null },
                title = { Text(text = "Eliminar Registro") },
                text = { Text(text = "¿Está seguro de que desea eliminar la tarea para ${task.title} (${task.cargoCode})?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            vasViewModel.removeTask(task)
                            showDeleteDialogForTask = null
                        }
                    ) {
                        Text("Eliminar", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialogForTask = null }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
fun OperatorHeaderView(
    session: UserSession,
    onLogout: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val darkTheme = isSystemInDarkTheme()
        // Menu item on the left
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (darkTheme) Color(0xFF352F44) else Color(0xFFE8DEF8))
                    .clickable { /* decorative menu action */ },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Menú",
                    tint = if (darkTheme) Color(0xFFD0BCFF) else Color(0xFF21005D),
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = "Logistics VAS",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Google profile avatar and action details
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "Google Account",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = LogiPurplePrimary,
                    letterSpacing = 1.sp
                )
                Text(
                    text = session.email.ifEmpty { "operador@logis.com" },
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Power initial avatar button with gradient border
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(LogiPurplePrimary, Color(0xFFD0BCFF))
                        )
                    )
                    .clickable { onLogout() }
                    .testTag("logout_button"),
                contentAlignment = Alignment.Center
            ) {
                val initial = if (session.name.isNotEmpty()) {
                    if (session.name.length >= 2) {
                        session.name.substring(0, 2).uppercase()
                    } else {
                        session.name.take(1).uppercase()
                    }
                } else if (session.email.isNotEmpty()) {
                    session.email.take(2).uppercase()
                } else {
                    "OP"
                }
                Text(
                    text = initial,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun AnalyticsGridView(
    total: Int,
    pending: Int,
    inProgress: Int,
    completed: Int
) {
    Column {
        Text(
            text = "Resumen de Carga (Turno Actual)",
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
        )

        // Custom responsive grid matching HTML's big rounded corner cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Purple primary active card style
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(115.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFD0BCFF))
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        imageVector = Icons.Default.Inventory2,
                        contentDescription = null,
                        tint = Color(0xFF21005D),
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = total.toString(),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D),
                            lineHeight = 32.sp
                        )
                        Text(
                            text = "Tareas Activas",
                            fontSize = 11.sp,
                            color = Color(0xFF21005D).copy(alpha = 0.8f),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Light violet secondary card style
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(115.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFEADDFF))
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalShipping,
                        contentDescription = null,
                        tint = Color(0xFF21005D),
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = pending.toString(),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D),
                            lineHeight = 32.sp
                        )
                        Text(
                            text = "Por Iniciar",
                            fontSize = 11.sp,
                            color = Color(0xFF21005D).copy(alpha = 0.8f),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Process details mini cards section (In Progress vs Completed)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // En Proceso Details
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF3CD)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Loop,
                            contentDescription = null,
                            tint = Color(0xFF856404),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(text = "En Proceso", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        Text(text = "$inProgress Lotes", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            // Listo Details
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFD4EDDA)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color(0xFF155724),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(text = "Completados", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                        Text(text = "$completed Lotes", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryDistributionChartView(distribution: Map<String, Int>) {
    val categories = listOf("Kitting", "Etiquetado", "Control Calidad", "Embalaje")
    val values = categories.map { category ->
        val rawKey = when (category) {
            "Kitting" -> "Kitting (Ensamblaje)"
            "Etiquetado" -> "Etiquetado"
            "Control Calidad" -> "Control de Calidad"
            "Embalaje" -> "Embalaje Especial"
            else -> category
        }
        distribution[rawKey] ?: 0
    }

    val maxVal = values.maxOrNull()?.coerceAtLeast(1) ?: 1

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Distribución de Servicios",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Lotes de valor agregado asignados",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Dynamic interactive Compose Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val barCount = categories.size
                val spacing = 20.dp.toPx()
                val totalSpacing = spacing * (barCount + 1)
                val barWidth = (canvasWidth - totalSpacing) / barCount

                for (i in 0 until barCount) {
                    val count = values[i]
                    val fraction = count.toFloat() / maxVal
                    val barHeight = canvasHeight * fraction * 0.70f

                    val x = spacing + i * (barWidth + spacing)
                    val y = canvasHeight - barHeight

                    // Render gorgeous bar columns
                    drawRoundRect(
                        color = when (i) {
                            0 -> LogiPurplePrimary
                            1 -> Color(0xFFC51162)
                            2 -> Color(0xFFEF6C00)
                            else -> Color(0xFF2E7D32)
                        },
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )

                    // Draw labels
                    drawContext.canvas.nativeCanvas.apply {
                        val paint = android.graphics.Paint().apply {
                            color = android.graphics.Color.GRAY
                            textSize = 11.sp.toPx()
                            isFakeBoldText = true
                            textAlign = android.graphics.Paint.Align.CENTER
                        }
                        drawText(
                            count.toString(),
                            x + barWidth / 2,
                            y - 6.dp.toPx(),
                            paint
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Label key guide under the canvas chart
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                categories.forEachIndexed { idx, label ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    when (idx) {
                                        0 -> LogiPurplePrimary
                                        1 -> Color(0xFFC51162)
                                        2 -> Color(0xFFEF6C00)
                                        else -> Color(0xFF2E7D32)
                                    },
                                    CircleShape
                                )
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FiltersBlockView(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedCategory: String?,
    onCategorySelect: (String?) -> Unit,
    selectedPriority: String?,
    onPrioritySelect: (String?) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
    ) {
        // High quality outlined text field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_ref_input"),
            placeholder = { Text("Buscar SKU, lote o cliente...") },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = LogiPurplePrimary) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = LogiPurplePrimary,
                unfocusedBorderColor = LogiBorderLight
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Category pills selector row
        val cats = listOf("Kitting (Ensamblaje)", "Etiquetado", "Control de Calidad", "Embalaje Especial")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterPill(
                label = "Todos los servicios",
                selected = selectedCategory == null,
                onClick = { onCategorySelect(null) }
            )

            cats.forEach { cat ->
                val shortName = when (cat) {
                    "Kitting (Ensamblaje)" -> "Kitting"
                    "Control de Calidad" -> "C. Calidad"
                    "Embalaje Especial" -> "Embalaje"
                    else -> cat
                }
                FilterPill(
                    label = shortName,
                    selected = selectedCategory == cat,
                    onClick = { onCategorySelect(cat) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Priority Quick Selector Row
        val priorities = listOf("Alta", "Media", "Baja")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Prioridad:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                modifier = Modifier.padding(end = 4.dp)
            )

            FilterPill(
                label = "Cualquiera",
                selected = selectedPriority == null,
                onClick = { onPrioritySelect(null) }
            )

            priorities.forEach { prio ->
                FilterPill(
                    label = prio,
                    selected = selectedPriority == prio,
                    onClick = { onPrioritySelect(prio) }
                )
            }
        }
    }
}

@Composable
fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) LogiPurplePrimary else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (selected) LogiPurplePrimary else LogiBorderLight),
        contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.height(36.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
fun VasTaskRowCard(
    task: VasTask,
    onAdvanceStatus: () -> Unit,
    onDeleteRequested: () -> Unit
) {
    // Elegant rounded-2rem card layout matching the professional polish HTML theme
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(24.dp))
            .testTag("task_item_card_${task.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, LogiBorderLight.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header with SKU ID, status & priority badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "SKU: ${task.cargoCode.uppercase()}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = LogiPurplePrimary,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = task.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }

                // Top Badge Status
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            when (task.status) {
                                "Completado" -> Color(0xFFD4EDDA)
                                "En Proceso" -> Color(0xFFE8DEF8)
                                else -> Color(0xFFE9ECEF)
                            }
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when (task.status) {
                            "Completado" -> "LISTO"
                            "En Proceso" -> "PROCESO"
                            else -> "PENDIENTE"
                        },
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = when (task.status) {
                            "Completado" -> Color(0xFF155724)
                            "En Proceso" -> Color(0xFF21005D)
                            else -> Color(0xFF495057)
                        }
                    )
                }
            }

            // Description block
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = task.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            // Dynamic Completion Progress Bar matching design specifications (e.g. 72% logic)
            if (task.status == "En Proceso") {
                Spacer(modifier = Modifier.height(12.dp))
                val completionFraction = 0.72f // Aesthetic status progression demo fraction
                val completionPercent = (completionFraction * 100).toInt()

                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Progreso del Lote",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Text(
                            text = "$completionPercent%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = LogiPurplePrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFE6E1E5))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(completionFraction)
                                .clip(RoundedCornerShape(4.dp))
                                .background(LogiPurplePrimary)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = LogiBorderLight.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(10.dp))

            // Footer metadata & Action triggers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Client details
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Business,
                            contentDescription = null,
                            tint = LogiPurplePrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column {
                        Text(
                            text = task.customerName,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Cant: ${task.quantity} u.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }

                // Interactive Primary Buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Trash Delete Trigger
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .clickable { onDeleteRequested() }
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Action status trigger
                    if (task.status != "Completado") {
                        Button(
                            onClick = onAdvanceStatus,
                            shape = RoundedCornerShape(20.dp), // pill shape matching HTML complete step
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LogiPurplePrimary,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .height(40.dp)
                                .testTag("advance_status_button_${task.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (task.status == "Pendiente") Icons.Default.PlayArrow else Icons.Default.Done,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (task.status == "Pendiente") "Iniciar" else "Mandar Listo",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        // Completely completed badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFD4EDDA))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                "LOTE CERRADO",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF155724)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecentOperationsSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Text(
            text = "OPERACIONES RECIENTES",
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Mock operational insight log 1 (Pink Badge tag label from HTML)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                .border(1.dp, LogiBorderLight.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(InsightPinkBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Label,
                    contentDescription = null,
                    tint = InsightPinkText,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Etiquetado (EU Standards)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "2,400 unidades procesadas hoy",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Mock operational insight log 2 (Blue Badge QC)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                .border(1.dp, LogiBorderLight.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(InsightBlueBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FactCheck,
                    contentDescription = null,
                    tint = InsightBlueText,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Inspección de Calidad",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Lote #442 - Control de Calidad Aprobado",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun EmptyStateView(hasFilters: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, LogiBorderLight.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (hasFilters) Icons.Default.FilterListOff else Icons.Default.Inbox,
                contentDescription = null,
                tint = LogiPurplePrimary.copy(alpha = 0.5f),
                modifier = Modifier.size(54.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (hasFilters) "Sin coincidencias" else "¡Todo listo!",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (hasFilters) {
                    "No se encontraron lotes de servicios que se ajusten a la búsqueda o filtros aplicados."
                } else {
                    "No tiene tareas de valor agregado pendientes asignadas a su terminal de operaciones."
                },
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}
