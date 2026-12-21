package com.example.util

import java.util.Locale

object EmailNameExtractor {

    private val trLocale = Locale.forLanguageTag("tr-TR")

    // Friendly display formatting for common ASCII-typed Turkish names in email prefixes
    private val commonTurkishNames = mapOf(
        "mirac" to "Miraç",
        "omer" to "Ömer",
        "ayse" to "Ayşe",
        "cagla" to "Çağla",
        "cagri" to "Çağrı",
        "gokhan" to "Gökhan",
        "gokce" to "Gökçe",
        "sule" to "Şule",
        "sukru" to "Şükrü",
        "seyma" to "Şeyma",
        "bugra" to "Buğra",
        "yagmur" to "Yağmur",
        "dogukan" to "Doğukan",
        "ugur" to "Uğur",
        "tugce" to "Tuğçe",
        "tugba" to "Tuğba",
        "ozgur" to "Özgür",
        "ozge" to "Özge",
        "ozlem" to "Özlem",
        "ilayda" to "İlayda",
        "irem" to "İrem",
        "ismail" to "İsmail",
        "ibrahim" to "İbrahim",
        "kubra" to "Kübra",
        "busra" to "Büşra",
        "gulsah" to "Gülşah",
        "gul" to "Gül",
        "cetin" to "Çetin",
        "huseyin" to "Hüseyin",
        "enes" to "Enes"
    )

    fun extractFirstName(email: String): String {
        val localPart = email.substringBefore("@").trim()
        if (localPart.isBlank()) return ""

        val firstToken = localPart
            .split(".", "_", "-", "+")
            .firstOrNull { it.any(Char::isLetter) }
            .orEmpty()
            .filter { it.isLetter() }

        if (firstToken.isBlank()) return ""

        val lowerAscii = firstToken.lowercase(Locale.ROOT)
        commonTurkishNames[lowerAscii]?.let { return it }

        val lowerTr = firstToken.lowercase(trLocale)
        return lowerTr.replaceFirstChar { ch ->
            ch.titlecase(trLocale)
        }
    }

    fun isValidEmail(email: String): Boolean {
        val trimmed = email.trim()
        return trimmed.contains("@") &&
            trimmed.substringBefore("@").isNotBlank() &&
            trimmed.substringAfter("@").contains(".") &&
            trimmed.substringAfterLast(".").length >= 2 &&
            !trimmed.contains(" ")
    }
}
