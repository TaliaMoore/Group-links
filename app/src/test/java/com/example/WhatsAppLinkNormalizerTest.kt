package com.example

import com.example.domain.ParsedWhatsAppLink
import com.example.domain.WhatsAppLinkNormalizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WhatsAppLinkNormalizerTest {
    @Test
    fun `normalizes standard, schemeless, http, trailing slash, and invite path to identical url`() {
        val variants = listOf(
            "https://chat.whatsapp.com/AbCdEf123456",
            "http://chat.whatsapp.com/AbCdEf123456/",
            "CHAT.WHATSAPP.COM/AbCdEf123456?mode=ac_c",
            "www.chat.whatsapp.com/invite/AbCdEf123456",
            "Join our group here: https://chat.whatsapp.com/AbCdEf123456",
        )

        variants.forEach { input ->
            val parsed = WhatsAppLinkNormalizer.parse(input)
            assertTrue("Expected valid parse for $input", parsed is ParsedWhatsAppLink.Valid)
            val valid = parsed as ParsedWhatsAppLink.Valid
            assertEquals("https://chat.whatsapp.com/AbCdEf123456", valid.normalizedUrl)
            assertEquals("AbCdEf123456", valid.inviteCode)
        }
    }

    @Test
    fun `preserves case sensitivity of invite code`() {
        val upper = WhatsAppLinkNormalizer.parse("https://chat.whatsapp.com/AbCdEf123456") as ParsedWhatsAppLink.Valid
        val lower = WhatsAppLinkNormalizer.parse("https://chat.whatsapp.com/abcdef123456") as ParsedWhatsAppLink.Valid
        assertEquals("AbCdEf123456", upper.inviteCode)
        assertEquals("abcdef123456", lower.inviteCode)
    }

    @Test
    fun `rejects empty and non-whatsapp links`() {
        assertEquals(ParsedWhatsAppLink.Empty, WhatsAppLinkNormalizer.parse("   "))
        assertEquals(ParsedWhatsAppLink.Invalid, WhatsAppLinkNormalizer.parse("https://t.me/somegroup"))
        assertEquals(ParsedWhatsAppLink.Invalid, WhatsAppLinkNormalizer.parse("https://chat.whatsapp.com/"))
    }
}
