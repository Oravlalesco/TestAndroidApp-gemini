package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.VasTask
import com.example.data.VasTaskRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class VasViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: VasTaskRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = VasTaskRepository(database.vasTaskDao())
    }

    private val _currentOperatorEmail = MutableStateFlow("")
    val currentOperatorEmail: StateFlow<String> = _currentOperatorEmail.asStateFlow()

    // Filters and search
    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedPriority = MutableStateFlow<String?>(null)
    val selectedPriority: StateFlow<String?> = _selectedPriority.asStateFlow()

    fun setOperator(email: String) {
        _currentOperatorEmail.value = email
        viewModelScope.launch {
            repository.prepopulateIfEmpty(email)
        }
    }

    // Reactive task list based on operator, filtered category, and search query
    val tasks: StateFlow<List<VasTask>> = combine(
        _currentOperatorEmail.flatMapLatest { email ->
            repository.getTasksByOperator(email)
        },
        _selectedCategory,
        _searchQuery,
        _selectedPriority
    ) { rawTasks, category, query, priority ->
        rawTasks.filter { task ->
            val matchCategory = category == null || task.category == category
            val matchQuery = query.isEmpty() || 
                    task.title.contains(query, ignoreCase = true) || 
                    task.cargoCode.contains(query, ignoreCase = true) ||
                    task.customerName.contains(query, ignoreCase = true)
            val matchPriority = priority == null || task.priority == priority
            matchCategory && matchQuery && matchPriority
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Derived statistics for analytics
    val totalTaskCount: StateFlow<Int> = tasks.map { it.size }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val completedCount: StateFlow<Int> = tasks.map { list ->
        list.count { it.status == "Completado" }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val inProgressCount: StateFlow<Int> = tasks.map { list ->
        list.count { it.status == "En Proceso" }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val pendingCount: StateFlow<Int> = tasks.map { list ->
        list.count { it.status == "Pendiente" }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val categoryDistribution: StateFlow<Map<String, Int>> = tasks.map { list ->
        list.groupBy { it.category }.mapValues { it.value.size }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
    }

    fun selectPriority(priority: String?) {
        _selectedPriority.value = priority
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addTask(
        cargoCode: String,
        title: String,
        category: String,
        description: String,
        customerName: String,
        quantity: Int,
        priority: String
    ) {
        viewModelScope.launch {
            val newTask = VasTask(
                cargoCode = cargoCode.trim().uppercase(),
                title = title.trim(),
                category = category,
                description = description.trim(),
                customerName = customerName.trim(),
                quantity = if (quantity <= 0) 1 else quantity,
                priority = priority,
                status = "Pendiente",
                operatorEmail = _currentOperatorEmail.value
            )
            repository.insertTask(newTask)
        }
    }

    fun updateTaskStatus(taskId: Int, nextStatus: String) {
        viewModelScope.launch {
            repository.updateTaskStatus(taskId, nextStatus)
        }
    }

    fun removeTask(task: VasTask) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }
}
