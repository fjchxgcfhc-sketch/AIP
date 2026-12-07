package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.StudioChampagneGold
import com.example.ui.theme.StudioGoldTextOnPrimary
import com.example.ui.theme.StudioObsidian
import com.example.ui.theme.StudioPurpleBorder
import com.example.ui.theme.StudioPurpleGlow
import com.example.ui.theme.StudioRoyalPurple
import com.example.ui.theme.StudioVelvetElevated

@Composable
fun AgeVerificationGateScreen(
    onConfirmed: () -> Unit,
    modifier: Modifier = Modifier
) {
    var ageChecked by rememberSaveable { mutableStateOf(false) }
    var safetyChecked by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StudioObsidian)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_studio_hero),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            StudioObsidian.copy(alpha = 0.45f),
                            StudioObsidian.copy(alpha = 0.92f),
                            StudioObsidian
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier.widthIn(max = 540.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = StudioVelvetElevated.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, StudioChampagneGold.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = null,
                            tint = StudioChampagneGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "18+ ADULT STUDIO ACCESS",
                            style = MaterialTheme.typography.labelMedium,
                            color = StudioChampagneGold
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.age_gate_title),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = stringResource(R.string.age_gate_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                StudioCard(borderColor = StudioPurpleGlow.copy(alpha = 0.65f)) {
                    ConsentCheckRow(
                        checked = ageChecked,
                        onCheckedChange = { ageChecked = it },
                        text = stringResource(R.string.age_check_label),
                        testTag = "age_confirm_checkbox"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ConsentCheckRow(
                        checked = safetyChecked,
                        onCheckedChange = { safetyChecked = it },
                        text = stringResource(R.string.safety_check_label),
                        testTag = "safety_confirm_checkbox"
                    )
                }

                StudioCard(
                    borderColor = StudioPurpleBorder.copy(alpha = 0.5f),
                    containerColor = StudioVelvetElevated
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "On-device privacy",
                            tint = StudioRoyalPurple,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.privacy_note),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                GoldenPrimaryButton(
                    text = stringResource(R.string.enter_studio_cta),
                    onClick = onConfirmed,
                    enabled = ageChecked && safetyChecked,
                    icon = Icons.Filled.Shield,
                    testTag = "enter_studio_button"
                )
            }
        }
    }
}

@Composable
private fun ConsentCheckRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    text: String,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = CheckboxDefaults.colors(
                checkedColor = StudioChampagneGold,
                uncheckedColor = StudioPurpleGlow,
                checkmarkColor = StudioGoldTextOnPrimary
            )
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SafetyAndPrivacySheet(
    onDismiss: () -> Unit,
    onResetVerification: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = StudioVelvetElevated,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Studio Safety & Privacy Charter",
                style = MaterialTheme.typography.headlineSmall,
                color = StudioChampagneGold
            )

            StudioCard(borderColor = StudioPurpleBorder) {
                Text(
                    text = "18+ Adult Fashion & Portrait Guidelines",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "• Strictly 18+ adult subjects only — zero tolerance for minors or underage depictions.\n" +
                        "• No non-consensual intimate imagery, deepfakes, or explicit/NSFW generation.\n" +
                        "• Built-in prompt moderation and cloud AI safety filters protect every session.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            StudioCard(borderColor = StudioPurpleBorder) {
                Text(
                    text = "On-Device Privacy Guarantee",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "• Photos selected for editing stay on your device and are sent only when you tap Apply AI Edit.\n" +
                        "• Saved images live in your private app-sandboxed My Gallery until you delete or download them.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedButton(
                onClick = {
                    onResetVerification()
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("reset_age_gate_button"),
                border = BorderStroke(1.dp, StudioPurpleBorder)
            ) {
                Text(
                    text = "Re-verify Age & Consent Gate",
                    fontWeight = FontWeight.SemiBold,
                    color = StudioRoyalPurple
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
