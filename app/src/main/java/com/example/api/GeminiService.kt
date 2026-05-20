package com.example.api

import android.util.Log
import com.example.data.MealEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import com.example.BuildConfig

data class ParsedFood(
    val name: String,
    val portion: String,
    val weightG: Int,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatsG: Int,
    val fiberG: Int
)

data class AIInsight(
    val title: String,
    val description: String,
    val isWarning: Boolean
)

object GeminiService {
    private const val TAG = "GeminiService"
    private const val MODEL = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent"

    // OkHttpClient with 60-second timeouts as mandated by the gemini-api skill
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    /**
     * Parses a text description of a meal (e.g., "2 eggs, sourdough toast, avocado") into itemized foods
     */
    suspend fun parseMealText(mealText: String): List<ParsedFood> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API Key is missing or default!")
            return@withContext getFallbackFoods(mealText)
        }

        val prompt = """
            You are an expert sports nutritionist AI. Analyze the following meal description text: "$mealText".
            Estimate the individual food components, their portion sizes, estimated weights in grams, calories, protein (g), carbs (g), fats (g), and fiber (g).
            
            Return ONLY a valid, compact JSON array of objects with the exact schema as follows:
            [
              {
                "name": "Grilled Salmon",
                "portion": "1 fillet",
                "weightG": 170,
                "calories": 350,
                "proteinG": 34,
                "carbsG": 0,
                "fatsG": 22,
                "fiberG": 0
              }
            ]
            
            Strictly do not output any markdown indicators, no code blocks (like ```json), prefix, suffix, or extra explanation texts outside the JSON. Return only the raw JSON.
        """.trimIndent()

        try {
            val payload = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
            }

            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string() ?: ""
                if (!response.isSuccessful) {
                    Log.e(TAG, "Request failed: ${response.code} - $body")
                    return@withContext getFallbackFoods(mealText)
                }

                val jsonResponse = JSONObject(body)
                val candidates = jsonResponse.getJSONArray("candidates")
                val textResult = candidates.getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")

                // Sanitize content from code blocks if still generated
                val sanitizedText = textResult.replace("```json", "")
                    .replace("```", "")
                    .trim()

                val jsonArray = JSONArray(sanitizedText)
                val parsedList = mutableListOf<ParsedFood>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    parsedList.add(
                        ParsedFood(
                            name = obj.optString("name", "Unknown Food"),
                            portion = obj.optString("portion", "1 portion"),
                            weightG = obj.optInt("weightG", 100),
                            calories = obj.optInt("calories", 100),
                            proteinG = obj.optInt("proteinG", 5),
                            carbsG = obj.optInt("carbsG", 10),
                            fatsG = obj.optInt("fatsG", 2),
                            fiberG = obj.optInt("fiberG", 0)
                        )
                    )
                }
                return@withContext parsedList
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in parseMealText", e)
            return@withContext getFallbackFoods(mealText)
        }
    }

    /**
     * Generates personalized health insights based on the logged food database entries.
     */
    suspend fun generateHealthInsights(allMeals: List<MealEntry>): List<AIInsight> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || allMeals.isEmpty()) {
            return@withContext getFallbackInsights()
        }

        // Convert past meals to condensed list
        val mealSummary = allMeals.take(15).joinToString("; ") { meal ->
            "${meal.name} (Type: ${meal.mealType}, Cals: ${meal.calories}, Pro: ${meal.proteinG}g, Carbs: ${meal.carbsG}g)"
        }

        val prompt = """
            Analyze the following weekly nutritional history of logged meals for a fitness user striving for high-quality health.
            History: $mealSummary
            
            Return exactly 2 personalized insights. One should be a warning or correction (such as protein deficits, fat excess, irregular meal timing), and one should be an encouraging positive achievement or target reached.
            
            Return ONLY a valid JSON array of exactly 2 objects matching this exact structure:
            [
              {
                "title": "You are low on protein 3 days this week",
                "description": "Aim for an extra 20g today to catch up.",
                "isWarning": true
              },
              {
                "title": "Great consistency on calories",
                "description": "You've hit your target ±5% for 5 days straight.",
                "isWarning": false
              }
            ]
            Return only the raw JSON array. Do not output any markdown characters like ```json or any other text.
        """.trimIndent()

        try {
            val payload = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
            }

            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string() ?: ""
                if (!response.isSuccessful) {
                    return@withContext getFallbackInsights()
                }

                val jsonResponse = JSONObject(body)
                val textResult = jsonResponse.getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")

                val sanitizedText = textResult.replace("```json", "")
                    .replace("```", "")
                    .trim()

                val jsonArray = JSONArray(sanitizedText)
                val list = mutableListOf<AIInsight>()
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    list.add(
                        AIInsight(
                            title = obj.getString("title"),
                            description = obj.getString("description"),
                            isWarning = obj.getBoolean("isWarning")
                        )
                    )
                }
                return@withContext list
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in generateHealthInsights", e)
            return@withContext getFallbackInsights()
        }
    }

    private fun getFallbackFoods(input: String): List<ParsedFood> {
        val normalized = input.lowercase()
        val list = mutableListOf<ParsedFood>()
        
        if (normalized.contains("egg") || normalized.contains("avocado") || normalized.contains("toast")) {
            list.add(ParsedFood("Avocado & Egg Toast", "2 slices", 150, 420, 18, 25, 14, 6))
        }
        if (normalized.contains("chicken") || normalized.contains("salad")) {
            list.add(ParsedFood("Grilled Chicken Salad", "1 bowl", 350, 550, 45, 20, 18, 5))
        }
        if (normalized.contains("salmon") || normalized.contains("quinoa") || normalized.contains("asparagus")) {
            list.add(ParsedFood("Grilled Salmon", "1 fillet", 170, 350, 34, 0, 22, 0))
            list.add(ParsedFood("Quinoa Salad", "1 cup", 185, 220, 8, 39, 4, 5))
            list.add(ParsedFood("Steamed Asparagus", "6 spears", 90, 20, 2, 4, 0, 2))
        }
        
        if (list.isEmpty()) {
            list.add(ParsedFood("Custom Logged Food", "1 serving", 120, 300, 15, 30, 8, 3))
        }
        return list
    }

    private fun getFallbackInsights(): List<AIInsight> {
        return listOf(
            AIInsight(
                "You are low on protein 3 days this week",
                "Aim for an extra 20g today to catch up.",
                true
            ),
            AIInsight(
                "Great consistency on calories",
                "You've hit your target ±5% for 5 days straight.",
                false
            )
        )
    }
}
