package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.remote.LlmRepository
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("複製大腦計劃", appName)
    }

    @Test
    fun `test speaker parsing`() {
        val repo = LlmRepository()
        val (speaker1, q1) = repo.parseInput("我係你阿媽，加唔加辣？")
        assertEquals("阿媽", speaker1)
        assertEquals("加唔加辣？", q1)

        val (speaker2, q2) = repo.parseInput("我係老婆，今晚食咩？")
        assertEquals("老婆", speaker2)
        assertEquals("今晚食咩？", q2)
    }

    @Test
    fun `test UserProfile fromJson with Python format and persistence`() {
        val pythonJson = """
        {
          "domain_1_identity": {
            "preferred_name": "Amos (阿明)",
            "age": 29
          },
          "domain_2_personality": {
            "three_word_style_description": "熱情、幽默、體貼"
          },
          "domain_3_communication_style": {
            "signature_phrases": {
              "catchphrases": ["好嘢", "真係㗎", "唔使急"],
              "pain_expression": ["好痛啊"],
              "greetings": ["早晨大家"],
              "yes": ["好啊好啊"],
              "no": ["唔得啦"],
              "thanks": ["真係唔該晒"]
            }
          },
          "domain_6_social_map": {
            "relationships": [
              {"id": "阿媽", "name": "陳媽", "nickname": "媽咪", "formality": "溫馨親切"}
            ]
          },
          "domain_7_routines_environments": {
            "time_of_day_variations": {
              "morning": {"phrases": ["早晨精神爽利"]},
              "evening": {"phrases": ["早點睡好夢"]}
            }
          }
        }
        """.trimIndent()

        val profile = com.example.data.UserProfile.fromJson(pythonJson, "test_amos_20260622.json")
        assertEquals("Amos (阿明)", profile.name)
        assertEquals(29, profile.age)
        assertEquals("熱情、幽默、體貼", profile.styleDescription)
        assertEquals(3, profile.catchphrases.size)
        assertEquals("test_amos_20260622.json", profile.sourceFileName)

        val summary = profile.summarize()
        org.junit.Assert.assertTrue(summary.contains("Amos (阿明)"))
        org.junit.Assert.assertTrue(summary.contains("29歲"))
        org.junit.Assert.assertTrue(summary.contains("熱情、幽默、體貼"))
        org.junit.Assert.assertTrue(summary.contains("好嘢、真係㗎、唔使急"))

        // Test toSavedJson and fromSavedJson
        val saved = profile.toSavedJson()
        val restored = com.example.data.UserProfile.fromSavedJson(saved)
        org.junit.Assert.assertNotNull(restored)
        assertEquals("Amos (阿明)", restored?.name)
        assertEquals("test_amos_20260622.json", restored?.sourceFileName)
    }
}
