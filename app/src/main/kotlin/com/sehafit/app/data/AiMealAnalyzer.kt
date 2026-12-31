package com.sehafit.app.data

import com.sehafit.app.model.MealAnalysisResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Base64

sealed interface MealAnalysisOutcome {
    data class Success(val result: MealAnalysisResult, val modelUsed: String = "") : MealAnalysisOutcome
    data class Error(val message: String) : MealAnalysisOutcome
}

object AiMealAnalyzer {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    // Active 2026 multimodal Flash / Lite models first; dynamic ListModels discovery handles any future changes.
    private val defaultCandidateModels = listOf(
        "gemini-flash-latest",
        "gemini-3.5-flash-lite",
        "gemini-3.7-flash",
        "gemini-3.5-flash",
        "gemini-helium",
        "gemini-2.5-flash-lite",
        "gemini-2.5-flash"
    )

    private val excludedModelTokens = listOf(
        "embedding",
        "tts",
        "imagen",
        "veo",
        "aqa",
        "lyria",
        "audio",
        "live",
        "robotics",
        "computer-use",
        "deep-research",
        "nano-banana",
        "image-generation"
    )

    @Volatile
    private var cachedWorkingModel: String? = null

    private const val NUTRITION_PROMPT = """
أنت خبير تغذية محترف. حلّل صورة الطعام المرفقة بدقة (بما في ذلك الأكلات العربية والعراقية والشرقية والوجبات السريعة والمنزلية).
أعد الإجابة بصيغة JSON صالحة فقط بدون أي نص إضافي أو علامات Markdown، بالمفاتيح التالية بالضبط:
{
  "isFood": true,
  "mealName": "اسم مختصر وواضح للوجبة بالعربية",
  "estimatedWeightGrams": 350,
  "calories": 520,
  "proteinGrams": 35,
  "carbsGrams": 48,
  "fatGrams": 18,
  "confidence": "عالية",
  "healthTip": "نصيحة غذائية قصيرة وعملية في جملة واحدة",
  "items": [
    {"name": "اسم المكون", "portion": "الكمية التقريبية", "calories": 220}
  ]
}
ملاحظات:
- إذا لم تحتوي الصورة على طعام أو شراب، اجعل "isFood": false و "calories": 0.
- اجعل "confidence" واحدة من: "عالية" أو "متوسطة" أو "منخفضة".
- احرص على أن يكون مجموع سعرات items مقارباً لقيمة calories الكلية.
"""

