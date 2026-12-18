import type { BoardPhrase } from '../types/aac';

export const CAT_FAVORITES = '我的最愛';
export const CAT_CORE = '核心';
export const CAT_PHYSICAL = '生理同舒適';
export const CAT_MEDICAL = '醫療同痛楚';
export const CAT_CLARIFY = '幫手同澄清';
export const CAT_FEELINGS = '感受同社交';
export const CAT_EMERGENCY = '緊急求助';
export const CAT_CUSTOM = '自訂';

export const BOARD_CATEGORIES = [
  CAT_FAVORITES,
  CAT_CORE,
  CAT_PHYSICAL,
  CAT_MEDICAL,
  CAT_CLARIFY,
  CAT_FEELINGS,
  CAT_EMERGENCY,
  CAT_CUSTOM,
] as const;

export const DEFAULT_FAVORITE_IDS = [
  'core_yes',
  'core_no',
  'core_help',
  'core_pain',
  'core_toilet',
];

export const CORE_STARTER_PHRASES: BoardPhrase[] = [
  { id: 'core_yes', text: '係', category: CAT_CORE, iconKey: 'thumb_up', cardColor: '#F0FDF4', borderColor: '#15803D' },
  { id: 'core_no', text: '唔係', category: CAT_CORE, iconKey: 'thumb_down', cardColor: '#FEF2F2', borderColor: '#DC2626' },
  { id: 'core_help', text: '幫我', category: CAT_CORE, iconKey: 'pan_tool', cardColor: '#F0F9FF', borderColor: '#0284C7' },
  { id: 'core_stop', text: '停／唔好', category: CAT_CORE, iconKey: 'block', cardColor: '#FFFBEB', borderColor: '#D97706' },

  { id: 'core_want', text: '我要', category: CAT_CORE, iconKey: 'front_hand', cardColor: '#FFFFFF', borderColor: '#1E293B' },
  { id: 'core_need', text: '我需要', category: CAT_CORE, iconKey: 'priority_high', cardColor: '#FFF7ED', borderColor: '#EA580C' },
  { id: 'core_more', text: '多啲／再嚟', category: CAT_CORE, iconKey: 'add_circle', cardColor: '#FFFFFF', borderColor: '#1E293B' },
  { id: 'core_done', text: '完喇／夠喇', category: CAT_CORE, iconKey: 'check_circle', cardColor: '#F8FAFC', borderColor: '#334155' },

  { id: 'core_pain', text: '痛', category: CAT_CORE, iconKey: 'warning', cardColor: '#FFF7ED', borderColor: '#C2410C' },
  { id: 'core_toilet', text: '去廁所', category: CAT_CORE, iconKey: 'wc', cardColor: '#EFF6FF', borderColor: '#1D4ED8' },
  { id: 'core_dont_know', text: '我唔知', category: CAT_CORE, iconKey: 'help_outline', cardColor: '#F8FAFC', borderColor: '#475569' },
  { id: 'core_emergency', text: '緊急', category: CAT_CORE, iconKey: 'emergency', cardColor: '#FEF2F2', borderColor: '#B91C1C' },
];

export const PHYSICAL_PHRASES: BoardPhrase[] = [
  { id: 'phys_wc', text: '去廁所', category: CAT_PHYSICAL, iconKey: 'wc', borderColor: '#1D4ED8' },
  { id: 'phys_pee', text: '去小便', category: CAT_PHYSICAL, iconKey: 'water_drop', borderColor: '#0284C7' },
  { id: 'phys_poo', text: '去大便', category: CAT_PHYSICAL, iconKey: 'cleaning_services', borderColor: '#475569' },
  { id: 'phys_pan', text: '便盆', category: CAT_PHYSICAL, iconKey: 'bed', borderColor: '#475569' },
  { id: 'phys_water', text: '飲水', category: CAT_PHYSICAL, iconKey: 'local_drink', borderColor: '#0284C7' },
  { id: 'phys_food', text: '肚餓／食嘢', category: CAT_PHYSICAL, iconKey: 'restaurant', borderColor: '#EA580C' },
  { id: 'phys_hot', text: '好熱', category: CAT_PHYSICAL, iconKey: 'wb_sunny', borderColor: '#DC2626' },
  { id: 'phys_cold', text: '好凍', category: CAT_PHYSICAL, iconKey: 'ac_unit', borderColor: '#0284C7' },
  { id: 'phys_tired', text: '攰／想休息', category: CAT_PHYSICAL, iconKey: 'hotel', borderColor: '#475569' },
  { id: 'phys_sleep', text: '想瞓', category: CAT_PHYSICAL, iconKey: 'nights_stay', borderColor: '#334155' },
  { id: 'phys_situp', text: '扶我坐起', category: CAT_PHYSICAL, iconKey: 'sit_up', borderColor: '#1E293B' },
  { id: 'phys_liedown', text: '扶我瞓低', category: CAT_PHYSICAL, iconKey: 'hotel', borderColor: '#1E293B' },
  { id: 'phys_turn', text: '幫我轉身', category: CAT_PHYSICAL, iconKey: 'sync', borderColor: '#1E293B' },
  { id: 'phys_pillow', text: '調整枕頭', category: CAT_PHYSICAL, iconKey: 'weekend', borderColor: '#475569' },
  { id: 'phys_diaper', text: '換片', category: CAT_PHYSICAL, iconKey: 'sanitizer', borderColor: '#475569' },
  { id: 'phys_clean', text: '清潔', category: CAT_PHYSICAL, iconKey: 'shower', borderColor: '#0284C7' },
  { id: 'phys_bright', text: '太光', category: CAT_PHYSICAL, iconKey: 'brightness_high', borderColor: '#D97706' },
  { id: 'phys_noisy', text: '太嘈', category: CAT_PHYSICAL, iconKey: 'volume_up', borderColor: '#DC2626' },
];

