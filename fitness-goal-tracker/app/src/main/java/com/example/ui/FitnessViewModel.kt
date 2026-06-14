package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.FitnessGoal
import com.example.data.FitnessRepository
import com.example.data.ProgressLog
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class FitnessViewModel(private val repository: FitnessRepository) : ViewModel() {

    val allGoals: StateFlow<List<FitnessGoal>> = repository.allGoals
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedGoal = MutableStateFlow<FitnessGoal?>(null)
    val selectedGoal: StateFlow<FitnessGoal?> = _selectedGoal.asStateFlow()

    val selectedGoalLogs: StateFlow<List<ProgressLog>> = _selectedGoal
        .flatMapLatest { goal ->
            if (goal != null) {
                repository.getLogsForGoal(goal.id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        // Automatically select the first goal once loaded
        viewModelScope.launch {
            allGoals.collectLatest { goals ->
                if (_selectedGoal.value == null && goals.isNotEmpty()) {
                    _selectedGoal.value = goals.first()
                } else if (_selectedGoal.value != null && !goals.any { it.id == _selectedGoal.value?.id }) {
                    // Reset if current selected got deleted
                    _selectedGoal.value = goals.firstOrNull()
                } else if (_selectedGoal.value != null) {
                    // Update referenced object in case values changed
                    val updated = goals.find { it.id == _selectedGoal.value?.id }
                    if (updated != null) {
                        _selectedGoal.value = updated
                    }
                }
            }
        }
    }

    fun selectGoal(goal: FitnessGoal) {
        _selectedGoal.value = goal
    }

    fun addFitnessGoal(title: String, category: String, targetValue: Double, unit: String, targetDays: Int) {
        viewModelScope.launch {
            val targetDate = System.currentTimeMillis() + (targetDays * 24L * 60L * 60L * 1000L)
            val newGoal = FitnessGoal(
                title = title,
                category = category,
                targetValue = targetValue,
                unit = unit,
                targetDate = targetDate
            )
            val id = repository.insertGoal(newGoal)
            
            // If it's the very first goal, auto-select it
            if (allGoals.value.isEmpty()) {
                _selectedGoal.value = newGoal.copy(id = id.toInt())
            }
        }
    }

    fun addProgressLog(goalId: Int, value: Double, notes: String) {
        viewModelScope.launch {
            val log = ProgressLog(
                goalId = goalId,
                value = value,
                notes = notes
            )
            repository.addLog(log)
        }
    }

    fun deleteProgressLog(log: ProgressLog) {
        viewModelScope.launch {
            repository.deleteLog(log)
        }
    }

    fun deleteGoal(goal: FitnessGoal) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
            if (_selectedGoal.value?.id == goal.id) {
                _selectedGoal.value = null
            }
        }
    }

    // Facilitate an optimal first-launch experience
    fun seedSampleData() {
        viewModelScope.launch {
            val cardId = repository.insertGoal(
                FitnessGoal(
                    title = "Weekly Running routine",
                    category = "Cardio",
                    targetValue = 25.0,
                    unit = "km",
                    targetDate = System.currentTimeMillis() + (7 * 24 * 60 * 60 * 1000L)
                )
            )
            repository.addLog(ProgressLog(goalId = cardId.toInt(), value = 5.0, notes = "Day 1 run: Felt amazing, weather was perfect!"))
            repository.addLog(ProgressLog(goalId = cardId.toInt(), value = 8.5, notes = "Interval training: pushed hard on final sprint!"))
            repository.addLog(ProgressLog(goalId = cardId.toInt(), value = 6.0, notes = "Quick recovery jog after work."))

            val weightId = repository.insertGoal(
                FitnessGoal(
                    title = "Target Weight Goal",
                    category = "Weight",
                    targetValue = 78.0,
                    unit = "kg",
                    targetDate = System.currentTimeMillis() + (30 * 24 * 60 * 60 * 1000L)
                )
            )
            // Seeding log from oldest to newest
            repository.addLog(ProgressLog(goalId = weightId.toInt(), value = 82.5, notes = "Starting weight check."))
            repository.addLog(ProgressLog(goalId = weightId.toInt(), value = 81.2, notes = "End of week 1: Clean diet payoffs."))
            repository.addLog(ProgressLog(goalId = weightId.toInt(), value = 80.1, notes = "End of week 2: Keep pushing cardio."))
            repository.addLog(ProgressLog(goalId = weightId.toInt(), value = 79.2, notes = "End of week 3: Strong progress!"))

            val pushId = repository.insertGoal(
                FitnessGoal(
                    title = "Pushup Challenge",
                    category = "Strength",
                    targetValue = 500.0,
                    unit = "reps",
                    targetDate = System.currentTimeMillis() + (14 * 24 * 60 * 60 * 1000L)
                )
            )
            repository.addLog(ProgressLog(goalId = pushId.toInt(), value = 50.0, notes = "Day 1: 5 sets of 10."))
            repository.addLog(ProgressLog(goalId = pushId.toInt(), value = 60.0, notes = "Day 2: Felt stronger!"))
            repository.addLog(ProgressLog(goalId = pushId.toInt(), value = 75.0, notes = "Day 3: Target pushups done."))
        }
    }
}

class FitnessViewModelFactory(private val repository: FitnessRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FitnessViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FitnessViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
