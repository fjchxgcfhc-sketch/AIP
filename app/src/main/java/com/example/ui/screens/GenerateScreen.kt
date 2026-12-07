package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BackgroundOption
import com.example.model.GeneratedPhotoResult
import com.example.model.HairstyleOption
import com.example.model.OutfitOption
import com.example.model.PoseOption
import com.example.model.StudioStyle
import com.example.ui.GenerateFormState
import com.example.ui.GenerationUiState
import com.example.ui.components.FullscreenBitmapDialog
import com.example.ui.components.GoldenPrimaryButton
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioErrorCard
import com.example.ui.components.StudioOptionChip
import com.example.ui.components.StudioShimmerCard
import com.example.ui.theme.StudioChampagneGold
import com.example.ui.theme.StudioObsidian
import com.example.ui.theme.StudioPurpleBorder
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioRoyalPurple
import com.example.ui.theme.StudioSuccessEmerald
import com.example.ui.theme.StudioVelvetElevated
import com.example.ui.theme.StudioVelvetHigh

@Composable
fun GenerateScreen(
    formState: GenerateFormState,
    generationState: GenerationUiState,
    onPromptChange: (String) -> Unit,
    onStyleSelect: (StudioStyle) -> Unit,
    onHairstyleSelect: (HairstyleOption) -> Unit,
    onOutfitSelect: (OutfitOption) -> Unit,
    onBackgroundSelect: (BackgroundOption) -> Unit,
    onPoseSelect: (PoseOption) -> Unit,
    onImageCountSelect: (Int) -> Unit,
    onGenerateClick: () -> Unit,
    onSaveToGallery: (String) -> Unit,
    onDownloadBitmap: (Bitmap) -> Unit,
    onSendToEdit: (Bitmap) -> Unit,
    modifier: Modifier = Modifier
) {
    var previewTarget by remember { mutableStateOf<GeneratedPhotoResult?>(null) }

    val isLoading = generationState is GenerationUiState.Loading
    val displayedResults = when (generationState) {
        is GenerationUiState.Loading -> generationState.completedResults
        is GenerationUiState.Success -> generationState.results
        is GenerationUiState.Error -> generationState.partialResults
        GenerationUiState.Idle -> emptyList()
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
                HeroStudioBanner()
            }

            item {
                StudioCard(borderColor = StudioPurpleGlow.copy(alpha = 0.65f)) {
                    Text(
                        text = stringResource(R.string.prompt_label),
                        style = MaterialTheme.typography.titleMedium,
                        color = StudioChampagneGold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = formState.prompt,
                        onValueChange = onPromptChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generate_prompt_input"),
                        placeholder = {
                            Text(
                                text = stringResource(R.string.prompt_placeholder),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        },
                        trailingIcon = {
                            if (formState.prompt.isNotEmpty()) {
                                IconButton(
                                    onClick = { onPromptChange("") },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Clear,
                                        contentDescription = "Clear prompt",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = StudioChampagneGold,
                            unfocusedBorderColor = StudioPurpleBorder,
                            focusedContainerColor = StudioVelvetElevated,
                            unfocusedContainerColor = StudioVelvetElevated,
                            cursorColor = StudioChampagneGold
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Safety moderated: adult 18+ fashion, glamour, and portrait subjects only.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                StudioCard {
                    SelectorSection(
                        title = "Studio Style",
                        options = StudioStyle.entries,
                        selectedOption = formState.style,
                        labelOf = { it.displayName },
                        onSelect = onStyleSelect,
                        tagPrefix = "style"
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    SelectorSection(
                        title = "Hairstyle",
                        options = HairstyleOption.entries,
                        selectedOption = formState.hairstyle,
                        labelOf = { it.label },
                        onSelect = onHairstyleSelect,
                        tagPrefix = "hair"
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    SelectorSection(
                        title = "Outfit",
                        options = OutfitOption.entries,
                        selectedOption = formState.outfit,
                        labelOf = { it.label },
                        onSelect = onOutfitSelect,
                        tagPrefix = "outfit"
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    SelectorSection(
                        title = "Background",
                        options = BackgroundOption.entries,
                        selectedOption = formState.background,
                        labelOf = { it.label },
                        onSelect = onBackgroundSelect,
                        tagPrefix = "background"
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    SelectorSection(
                        title = "Pose",
                        options = PoseOption.entries,
                        selectedOption = formState.pose,
                        labelOf = { it.label },
                        onSelect = onPoseSelect,
                        tagPrefix = "pose"
                    )
                }
            }

            item {
                StudioCard {
                    Text(
                        text = "Image Count",
                        style = MaterialTheme.typography.titleSmall,
                        color = StudioChampagneGold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(1, 2, 4).forEach { count ->
                            val selected = formState.imageCount == count
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .testTag("image_count_$count")
                                    .clickable(enabled = !isLoading) { onImageCountSelect(count) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) StudioVelvetHigh else StudioVelvetElevated,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) StudioChampagneGold else StudioPurpleBorder
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (count == 1) "1 Photo" else "$count Photos",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) StudioChampagneGold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    GoldenPrimaryButton(
                        text = if (isLoading) {
                            val loading = generationState as GenerationUiState.Loading
                            "Generating ${loading.currentIndex} of ${loading.totalCount}..."
                        } else {
                            stringResource(R.string.generate_cta)
                        },
                        onClick = onGenerateClick,
                        isLoading = isLoading,
                        icon = Icons.Filled.AutoAwesome,
                        testTag = "generate_photo_button"
                    )
                }
            }

            if (generationState is GenerationUiState.Loading) {
                item {
                    StudioShimmerCard(
                        statusText = "Synthesizing Photo ${generationState.currentIndex} of ${generationState.totalCount}",
                        subText = "Studio AI rendering typically takes 30–60s per portrait"
                    )
                }
            }

            if (generationState is GenerationUiState.Error) {
                item {
                    StudioErrorCard(message = generationState.message)
                }
            }

            if (displayedResults.isNotEmpty()) {
                item {
                    Text(
                        text = "Studio Results (${displayedResults.size})",
                        style = MaterialTheme.typography.headlineSmall,
                        color = StudioChampagneGold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(displayedResults, key = { it.id }) { item ->
                    GeneratedPhotoCard(
                        item = item,
                        onZoomClick = { previewTarget = item },
                        onSaveToGallery = { onSaveToGallery(item.id) },
                        onDownload = { onDownloadBitmap(item.bitmap) },
                        onSendToEdit = { onSendToEdit(item.bitmap) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    previewTarget?.let { target ->
        FullscreenBitmapDialog(
            bitmap = target.bitmap,
            title = target.styleName,
            onDismiss = { previewTarget = null }
        )
    }
}

@Composable
private fun HeroStudioBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(156.dp)
            .clip(RoundedCornerShape(22.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_studio_hero),
            contentDescription = "AI Adult Photo Studio banner",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            StudioObsidian.copy(alpha = 0.92f),
                            StudioObsidian.copy(alpha = 0.55f),
                            StudioRoyalPurple.copy(alpha = 0.25f)
                        )
                    )
                )
        )
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = androidx.compose.ui.graphics.Color.Transparent,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, StudioPurpleGlow.copy(alpha = 0.65f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = StudioVelvetElevated.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, StudioChampagneGold.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = "LIVE GEMINI STUDIO ENGINE",
                        style = MaterialTheme.typography.labelSmall,
                        color = StudioChampagneGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Column {
                    Text(
                        text = "Editorial Photo Atelier",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Craft couture portraits & fashion shoots on demand",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun <T> SelectorSection(
    title: String,
    options: List<T>,
    selectedOption: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
    tagPrefix: String
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(options) { option ->
                val label = labelOf(option)
                StudioOptionChip(
                    label = label,
                    selected = option == selectedOption,
                    onClick = { onSelect(option) },
                    testTag = "${tagPrefix}_${label.lowercase().replace(" ", "_")}"
                )
            }
        }
    }
}

@Composable
private fun GeneratedPhotoCard(
    item: GeneratedPhotoResult,
    onZoomClick: () -> Unit,
    onSaveToGallery: () -> Unit,
    onDownload: () -> Unit,
    onSendToEdit: () -> Unit
) {
    StudioCard(
        borderColor = StudioChampagneGold.copy(alpha = 0.6f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onZoomClick)
        ) {
            Image(
                bitmap = item.bitmap.asImageBitmap(),
                contentDescription = item.prompt,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp),
                shape = RoundedCornerShape(50),
                color = StudioObsidian.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, StudioPurpleGlow)
            ) {
                Text(
                    text = item.styleName,
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioChampagneGold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp),
                shape = RoundedCornerShape(50),
                color = StudioObsidian.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, StudioPurpleBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ZoomIn,
                        contentDescription = "Tap to enlarge",
                        tint = StudioChampagneGold,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Preview",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = item.prompt,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onSaveToGallery,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("save_generated_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.dp,
                    if (item.isSavedToGallery) StudioSuccessEmerald else StudioPurpleBorder
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (item.isSavedToGallery) StudioSuccessEmerald else MaterialTheme.colorScheme.onSurface
                ),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Icon(
                    imageVector = if (item.isSavedToGallery) Icons.Filled.BookmarkAdded else Icons.Filled.BookmarkBorder,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (item.isSavedToGallery) stringResource(R.string.saved_to_gallery) else stringResource(R.string.save_to_gallery),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            OutlinedButton(
                onClick = onDownload,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("download_generated_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, StudioChampagneGold.copy(alpha = 0.8f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = StudioChampagneGold),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Download,
                    contentDescription = "Download image",
                    modifier = Modifier.size(18.dp)
                )
            }

            OutlinedButton(
                onClick = onSendToEdit,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("edit_generated_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, StudioRoyalPurple),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = StudioRoyalPurple),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Send to Edit tab",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
