package com.sehafit.app.data

import com.sehafit.app.model.MealAnalysisResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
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
    data class Success(val result: MealAnalysisResult) : MealAnalysisOutcome
    data class Error(val message: String) : MealAnalysisOutcome
}

object AiMealAnalyzer {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val candidateModels = listOf(
        "gemini-2.5-flash",
        "gemini-2.0-flash"
    )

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

        var lastError = "تعذّر الاتصال بخدمة التحليل الذكي."
        for (model in candidateModels) {
            val encodedKey = URLEncoder.encode(cleanKey, "UTF-8")
            val endpoint =
                "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$encodedKey"
            val response = postJson(endpoint, requestBody)
            when (response.httpCode) {
                in 200..299 -> {
                    return@withContext parseGeminiEnvelope(response.body)
                }
                400, 401, 403 -> {
                    return@withContext MealAnalysisOutcome.Error(
                        "مفتاح Gemini API غير صالح أو لا يملك الصلاحية المطلوبة (HTTP ${response.httpCode}). تحقق من المفتاح في الإعدادات."
                    )
                }
                429 -> {
                    return@withContext MealAnalysisOutcome.Error(
                        "تم تجاوز حد الطلبات المؤقت لمفتاح Gemini API. انتظر دقيقة ثم حاول مجدداً."
                    )
                }
                404 -> {
                    lastError = "النموذج $model غير متاح، جارٍ تجربة بديل..."
                    continue
                }
                -1 -> {
                    return@withContext MealAnalysisOutcome.Error(
                        "تعذّر الاتصال بالإنترنت. تأكد من اتصالك بالشبكة ثم أعد المحاولة."
                    )
                }
                else -> {
                    lastError = "حدث خطأ من الخادم (HTTP ${response.httpCode}). حاول مرة أخرى."
                }
            }
        }
        MealAnalysisOutcome.Error(lastError)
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

    private fun postJson(endpoint: String, body: String): HttpResponse {
        var connection: HttpURLConnection? = null
        return try {
            val url = URL(endpoint)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20_000
                readTimeout = 35_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }
            connection.outputStream.use { os ->
                os.write(body.toByteArray(Charsets.UTF_8))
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
