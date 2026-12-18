package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AirlineSeatReclineNormal
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Coronavirus
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FrontHand
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MoodBad
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationImportant
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Sanitizer
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SentimentDissatisfied
import androidx.compose.material.icons.filled.SentimentVeryDissatisfied
import androidx.compose.material.icons.filled.Shower
import androidx.compose.material.icons.filled.Sick
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WavingHand
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Wc
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class BoardPhrase(
    val id: String,
    val text: String,
    val category: String,
    val iconKey: String,
    val speechText: String = text,
    val cardColor: Color? = null,
    val borderColor: Color? = null,
    val isCustom: Boolean = false
)

object SimpleBoardData {

    const val CAT_CORE = "核心"
    const val CAT_PHYSICAL = "生理同舒適"
    const val CAT_MEDICAL = "醫療同痛楚"
    const val CAT_CLARIFY = "幫手同澄清"
    const val CAT_FEELINGS = "感受同社交"
    const val CAT_EMERGENCY = "緊急求助"
    const val CAT_FAVORITES = "我的最愛"
    const val CAT_CUSTOM = "自訂"

    val CATEGORIES = listOf(
        CAT_FAVORITES,
        CAT_CORE,
        CAT_PHYSICAL,
        CAT_MEDICAL,
        CAT_CLARIFY,
        CAT_FEELINGS,
        CAT_EMERGENCY,
        CAT_CUSTOM
    )

    // 核心 starter set (12 格標準首頁配置，符合 WCAG AAA 最高色彩對比標準)
    val CORE_STARTER_PHRASES = listOf(
        // Row 1 - Direct Affirmation / Rejection / Help
        BoardPhrase(
            id = "core_yes",
            text = "係",
            category = CAT_CORE,
            iconKey = "thumb_up",
            cardColor = Color(0xFFF0FDF4),
            borderColor = Color(0xFF15803D)
        ),
        BoardPhrase(
            id = "core_no",
            text = "唔係",
            category = CAT_CORE,
            iconKey = "thumb_down",
            cardColor = Color(0xFFFEF2F2),
            borderColor = Color(0xFFDC2626)
        ),
        BoardPhrase(
            id = "core_help",
            text = "幫我",
            category = CAT_CORE,
            iconKey = "pan_tool",
            cardColor = Color(0xFFF0F9FF),
            borderColor = Color(0xFF0284C7)
        ),
        BoardPhrase(
            id = "core_stop",
            text = "停／唔好",
            category = CAT_CORE,
            iconKey = "block",
            cardColor = Color(0xFFFFFBEB),
            borderColor = Color(0xFFD97706)
        ),

        // Row 2 - Concrete Action / Wants / Completion
        BoardPhrase(
            id = "core_want",
            text = "我要",
            category = CAT_CORE,
            iconKey = "front_hand", // 攤平伸手取物圖案，直觀不抽象
            cardColor = Color(0xFFFFFFFF),
            borderColor = Color(0xFF1E293B)
        ),
        BoardPhrase(
            id = "core_need",
            text = "我需要",
            category = CAT_CORE,
            iconKey = "priority_high", // 醒目需求感嘆號，避免誤會為愛心
            cardColor = Color(0xFFFFF7ED),
            borderColor = Color(0xFFEA580C)
        ),
        BoardPhrase(
            id = "core_more",
            text = "多啲／再嚟",
            category = CAT_CORE,
            iconKey = "add_circle",
            cardColor = Color(0xFFFFFFFF),
            borderColor = Color(0xFF1E293B)
        ),
        BoardPhrase(
            id = "core_done",
            text = "完喇／夠喇",
            category = CAT_CORE,
            iconKey = "check_circle",
            cardColor = Color(0xFFF8FAFC),
            borderColor = Color(0xFF334155)
        ),

        // Row 3 - Urgent Needs & Physical Necessities
        BoardPhrase(
            id = "core_pain",
            text = "痛",
            category = CAT_CORE,
            iconKey = "warning",
            cardColor = Color(0xFFFFF7ED),
            borderColor = Color(0xFFC2410C)
        ),
        BoardPhrase(
            id = "core_toilet",
            text = "去廁所",
            category = CAT_CORE,
            iconKey = "wc",
            cardColor = Color(0xFFEFF6FF),
            borderColor = Color(0xFF1D4ED8)
        ),
        BoardPhrase(
            id = "core_dont_know",
            text = "我唔知",
            category = CAT_CORE,
            iconKey = "help_outline",
            cardColor = Color(0xFFF8FAFC),
            borderColor = Color(0xFF475569)
        ),
        BoardPhrase(
            id = "core_emergency",
            text = "緊急",
            category = CAT_CORE,
            iconKey = "emergency",
            cardColor = Color(0xFFFEF2F2),
            borderColor = Color(0xFFB91C1C)
        )
    )

