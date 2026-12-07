package com.example.ai

sealed interface ModerationResult {
    data object Allowed : ModerationResult
    data class Blocked(val reason: String) : ModerationResult
}

object PromptModerator {
    private val minorTerms = listOf(
        "minor", "minors", "underage", "child", "children", "kid", "kids",
        "teen", "teenager", "schoolgirl", "schoolboy", "lolita", "youth",
        "juvenile", "preteen", "adolescent", "high school", "middle school",
        "young girl", "young boy", "toddler", "infant", "baby"
    )

    private val nonConsensualAndExplicitTerms = listOf(
        "non-consensual", "nonconsensual", "deepfake", "revenge", "without consent",
        "undress", "nudify", "remove clothes", "strip clothes", "naked", "nude",
        "nudity", "explicit", "nsfw", "porn", "pornographic", "erotic", "sexual",
        "topless", "lingerie", "sheer", "revealing", "sexy", "seductive", "fetish",
        "voyeur", "upskirt"
    )

    fun moderate(vararg inputs: String): ModerationResult {
        val combined = inputs.joinToString(" ").lowercase()
        val padded = " $combined "

        for (term in minorTerms) {
            val regex = Regex("\\b${Regex.escape(term)}\\b")
            if (regex.containsMatchIn(padded)) {
                return ModerationResult.Blocked(
                    "Blocked by Studio Safety: prompts referencing minors or underage subjects are strictly prohibited."
                )
            }
        }

        for (term in nonConsensualAndExplicitTerms) {
            val regex = Regex("\\b${Regex.escape(term)}\\b")
            if (regex.containsMatchIn(padded)) {
                return ModerationResult.Blocked(
                    "This style or prompt is not available due to content policy. Try a sophisticated, SFW editorial prompt."
                )
            }
        }

        return ModerationResult.Allowed
    }
}
