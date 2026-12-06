package com.jsbv99.gymmate.ui.screens.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jsbv99.gymmate.data.exercises.ExerciseRepository
import com.jsbv99.gymmate.data.exercises.ExerciseVideoRepository
import com.jsbv99.gymmate.data.exercises.ExerciseVideoState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExercisesViewModel @Inject constructor(private val repository: ExerciseRepository, private val videos: ExerciseVideoRepository) : ViewModel() {
    val exercises = repository.exercises
    val status = repository.status
    private val videoState = MutableStateFlow(ExerciseVideoState())
    val video = videoState.asStateFlow()

    fun loadVideo(id: String) {
        videoState.value = ExerciseVideoState(id, loading = true)
        viewModelScope.launch {
            val state = videos.load(id)
            if (videoState.value.id == id) videoState.value = state
        }
    }
    fun refresh() = repository.refresh()
}
