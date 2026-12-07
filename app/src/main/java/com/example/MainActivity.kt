package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.StudioAiService
import com.example.ai.configureAppCheck
import com.example.data.ConsentPreferencesRepository
import com.example.data.GalleryRepository
import com.example.data.local.StudioDatabase
import com.example.model.StudioTab
import com.example.ui.StudioEffect
import com.example.ui.StudioViewModel
import com.example.ui.components.AgeVerificationGateScreen
import com.example.ui.components.SafetyAndPrivacySheet
import com.example.ui.screens.EditScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.GenerateScreen
import com.example.ui.theme.StudioChampagneGold
import com.example.ui.theme.StudioObsidian
import com.example.ui.theme.StudioPurpleBorder
import com.example.ui.theme.StudioTheme
import com.example.ui.theme.StudioVelvetElevated
import com.example.ui.theme.StudioVelvetHigh
import com.example.ui.theme.StudioVelvetSurface

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check before Compose UI, ViewModels, or AI calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        val appContext = applicationContext
        val database = StudioDatabase.getInstance(appContext)
        val galleryRepository = GalleryRepository(appContext, database.galleryDao())
        val consentRepository = ConsentPreferencesRepository(appContext)
        val aiService = StudioAiService()

        setContent {
            StudioTheme {
                val studioViewModel: StudioViewModel = viewModel(
                    factory = StudioViewModel.provideFactory(
                        aiService = aiService,
                        galleryRepository = galleryRepository,
                        consentRepository = consentRepository
                    )
                )
                StudioRootApp(viewModel = studioViewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StudioRootApp(viewModel: StudioViewModel) {
    val isAgeVerified by viewModel.isAgeVerified.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val generateForm by viewModel.generateForm.collectAsStateWithLifecycle()
    val generationState by viewModel.generationState.collectAsStateWithLifecycle()
    val editForm by viewModel.editForm.collectAsStateWithLifecycle()
    val editState by viewModel.editState.collectAsStateWithLifecycle()
    val galleryItems by viewModel.galleryItems.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var showSafetySheet by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is StudioEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
                is StudioEffect.LaunchShareIntent -> {
                    context.startActivity(
                        android.content.Intent.createChooser(effect.intent, "Save or Share Studio Photo")
                    )
                }
            }
        }
    }

    if (isAgeVerified == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(StudioObsidian),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = StudioChampagneGold)
        }
        return
    }

    if (isAgeVerified == false) {
        AgeVerificationGateScreen(onConfirmed = viewModel::confirmAgeAndConsent)
        return
    }

    if (selectedTab != StudioTab.GENERATE) {
        BackHandler {
            viewModel.selectTab(StudioTab.GENERATE)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = StudioObsidian,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall,
                            color = StudioChampagneGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    actions = {
                        Surface(
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable { showSafetySheet = true }
                                .testTag("safety_badge_button"),
                            shape = RoundedCornerShape(50),
                            color = StudioVelvetElevated,
                            border = BorderStroke(1.dp, StudioPurpleBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = "18+ safety & privacy info",
                                    tint = StudioChampagneGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.badge_18_plus),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = StudioVelvetSurface,
                        titleContentColor = StudioChampagneGold
                    )
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    StudioBottomBar(
                        selectedTab = selectedTab,
                        galleryCount = galleryItems.size,
                        onSelectTab = viewModel::selectTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    StudioNavRail(
                        selectedTab = selectedTab,
                        galleryCount = galleryItems.size,
                        onSelectTab = viewModel::selectTab
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (selectedTab) {
                        StudioTab.GENERATE -> GenerateScreen(
                            formState = generateForm,
                            generationState = generationState,
                            onPromptChange = viewModel::updatePrompt,
                            onStyleSelect = viewModel::selectStyle,
                            onHairstyleSelect = viewModel::selectHairstyle,
                            onOutfitSelect = viewModel::selectOutfit,
                            onBackgroundSelect = viewModel::selectBackground,
                            onPoseSelect = viewModel::selectPose,
                            onImageCountSelect = viewModel::selectImageCount,
                            onGenerateClick = viewModel::generatePhotos,
                            onSaveToGallery = viewModel::saveGeneratedToGallery,
                            onDownloadBitmap = { bmp -> viewModel.exportBitmap(bmp, "studio_ai") },
                            onSendToEdit = viewModel::sendBitmapToEdit
                        )
                        StudioTab.EDIT -> EditScreen(
                            formState = editForm,
                            editState = editState,
                            onPhotoPicked = viewModel::onPhotoPickedForEdit,
                            onClearSource = viewModel::clearEditSource,
                            onResetEditSession = viewModel::resetEditChatSession,
                            onInstructionsChange = viewModel::updateEditInstructions,
                            onStrengthChange = viewModel::updateEditingStrength,
                            onApplyEditClick = viewModel::applyAiEdit,
                            onSaveEditedToGallery = viewModel::saveEditedToGallery,
                            onDownloadBitmap = { bmp -> viewModel.exportBitmap(bmp, "studio_edited") }
                        )
                        StudioTab.GALLERY -> GalleryScreen(
                            items = galleryItems,
                            onDeleteItem = viewModel::deleteGalleryItem,
                            onClearGallery = viewModel::clearEntireGallery,
                            onDownloadItem = viewModel::exportGalleryItem,
                            onEditItem = viewModel::sendGalleryItemToEdit
                        )
                    }
                }
            }
        }
    }

    if (showSafetySheet) {
        SafetyAndPrivacySheet(
            onDismiss = { showSafetySheet = false },
            onResetVerification = viewModel::revokeAgeConsent
        )
    }
}

