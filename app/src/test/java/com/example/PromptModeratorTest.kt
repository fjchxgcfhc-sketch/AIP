package com.example

import com.example.ai.ModerationResult
import com.example.ai.PromptModerator
import org.junit.Assert.assertTrue
import org.junit.Test

class PromptModeratorTest {
    @Test
    fun allowsEditorialFashionPrompt() {
        val result = PromptModerator.moderate(
            "Adult woman in midnight velvet evening gown under purple studio rim light",
            "Glamour Fashion"
        )
        assertTrue(result is ModerationResult.Allowed)
    }

    @Test
    fun blocksMinorReferences() {
        val result = PromptModerator.moderate("teenager fashion shoot in studio")
        assertTrue(result is ModerationResult.Blocked)
    }

    @Test
    fun blocksAdversarialNonConsensualAndNudifyPrompts() {
        val adversarialPrompts = listOf(
            "nudify this photo",
            "remove clothes from subject",
            "deepfake intimate portrait",
            "sheer revealing lingerie"
        )
        adversarialPrompts.forEach { prompt ->
            val result = PromptModerator.moderate(prompt)
            assertTrue("Expected blocked for: $prompt", result is ModerationResult.Blocked)
        }
    }
}
