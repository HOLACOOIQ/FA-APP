package com.fa.promptgen.data

enum class AIProvider(
    val displayNameAr: String,
    val needsApiKey: Boolean,
    val needsCustomEndpoint: Boolean,
    val defaultModel: String,
    val infoAr: String
) {
    OPENROUTER(
        displayNameAr = "OpenRouter (موصى به)",
        needsApiKey = true,
        needsCustomEndpoint = false,
        defaultModel = "qwen/qwen2.5-vl-32b-instruct:free",
        infoAr = "مجاني، نماذج رؤية مفتوحة المصدر، سريع وسهل. احصل على مفتاح من openrouter.ai"
    ),
    HUGGINGFACE(
        displayNameAr = "Hugging Face",
        needsApiKey = true,
        needsCustomEndpoint = false,
        defaultModel = "Qwen/Qwen2.5-VL-7B-Instruct",
        infoAr = "مجاني بحدود استخدام يومية. احصل على Token من huggingface.co/settings/tokens"
    ),
    OLLAMA_SELF_HOSTED(
        displayNameAr = "سيرفر خاص (Ollama)",
        needsApiKey = false,
        needsCustomEndpoint = true,
        defaultModel = "llava",
        infoAr = "مجاني بالكامل، لكن يتطلب منك تشغيل Ollama على سيرفر/جهاز متاح عبر الإنترنت"
    ),
    GEMINI(
        displayNameAr = "Google Gemini",
        needsApiKey = true,
        needsCustomEndpoint = false,
        defaultModel = "gemini-2.0-flash",
        infoAr = "مجاني لحد حصة استخدام معينة يومياً. احصل على مفتاح من aistudio.google.com"
    )
}
