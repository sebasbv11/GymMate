package com.jsbv99.gymmate.ui.screens.routines

import androidx.lifecycle.ViewModel
import com.jsbv99.gymmate.data.routines.RoutineRepository
import com.jsbv99.gymmate.model.Routine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class RoutinesViewModel @Inject constructor(private val repository: RoutineRepository) : ViewModel() {
    val routines = repository.routines
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    suspend fun delete(id: String): Boolean = try {
        _error.value = null
        repository.delete(id)
        true
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (failure: Exception) {
        _error.value = "No se pudo eliminar la rutina. Revisa tu conexión e inténtalo de nuevo."
        false
    }
    suspend fun save(routine: Routine): Boolean = try {
        _error.value = null
        repository.save(routine)
        true
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (failure: Exception) {
        _error.value = "No se pudo guardar la rutina. Revisa tu conexión e inténtalo de nuevo."
        false
    }
}
