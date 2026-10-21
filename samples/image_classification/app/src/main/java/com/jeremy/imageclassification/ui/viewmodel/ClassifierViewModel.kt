package com.jeremy.imageclassification.ui.viewmodel

import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jeremy.imageclassification.domain.DataResult
import com.jeremy.imageclassification.domain.models.PredictionDomain
import com.jeremy.imageclassification.domain.repository.ClassifierRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger

enum class ClassifierMode {
    LIVE,
    PHOTO,
}

sealed interface ClassifierAction {
    data class ClassifyFrame(
        val bitmap: Bitmap,
        val rotationDegrees: Int,
    ) : ClassifierAction

    data class SelectPhoto(
        val bitmap: Bitmap,
        val rotationDegrees: Int,
    ) : ClassifierAction

    data class SetMode(
        val mode: ClassifierMode,
    ) : ClassifierAction

    data object ClearPhoto : ClassifierAction

    data class CaptureFailed(
        val message: String?,
    ) : ClassifierAction
}

sealed interface ClassifierEvent {
    data class ShowMessage(
        val message: String,
    ) : ClassifierEvent
}

data class ClassifierUiState(
    val isLoading: Boolean = true,
    val predictions: List<PredictionDomain> = emptyList(),
    val inferenceMs: Long? = null,
    val error: String? = null,
    val mode: ClassifierMode = ClassifierMode.LIVE,
    val photo: Bitmap? = null,
)

class ClassifierViewModel(
    private val classifierRepository: ClassifierRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ClassifierUiState())
    val uiState: StateFlow<ClassifierUiState> = _uiState.asStateFlow()
    private val _events = Channel<ClassifierEvent>(Channel.BUFFERED)
    val events: Flow<ClassifierEvent> = _events.receiveAsFlow()

    private val lock = Any()
    private val generation = AtomicInteger()

    @Volatile
    private var closed = false

    private fun updateState(transform: ClassifierUiState.() -> ClassifierUiState) {
        _uiState.update(transform)
    }

    fun onAction(action: ClassifierAction) {
        when (action) {
            is ClassifierAction.ClassifyFrame -> {
                classify(action.bitmap, action.rotationDegrees)
            }

            is ClassifierAction.SelectPhoto -> {
                val photoGeneration = generation.incrementAndGet()
                viewModelScope.launch(Dispatchers.Default) {
                    onPhotoSelected(action.bitmap, action.rotationDegrees, photoGeneration)
                }
            }

            is ClassifierAction.SetMode -> {
                setMode(action.mode)
            }

            ClassifierAction.ClearPhoto -> {
                clearPhoto()
            }

            is ClassifierAction.CaptureFailed -> {
                _events.trySend(ClassifierEvent.ShowMessage("Couldn't capture photo"))
            }
        }
    }

    private fun classify(
        bitmap: Bitmap,
        rotationDegrees: Int,
        expectedMode: ClassifierMode = _uiState.value.mode,
        expectedGeneration: Int = generation.get(),
    ) {
        val result =
            synchronized(lock) {
                if (
                    closed ||
                    generation.get() != expectedGeneration ||
                    _uiState.value.mode != expectedMode
                ) {
                    return
                }
                classifierRepository.classify(bitmap, rotationDegrees)
            }

        updateState {
            if (closed || generation.get() != expectedGeneration || mode != expectedMode) {
                this
            } else {
                when (result) {
                    is DataResult.Success -> {
                        copy(
                            isLoading = false,
                            predictions = result.data.predictions,
                            inferenceMs = result.data.inferenceTimeMillis,
                            error = null,
                        )
                    }

                    is DataResult.Error -> {
                        copy(
                            isLoading = false,
                            predictions = emptyList(),
                            inferenceMs = null,
                            error = result.message,
                        )
                    }
                }
            }
        }
    }

    private fun setMode(mode: ClassifierMode) {
        generation.incrementAndGet()
        updateState {
            copy(
                mode = mode,
                isLoading = false,
                predictions = emptyList(),
                inferenceMs = null,
                error = null,
                photo = null,
            )
        }
    }

    private fun clearPhoto() {
        generation.incrementAndGet()
        updateState {
            copy(
                isLoading = false,
                predictions = emptyList(),
                inferenceMs = null,
                error = null,
                photo = null,
            )
        }
    }

    private fun onPhotoSelected(
        bitmap: Bitmap,
        rotationDegrees: Int,
        photoGeneration: Int,
    ) {
        val rotation = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
        val rotated =
            Bitmap.createBitmap(
                bitmap,
                0,
                0,
                bitmap.width,
                bitmap.height,
                rotation,
                true,
            )
        val upright =
            if (rotated === bitmap) {
                bitmap.copy(Bitmap.Config.ARGB_8888, false)
            } else {
                rotated
            }
        val photo =
            if (maxOf(upright.width, upright.height) > MAX_PHOTO_SIDE) {
                val scale = MAX_PHOTO_SIDE.toFloat() / maxOf(upright.width, upright.height)
                Bitmap.createScaledBitmap(
                    upright,
                    (upright.width * scale).toInt().coerceAtLeast(1),
                    (upright.height * scale).toInt().coerceAtLeast(1),
                    true,
                )
            } else {
                upright
            }

        updateState {
            if (generation.get() != photoGeneration) {
                this
            } else {
                copy(
                    mode = ClassifierMode.PHOTO,
                    photo = photo,
                    isLoading = true,
                    predictions = emptyList(),
                    inferenceMs = null,
                    error = null,
                )
            }
        }
        classify(photo, 0, ClassifierMode.PHOTO, photoGeneration)
    }

    override fun onCleared() {
        synchronized(lock) {
            closed = true
            classifierRepository.close()
        }
    }

    private companion object {
        const val MAX_PHOTO_SIDE = 1024
    }
}
