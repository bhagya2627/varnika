package com.example.network

import android.util.Log
import com.example.BuildConfig
import com.example.data.ShopItem
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiPart(val text: String? = null)

@JsonClass(generateAdapter = true)
data class GeminiContent(val parts: List<GeminiPart>)

@JsonClass(generateAdapter = true)
data class GeminiRequest(val contents: List<GeminiContent>)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<GeminiCandidate>? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    val content: GeminiContent? = null
)

interface GeminiApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

data class ReimaginedDesignResult(
    val layoutAdvice: String,
    val colorAccentTitle: String,
    val colorAccentHex: String,
    val shoppingItems: List<ShopItem>
)

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val api: GeminiApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApi::class.java)
    }

    suspend fun reimagineRoom(roomType: String, style: String): ReimaginedDesignResult = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API key is not configured. Falling back to high-fidelity mock recommendation.")
            return@withContext getFallbackDesign(roomType, style)
        }

        val prompt = """
            You are Varnika, a premium high-end AI interior designer.
            Provide design advice for:
            Room Type: $roomType
            Interior Decor Style: $style
            Your target color palette consists of dark rich ebony (#2F261F) backgrounds, sage greens (#C9D8A8), and warm champagne cream (#E7DDC7).
            
            Format your response STRICTLY as a raw JSON with the following structure:
            {
               "advice": "General designer recommendation (around 2-3 sentences max) tailored specifically to the requested style and room.",
               "accentTitle": "Sage & Champagne Alabaster",
               "accentHex": "#C9D8A8",
               "items": [
                  {
                     "name": "Luxury item name matching the vibe (no quotes)",
                     "category": "Furniture / Lighting / Accessories / Textiles",
                     "price": "${'$'}950",
                     "description": "Short designer summary of style (max 8 words)",
                     "placement": "Suggested placement in room"
                  },
                  ...
               ]
            }
            Provide EXACTLY 3 luxury shopping items. Keep descriptions exceptionally short. Return ONLY the raw JSON string; no markdown block surrounds, no tick marks.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = prompt)))
            )
        )

        try {
            val response = api.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (jsonText != null) {
                // Parse it out using Moshi or a basic regex if markdown blocks exist
                val cleanJson = cleanJsonString(jsonText)
                val adapter = moshi.adapter(Map::class.java)
                val mapped = adapter.fromJson(cleanJson) as? Map<*, *>
                
                if (mapped != null) {
                    val advice = mapped["advice"] as? String ?: "Enhance the room with textured sage fabrics and solid travertine accents to break up geometric dark wood paneling."
                    val accentTitle = mapped["accentTitle"] as? String ?: "Muted Sage & Pearl"
                    val accentHex = mapped["accentHex"] as? String ?: "#C9D8A8"
                    val itemsRaw = mapped["items"] as? List<*>
                    val items = mutableListOf<ShopItem>()
                    
                    itemsRaw?.forEach { itemMap ->
                        if (itemMap is Map<*, *>) {
                            val name = itemMap["name"] as? String ?: "Luxury Accent"
                            val category = itemMap["category"] as? String ?: "Furniture"
                            val price = itemMap["price"] as? String ?: "$450"
                            val description = itemMap["description"] as? String ?: "Elegant minimalist piece."
                            val placement = itemMap["placement"] as? String ?: "Focal wall"
                            items.add(ShopItem(name, category, price, description, placement))
                        }
                    }
                    if (items.isNotEmpty()) {
                        return@withContext ReimaginedDesignResult(advice, accentTitle, accentHex, items)
                    }
                }
            }
            return@withContext getFallbackDesign(roomType, style)
        } catch (e: Exception) {
            Log.e(TAG, "Error executing Gemini API call, falling back.", e)
            return@withContext getFallbackDesign(roomType, style)
        }
    }

    private fun cleanJsonString(raw: String): String {
        return raw.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
    }

    private fun getFallbackDesign(roomType: String, style: String): ReimaginedDesignResult {
        val advice: String
        val accentTitle: String
        val accentHex: String
        val items: List<ShopItem>

        when (style) {
            "Japandi" -> {
                advice = "Combine elegant Japanese simplicity with cozy Scandinavian functionality. Create fluid space using a low-slung profile and light natural wood accents to balance the rich dark chocolate floor."
                accentTitle = "Alabaster & Pale Sage"
                accentHex = "#C9D8A8"
                items = listOf(
                    ShopItem("Sola Zen Oak Sideboard", "Furniture", "$1,450", "Hand-carved premium white-oak framework", "Against the main accent wall"),
                    ShopItem("Asahi Cream Boucle Chair", "Furniture", "$890", "Curved organic champagne-white sensory padding", "Fireside reading corner"),
                    ShopItem("Tessela Raw travertine Coffee Table", "Furniture", "$1,200", "Polished natural stone offset platform", "Center of active seating group")
                )
            }
            "Classic Luxury" -> {
                advice = "Saturate the ambiance with deep warmth. Offset the solid architectural walls with champagne silk accents and majestic brass or marble finishes to cultivate an executive level of elegance."
                accentTitle = "Gilded Imperial Cream"
                accentHex = "#E7DDC7"
                items = listOf(
                    ShopItem("Aurelia Brushed Brass Sconce", "Lighting", "$480", "Hand-spun vintage heavy champagne metal", "Flanking the mantle mirror"),
                    ShopItem("Marcellus Emerald Velvet Sofa", "Furniture", "$3,600", "Custom deep ribbed lounge set", "Centered on the primary viewpoint"),
                    ShopItem("Onyx Travertine Pedestal Table", "Furniture", "$1,950", "Italian raw edge ivory onyx slab", "Entryway visual statement")
                )
            }
            "Brutalist" -> {
                advice = "Highlight raw tactile structures. Leverage thick matte surfaces, heavy metal forms, and linear geometry to structure a balanced, dramatic counter weight to the dark cozy background."
                accentTitle = "Raw Slate & Iron Oxide"
                accentHex = "#E7DDC7"
                items = listOf(
                    ShopItem("Monolith Concrete End Table", "Furniture", "$750", "Cast architectural micro-cement block", "Next to the accent chair"),
                    ShopItem("Gridiron Matte Black Pendant", "Lighting", "$620", "Welded heavy iron framing grid", "Directly suspended over main table"),
                    ShopItem("Fibre Cast Belgian Flax Linen Rug", "Textiles", "$1,100", "Thick woven dark raw textured weave", "Anchoring the seating area")
                )
            }
            else -> { // Mid-Century
                advice = "Celebrate historic mid-century organic forms. Contrast the tall ambient space with curved premium walnut furniture, and geometric cream textiles to trigger an nostalgic architectural flow."
                accentTitle = "Warm Ochre & Olive Scent"
                accentHex = "#C9D8A8"
                items = listOf(
                    ShopItem("Noguchi Heritage Walnut Table", "Furniture", "$1,800", "Iconic triangular glass and curved wood", "Focal point of seating niche"),
                    ShopItem("Hans Wegner Shell Lounge Chair", "Furniture", "$1,250", "Molded walnut with champagne leather padding", "Facing the primary window"),
                    ShopItem("Sputnik Champagne Brass chandelier", "Lighting", "$950", "Adjustable radial multi-bulb focal light", "Suspended in central ceiling zone")
                )
            }
        }

        return ReimaginedDesignResult(advice, accentTitle, accentHex, items)
    }
}
