package com.example.ui

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.ModerationResult
import com.example.ai.PromptModerator
import com.example.ai.StudioAiService
import com.example.data.ConsentPreferencesRepository
import com.example.data.ExportResult
import com.example.data.GalleryRepository
import com.example.data.local.GalleryItemEntity
import com.example.model.BackgroundOption
import com.example.model.GeneratedPhotoResult
import com.example.model.HairstyleOption
import com.example.model.OutfitOption
import com.example.model.PoseOption
import com.example.model.StudioStyle
import com.example.model.StudioTab
import com.google.firebase.ai.type.Content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "StudioViewModel"

sealed interface GenerationUiState {
    data object Idle : GenerationUiState
    data class Loading(
        val currentIndex: Int,
        val totalCount: Int,
        val completedResults: List<GeneratedPhotoResult>
    ) : GenerationUiState
    data class Success(val results: List<GeneratedPhotoResult>) : GenerationUiState
    data class Error(
        val message: String,
        val partialResults: List<GeneratedPhotoResult> = emptyList()
    ) : GenerationUiState
}

sealed interface EditUiState {
    data object Idle : EditUiState
    data object Loading : EditUiState
    data class Success(
        val editedBitmap: Bitmap,
        val appliedInstruction: String,
        val strengthPercent: Int,
        val turnCount: Int,
        val isSavedToGallery: Boolean = false
    ) : EditUiState
    data class Error(val message: String) : EditUiState
}

data class GenerateFormState(
    val prompt: String = "",
    val style: StudioStyle = StudioStyle.REALISTIC_FASHION,
    val hairstyle: HairstyleOption = HairstyleOption.NATURAL_STUDIO,
    val outfit: OutfitOption = OutfitOption.EVENING_COUTURE,
    val background: BackgroundOption = BackgroundOption.OBSIDIAN_STUDIO,
    val pose: PoseOption = PoseOption.EDITORIAL_CONFIDENCE,
    val imageCount: Int = 1
)

data class EditFormState(
    val sourceBitmap: Bitmap? = null,
    val instructions: String = "",
    val strengthPercent: Float = 65f,
    val chatTurnCount: Int = 0
)

sealed interface StudioEffect {
    data class ShowMessage(val message: String) : StudioEffect
    data class LaunchShareIntent(val intent: Intent) : StudioEffect
}

