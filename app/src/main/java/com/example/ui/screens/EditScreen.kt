package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.EditFormState
import com.example.ui.EditUiState
import com.example.ui.components.FullscreenBitmapDialog
import com.example.ui.components.GoldenPrimaryButton
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioErrorCard
import com.example.ui.components.StudioOptionChip
import com.example.ui.components.StudioShimmerCard
import com.example.ui.theme.StudioChampagneGold
import com.example.ui.theme.StudioPurpleBorder
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioSuccessEmerald
import com.example.ui.theme.StudioVelvetElevated
import com.example.ui.theme.StudioVelvetHigh

private val editPresets = listOf(
    "Add warm golden hour studio rim lighting",
    "Transform backdrop into a dark purple neon loft",
    "Classic black-and-white Vogue editorial grade",
    "Refine wardrobe into sleek evening couture"
)

@Composable
fun EditScreen(
    formState: EditFormState,
    editState: EditUiState,
    onPhotoPicked: (Uri) -> Unit,
    onClearSource: () -> Unit,
    onResetEditSession: () -> Unit,
    onInstructionsChange: (String) -> Unit,
    onStrengthChange: (Float) -> Unit,
    onApplyEditClick: () -> Unit,
    onSaveEditedToGallery: () -> Unit,
    onDownloadBitmap: (Bitmap) -> Unit,
    modifier: Modifier = Modifier
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let(onPhotoPicked) }
    )

    var showBeforeAfterOriginal by remember { mutableStateOf(false) }
    var fullscreenBitmap by remember { mutableStateOf<Pair<Bitmap, String>?>(null) }

    val isLoading = editState is EditUiState.Loading
    val strengthInt = formState.strengthPercent.toInt()
    val strengthLabel = when {
        strengthInt <= 35 -> "Slightly Modify ($strengthInt%)"
        strengthInt <= 70 -> "Balanced ($strengthInt%)"
        else -> "Dramatically Change ($strengthInt%)"
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                StudioCard(
                    borderColor = StudioPurpleBorder.copy(alpha = 0.55f),
                    containerColor = StudioVelvetElevated
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "On-device privacy",
                            tint = StudioChampagneGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Private On-Device Selection: Selected photos stay on your device with zero automatic uploads.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                StudioCard(borderColor = StudioPurpleGlow.copy(alpha = 0.65f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Source Photo",
                                style = MaterialTheme.typography.titleMedium,
                                color = StudioChampagneGold
                            )
                            if (formState.chatTurnCount > 0) {
                                Text(
                                    text = "Conversational Studio Chat • Turn ${formState.chatTurnCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StudioPurpleGlow
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (formState.chatTurnCount > 0) {
                                OutlinedButton(
                                    onClick = onResetEditSession,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("reset_edit_chat_button"),
                                    border = BorderStroke(1.dp, StudioChampagneGold.copy(alpha = 0.7f)),
                                    contentPadding = PaddingValues(horizontal = 10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = "Reset edit chat session",
                                        tint = StudioChampagneGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Reset",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = StudioChampagneGold
                                    )
                                }
                            }
                            if (formState.sourceBitmap != null) {
                                OutlinedButton(
                                    onClick = onClearSource,
                                    modifier = Modifier.height(48.dp),
                                    border = BorderStroke(1.dp, StudioPurpleBorder),
                                    contentPadding = PaddingValues(horizontal = 12.dp)
                                ) {
                                    Text("Clear", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val source = formState.sourceBitmap
                    if (source == null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("pick_photo_dropzone"),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                modifier = Modifier.fillMaxSize(),
                                shape = RoundedCornerShape(16.dp),
                                color = StudioVelvetElevated,
                                border = BorderStroke(1.5.dp, StudioPurpleBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AddPhotoAlternate,
                                        contentDescription = "Upload existing photo",
                                        tint = StudioChampagneGold,
                                        modifier = Modifier.size(42.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = stringResource(R.string.pick_photo_cta),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Uses Android Photo Picker — no storage permission needed",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { fullscreenBitmap = source to "Source Photo" }
                        ) {
                            Image(
                                bitmap = source.asImageBitmap(),
                                contentDescription = "Selected photo to edit",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("change_source_photo_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, StudioPurpleBorder)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddPhotoAlternate,
                                contentDescription = null,
                                tint = StudioChampagneGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Choose Different Photo", color = StudioChampagneGold)
                        }
                    }
                }
            }

            item {
                StudioCard {
                    Text(
                        text = if (formState.chatTurnCount > 0) {
                            "Follow-up Edit Instruction (Conversational)"
                        } else {
                            "Edit Instructions"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = StudioChampagneGold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = formState.instructions,
                        onValueChange = onInstructionsChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_instructions_input"),
                        placeholder = {
                            Text(
                                text = if (formState.chatTurnCount > 0) {
                                    "Describe your next refinement (e.g., soften shadows, deepen purple backdrop)..."
                                } else {
                                    "e.g., Add purple studio rim lighting and warm gold highlights..."
                                },
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        },
                        trailingIcon = {
                            if (formState.instructions.isNotEmpty()) {
                                IconButton(
                                    onClick = { onInstructionsChange("") },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Clear,
                                        contentDescription = "Clear instructions",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = StudioChampagneGold,
                            unfocusedBorderColor = StudioPurpleBorder,
                            focusedContainerColor = StudioVelvetElevated,
                            unfocusedContainerColor = StudioVelvetElevated,
                            cursorColor = StudioChampagneGold
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(editPresets) { preset ->
                            StudioOptionChip(
                                label = preset,
                                selected = formState.instructions == preset,
                                onClick = { onInstructionsChange(preset) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Editing Strength",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strengthLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = StudioChampagneGold
                        )
                    }

                    Slider(
                        value = formState.strengthPercent,
                        onValueChange = onStrengthChange,
                        valueRange = 10f..100f,
                        steps = 8,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editing_strength_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = StudioChampagneGold,
                            activeTrackColor = StudioChampagneGold,
                            inactiveTrackColor = StudioPurpleBorder.copy(alpha = 0.45f)
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    GoldenPrimaryButton(
                        text = when {
                            isLoading -> "Applying AI Studio Edit..."
                            formState.chatTurnCount > 0 -> "Refine Edited Photo (Turn ${formState.chatTurnCount + 1})"
                            else -> stringResource(R.string.apply_edit_cta)
                        },
                        onClick = onApplyEditClick,
                        enabled = formState.sourceBitmap != null && formState.instructions.isNotBlank(),
                        isLoading = isLoading,
                        icon = Icons.Filled.AutoFixHigh,
                        testTag = "apply_ai_edit_button"
                    )
                }
            }

            if (editState is EditUiState.Loading) {
                item {
                    StudioShimmerCard(
                        statusText = "Applying Studio AI Edit",
                        subText = "Blending lighting & styling at $strengthInt% strength (30–60s)"
                    )
                }
            }

            if (editState is EditUiState.Error) {
                item {
                    StudioErrorCard(message = editState.message)
                }
            }

            if (editState is EditUiState.Success) {
                item {
                    StudioCard(borderColor = StudioChampagneGold.copy(alpha = 0.7f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Edited Preview",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = StudioChampagneGold
                                )
                                Text(
                                    text = "Turn ${editState.turnCount} • ${editState.strengthPercent}% strength",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StudioOptionChip(
                                    label = "Edited",
                                    selected = !showBeforeAfterOriginal,
                                    onClick = { showBeforeAfterOriginal = false }
                                )
                                StudioOptionChip(
                                    label = "Original",
                                    selected = showBeforeAfterOriginal,
                                    onClick = { showBeforeAfterOriginal = true }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        val shownBitmap = if (showBeforeAfterOriginal && formState.sourceBitmap != null) {
                            formState.sourceBitmap
                        } else {
                            editState.editedBitmap
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    fullscreenBitmap = shownBitmap to (if (showBeforeAfterOriginal) "Original Photo" else "AI Edited Photo")
                                }
                        ) {
                            Image(
                                bitmap = shownBitmap.asImageBitmap(),
                                contentDescription = "Edited photo preview",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onSaveEditedToGallery,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("save_edited_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (editState.isSavedToGallery) StudioSuccessEmerald else StudioPurpleBorder
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = if (editState.isSavedToGallery) StudioSuccessEmerald else MaterialTheme.colorScheme.onSurface
                                )
                            ) {
                                Icon(
                                    imageVector = if (editState.isSavedToGallery) Icons.Filled.BookmarkAdded else Icons.Filled.BookmarkBorder,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (editState.isSavedToGallery) stringResource(R.string.saved_to_gallery) else stringResource(R.string.save_to_gallery),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            OutlinedButton(
                                onClick = { onDownloadBitmap(editState.editedBitmap) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("download_edited_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, StudioChampagneGold),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = StudioChampagneGold)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.download_image),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    fullscreenBitmap?.let { (bmp, label) ->
        FullscreenBitmapDialog(
            bitmap = bmp,
            title = label,
            onDismiss = { fullscreenBitmap = null }
        )
    }
}
