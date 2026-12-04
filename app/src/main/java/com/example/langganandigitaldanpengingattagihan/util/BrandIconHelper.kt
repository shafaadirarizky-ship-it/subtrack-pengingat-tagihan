package com.example.langganandigitaldanpengingattagihan.util

import com.example.langganandigitaldanpengingattagihan.R

data class BrandVisual(
    val iconResId: Int,
    val bgResId: Int
)

object BrandIconHelper {

    /**
     * Mendapatkan logo spesifik brand jika nama layanan cocok (misal: Netflix, Disney+, Spotify,
     * YouTube, Prime, HBO, Vidio, Viu, ChatGPT, Claude, Gemini, Google, Microsoft, Adobe, Figma, dll)
     * atau kembali ke ikon kategori visual jika tidak cocok.
     */
    fun getVisual(serviceName: String, category: String): BrandVisual {
        val nameLower = serviceName.lowercase().trim()

        return when {
            // Streaming Film & Video
            nameLower.contains("netflix") -> BrandVisual(
                iconResId = R.drawable.ic_brand_netflix,
                bgResId = R.drawable.bg_badge_pill
            )
            nameLower.contains("disney") || nameLower.contains("hotstar") -> BrandVisual(
                iconResId = R.drawable.ic_brand_disney,
                bgResId = R.drawable.bg_category_education
            )
            nameLower.contains("youtube") || nameLower.contains("yt ") || nameLower.endsWith("yt") -> BrandVisual(
                iconResId = R.drawable.ic_brand_youtube,
                bgResId = R.drawable.bg_badge_upcoming_danger
            )
            nameLower.contains("prime") || nameLower.contains("amazon") -> BrandVisual(
                iconResId = R.drawable.ic_brand_amazon_prime,
                bgResId = R.drawable.bg_category_education
            )
            nameLower.contains("hbo") || nameLower.contains("max") -> BrandVisual(
                iconResId = R.drawable.ic_brand_hbo,
                bgResId = R.drawable.bg_category_entertainment
            )
            nameLower.contains("vidio") -> BrandVisual(
                iconResId = R.drawable.ic_brand_vidio,
                bgResId = R.drawable.bg_badge_upcoming_danger
            )
            nameLower.contains("viu") -> BrandVisual(
                iconResId = R.drawable.ic_brand_viu,
                bgResId = R.drawable.bg_badge_upcoming_warning
            )

            // Musik & Audio
            nameLower.contains("spotify") -> BrandVisual(
                iconResId = R.drawable.ic_brand_spotify,
                bgResId = R.drawable.bg_category_software
            )

            // Ekosistem Apple
            nameLower.contains("apple") || nameLower.contains("icloud") || nameLower.contains("itunes") -> BrandVisual(
                iconResId = R.drawable.ic_brand_apple,
                bgResId = R.drawable.bg_category_other
            )

            // Ekosistem Google & Microsoft
            nameLower.contains("google") || nameLower.contains("drive") || nameLower.contains("gdrive") -> BrandVisual(
                iconResId = R.drawable.ic_brand_google,
                bgResId = R.drawable.bg_badge_pill
            )
            nameLower.contains("microsoft") || nameLower.contains("office") || nameLower.contains("onedrive") || nameLower.contains("365") -> BrandVisual(
                iconResId = R.drawable.ic_brand_microsoft,
                bgResId = R.drawable.bg_badge_pill
            )

            // AI & Developer
            nameLower.contains("chatgpt") || nameLower.contains("openai") -> BrandVisual(
                iconResId = R.drawable.ic_brand_chatgpt,
                bgResId = R.drawable.bg_category_software
            )
            nameLower.contains("claude") || nameLower.contains("anthropic") -> BrandVisual(
                iconResId = R.drawable.ic_brand_claude,
                bgResId = R.drawable.bg_badge_upcoming_warning
            )
            nameLower.contains("gemini") || nameLower.contains("bard") -> BrandVisual(
                iconResId = R.drawable.ic_brand_gemini,
                bgResId = R.drawable.bg_badge_upcoming_normal
            )
            nameLower.contains("github") || nameLower.contains("copilot") -> BrandVisual(
                iconResId = R.drawable.ic_brand_github,
                bgResId = R.drawable.bg_category_other
            )

            // Desain & Produktivitas
            nameLower.contains("adobe") || nameLower.contains("photoshop") || nameLower.contains("illustrator") -> BrandVisual(
                iconResId = R.drawable.ic_brand_adobe,
                bgResId = R.drawable.bg_badge_upcoming_danger
            )
            nameLower.contains("canva") -> BrandVisual(
                iconResId = R.drawable.ic_brand_canva,
                bgResId = R.drawable.bg_category_education
            )
            nameLower.contains("figma") -> BrandVisual(
                iconResId = R.drawable.ic_brand_figma,
                bgResId = R.drawable.bg_badge_pill
            )
            nameLower.contains("notion") -> BrandVisual(
                iconResId = R.drawable.ic_brand_notion,
                bgResId = R.drawable.bg_category_other
            )
            nameLower.contains("dropbox") -> BrandVisual(
                iconResId = R.drawable.ic_brand_dropbox,
                bgResId = R.drawable.bg_category_education
            )

            // Edukasi
            nameLower.contains("duolingo") -> BrandVisual(
                iconResId = R.drawable.ic_brand_duolingo,
                bgResId = R.drawable.bg_category_software
            )
            nameLower.contains("coursera") || nameLower.contains("udemy") || nameLower.contains("skillshare") -> BrandVisual(
                iconResId = R.drawable.ic_brand_coursera,
                bgResId = R.drawable.bg_category_education
            )

            // Internet & Utilitas Indonesia
            nameLower.contains("telkomsel") || nameLower.contains("by.u") || nameLower.contains("byu") -> BrandVisual(
                iconResId = R.drawable.ic_brand_telkomsel,
                bgResId = R.drawable.bg_badge_upcoming_danger
            )
            nameLower.contains("indihome") -> BrandVisual(
                iconResId = R.drawable.ic_brand_indihome,
                bgResId = R.drawable.bg_badge_upcoming_danger
            )
            nameLower.contains("pln") || nameLower.contains("listrik") -> BrandVisual(
                iconResId = R.drawable.ic_brand_pln,
                bgResId = R.drawable.bg_badge_upcoming_warning
            )
            nameLower.contains("bpjs") -> BrandVisual(
                iconResId = R.drawable.ic_brand_bpjs,
                bgResId = R.drawable.bg_category_software
            )

            else -> getCategoryFallback(category)
        }
    }

    private fun getCategoryFallback(category: String): BrandVisual {
        return when (category) {
            "Hiburan" -> BrandVisual(R.drawable.ic_category_entertainment, R.drawable.bg_category_entertainment)
            "Edukasi" -> BrandVisual(R.drawable.ic_category_education, R.drawable.bg_category_education)
            "Utilitas" -> BrandVisual(R.drawable.ic_category_utility, R.drawable.bg_category_utility)
            "Software" -> BrandVisual(R.drawable.ic_category_software, R.drawable.bg_category_software)
            else -> BrandVisual(R.drawable.ic_category_other, R.drawable.bg_category_other)
        }
    }
}