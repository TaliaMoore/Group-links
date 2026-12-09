package com.example.domain

enum class JoinStatus {
    PENDING,
    JOINED,
    NOT_JOINED,
}

sealed interface ParsedWhatsAppLink {
    data class Valid(
        val normalizedUrl: String,
        val inviteCode: String,
    ) : ParsedWhatsAppLink

    data object Empty : ParsedWhatsAppLink
    data object Invalid : ParsedWhatsAppLink
}

object WhatsAppLinkNormalizer {
    private val linkPattern = Regex(
        pattern = """(?:https?://)?(?:www\.)?chat\.whatsapp\.com/(?:invite/)?([A-Za-z0-9_-]{6,64})(?:[/?#][^\s]*)?""",
        option = RegexOption.IGNORE_CASE,
    )

    fun parse(rawInput: String): ParsedWhatsAppLink {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return ParsedWhatsAppLink.Empty

        val match = linkPattern.find(trimmed) ?: return ParsedWhatsAppLink.Invalid

        // Reject inputs that contain extra non-URL text if multiple URLs or unrelated text
        // only when there isn't a clean single invite URL token; allow typical share snippets
        // like "Join group: https://chat.whatsapp.com/AbCdEf123456".
        val inviteCode = match.groupValues[1]
        if (inviteCode.length < 6) return ParsedWhatsAppLink.Invalid

        return ParsedWhatsAppLink.Valid(
            normalizedUrl = "https://chat.whatsapp.com/$inviteCode",
            inviteCode = inviteCode,
        )
    }
}