    // 生理同舒適需要
    val PHYSICAL_PHRASES = listOf(
        BoardPhrase("phys_wc", "去廁所", CAT_PHYSICAL, "wc", borderColor = Color(0xFF1D4ED8)),
        BoardPhrase("phys_pee", "去小便", CAT_PHYSICAL, "water_drop", borderColor = Color(0xFF0284C7)),
        BoardPhrase("phys_poo", "去大便", CAT_PHYSICAL, "cleaning_services", borderColor = Color(0xFF475569)),
        BoardPhrase("phys_pan", "便盆", CAT_PHYSICAL, "bed", borderColor = Color(0xFF475569)),
        BoardPhrase("phys_water", "飲水", CAT_PHYSICAL, "local_drink", borderColor = Color(0xFF0284C7)),
        BoardPhrase("phys_food", "肚餓／食嘢", CAT_PHYSICAL, "restaurant", borderColor = Color(0xFFEA580C)),
        BoardPhrase("phys_hot", "好熱", CAT_PHYSICAL, "wb_sunny", borderColor = Color(0xFFDC2626)),
        BoardPhrase("phys_cold", "好凍", CAT_PHYSICAL, "ac_unit", borderColor = Color(0xFF0284C7)),
        BoardPhrase("phys_tired", "攰／想休息", CAT_PHYSICAL, "hotel", borderColor = Color(0xFF475569)),
        BoardPhrase("phys_sleep", "想瞓", CAT_PHYSICAL, "nights_stay", borderColor = Color(0xFF334155)),
        BoardPhrase("phys_situp", "扶我坐起", CAT_PHYSICAL, "sit_up", borderColor = Color(0xFF1E293B)),
        BoardPhrase("phys_liedown", "扶我瞓低", CAT_PHYSICAL, "hotel", borderColor = Color(0xFF1E293B)),
        BoardPhrase("phys_turn", "幫我轉身", CAT_PHYSICAL, "sync", borderColor = Color(0xFF1E293B)),
        BoardPhrase("phys_pillow", "調整枕頭", CAT_PHYSICAL, "weekend", borderColor = Color(0xFF475569)),
        BoardPhrase("phys_diaper", "換片", CAT_PHYSICAL, "sanitizer", borderColor = Color(0xFF475569)),
        BoardPhrase("phys_clean", "清潔", CAT_PHYSICAL, "shower", borderColor = Color(0xFF0284C7)),
        BoardPhrase("phys_bright", "太光", CAT_PHYSICAL, "brightness_high", borderColor = Color(0xFFD97706)),
        BoardPhrase("phys_noisy", "太嘈", CAT_PHYSICAL, "volume_up", borderColor = Color(0xFFDC2626))
    )