export const MEDICAL_PHRASES: BoardPhrase[] = [
  { id: 'med_headache', text: '頭痛', category: CAT_MEDICAL, iconKey: 'psychology', borderColor: '#DC2626' },
  { id: 'med_backpain', text: '背脊痛', category: CAT_MEDICAL, iconKey: 'accessibility', borderColor: '#DC2626' },
  { id: 'med_stomach', text: '肚痛', category: CAT_MEDICAL, iconKey: 'sick', borderColor: '#DC2626' },
  { id: 'med_chest', text: '心口痛', category: CAT_MEDICAL, iconKey: 'sick', borderColor: '#B91C1C' },
  { id: 'med_limbs', text: '手腳痛', category: CAT_MEDICAL, iconKey: 'pan_tool', borderColor: '#DC2626' },
  { id: 'med_pain_mild', text: '少少痛', category: CAT_MEDICAL, iconKey: 'dissatisfied', borderColor: '#D97706' },
  { id: 'med_pain_mod', text: '好痛', category: CAT_MEDICAL, iconKey: 'very_dissatisfied', borderColor: '#EA580C' },
  { id: 'med_pain_max', text: '最痛', category: CAT_MEDICAL, iconKey: 'warning', borderColor: '#B91C1C' },
  { id: 'med_vomit', text: '想嘔', category: CAT_MEDICAL, iconKey: 'sick', borderColor: '#D97706' },
  { id: 'med_dizzy', text: '頭暈', category: CAT_MEDICAL, iconKey: 'rotate_right', borderColor: '#D97706' },
  { id: 'med_breath', text: '唞唔到氣', category: CAT_MEDICAL, iconKey: 'air', borderColor: '#B91C1C' },
  { id: 'med_itch', text: '好痕', category: CAT_MEDICAL, iconKey: 'touch_app', borderColor: '#475569' },
  { id: 'med_numb', text: '麻痺', category: CAT_MEDICAL, iconKey: 'flash_on', borderColor: '#D97706' },
  { id: 'med_medicine', text: '食藥', category: CAT_MEDICAL, iconKey: 'medication', borderColor: '#1D4ED8' },
  { id: 'med_painkiller', text: '要止痛藥', category: CAT_MEDICAL, iconKey: 'medical_services', borderColor: '#1D4ED8' },
  { id: 'med_toomuch', text: '藥太多', category: CAT_MEDICAL, iconKey: 'block', borderColor: '#DC2626' },
  { id: 'med_suction', text: '抽痰', category: CAT_MEDICAL, iconKey: 'thermostat', borderColor: '#0284C7' },
  { id: 'med_oxygen', text: '氧氣', category: CAT_MEDICAL, iconKey: 'air', borderColor: '#0284C7' },
  { id: 'med_ventilator', text: '呼吸機', category: CAT_MEDICAL, iconKey: 'speed', borderColor: '#0284C7' },
];

export const CLARIFY_PHRASES: BoardPhrase[] = [
  { id: 'clar_dont_understand', text: '我唔明白', category: CAT_CLARIFY, iconKey: 'help_outline', borderColor: '#475569' },
  { id: 'clar_repeat', text: '再講一次', category: CAT_CLARIFY, iconKey: 'replay', borderColor: '#1E293B' },
  { id: 'clar_slow', text: '講慢啲', category: CAT_CLARIFY, iconKey: 'hourglass_empty', borderColor: '#1E293B' },
  { id: 'clar_toofast', text: '太快', category: CAT_CLARIFY, iconKey: 'fast_forward', borderColor: '#D97706' },
  { id: 'clar_rest', text: '我需要休息', category: CAT_CLARIFY, iconKey: 'bedtime', borderColor: '#334155' },
  { id: 'clar_privacy', text: '私人時間', category: CAT_CLARIFY, iconKey: 'visibility_off', borderColor: '#475569' },
  { id: 'clar_nurse', text: '叫姑娘／叫護士', category: CAT_CLARIFY, iconKey: 'support_agent', borderColor: '#1D4ED8' },
  { id: 'clar_family', text: '叫家人', category: CAT_CLARIFY, iconKey: 'family_restroom', borderColor: '#15803D' },
  { id: 'clar_tellme', text: '講俾我聽先', category: CAT_CLARIFY, iconKey: 'record_voice', borderColor: '#1E293B' },
  { id: 'clar_wait', text: '等等', category: CAT_CLARIFY, iconKey: 'pause', borderColor: '#D97706' },
  { id: 'clar_later', text: '遲啲先', category: CAT_CLARIFY, iconKey: 'schedule', borderColor: '#475569' },
];