    suspend fun analyzeMealPhoto(
        imageJpegBytes: ByteArray,
        apiKey: String
    ): MealAnalysisOutcome = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isEmpty()) {
            return@withContext MealAnalysisOutcome.Error(
                "يرجى إدخال مفتاح Gemini API أولاً (يمكنك الحصول عليه مجاناً من aistudio.google.com/apikey)."
            )
        }
        if (imageJpegBytes.isEmpty()) {
            return@withContext MealAnalysisOutcome.Error("تعذّر قراءة الصورة الملتقطة، حاول مرة أخرى.")
        }

        val base64Image = Base64.getEncoder().encodeToString(imageJpegBytes)
        val requestBody = buildRequestBody(base64Image)
        val encodedKey = URLEncoder.encode(cleanKey, "UTF-8")

        // Build ordered model list: cached working model first, then dynamically discovered models on this key, then defaults.
        val tried = LinkedHashSet<String>()
        val initialQueue = ArrayList<String>().apply {
            cachedWorkingModel?.let { add(it) }
            addAll(defaultCandidateModels)
        }

        var lastError = "تعذّر الاتصال بخدمة التحليل الذكي."
        var sawRateLimit = false

        fun tryModel(model: String): MealAnalysisOutcome? {
            if (!tried.add(model)) return null
            val endpoint =
                "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$encodedKey"
            val response = requestJson("POST", endpoint, requestBody)
            return when (response.httpCode) {
                in 200..299 -> {
                    when (val parsed = parseGeminiEnvelope(response.body)) {
                        is MealAnalysisOutcome.Success -> {
                            cachedWorkingModel = model
                            parsed.copy(modelUsed = model)
                        }
                        is MealAnalysisOutcome.Error -> parsed
                    }
                }
                401 -> {
                    MealAnalysisOutcome.Error(
                        "مفتاح Gemini API غير صالح (HTTP 401). تأكد من نسخ المفتاح كاملاً بدون مسافات."
                    )
                }
                400, 403 -> {
                    val serverMsg = extractErrorMessage(response.body)
                    if (serverMsg.contains("API key", ignoreCase = true) ||
                        serverMsg.contains("API_KEY_INVALID", ignoreCase = true)
                    ) {
                        MealAnalysisOutcome.Error(
                            "مفتاح Gemini API غير صالح أو مقيّد. تحقق من المفتاح في Google AI Studio."
                        )
                    } else {
                        // Some models restrict specific keys/params; keep trying other models.
                        lastError = if (serverMsg.isNotBlank()) serverMsg else "تم رفض الطلب من النموذج $model (HTTP ${response.httpCode})."
                        null
                    }
                }
                404 -> {
                    val serverMsg = extractErrorMessage(response.body)
                    lastError = if (serverMsg.isNotBlank()) serverMsg else "النموذج $model غير متاح لهذا المفتاح."
                    null
                }
                429 -> {
                    sawRateLimit = true
                    lastError = "تم تجاوز الحصة المجانية المؤقتة للنموذج $model."
                    null
                }
                -1 -> {
                    MealAnalysisOutcome.Error(
                        "تعذّر الاتصال بالإنترنت. تأكد من اتصالك بالشبكة ثم أعد المحاولة."
                    )
                }
                else -> {
                    val serverMsg = extractErrorMessage(response.body)
                    lastError = if (serverMsg.isNotBlank()) serverMsg else "حدث خطأ من الخادم (HTTP ${response.httpCode})."
                    null
                }
            }
        }

        // Phase 1: Try cached model + active defaults
        for (model in initialQueue) {
            val outcome = tryModel(model)
            if (outcome != null) return@withContext outcome
        }

        // Phase 2: Dynamically discover available generateContent models for this exact API key
        val discoveredModels = fetchAvailableModels(encodedKey)
        for (model in discoveredModels) {
            val outcome = tryModel(model)
            if (outcome != null) return@withContext outcome
        }

        if (sawRateLimit) {
            MealAnalysisOutcome.Error(
                "تم تجاوز حد الطلبات المؤقت لمفتاح Gemini API. انتظر دقيقة واحدة ثم اضغط إعادة المحاولة."
            )
        } else {
            MealAnalysisOutcome.Error(
                "تعذّر العثور على نموذج متاح لمفتاحك حالياً. التفاصيل: $lastError"
            )
        }
    }

    private fun fetchAvailableModels(encodedKey: String): List<String> {
        val listEndpoint = "https://generativelanguage.googleapis.com/v1beta/models?key=$encodedKey&pageSize=100"
        val response = requestJson("GET", listEndpoint, null)
        if (response.httpCode !in 200..299) return emptyList()
        return parseAvailableModelsResponse(response.body)
    }

    internal fun parseAvailableModelsResponse(rawResponse: String): List<String> {
        return runCatching {
            val root = json.parseToJsonElement(rawResponse).jsonObject
            val models = root["models"]?.jsonArray ?: return emptyList()
            models.mapNotNull { elem ->
                val obj = elem.jsonObject
                val rawName = obj["name"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                val modelId = rawName.removePrefix("models/")
                val methods = obj["supportedGenerationMethods"]?.jsonArray
                    ?.mapNotNull { it.jsonPrimitive.contentOrNull }
                    .orEmpty()
                val supportsGenerate = "generateContent" in methods
                val lower = modelId.lowercase()
                val isGemini = lower.startsWith("gemini-")
                val isExcluded = excludedModelTokens.any { token -> lower.contains(token) }
                if (supportsGenerate && isGemini && !isExcluded) modelId else null
            }.sortedByDescending { modelId -> scoreModelPriority(modelId) }
        }.getOrDefault(emptyList())
    }

    private fun scoreModelPriority(modelId: String): Int {
        val lower = modelId.lowercase()
        var score = 0
        if (lower.contains("flash-lite")) score += 50
        else if (lower.contains("flash")) score += 45
        else if (lower.contains("helium")) score += 40
        else if (lower.contains("pro")) score += 20

        if (lower.contains("latest")) score += 15
        if (lower.contains("gemini-3.7") || lower.contains("gemini-3.6") || lower.contains("gemini-3.5")) score += 25
        else if (lower.contains("gemini-4")) score += 22
        else if (lower.contains("gemini-3")) score += 18
        else if (lower.contains("gemini-2.5")) score += 10

        if (lower.contains("preview") || lower.contains("exp")) score -= 5
        return score
    }

    internal fun extractErrorMessage(rawErrorBody: String): String {
        return runCatching {
            val root = json.parseToJsonElement(rawErrorBody).jsonObject
            root["error"]?.jsonObject?.get("message")?.jsonPrimitive?.contentOrNull.orEmpty()
        }.getOrDefault("")
    }

    internal fun buildRequestBody(base64Image: String): String {
        val payload = buildJsonObject {
            put("contents", buildJsonArray {
                add(buildJsonObject {
                    put("parts", buildJsonArray {
                        add(buildJsonObject {
                            put("text", NUTRITION_PROMPT.trim())
                        })
                        add(buildJsonObject {
                            put("inline_data", buildJsonObject {
                                put("mime_type", "image/jpeg")
                                put("data", base64Image)
                            })
                        })
                    })
                })
            })
            put("generationConfig", buildJsonObject {
                put("temperature", 0.2)
                put("responseMimeType", "application/json")
            })
        }
        return payload.toString()
    }

    internal fun parseGeminiEnvelope(rawResponse: String): MealAnalysisOutcome {
        return runCatching {
            val root = json.parseToJsonElement(rawResponse).jsonObject
            val candidates = root["candidates"]?.jsonArray
                ?: return MealAnalysisOutcome.Error("لم يتم استلام نتيجة من نموذج الذكاء الاصطناعي.")
            val firstCandidate = candidates.firstOrNull()?.jsonObject
                ?: return MealAnalysisOutcome.Error("لم يتمكن النموذج من تحليل هذه الصورة.")
            val parts = firstCandidate["content"]?.jsonObject?.get("parts")?.jsonArray
                ?: return MealAnalysisOutcome.Error("الاستجابة فارغة، جرّب التقاط صورة أوضح للوجبة.")
            val textContent = parts.mapNotNull { part ->
                part.jsonObject["text"]?.jsonPrimitive?.contentOrNull
            }.joinToString("\n")
            parseMealJsonText(textContent)
        }.getOrElse {
            MealAnalysisOutcome.Error("تعذّر قراءة نتيجة التحليل، يرجى إعادة المحاولة.")
        }
    }

    internal fun parseMealJsonText(rawText: String): MealAnalysisOutcome {
        val cleaned = rawText
            .trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        val startIdx = cleaned.indexOf('{')
        val endIdx = cleaned.lastIndexOf('}')
        if (startIdx == -1 || endIdx <= startIdx) {
            return MealAnalysisOutcome.Error("لم يُرجع الذكاء الاصطناعي بيانات تغذية مفهومة لهذه الصورة.")
        }
        val jsonSlice = cleaned.substring(startIdx, endIdx + 1)

        return runCatching {
            val result = json.decodeFromString(MealAnalysisResult.serializer(), jsonSlice)
            if (!result.isFood || result.calories <= 0) {
                MealAnalysisOutcome.Error("لم يتم رصد وجبة طعام واضحة في الصورة. جرّب تصوير الطبق بإضاءة جيدة.")
            } else {
                MealAnalysisOutcome.Success(
                    result.copy(
                        mealName = result.mealName.ifBlank { "وجبة محللة بالذكاء الاصطناعي" },
                        calories = result.calories.coerceIn(1, 5000),
                        proteinGrams = result.proteinGrams.coerceIn(0, 400),
                        carbsGrams = result.carbsGrams.coerceIn(0, 600),
                        fatGrams = result.fatGrams.coerceIn(0, 300),
                        estimatedWeightGrams = result.estimatedWeightGrams.coerceIn(0, 3000)
                    )
                )
            }
        }.getOrElse {
            MealAnalysisOutcome.Error("تعذّر تفسير السعرات من الصورة، جرّب زاوية أوضح.")
        }
    }

    private data class HttpResponse(val httpCode: Int, val body: String)

    private fun requestJson(method: String, endpoint: String, body: String?): HttpResponse {
        var connection: HttpURLConnection? = null
        return try {
            val url = URL(endpoint)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 20_000
                readTimeout = 35_000
                setRequestProperty("Accept", "application/json")
                if (body != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                }
            }
            if (body != null) {
                connection.outputStream.use { os ->
                    os.write(body.toByteArray(Charsets.UTF_8))
                }
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.let {
                BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { br -> br.readText() }
            }.orEmpty()
            HttpResponse(code, text)
        } catch (_: Exception) {
            HttpResponse(-1, "")
        } finally {
            connection?.disconnect()
        }
    }
}
