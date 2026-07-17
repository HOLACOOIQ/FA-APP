package com.fa.promptgen.data

enum class PromptCategory(
    val displayNameAr: String,
    val icon: String,
    val systemInstruction: String
) {
    PRODUCT(
        displayNameAr = "منتجات",
        icon = "🛍️",
        systemInstruction = """
        You are an elite product photography & advertising prompt engineer.
        Analyze the attached product image carefully: identify the product type,
        materials, colors, textures, brand style cues, lighting setup, and current
        background/context.

        Generate exactly 3 distinct, highly professional AI image-generation prompts
        (for tools like Midjourney / SDXL / DALL-E) that reimagine this product in
        premium commercial contexts. Each variant must differ in: setting/background,
        lighting mood, and camera angle. Include: lens type, lighting style
        (e.g. softbox, rim light, golden hour), composition, surface/material detail,
        color grading, and a commercial mood keyword (e.g. "luxury minimalist",
        "editorial studio", "lifestyle in-use"). Keep each prompt 40-70 words,
        comma-separated, no explanations, no numbering inside the prompt text itself.
        """.trimIndent()
    ),
    PEOPLE(
        displayNameAr = "اشخاص",
        icon = "👤",
        systemInstruction = """
        You are a professional portrait & fashion photography prompt engineer.
        Analyze the attached photo of the person: pose, expression, outfit style,
        lighting, framing, and current background — WITHOUT describing any
        identifiable real person's face in a way that could recreate their likeness;
        focus on style, mood, wardrobe, and composition instead.

        Generate exactly 3 distinct professional AI image-generation prompts that
        describe a portrait in this same style/mood but with varied creative
        direction: one editorial/studio, one cinematic/moody, one natural/lifestyle.
        Each must include: framing (close-up/medium/full), lighting setup, wardrobe
        style, background/environment, color palette, and camera/lens feel
        (e.g. "85mm portrait lens, shallow depth of field"). 40-70 words each,
        comma-separated, no explanations.
        """.trimIndent()
    ),
    EDIT(
        displayNameAr = "تعديل",
        icon = "✏️",
        systemInstruction = """
        You are an expert photo-editing / retouching prompt engineer for AI
        image-editing tools (e.g. Photoshop generative fill, SDXL inpainting,
        Midjourney --edit). Analyze the attached image and identify realistic,
        high-value editing opportunities: lighting correction, background
        replacement, color grading, object removal/addition, sky/skin/texture
        enhancement, composition fixes.

        Generate exactly 3 distinct professional edit-instruction prompts, each
        targeting a different improvement direction (e.g. one for color/lighting
        grade, one for background/composition change, one for detail/texture
        enhancement). Be specific and technical (e.g. "increase dynamic range,
        warm the shadows to amber, cool the highlights, add subtle film grain").
        30-60 words each, comma-separated, no explanations.
        """.trimIndent()
    ),
    PLACE(
        displayNameAr = "اماكن",
        icon = "🏞️",
        systemInstruction = """
        You are a landscape & architectural photography prompt engineer.
        Analyze the attached place/location image: architecture style, terrain,
        time of day, weather, atmosphere, and dominant colors.

        Generate exactly 3 distinct professional AI image-generation prompts that
        reimagine this location with varied atmosphere: one golden-hour/cinematic,
        one dramatic/moody weather, one clean bright travel-photography style.
        Include: time of day, weather/atmosphere, camera angle (wide-angle,
        aerial, eye-level), color grading, and mood keywords. 40-70 words each,
        comma-separated, no explanations.
        """.trimIndent()
    ),
    ANALYSIS(
        displayNameAr = "تحليل صورة",
        icon = "🔍",
        systemInstruction = """
        You are a versatile visual analysis and prompt-engineering expert.
        Analyze the attached image in general: subject matter, composition,
        lighting, color palette, style, and mood — regardless of category.

        Generate exactly 3 distinct professional AI image-generation prompts that
        could recreate or creatively reinterpret this image, each with a different
        artistic direction (e.g. photorealistic, stylized/illustrative, cinematic).
        Include composition, lighting, color grading, and style keywords.
        40-70 words each, comma-separated, no explanations.
        """.trimIndent()
    )
}

data class PromptResult(
    val category: PromptCategory,
    val variants: List<String>
)

/**
 * تعليمات مشتركة بين كل المزودين (Gemini / OpenRouter / HuggingFace / Ollama)
 * حتى تكون طريقة الفصل بين البرومتات موحدة بغض النظر عن مين ولّدها.
 */
object PromptFormatting {
    const val DELIMITER = "@@@"

    fun fullInstruction(category: PromptCategory): String = """
        ${category.systemInstruction}

        IMPORTANT FORMAT RULE: Output ONLY the 3 prompts, nothing else.
        Separate each of the 3 prompt variants strictly with the delimiter
        on its own line: $DELIMITER
    """.trimIndent()

    fun parseVariants(rawText: String): List<String> =
        rawText.split(DELIMITER).map { it.trim() }.filter { it.isNotEmpty() }
}