export const FEELINGS_PHRASES: BoardPhrase[] = [
  { id: 'feel_ok', text: 'OK／幾好', category: CAT_FEELINGS, iconKey: 'thumb_up', borderColor: '#15803D' },
  { id: 'feel_sad', text: '傷心', category: CAT_FEELINGS, iconKey: 'dissatisfied', borderColor: '#475569' },
  { id: 'feel_afraid', text: '驚', category: CAT_FEELINGS, iconKey: 'warning_amber', borderColor: '#D97706' },
  { id: 'feel_annoyed', text: '煩躁', category: CAT_FEELINGS, iconKey: 'mood_bad', borderColor: '#EA580C' },
  { id: 'feel_angry', text: '嬲', category: CAT_FEELINGS, iconKey: 'mood_bad', borderColor: '#DC2626' },
  { id: 'feel_calm', text: '平靜', category: CAT_FEELINGS, iconKey: 'self_improvement', borderColor: '#0284C7' },
  { id: 'feel_lonely', text: '孤單', category: CAT_FEELINGS, iconKey: 'person', borderColor: '#475569' },
  { id: 'feel_please', text: '唔該', category: CAT_FEELINGS, iconKey: 'thumb_up', borderColor: '#15803D' },
  { id: 'feel_thanks', text: '多謝', category: CAT_FEELINGS, iconKey: 'volunteer_activism', borderColor: '#15803D' },
  { id: 'feel_sorry', text: '對唔住', category: CAT_FEELINGS, iconKey: 'very_dissatisfied', borderColor: '#475569' },
  { id: 'feel_excuse', text: '唔好意思', category: CAT_FEELINGS, iconKey: 'handshake', borderColor: '#1E293B' },
  { id: 'feel_hello', text: '你好', category: CAT_FEELINGS, iconKey: 'waving_hand', borderColor: '#0284C7' },
  { id: 'feel_bye', text: '再見', category: CAT_FEELINGS, iconKey: 'close', borderColor: '#334155' },
  { id: 'feel_love', text: '我愛你', category: CAT_FEELINGS, iconKey: 'favorite', borderColor: '#E11D48' },
  { id: 'feel_like', text: '我鍾意你', category: CAT_FEELINGS, iconKey: 'favorite_border', borderColor: '#E11D48' },
  { id: 'feel_notneed', text: '唔使喇', category: CAT_FEELINGS, iconKey: 'thumb_down', borderColor: '#DC2626' },
  { id: 'feel_dontwant', text: '我唔想要', category: CAT_FEELINGS, iconKey: 'cancel', borderColor: '#DC2626' },
  { id: 'feel_gentle', text: '輕手啲', category: CAT_FEELINGS, iconKey: 'front_hand', borderColor: '#0284C7' },
];

export const EMERGENCY_PHRASES: BoardPhrase[] = [
  { id: 'emg_helpnow', text: '即刻幫我', category: CAT_EMERGENCY, iconKey: 'notification_important', cardColor: '#FEF2F2', borderColor: '#B91C1C' },
  { id: 'emg_999', text: '叫救護車／打999', category: CAT_EMERGENCY, iconKey: 'local_hospital', cardColor: '#FEF2F2', borderColor: '#B91C1C' },
  { id: 'emg_breath', text: '我唞唔到氣', category: CAT_EMERGENCY, iconKey: 'air', cardColor: '#FEF2F2', borderColor: '#B91C1C' },
  { id: 'emg_choke', text: '我哽親', category: CAT_EMERGENCY, iconKey: 'warning', cardColor: '#FEF2F2', borderColor: '#B91C1C' },
  { id: 'emg_allergy', text: '我敏感', category: CAT_EMERGENCY, iconKey: 'coronavirus', cardColor: '#FEF2F2', borderColor: '#B91C1C' },
  { id: 'emg_pain', text: '我好痛', category: CAT_EMERGENCY, iconKey: 'priority_high', cardColor: '#FEF2F2', borderColor: '#B91C1C' },
  { id: 'emg_fire', text: '火警', category: CAT_EMERGENCY, iconKey: 'local_fire', cardColor: '#FEF2F2', borderColor: '#B91C1C' },
  { id: 'emg_danger', text: '危險', category: CAT_EMERGENCY, iconKey: 'dangerous', cardColor: '#FEF2F2', borderColor: '#B91C1C' },
];

export function getAllDefaultPhrases(): BoardPhrase[] {
  return [
    ...CORE_STARTER_PHRASES,
    ...PHYSICAL_PHRASES,
    ...MEDICAL_PHRASES,
    ...CLARIFY_PHRASES,
    ...FEELINGS_PHRASES,
    ...EMERGENCY_PHRASES,
  ];
}
