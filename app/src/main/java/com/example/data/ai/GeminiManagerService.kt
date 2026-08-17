package com.example.data.ai

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiPart(
  val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
  val role: String? = null,
  val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class ThinkingConfig(
  val thinkingLevel: String = "high"
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
  val temperature: Float? = 0.7f,
  val thinkingConfig: ThinkingConfig? = ThinkingConfig(thinkingLevel = "high")
)

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
  val contents: List<GeminiContent>,
  val generationConfig: GenerationConfig? = GenerationConfig(),
  val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
  val content: GeminiContent?
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
  val candidates: List<GeminiCandidate>? = null
)

class GeminiManagerService {

  private val client = OkHttpClient.Builder()
    .connectTimeout(60, TimeUnit.SECONDS)
    .readTimeout(60, TimeUnit.SECONDS)
    .writeTimeout(60, TimeUnit.SECONDS)
    .build()

  private val moshi = Moshi.Builder()
    .add(KotlinJsonAdapterFactory())
    .build()

  private val requestAdapter = moshi.adapter(GenerateContentRequest::class.java)
  private val responseAdapter = moshi.adapter(GenerateContentResponse::class.java)

  suspend fun askExecutiveAdvisor(
    userPrompt: String,
    contextSummary: String = ""
  ): String = withContext(Dispatchers.IO) {
    val apiKey = runCatching { BuildConfig.GEMINI_API_KEY }.getOrNull()?.trim() ?: ""

    if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
      return@withContext generateOfflineStrategicAdvice(userPrompt, contextSummary)
    }

    try {
      val fullPrompt = if (contextSummary.isNotBlank()) {
        "بيانات التطبيق الحالية للمدير:\n$contextSummary\n\nطلب واستشارة المستخدم:\n$userPrompt"
      } else {
        userPrompt
      }

      val requestPayload = GenerateContentRequest(
        contents = listOf(
          GeminiContent(
            parts = listOf(GeminiPart(text = fullPrompt))
          )
        ),
        generationConfig = GenerationConfig(
          temperature = 0.7f,
          thinkingConfig = ThinkingConfig(thinkingLevel = "high")
        ),
        systemInstruction = GeminiContent(
          parts = listOf(
            GeminiPart(
              text = "أنت 'المستشار الاستراتيجي والتنفيذي لتطبيق المدير'. ساعد المستخدم كمدير أعمال محترف في إدارة مهامه، أهدافه، ميزانيته المالية، تسديد ديونه، وتطوير مشاريعه. قدم إجابات محددة، عملية، منظمة، مقسمة إلى نقاط واضحة باللغة العربية، مع التركيز على الكفاءة وأعلى عائد للوقت والمال."
            )
          )
        )
      )

      val jsonString = requestAdapter.toJson(requestPayload)
      val mediaType = "application/json; charset=utf-8".toMediaType()
      val body = jsonString.toRequestBody(mediaType)

      val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.1-pro-preview:generateContent?key=$apiKey"
      val request = Request.Builder()
        .url(url)
        .post(body)
        .build()

      val response = client.newCall(request).execute()
      val responseBodyString = response.body?.string()

      if (!response.isSuccessful || responseBodyString == null) {
        return@withContext generateOfflineStrategicAdvice(userPrompt, contextSummary)
      }

      val parsedResponse = responseAdapter.fromJson(responseBodyString)
      val textResult = parsedResponse?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text

      textResult ?: generateOfflineStrategicAdvice(userPrompt, contextSummary)
    } catch (e: Exception) {
      generateOfflineStrategicAdvice(userPrompt, contextSummary)
    }
  }

  private fun generateOfflineStrategicAdvice(prompt: String, contextSummary: String): String {
    val p = prompt.lowercase()
    return when {
      p.contains("دين") || p.contains("ديون") -> """
        🎯 **استراتيجية تسديد وإدارة الديون (خطة كرة الثلج المالية):**
        
        1. **حصر الأولويات**: ابدأ بتسديد أصغر الديون حجماً للحصول على دافع نفسي وسرعة إغلاق المستحقات.
        2. **التواصل الاستباقي**: تواصل مع الدائنين لجدولة مبالغ محددة وثابتة شهرياً.
        3. **تحصيل مستحقاتك (لي)**: ضع تاريخ استحقاق محدد لكل دين لك، وتواصل بأسلوب مهني مع تذكير أسبوعي.
        4. **قاعدة الـ 20%**: خصص ما لا يقل عن 20% من أي فائض مالي أو إيراد إضافي لخفض رصيد الديون مباشرة.
      """.trimIndent()

      p.contains("مال") || p.contains("ميزانية") || p.contains("توفير") || p.contains("مصروف") -> """
        💼 **تحليل وخطة الميزانية الذكية (قاعدة 50/30/20):**
        
        1. **الاحتياجات الأساسية (50%)**: الإيجار، الفواتير، والتشغيل الأساسي.
        2. **الاستثمار والتطوير (30%)**: تطوير المشاريع، التسويق، والتحسينات.
        3. **الادخار وصندوق الطوارئ (20%)**: تحويل فوري لحساب مستقل غير متاح للصرف اليومي.
        4. **تقليل هدر المصاريف غير المصنفة**: راجع بنود المصاريف الصغيرة المتكررة أسبوعياً.
      """.trimIndent()

      p.contains("مشروع") || p.contains("خطة") -> """
        🚀 **دليل إطلاق وإدارة المشاريع الناجحة:**
        
        1. **تحديد نطاق المشروع (MVP)**: ركّز أولاً على الميزات الجوهرية التي تحقق العائد الأسرع.
        2. **توزيع الميزانية**: قسّم ميزانية المشروع إلى (50% تطوير وتشغيل، 30% تسويق واكتساب عملاء، 20% طوارئ).
        3. **ربط المهام بمواعيد نهائية صارمة**: قسّم المشروع إلى مراحل أسبوعية لا تتجاوز 7 أيام لكل مرحلة.
        4. **مؤشرات الأداء (KPIs)**: قس نسبة التقدم أسبوعياً بناءً على المهام المنجزة فعلياً.
      """.trimIndent()

      p.contains("مهمة") || p.contains("أولويات") || p.contains("يوم") -> """
        ⏱️ **قاعدة إدارة الوقت والأولويات التنفيذية (مصفوفة آيزنهاور):**
        
        1. **العاجل والمهم (نفّذ الآن)**: ركّز في الساعات الأولى من اليوم على المهام ذات الأثر المالي أو التشغيلي المباشر.
        2. **المهم غير العاجل (جدول زمني)**: الأهداف الكبرى وبناء المشاريع؛ خصص لها جلسة تركيز 90 دقيقة يومياً.
        3. **تطبيق قاعدة الـ 2 دقيقة**: أي مهمة تتطلب أقل من دقيقتين، أنجزها فوراً ولا تؤجلها للقائمة.
      """.trimIndent()

      else -> """
        📊 **توجيه تنفيذي للمدير:**
        
        - **التركيز على العائد الأعلى**: راجع قائمة أهدافك ومشاريعك، وابدأ اليوم بالمهمة التي تحرك مؤشر الأداء الأهم.
        - **السيولة والأمان المالي**: حافظ دائماً على توازن صحي بين الإيرادات والالتزامات القصيرة الأجل.
        - **المتابعة الدورية**: فحص لوحة التحكم والمهام بشكل يومي يضمن تنفيذ الخطط بكفاءة تتجاوز 90%.
      """.trimIndent()
    }
  }
}
