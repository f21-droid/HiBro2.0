package com.example.data

import android.util.Log
import com.example.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

data class Part(val text: String)
data class Content(val parts: List<Part>, val role: String? = null)
data class GenerateContentRequest(val contents: List<Content>, val systemInstruction: Content? = null)

data class Candidate(val content: Content)
data class GenerateContentResponse(val candidates: List<Candidate>?)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    suspend fun generateAiResponse(prompt: String, systemInstruction: String? = null): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w("GeminiClient", "API key is empty or default. Simulating response.")
            return simulateResponse(prompt, systemInstruction)
        }

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(prompt)), role = "user")),
            systemInstruction = systemInstruction?.let { Content(parts = listOf(Part(it))) }
        )

        return try {
            val response = service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "I couldn't generate a response. Let's try reflecting on another angle, Bro!"
        } catch (e: Exception) {
            Log.e("GeminiClient", "API error: ${e.message}. Falling back to simulation.", e)
            simulateResponse(prompt, systemInstruction)
        }
    }

    private fun simulateResponse(prompt: String, systemInstruction: String?): String {
        val promptLower = prompt.lowercase()
        val isTherapy = systemInstruction?.contains("therapy", ignoreCase = true) == true

        if (isTherapy) {
            return when {
                promptLower.contains("sad") || promptLower.contains("depressed") || promptLower.contains("lonely") || promptLower.contains("blue") -> {
                    "Aw, man. I hear you. It's totally okay to feel that way. Rest up, take a deep breath, and remember that stars can't shine without a little darkness, Bro. What is on your mind right now? I'm right here with ya."
                }
                promptLower.contains("stress") || promptLower.contains("anxious") || promptLower.contains("overwhelm") || promptLower.contains("scared") -> {
                    "Breathe in... hold it... breathe out. Let's ground ourselves, Bro. You're doing the absolute best you can. Let's make a hot green tea, cozy up, and take it one single step at a time."
                }
                promptLower.contains("hello") || promptLower.contains("hi") || promptLower.contains("hey") -> {
                    "Hey, greeting! I'm here. This is your safe cozy corner. Tell me how your day went, no judgment here, only brotherly love and good vibes."
                }
                promptLower.contains("thank") -> {
                    "Anytime, Bro! Helping you clear your mind is what I do best. Keep shining!"
                }
                else -> {
                    "That sounds like a lot to process, but I believe in you. I'm listening. Tell me more about what's going on, let's unpack it together page by page."
                }
            }
        } else {
            return when {
                promptLower.contains("arduino") || promptLower.contains("code") || promptLower.contains("led") || promptLower.contains("blink") -> {
                    "Dude, electronics are legendary! To blink an LED on pin 13, you set pinMode(13, OUTPUT), then repeat digitalWrite(13, HIGH), delay(1000), digitalWrite(13, LOW). Go try running it in our Workbench simulation!"
                }
                promptLower.contains("weather") -> {
                    "I love watching the weather change. When it rains, I like putting on a cozy vinyl, drinking matcha, and sketching circuits. What's your ideal weather vibe?"
                }
                promptLower.contains("hello") || promptLower.contains("hi") || promptLower.contains("hey") -> {
                    "Yooo! What's up, Bro? Welcome to HiBro. I'm your futuristic, neon-green companion. Let's build something epic today!"
                }
                promptLower.contains("quote") -> {
                    "Here's one of my personal favorites: 'The best way to predict the future is to invent it.' Let's create something cool today!"
                }
                else -> {
                    "That is an absolutely mind-blowing concept! It really highlights how technology, creativity, and cozy vibes intersect. Let's continue exploring this or build a schematic circuit diagram for it!"
                }
            }
        }
    }
}