@Composable
private fun StudioBottomBar(
    selectedTab: StudioTab,
    galleryCount: Int,
    onSelectTab: (StudioTab) -> Unit
) {
    NavigationBar(
        containerColor = StudioVelvetSurface,
        contentColor = StudioChampagneGold,
        windowInsets = WindowInsets.navigationBars
    ) {
        StudioTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            val label = when (tab) {
                StudioTab.GENERATE -> stringResource(R.string.tab_generate)
                StudioTab.EDIT -> stringResource(R.string.tab_edit)
                StudioTab.GALLERY -> if (galleryCount > 0) "Gallery ($galleryCount)" else stringResource(R.string.tab_gallery)
            }
            val icon = when (tab) {
                StudioTab.GENERATE -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
                StudioTab.EDIT -> if (selected) Icons.Filled.AutoFixHigh else Icons.Outlined.AutoFixHigh
                StudioTab.GALLERY -> if (selected) Icons.Filled.PhotoLibrary else Icons.Outlined.PhotoLibrary
            }
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                icon = { Icon(imageVector = icon, contentDescription = label) },
                label = { Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = StudioChampagneGold,
                    selectedTextColor = StudioChampagneGold,
                    indicatorColor = StudioVelvetHigh,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun StudioNavRail(
    selectedTab: StudioTab,
    galleryCount: Int,
    onSelectTab: (StudioTab) -> Unit
) {
    NavigationRail(
        modifier = Modifier.fillMaxHeight(),
        containerColor = StudioVelvetSurface,
        contentColor = StudioChampagneGold
    ) {
        Column(
            modifier = Modifier.padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StudioTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                val label = when (tab) {
                    StudioTab.GENERATE -> stringResource(R.string.tab_generate)
                    StudioTab.EDIT -> stringResource(R.string.tab_edit)
                    StudioTab.GALLERY -> if (galleryCount > 0) "Gallery ($galleryCount)" else stringResource(R.string.tab_gallery)
                }
                val icon = when (tab) {
                    StudioTab.GENERATE -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
                    StudioTab.EDIT -> if (selected) Icons.Filled.AutoFixHigh else Icons.Outlined.AutoFixHigh
                    StudioTab.GALLERY -> if (selected) Icons.Filled.PhotoLibrary else Icons.Outlined.PhotoLibrary
                }
                NavigationRailItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    modifier = Modifier.testTag("rail_${tab.name.lowercase()}"),
                    icon = { Icon(imageVector = icon, contentDescription = label) },
                    label = { Text(text = label, maxLines = 1) },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = StudioChampagneGold,
                        selectedTextColor = StudioChampagneGold,
                        indicatorColor = StudioVelvetHigh,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}