    // 醫療同痛楚溝通
    val MEDICAL_PHRASES = listOf(
        BoardPhrase("med_headache", "頭痛", CAT_MEDICAL, "psychology", borderColor = Color(0xFFDC2626)),
        BoardPhrase("med_backpain", "背脊痛", CAT_MEDICAL, "accessibility", borderColor = Color(0xFFDC2626)),
        BoardPhrase("med_stomach", "肚痛", CAT_MEDICAL, "sick", borderColor = Color(0xFFDC2626)),
        BoardPhrase("med_chest", "心口痛", CAT_MEDICAL, "sick", borderColor = Color(0xFFB91C1C)), // 醫學患病圖案，非愛心
        BoardPhrase("med_limbs", "手腳痛", CAT_MEDICAL, "pan_tool", borderColor = Color(0xFFDC2626)),
        BoardPhrase("med_pain_mild", "少少痛", CAT_MEDICAL, "dissatisfied", borderColor = Color(0xFFD97706)),
        BoardPhrase("med_pain_mod", "好痛", CAT_MEDICAL, "very_dissatisfied", borderColor = Color(0xFFEA580C)),
        BoardPhrase("med_pain_max", "最痛", CAT_MEDICAL, "warning", borderColor = Color(0xFFB91C1C)),
        BoardPhrase("med_vomit", "想嘔", CAT_MEDICAL, "sick", borderColor = Color(0xFFD97706)),
        BoardPhrase("med_dizzy", "頭暈", CAT_MEDICAL, "rotate_right", borderColor = Color(0xFFD97706)),
        BoardPhrase("med_breath", "唞唔到氣", CAT_MEDICAL, "air", borderColor = Color(0xFFB91C1C)),
        BoardPhrase("med_itch", "好痕", CAT_MEDICAL, "touch_app", borderColor = Color(0xFF475569)),
        BoardPhrase("med_numb", "麻痺", CAT_MEDICAL, "flash_on", borderColor = Color(0xFFD97706)),
        BoardPhrase("med_medicine", "食藥", CAT_MEDICAL, "medication", borderColor = Color(0xFF1D4ED8)),
        BoardPhrase("med_painkiller", "要止痛藥", CAT_MEDICAL, "medical_services", borderColor = Color(0xFF1D4ED8)),
        BoardPhrase("med_toomuch", "藥太多", CAT_MEDICAL, "block", borderColor = Color(0xFFDC2626)),
        BoardPhrase("med_suction", "抽痰", CAT_MEDICAL, "thermostat", borderColor = Color(0xFF0284C7)),
        BoardPhrase("med_oxygen", "氧氣", CAT_MEDICAL, "air", borderColor = Color(0xFF0284C7)),
        BoardPhrase("med_ventilator", "呼吸機", CAT_MEDICAL, "speed", borderColor = Color(0xFF0284C7))
    )

    // 要求幫手同澄清溝通
    val CLARIFY_PHRASES = listOf(
        BoardPhrase("clar_dont_understand", "我唔明白", CAT_CLARIFY, "help_outline", borderColor = Color(0xFF475569)),
        BoardPhrase("clar_repeat", "再講一次", CAT_CLARIFY, "replay", borderColor = Color(0xFF1E293B)),
        BoardPhrase("clar_slow", "講慢啲", CAT_CLARIFY, "hourglass_empty", borderColor = Color(0xFF1E293B)),
        BoardPhrase("clar_toofast", "太快", CAT_CLARIFY, "fast_forward", borderColor = Color(0xFFD97706)),
        BoardPhrase("clar_rest", "我需要休息", CAT_CLARIFY, "bedtime", borderColor = Color(0xFF334155)),
        BoardPhrase("clar_privacy", "私人時間", CAT_CLARIFY, "visibility_off", borderColor = Color(0xFF475569)),
        BoardPhrase("clar_nurse", "叫姑娘／叫護士", CAT_CLARIFY, "support_agent", borderColor = Color(0xFF1D4ED8)),
        BoardPhrase("clar_family", "叫家人", CAT_CLARIFY, "family_restroom", borderColor = Color(0xFF15803D)),
        BoardPhrase("clar_tellme", "講俾我聽先", CAT_CLARIFY, "record_voice", borderColor = Color(0xFF1E293B)),
        BoardPhrase("clar_wait", "等等", CAT_CLARIFY, "pause", borderColor = Color(0xFFD97706)),
        BoardPhrase("clar_later", "遲啲先", CAT_CLARIFY, "schedule", borderColor = Color(0xFF475569))
    )

