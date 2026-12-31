package com.sehafit.app.data

import com.sehafit.app.model.AnalyzedFoodItem
import com.sehafit.app.model.MealAnalysisResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiMealAnalyzerTest {

    @Test
    fun parseMealJsonText_validArabicJsonWithCodeFences_succeeds() {
        val raw = """
            ```json
            {
              "isFood": true,
              "mealName": "كبسة دجاج مشوي مع سلطة",
              "estimatedWeightGrams": 420,
              "calories": 640,
              "proteinGrams": 42,
              "carbsGrams": 68,
              "fatGrams": 20,
              "confidence": "عالية",
              "healthTip": "خفف كمية الأرز قليلاً وأضف سلطة لرفع الألياف.",
              "items": [
                {"name": "أرز بسمتي", "portion": "200غ", "calories": 260},
                {"name": "صدر دجاج مشوي", "portion": "180غ", "calories": 320},
                {"name": "سلطة خضراء", "portion": "40غ", "calories": 60}
              ]
            }
            ```
        """.trimIndent()

        val outcome = AiMealAnalyzer.parseMealJsonText(raw)
        assertTrue(outcome is MealAnalysisOutcome.Success)
        val result = (outcome as MealAnalysisOutcome.Success).result
        assertEquals("كبسة دجاج مشوي مع سلطة", result.mealName)
        assertEquals(640, result.calories)
        assertEquals(42, result.proteinGrams)
        assertEquals(3, result.items.size)
    }

    @Test
    fun parseMealJsonText_nonFoodImage_returnsHelpfulError() {
        val raw = """{"isFood": false, "mealName": "", "calories": 0}"""
        val outcome = AiMealAnalyzer.parseMealJsonText(raw)
        assertTrue(outcome is MealAnalysisOutcome.Error)
    }

    @Test
    fun scaled_adjustsCaloriesMacrosAndItemsProportionally() {
        val result = MealAnalysisResult(
            mealName = "دولمة عراقية",
            estimatedWeightGrams = 300,
            calories = 480,
            proteinGrams = 20,
            carbsGrams = 56,
            fatGrams = 18,
            items = listOf(AnalyzedFoodItem("دولمة", "6 قطع", 480))
        )

        val half = result.scaled(0.5)
        assertEquals(240, half.calories)
        assertEquals(10, half.proteinGrams)
        assertEquals(28, half.carbsGrams)
        assertEquals(9, half.fatGrams)
        assertEquals(240, half.items.first().calories)
    }

    @Test
    fun analyzeMealPhoto_emptyApiKey_returnsErrorWithoutNetwork() = runTest {
        val outcome = AiMealAnalyzer.analyzeMealPhoto(byteArrayOf(1, 2, 3), "   ")
        assertTrue(outcome is MealAnalysisOutcome.Error)
    }

    @Test
    fun parseAvailableModelsResponse_filtersNonVisionAndRanksFlashFirst() {
        val sampleResponse = """
            {
              "models": [
                {"name": "models/gemini-embedding-001", "supportedGenerationMethods": ["embedContent"]},
                {"name": "models/gemini-2.5-flash-tts", "supportedGenerationMethods": ["generateContent"]},
                {"name": "models/gemini-2.5-pro", "supportedGenerationMethods": ["generateContent"]},
                {"name": "models/gemini-3.5-flash-lite", "supportedGenerationMethods": ["generateContent"]},
                {"name": "models/gemini-3.7-flash", "supportedGenerationMethods": ["generateContent"]}
              ]
            }
        """.trimIndent()

        val models = AiMealAnalyzer.parseAvailableModelsResponse(sampleResponse)
        assertEquals(listOf("gemini-3.5-flash-lite", "gemini-3.7-flash", "gemini-2.5-pro"), models)
    }

    @Test
    fun extractErrorMessage_parsesStandardGoogleApiError() {
        val err = """{"error": {"code": 404, "message": "models/gemini-2.0-flash is not found"}}"""
        assertEquals("models/gemini-2.0-flash is not found", AiMealAnalyzer.extractErrorMessage(err))
    }
}