class StudioViewModel(
    private val aiService: StudioAiService,
    private val galleryRepository: GalleryRepository,
    private val consentRepository: ConsentPreferencesRepository
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(StudioTab.GENERATE)
    val selectedTab: StateFlow<StudioTab> = _selectedTab.asStateFlow()

    val isAgeVerified: StateFlow<Boolean?> = consentRepository.isVerifiedFlow
        .map<Boolean, Boolean?> { it }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    private val _generateForm = MutableStateFlow(GenerateFormState())
    val generateForm: StateFlow<GenerateFormState> = _generateForm.asStateFlow()

    private val _generationState = MutableStateFlow<GenerationUiState>(GenerationUiState.Idle)
    val generationState: StateFlow<GenerationUiState> = _generationState.asStateFlow()

    private val _editForm = MutableStateFlow(EditFormState())
    val editForm: StateFlow<EditFormState> = _editForm.asStateFlow()

    private val _editState = MutableStateFlow<EditUiState>(EditUiState.Idle)
    val editState: StateFlow<EditUiState> = _editState.asStateFlow()

    private var editChatHistory: List<Content> = emptyList()

    val galleryItems: StateFlow<List<GalleryItemEntity>> = galleryRepository.galleryItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _effects = MutableSharedFlow<StudioEffect>()
    val effects: SharedFlow<StudioEffect> = _effects.asSharedFlow()

    fun selectTab(tab: StudioTab) {
        _selectedTab.value = tab
    }

    fun confirmAgeAndConsent() {
        viewModelScope.launch {
            consentRepository.setVerified(true)
        }
    }

    fun revokeAgeConsent() {
        viewModelScope.launch {
            consentRepository.setVerified(false)
        }
    }

    fun updatePrompt(value: String) {
        _generateForm.update { it.copy(prompt = value) }
    }

    fun selectStyle(style: StudioStyle) {
        _generateForm.update { it.copy(style = style) }
    }

    fun selectHairstyle(hairstyle: HairstyleOption) {
        _generateForm.update { it.copy(hairstyle = hairstyle) }
    }

    fun selectOutfit(outfit: OutfitOption) {
        _generateForm.update { it.copy(outfit = outfit) }
    }

    fun selectBackground(background: BackgroundOption) {
        _generateForm.update { it.copy(background = background) }
    }

    fun selectPose(pose: PoseOption) {
        _generateForm.update { it.copy(pose = pose) }
    }

    fun selectImageCount(count: Int) {
        if (count in listOf(1, 2, 4)) {
            _generateForm.update { it.copy(imageCount = count) }
        }
    }

    fun generatePhotos() {
        val form = _generateForm.value
        val moderation = PromptModerator.moderate(
            form.prompt,
            form.style.displayName,
            form.outfit.label
        )
        if (moderation is ModerationResult.Blocked) {
            _generationState.value = GenerationUiState.Error(moderation.reason)
            return
        }

        viewModelScope.launch {
            val collected = mutableListOf<GeneratedPhotoResult>()
            val total = form.imageCount
            try {
                for (index in 0 until total) {
                    _generationState.value = GenerationUiState.Loading(
                        currentIndex = index + 1,
                        totalCount = total,
                        completedResults = collected.toList()
                    )
                    val bitmap = aiService.generateSinglePhoto(
                        prompt = form.prompt,
                        style = form.style,
                        hairstyle = form.hairstyle,
                        outfit = form.outfit,
                        background = form.background,
                        pose = form.pose,
                        variationIndex = index,
                        totalCount = total
                    )
                    val item = GeneratedPhotoResult(
                        id = UUID.randomUUID().toString(),
                        bitmap = bitmap,
                        prompt = form.prompt.ifBlank {
                            "${form.style.displayName} • ${form.outfit.label} • ${form.background.label}"
                        },
                        styleName = form.style.displayName
                    )
                    collected.add(item)
                }
                _generationState.value = GenerationUiState.Success(collected.toList())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Photo generation failed", e)
                _generationState.value = GenerationUiState.Error(
                    message = e.localizedMessage ?: "Failed to generate photo.",
                    partialResults = collected.toList()
                )
            }
        }
    }

    fun saveGeneratedToGallery(resultId: String) {
        val currentList = when (val state = _generationState.value) {
            is GenerationUiState.Success -> state.results
            is GenerationUiState.Error -> state.partialResults
            is GenerationUiState.Loading -> state.completedResults
            GenerationUiState.Idle -> emptyList()
        }
        val target = currentList.firstOrNull { it.id == resultId } ?: return
        if (target.isSavedToGallery) {
            emitMessage("Already saved to My Gallery.")
            return
        }

        viewModelScope.launch {
            try {
                galleryRepository.saveBitmapToGallery(
                    bitmap = target.bitmap,
                    prompt = target.prompt,
                    styleName = target.styleName,
                    sourceType = "AI Generated"
                )
                markResultAsSaved(resultId)
                emitMessage("Saved to private My Gallery.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed saving generated image", e)
                emitMessage("Could not save image: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    private fun markResultAsSaved(resultId: String) {
        _generationState.update { state ->
            when (state) {
                is GenerationUiState.Success -> state.copy(
                    results = state.results.map {
                        if (it.id == resultId) it.copy(isSavedToGallery = true) else it
                    }
                )
                is GenerationUiState.Error -> state.copy(
                    partialResults = state.partialResults.map {
                        if (it.id == resultId) it.copy(isSavedToGallery = true) else it
                    }
                )
                is GenerationUiState.Loading -> state.copy(
                    completedResults = state.completedResults.map {
                        if (it.id == resultId) it.copy(isSavedToGallery = true) else it
                    }
                )
                GenerationUiState.Idle -> state
            }
        }
    }

    fun onPhotoPickedForEdit(uri: Uri) {
        viewModelScope.launch {
            try {
                val bitmap = galleryRepository.decodeBitmapFromUri(uri)
                editChatHistory = emptyList()
                _editForm.update { it.copy(sourceBitmap = bitmap, chatTurnCount = 0) }
                _editState.value = EditUiState.Idle
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed decoding picked photo", e)
                _editState.value = EditUiState.Error(
                    "Unable to load photo from device: ${e.localizedMessage ?: "Unsupported format"}"
                )
            }
        }
    }

    fun sendBitmapToEdit(bitmap: Bitmap) {
        editChatHistory = emptyList()
        _editForm.update { it.copy(sourceBitmap = bitmap, chatTurnCount = 0) }
        _editState.value = EditUiState.Idle
        _selectedTab.value = StudioTab.EDIT
    }

    fun sendGalleryItemToEdit(item: GalleryItemEntity) {
        viewModelScope.launch {
            try {
                val bitmap = galleryRepository.decodeBitmapFromFile(item.filePath)
                sendBitmapToEdit(bitmap)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitMessage("Failed to load image for editing.")
            }
        }
    }

    fun updateEditInstructions(instructions: String) {
        _editForm.update { it.copy(instructions = instructions) }
    }

    fun updateEditingStrength(strength: Float) {
        _editForm.update { it.copy(strengthPercent = strength.coerceIn(10f, 100f)) }
    }

    fun resetEditChatSession() {
        editChatHistory = emptyList()
        _editForm.update { it.copy(chatTurnCount = 0) }
        _editState.value = EditUiState.Idle
        emitMessage("Edit session reset to original photo.")
    }

    fun clearEditSource() {
        editChatHistory = emptyList()
        _editForm.update { it.copy(sourceBitmap = null, chatTurnCount = 0) }
        _editState.value = EditUiState.Idle
    }

    fun applyAiEdit() {
        val form = _editForm.value
        val source = form.sourceBitmap
        if (source == null) {
            _editState.value = EditUiState.Error("Select an existing photo from your device first.")
            return
        }
        if (form.instructions.isBlank()) {
            _editState.value = EditUiState.Error("Enter edit instructions to apply to your photo.")
            return
        }
        val moderation = PromptModerator.moderate(form.instructions)
        if (moderation is ModerationResult.Blocked) {
            _editState.value = EditUiState.Error(moderation.reason)
            return
        }

        val strengthInt = form.strengthPercent.toInt()
        viewModelScope.launch {
            _editState.value = EditUiState.Loading
            try {
                val turnOutput = aiService.editPhotoWithChat(
                    history = editChatHistory,
                    inputBitmap = source,
                    instructions = form.instructions,
                    strengthPercent = strengthInt
                )
                editChatHistory = turnOutput.updatedHistory
                val nextTurnCount = form.chatTurnCount + 1
                _editForm.update { it.copy(chatTurnCount = nextTurnCount, instructions = "") }
                _editState.value = EditUiState.Success(
                    editedBitmap = turnOutput.bitmap,
                    appliedInstruction = form.instructions.trim(),
                    strengthPercent = strengthInt,
                    turnCount = nextTurnCount
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI photo edit failed", e)
                _editState.value = EditUiState.Error(
                    e.localizedMessage ?: "Failed to edit photo."
                )
            }
        }
    }

    fun saveEditedToGallery() {
        val current = _editState.value as? EditUiState.Success ?: return
        if (current.isSavedToGallery) {
            emitMessage("Already saved to My Gallery.")
            return
        }
        viewModelScope.launch {
            try {
                galleryRepository.saveBitmapToGallery(
                    bitmap = current.editedBitmap,
                    prompt = current.appliedInstruction,
                    styleName = "Edited (${current.strengthPercent}%)",
                    sourceType = "AI Edited"
                )
                _editState.value = current.copy(isSavedToGallery = true)
                emitMessage("Edited photo saved to My Gallery.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitMessage("Could not save edited photo: ${e.localizedMessage ?: "Error"}")
            }
        }
    }

    fun exportBitmap(bitmap: Bitmap, titlePrefix: String) {
        viewModelScope.launch {
            try {
                when (val result = galleryRepository.exportBitmapToDevice(bitmap, titlePrefix)) {
                    is ExportResult.SavedToDevice -> emitMessage(result.message)
                    is ExportResult.ShareReady -> {
                        val intent = galleryRepository.buildShareIntent(result.shareUri)
                        _effects.emit(StudioEffect.LaunchShareIntent(intent))
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Export failed", e)
                emitMessage("Download failed: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    fun exportGalleryItem(item: GalleryItemEntity) {
        viewModelScope.launch {
            try {
                val bitmap = galleryRepository.decodeBitmapFromFile(item.filePath)
                exportBitmap(bitmap, "studio_gallery")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitMessage("Could not export saved image.")
            }
        }
    }

    fun deleteGalleryItem(item: GalleryItemEntity) {
        viewModelScope.launch {
            try {
                galleryRepository.deleteItem(item)
                emitMessage("Photo removed from My Gallery.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitMessage("Could not delete photo.")
            }
        }
    }

    fun clearEntireGallery() {
        viewModelScope.launch {
            try {
                galleryRepository.clearGallery()
                emitMessage("My Gallery cleared.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                emitMessage("Could not clear gallery.")
            }
        }
    }

    private fun emitMessage(message: String) {
        viewModelScope.launch {
            _effects.emit(StudioEffect.ShowMessage(message))
        }
    }

    companion object {
        fun provideFactory(
            aiService: StudioAiService,
            galleryRepository: GalleryRepository,
            consentRepository: ConsentPreferencesRepository
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                StudioViewModel(
                    aiService = aiService,
                    galleryRepository = galleryRepository,
                    consentRepository = consentRepository
                )
            }
        }
    }
}