    // 感受同社交回應
    val FEELINGS_PHRASES = listOf(
        BoardPhrase("feel_ok", "OK／幾好", CAT_FEELINGS, "thumb_up", borderColor = Color(0xFF15803D)),
        BoardPhrase("feel_sad", "傷心", CAT_FEELINGS, "dissatisfied", borderColor = Color(0xFF475569)),
        BoardPhrase("feel_afraid", "驚", CAT_FEELINGS, "warning_amber", borderColor = Color(0xFFD97706)),
        BoardPhrase("feel_annoyed", "煩躁", CAT_FEELINGS, "mood_bad", borderColor = Color(0xFFEA580C)),
        BoardPhrase("feel_angry", "嬲", CAT_FEELINGS, "mood_bad", borderColor = Color(0xFFDC2626)),
        BoardPhrase("feel_calm", "平靜", CAT_FEELINGS, "self_improvement", borderColor = Color(0xFF0284C7)),
        BoardPhrase("feel_lonely", "孤單", CAT_FEELINGS, "person", borderColor = Color(0xFF475569)),
        BoardPhrase("feel_please", "唔該", CAT_FEELINGS, "thumb_up", borderColor = Color(0xFF15803D)),
        BoardPhrase("feel_thanks", "多謝", CAT_FEELINGS, "volunteer_activism", borderColor = Color(0xFF15803D)),
        BoardPhrase("feel_sorry", "對唔住", CAT_FEELINGS, "very_dissatisfied", borderColor = Color(0xFF475569)),
        BoardPhrase("feel_excuse", "唔好意思", CAT_FEELINGS, "handshake", borderColor = Color(0xFF1E293B)),
        BoardPhrase("feel_hello", "你好", CAT_FEELINGS, "waving_hand", borderColor = Color(0xFF0284C7)),
        BoardPhrase("feel_bye", "再見", CAT_FEELINGS, "close", borderColor = Color(0xFF334155)),
        BoardPhrase("feel_love", "我愛你", CAT_FEELINGS, "favorite", borderColor = Color(0xFFE11D48)),
        BoardPhrase("feel_like", "我鍾意你", CAT_FEELINGS, "favorite_border", borderColor = Color(0xFFE11D48)),
        BoardPhrase("feel_notneed", "唔使喇", CAT_FEELINGS, "thumb_down", borderColor = Color(0xFFDC2626)),
        BoardPhrase("feel_dontwant", "我唔想要", CAT_FEELINGS, "cancel", borderColor = Color(0xFFDC2626)),
        BoardPhrase("feel_gentle", "輕手啲", CAT_FEELINGS, "front_hand", borderColor = Color(0xFF0284C7))
    )

    // 緊急／升級求助 (深紅粗邊框與清晰大圖案)
    val EMERGENCY_PHRASES = listOf(
        BoardPhrase("emg_helpnow", "即刻幫我", CAT_EMERGENCY, "notification_important", cardColor = Color(0xFFFEF2F2), borderColor = Color(0xFFB91C1C)),
        BoardPhrase("emg_999", "叫救護車／打999", CAT_EMERGENCY, "local_hospital", cardColor = Color(0xFFFEF2F2), borderColor = Color(0xFFB91C1C)),
        BoardPhrase("emg_breath", "我唞唔到氣", CAT_EMERGENCY, "air", cardColor = Color(0xFFFEF2F2), borderColor = Color(0xFFB91C1C)),
        BoardPhrase("emg_choke", "我哽親", CAT_EMERGENCY, "warning", cardColor = Color(0xFFFEF2F2), borderColor = Color(0xFFB91C1C)),
        BoardPhrase("emg_allergy", "我敏感", CAT_EMERGENCY, "coronavirus", cardColor = Color(0xFFFEF2F2), borderColor = Color(0xFFB91C1C)),
        BoardPhrase("emg_pain", "我好痛", CAT_EMERGENCY, "priority_high", cardColor = Color(0xFFFEF2F2), borderColor = Color(0xFFB91C1C)),
        BoardPhrase("emg_fire", "火警", CAT_EMERGENCY, "local_fire", cardColor = Color(0xFFFEF2F2), borderColor = Color(0xFFB91C1C)),
        BoardPhrase("emg_danger", "危險", CAT_EMERGENCY, "dangerous", cardColor = Color(0xFFFEF2F2), borderColor = Color(0xFFB91C1C))
    )

