package com.example.Laboratorio8.ui

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.Laboratorio8.data.DataStoreManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReviewViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val dataStoreManager: DataStoreManager
) : ViewModel() {

    companion object {
        private const val KEY_COMMENT = "comment"
    }

    // 2. SavedStateHandle para el comentario (sobrevive a muerte de proceso y rotación)
    val comment = savedStateHandle.getStateFlow(KEY_COMMENT, "")

    // 3. Puntaje numérico observable por Compose (sobrevive a rotación al estar en el ViewModel)
    private var _score = mutableIntStateOf(1) // Iniciamos en 1 como mínimo
    val score: State<Int> = _score

    init {
        // Al iniciar, si no hay nada en el estado guardado, cargamos del disco
        viewModelScope.launch {
            if (comment.value.isEmpty()) {
                val savedDraft = dataStoreManager.draftContentFlow.first()
                savedStateHandle[KEY_COMMENT] = savedDraft
            }
        }
    }

    // 4. Funciones para actualizar estado
    fun onCommentChange(newComment: String) {
        // Actualizamos el estado en SavedStateHandle (sobrevive a muerte de proceso)
        savedStateHandle[KEY_COMMENT] = newComment
    }

    fun onScoreChange(newScore: Int) {
        _score.intValue = newScore
    }

    // 5. Función para persistir en disco (Borrador)
    fun saveDraft() {
        viewModelScope.launch {
            dataStoreManager.saveDraftContent(comment.value)
        }
    }
}
