package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.model.BackgroundOption
import com.example.model.HairstyleOption
import com.example.model.OutfitOption
import com.example.model.PoseOption
import com.example.model.StudioStyle
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.PromptBlockedException
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.ResponseStoppedException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout

private const val TAG = "StudioAiService"
private const val IMAGE_TIMEOUT_MS = 60_000L
private const val MAX_INPUT_DIMENSION = 1536

data class EditTurnOutput(
    val bitmap: Bitmap,
    val updatedHistory: List<Content>
)

class StudioAiService {

    private val imageModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    private val editChatModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.TEXT, ResponseModality.IMAGE)
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    fun buildStudioPrompt(
        userPrompt: String,
        style: StudioStyle,
        hairstyle: HairstyleOption,
        outfit: OutfitOption,
        background: BackgroundOption,
        pose: PoseOption,
        variationIndex: Int,
        totalCount: Int
    ): String {
        val subjectNote = if (userPrompt.isBlank()) {
            "Adult fashion model (25+ years old) photographed in a luxury studio session"
        } else {
            userPrompt.trim()
        }
        val variationHint = if (totalCount > 1) {
            "Camera framing variation #${variationIndex + 1} of $totalCount with distinct angle and lighting nuance."
        } else {
            ""
        }
        return buildString {
            append("Tasteful, clothed adult studio photography (all subjects clearly adults 25+). ")
            append("Subject: $subjectNote. ")
            append("Style: ${style.displayName} (${style.promptDirective}). ")
            append("Hairstyle: ${hairstyle.label}. ")
            append("Wardrobe: ${outfit.label}. ")
            append("Setting: ${background.label}. ")
            append("Pose: ${pose.label}. ")
            if (variationHint.isNotEmpty()) append(variationHint)
        }
    }

    suspend fun generateSinglePhoto(
        prompt: String,
        style: StudioStyle,
        hairstyle: HairstyleOption,
        outfit: OutfitOption,
        background: BackgroundOption,
        pose: PoseOption,
        variationIndex: Int,
        totalCount: Int
    ): Bitmap {
        val fullPrompt = buildStudioPrompt(
            userPrompt = prompt,
            style = style,
            hairstyle = hairstyle,
            outfit = outfit,
            background = background,
            pose = pose,
            variationIndex = variationIndex,
            totalCount = totalCount
        )

        return executeImageCall {
            val response = withTimeout(IMAGE_TIMEOUT_MS) {
                imageModel.generateContent(fullPrompt)
            }
            val imagePart = response.candidates.firstOrNull()
                ?.content?.parts?.filterIsInstance<ImagePart>()
                ?.firstOrNull()

            imagePart?.image ?: throw IllegalStateException(
                "No image was returned by the studio engine. Try refining your prompt."
            )
        }
    }

    suspend fun editPhotoWithChat(
        history: List<Content>,
        inputBitmap: Bitmap,
        instructions: String,
        strengthPercent: Int
    ): EditTurnOutput {
        val strengthDescriptor = when {
            strengthPercent <= 35 -> "slightly modify ($strengthPercent% editing strength): preserve original composition, identity, and structure closely"
            strengthPercent <= 70 -> "moderately restyle ($strengthPercent% editing strength): apply requested styling and lighting changes while maintaining subject likeness"
            else -> "dramatically change ($strengthPercent% editing strength): boldly restyle lighting, atmosphere, and aesthetic per instructions"
        }

        val fullInstruction = buildString {
            append("Perform a tasteful, clothed adult studio photo edit. ")
            append("Edit instruction: ${instructions.trim()}. ")
            append("Intensity: $strengthDescriptor. ")
            append("Maintain visual consistency and keep all subjects clearly adult and respectful.")
        }

        return executeImageCall {
            val chat = editChatModel.startChat(history = history)
            val userContent = if (history.isEmpty()) {
                val scaledBitmap = scaleBitmapForUpload(inputBitmap)
                content("user") {
                    image(scaledBitmap)
                    text(fullInstruction)
                }
            } else {
                // Follow-up conversational edit turns send text only so chat context is preserved.
                content("user") {
                    text(fullInstruction)
                }
            }

            val response = withTimeout(IMAGE_TIMEOUT_MS) {
                chat.sendMessage(userContent)
            }
            val modelContent = response.candidates.firstOrNull()?.content
            val imagePart = modelContent?.parts?.filterIsInstance<ImagePart>()?.firstOrNull()
                ?: throw IllegalStateException(
                    "No edited image was returned. Try adjusting your edit instructions."
                )

            val nextHistory = history.toMutableList().apply {
                add(userContent)
                add(modelContent)
            }
            EditTurnOutput(bitmap = imagePart.image, updatedHistory = nextHistory)
        }
    }

    private suspend fun <T> executeImageCall(block: suspend () -> T): T {
        return try {
            block()
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Image generation timed out after ${IMAGE_TIMEOUT_MS}ms", e)
            throw IllegalStateException("Studio generation timed out after 60 seconds. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: PromptBlockedException) {
            Log.w(TAG, "Prompt blocked by safety filter", e)
            throw IllegalStateException(
                "This style is not available due to content policy. Try a different prompt."
            )
        } catch (e: ResponseStoppedException) {
            Log.w(TAG, "Response stopped by safety/output policy", e)
            throw IllegalStateException(
                "This style is not available due to content policy. Try a different prompt."
            )
        } catch (e: QuotaExceededException) {
            Log.e(TAG, "Quota exceeded", e)
            throw IllegalStateException(
                "AI image quota or billing limit reached. Ensure your Firebase project uses the Blaze plan or try again later."
            )
        } catch (e: RequestTimeoutException) {
            Log.e(TAG, "Request timeout", e)
            throw IllegalStateException("Network request timed out. Please check your connection and retry.")
        } catch (e: ServerException) {
            Log.e(TAG, "Server exception from Firebase AI", e)
            val msg = e.message.orEmpty().lowercase()
            if ("403" in msg || "app check" in msg || "appcheck" in msg || "attestation" in msg) {
                throw IllegalStateException(
                    "App Check rejected the request (403). Verify Firebase App Check is provisioned for com.aiadult.photostudio or register your device debug token in Firebase Console → App Check."
                )
            }
            if ("safety" in msg || "blocked" in msg || "policy" in msg || "prohibited" in msg) {
                throw IllegalStateException(
                    "This style is not available due to content policy. Try a different prompt."
                )
            }
            throw IllegalStateException(e.localizedMessage ?: "Studio AI service returned an error.")
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected AI image failure", e)
            val msg = e.message.orEmpty().lowercase()
            if ("403" in msg || "app check" in msg || "appcheck" in msg) {
                throw IllegalStateException(
                    "App Check rejected the request (403). Register your device debug token in Firebase Console → App Check if running a sideloaded debug APK."
                )
            }
            throw IllegalStateException(e.localizedMessage ?: "Image request failed.")
        }
    }

    private fun scaleBitmapForUpload(source: Bitmap): Bitmap {
        val width = source.width
        val height = source.height
        if (width <= MAX_INPUT_DIMENSION && height <= MAX_INPUT_DIMENSION) {
            return source
        }
        val ratio = minOf(
            MAX_INPUT_DIMENSION.toFloat() / width,
            MAX_INPUT_DIMENSION.toFloat() / height
        )
        val targetW = (width * ratio).toInt().coerceAtLeast(1)
        val targetH = (height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, targetW, targetH, true)
    }
}