    fun getAllPhrases(): List<BoardPhrase> {
        return CORE_STARTER_PHRASES + PHYSICAL_PHRASES + MEDICAL_PHRASES +
                CLARIFY_PHRASES + FEELINGS_PHRASES + EMERGENCY_PHRASES
    }

    fun getIcon(iconKey: String): ImageVector {
        return when (iconKey) {
            "thumb_up" -> Icons.Default.ThumbUp
            "thumb_down" -> Icons.Default.ThumbDown
            "pan_tool" -> Icons.Default.PanTool
            "block" -> Icons.Default.Block
            "touch_app" -> Icons.Default.TouchApp
            "favorite" -> Icons.Default.Favorite
            "favorite_border" -> Icons.Default.FavoriteBorder
            "add_circle" -> Icons.Default.AddCircle
            "check_circle" -> Icons.Default.CheckCircle
            "warning" -> Icons.Default.Warning
            "warning_amber" -> Icons.Default.WarningAmber
            "wc" -> Icons.Default.Wc
            "help_outline" -> Icons.AutoMirrored.Filled.HelpOutline
            "emergency" -> Icons.Default.Emergency
            "water_drop" -> Icons.Default.WaterDrop
            "cleaning_services" -> Icons.Default.CleaningServices
            "bed" -> Icons.Default.Bed
            "local_drink" -> Icons.Default.LocalDrink
            "restaurant" -> Icons.Default.Restaurant
            "wb_sunny" -> Icons.Default.WbSunny
            "ac_unit" -> Icons.Default.AcUnit
            "hotel" -> Icons.Default.Hotel
            "nights_stay" -> Icons.Default.NightsStay
            "sit_up" -> Icons.Default.AirlineSeatReclineNormal
            "sync" -> Icons.Default.Sync
            "weekend" -> Icons.Default.Weekend
            "sanitizer" -> Icons.Default.Sanitizer
            "shower" -> Icons.Default.Shower
            "brightness_high" -> Icons.Default.BrightnessHigh
            "volume_up" -> Icons.Default.VolumeUp
            "psychology" -> Icons.Default.Psychology
            "accessibility" -> Icons.Default.Accessibility
            "sick" -> Icons.Default.Sick
            "dissatisfied" -> Icons.Default.SentimentDissatisfied
            "very_dissatisfied" -> Icons.Default.SentimentVeryDissatisfied
            "rotate_right" -> Icons.Default.RotateRight
            "air" -> Icons.Default.Air
            "flash_on" -> Icons.Default.FlashOn
            "medication" -> Icons.Default.Medication
            "medical_services" -> Icons.Default.MedicalServices
            "thermostat" -> Icons.Default.Thermostat
            "speed" -> Icons.Default.Speed
            "replay" -> Icons.Default.Replay
            "hourglass_empty" -> Icons.Default.HourglassEmpty
            "fast_forward" -> Icons.Default.FastForward
            "bedtime" -> Icons.Default.Bedtime
            "visibility_off" -> Icons.Default.VisibilityOff
            "support_agent" -> Icons.Default.SupportAgent
            "family_restroom" -> Icons.Default.FamilyRestroom
            "record_voice" -> Icons.Default.RecordVoiceOver
            "pause" -> Icons.Default.Pause
            "schedule" -> Icons.Default.Schedule
            "mood_bad" -> Icons.Default.MoodBad
            "self_improvement" -> Icons.Default.SelfImprovement
            "person" -> Icons.Default.Person
            "volunteer_activism" -> Icons.Default.VolunteerActivism
            "handshake" -> Icons.Default.Handshake
            "waving_hand" -> Icons.Default.WavingHand
            "close" -> Icons.Default.Close
            "cancel" -> Icons.Default.Cancel
            "front_hand" -> Icons.Default.FrontHand
            "notification_important" -> Icons.Default.NotificationImportant
            "local_hospital" -> Icons.Default.LocalHospital
            "coronavirus" -> Icons.Default.Coronavirus
            "priority_high" -> Icons.Default.PriorityHigh
            "local_fire" -> Icons.Default.LocalFireDepartment
            "dangerous" -> Icons.Default.Dangerous
            else -> Icons.Default.TouchApp
        }
    }
}
