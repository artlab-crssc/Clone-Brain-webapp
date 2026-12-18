import type { UserProfile } from '../types/aac';

export function createPatsyProfile(): UserProfile {
  return {
    name: 'Patsy',
    age: '年長',
    gender: '女性',
    pronouns: '佢',
    nativeLanguage: '廣東話',
    otherLanguages: ['英文', '國語(基本）'],
    culturalAffiliations: '身旁朋友，gym朋友，外國朋友',

    styleDescription: '直率、有愛心、樂於助人',
    introExtroversion: 4,
    formalityCasualness: 4,
    directness: 2,
    optimism: 4,
    humorStyle: ['傻氣/玩鬧'],
    sarcasm: '間中',
    swearing: '好少',
    fillerWords: ['係'],

    avgSentenceLength: '短（4–7字）',
    catchphrases: ['早晨'],
    greetings: ['早晨', '談天氣'],
    goodbyes: ['拜拜', '下次見好'],
    yesPhrases: ['好呀', '都可以'],
    noPhrases: ['唔好'],
    thanksPhrases: ['唔該', '謝謝'],
    apologies: ['sorry'],
    dislikedPhrases: ['人死唔見你死'],

    lifeSummary:
      '爸爸過身後自主安排學業；成年後全心照顧母親、發展事業與伴侶生活；曾歷度日如年之確診歷程，一生以照顧母親為最大驕傲。',
    formativeInfluences: '母親',
    proudestMoment: '照顧母親',

    foodDrinkLikes: ['水果', '酒'],
    musicLikes: ['英文歌'],
    sportsLikes: ['做運動'],
    hobbiesLikes: ['看書'],
    placesLikes: ['去旅行'],
    generalDislikes: ['打架', '食煙', '說髒話'],
    lifeMotto: '忘記背後、努力面前',

    relationshipsSummary: {
      媽媽: '叫「媽媽。你今天好嗎？」，孝順親近關懷',
      Honey: '叫伴侶「Honey」，日常稱呼「早」，語氣親密放鬆',
      醫生: '叫「醫生」，語氣認真正式、清晰準確講出病況',
      工作夥伴: '保持客氣專業莊重',
    },

    morningRoutine: '梳洗、上班、check手機，晨早較易腰痛',
    eveningRoutine: '在家或做運動、飲酒放鬆',
    weekendRoutine: '週末休息、看書、追劇、做運動、約朋友',
    morningState: '腰痛',
    eveningState: '飲酒',

    painPhrases: ['冤痛'],
    fatiguePhrases: ['攰呀'],
    spasmsDescription: '隻腳抽筋、難受',
    uncomfortableArea: '腰，常痛',
    emotionalReactions:
      '開心時說「開心」；失落或煩躁時傾向「不說話」沉澱安靜；不需要人刻意安慰，自己有能力處理面對',
    careRequests: ['我不夠力，可以幫忙提起它嗎？', '可以幫忙取藥嗎？'],

    whenUnsure: '提示我打字輸入',

    sourceFileName: 'Patsy_20261030.json',
    loadedTimestamp: '',
  };
}

export function createAmosProfile(): UserProfile {
  return {
    ...createPatsyProfile(),
    name: 'Amos (阿明)',
    age: '28',
    gender: '男性',
    pronouns: '佢',
    styleDescription: '溫柔、詳細、友善',
    catchphrases: ['係咪咁先', '慢慢嚟啦', '唔緊要喎', '好得意啊'],
    painPhrases: ['痛痛地', '好痺', '要抖下'],
    greetings: ['早晨啊', '哈囉', '好耐無見'],
    yesPhrases: ['好啊，冇問題', 'OK啦，搞得掂', '我都覺'],
    noPhrases: ['唔好啦', '我唔係好想', '改日再算'],
    thanksPhrases: ['唔該晒你啊', '多謝先', '辛苦晒'],
    dislikedPhrases: [],
    lifeMotto: '隨遇而安，關懷身邊人',
    sourceFileName: '預設人物 (Amos)',
    loadedTimestamp: '',
  };
}

export function summarizeUserProfile(profile: UserProfile): string {
  const lines: string[] = [];

  const idList: string[] = [];
  if (profile.gender) idList.push(`性別：${profile.gender}`);
  if (profile.age) idList.push(`年齡：${profile.age}`);
  if (profile.pronouns) idList.push(`稱謂：${profile.pronouns}`);
  if (profile.nativeLanguage) idList.push(`母語：${profile.nativeLanguage}`);
  if (profile.otherLanguages.length > 0) {
    idList.push(`其他語言：${profile.otherLanguages.join('、')}`);
  }
  if (profile.culturalAffiliations) {
    idList.push(`生活圈子：${profile.culturalAffiliations}`);
  }
  lines.push(
    `【人物身份】姓名/暱稱：${profile.name}${idList.length ? `（${idList.join('，')}）` : ''}`,
  );

  if (profile.styleDescription) {
    const pTraits: string[] = [];
    if (profile.humorStyle.length > 0) {
      pTraits.push(`幽默風格：${profile.humorStyle.join('、')}`);
    }
    if (profile.sarcasm && profile.sarcasm !== '從不') {
      pTraits.push(`調侃習慣：${profile.sarcasm}`);
    }
    if (profile.swearing) {
      pTraits.push(`粗言習慣：${profile.swearing}`);
    }
    if (profile.fillerWords.length > 0) {
      pTraits.push(`口頭過渡詞：「${profile.fillerWords.join('、')}」`);
    }
    lines.push(
      `【性格風格】${profile.styleDescription}${pTraits.length ? `（${pTraits.join('；')}）` : ''}`,
    );
  }

  const commList: string[] = [];
  if (profile.greetings.length) commList.push(`打招呼：${profile.greetings.join('、')}`);
  if (profile.goodbyes.length) commList.push(`告別：${profile.goodbyes.join('、')}`);
  if (profile.yesPhrases.length) commList.push(`同意：${profile.yesPhrases.join('、')}`);
  if (profile.noPhrases.length) commList.push(`拒絕：${profile.noPhrases.join('、')}`);
  if (profile.thanksPhrases.length) commList.push(`道謝：${profile.thanksPhrases.join('、')}`);
  if (profile.apologies.length) commList.push(`道歉：${profile.apologies.join('、')}`);
  if (profile.catchphrases.length) commList.push(`口頭禪：${profile.catchphrases.join('、')}`);
  if (commList.length > 0) {
    lines.push(`【日常溝通慣用語】\n★ ${commList.join('；')}`);
  }

  if (profile.dislikedPhrases.length > 0) {
    lines.push(`★ 人物忌諱詞句（請勿使用）：${profile.dislikedPhrases.join('、')}`);
  }

  const lifeItems: string[] = [];
  if (profile.lifeMotto) lifeItems.push(`人生座右銘：「${profile.lifeMotto}」`);
  if (profile.lifeSummary) lifeItems.push(`經歷背景：${profile.lifeSummary}`);
  if (profile.formativeInfluences) lifeItems.push(`重要影響：${profile.formativeInfluences}`);
  if (profile.proudestMoment) lifeItems.push(`最引以為傲：${profile.proudestMoment}`);
  if (lifeItems.length > 0) {
    lines.push(`【人生價值與經歷】\n★ ${lifeItems.join('；')}`);
  }

  const likesItems: string[] = [];
  if (profile.foodDrinkLikes.length) likesItems.push(`飲食喜好：${profile.foodDrinkLikes.join('、')}`);
  if (profile.musicLikes.length) likesItems.push(`音樂喜好：${profile.musicLikes.join('、')}`);
  if (profile.sportsLikes.length) likesItems.push(`運動愛好：${profile.sportsLikes.join('、')}`);
  if (profile.hobbiesLikes.length) likesItems.push(`興趣休閒：${profile.hobbiesLikes.join('、')}`);
  if (profile.placesLikes.length) likesItems.push(`喜愛地點：${profile.placesLikes.join('、')}`);
  if (profile.generalDislikes.length) likesItems.push(`厭惡反感：${profile.generalDislikes.join('、')}`);
  if (likesItems.length > 0) {
    lines.push(`【個人喜惡】\n★ ${likesItems.join('；')}`);
  }

  const relEntries = Object.entries(profile.relationshipsSummary);
  if (relEntries.length > 0) {
    lines.push('【對象關係與稱呼習慣】');
    for (const [rel, desc] of relEntries) {
      lines.push(`  - 面對「${rel}」：${desc}`);
    }
  }

  const somaticList: string[] = [];
  if (profile.painPhrases.length) somaticList.push(`痛楚表達：${profile.painPhrases.join('、')}`);
  if (profile.fatiguePhrases.length) somaticList.push(`疲憊表達：${profile.fatiguePhrases.join('、')}`);
  if (profile.spasmsDescription) somaticList.push(`特定不適：${profile.spasmsDescription}`);
  if (profile.uncomfortableArea) somaticList.push(`常不適部位：${profile.uncomfortableArea}`);
  if (profile.careRequests.length) somaticList.push(`求助需要：${profile.careRequests.join('、')}`);
  if (profile.emotionalReactions) somaticList.push(`情緒應對：${profile.emotionalReactions}`);
  if (somaticList.length > 0) {
    lines.push(`【身體感知與感受表達】\n★ ${somaticList.join('；')}`);
  }

  return lines.join('\n').trim();
}

function asStringList(val: unknown, fallback: string[]): string[] {
  if (!Array.isArray(val)) return fallback;
  const cleaned = val
    .map((v) => (typeof v === 'string' ? v.trim() : ''))
    .filter((v) => v.length > 0);
  return cleaned.length > 0 ? cleaned : fallback;
}

function asString(val: unknown, fallback: string): string {
  return typeof val === 'string' && val.trim().length > 0 ? val.trim() : fallback;
}

/**
 * Parses either a 11-domain AAC persona JSON (like Patsy_20261030.json)
 * or a flat saved UserProfile JSON.
 */
export function parseUserProfileJson(jsonStr: string, fileName = '自訂人物.json'): UserProfile {
  const root = JSON.parse(jsonStr) as Record<string, unknown>;
  const def = createPatsyProfile();

  // Check if it's already in our flat saved format
  if (
    typeof root.name === 'string' &&
    typeof root.styleDescription === 'string' &&
    !root.domain_1_identity
  ) {
    return {
      ...def,
      ...(root as Partial<UserProfile>),
      sourceFileName: asString(root.sourceFileName, fileName),
      loadedTimestamp: new Date().toLocaleString('zh-HK', { hour12: false }),
    };
  }

  const ident = (root.domain_1_identity as Record<string, unknown> | undefined) ?? {};
  const pers = (root.domain_2_personality as Record<string, unknown> | undefined) ?? {};
  const comm = (root.domain_3_communication_style as Record<string, unknown> | undefined) ?? {};
  const sig =
    (comm.signature_phrases as Record<string, unknown> | undefined) ??
    (root.signature_phrases as Record<string, unknown> | undefined) ??
    {};
  const bio = (root.domain_4_biography as Record<string, unknown> | undefined) ?? {};
  const pref = (root.domain_5_preferences_values as Record<string, unknown> | undefined) ?? {};
  const likesDislikes = (pref.likes_dislikes as Record<string, unknown> | undefined) ?? {};
  const vals = (pref.values_opinions as Record<string, unknown> | undefined) ?? {};
  const social = (root.domain_6_social_map as Record<string, unknown> | undefined) ?? {};
  const routines = (root.domain_7_routines_environments as Record<string, unknown> | undefined) ?? {};
  const timeVar = (routines.time_of_day_variations as Record<string, unknown> | undefined) ?? {};
  const emo = (root.domain_8_emotional_somatic_vocab as Record<string, unknown> | undefined) ?? {};
  const somatic = (emo.somatic_states as Record<string, unknown> | undefined) ?? {};
  const specific = (somatic.specific as Record<string, unknown> | undefined) ?? {};
  const emoStates = (emo.emotional_states as Record<string, unknown> | undefined) ?? {};
  const careObj = (emo.care_requests as Record<string, unknown> | undefined) ?? {};
  const bound = (root.domain_11_consent_boundaries as Record<string, unknown> | undefined) ?? {};

  const getLove = (cat: string, fallback: string[]) => {
    const catObj = likesDislikes[cat] as Record<string, unknown> | undefined;
    return asStringList(catObj?.love, fallback);
  };

  // Life periods summary
  let lifeSummary = def.lifeSummary;
  if (Array.isArray(bio.life_periods)) {
    const parts = (bio.life_periods as Array<Record<string, unknown>>)
      .map((p) => (typeof p?.summary === 'string' ? p.summary.trim() : ''))
      .filter(Boolean);
    if (parts.length > 0) lifeSummary = parts.join('；');
  }

  // Relationships
  const relMap: Record<string, string> = {};
  const relArr = (social.relationships ?? root.relationships) as Array<Record<string, unknown>> | undefined;
  if (Array.isArray(relArr)) {
    for (const r of relArr) {
      const id = asString(r?.id, '') || asString(r?.role, '');
      if (!id) continue;
      const rName = asString(r?.name, id);
      const nickname = asString(r?.nickname, rName);
      const formality = asString(r?.formality, '親切');
      const greeting = asString(r?.greeting, '');
      const gText = greeting ? `，稱呼/打招呼：「${greeting}」` : '';
      relMap[id] = `叫${rName}做「${nickname}」${gText}，語氣${formality}`;
    }
  }
  const formalPeople = asStringList(social.people_requiring_formality, []);
  for (const person of formalPeople) {
    if (!relMap[person]) {
      relMap[person] = `面向${person}需保持莊重正式`;
    }
  }

  // Emotional reactions
  const happySay = (emoStates.happy as Record<string, unknown> | undefined)?.likely_to_say as string | undefined;
  const sadSay = (emoStates.sad as Record<string, unknown> | undefined)?.likely_to_say as string | undefined;
  const frustSay = (emoStates.frustrated as Record<string, unknown> | undefined)?.likely_to_say as string | undefined;
  const comfortNote = somatic.comfort as string | undefined;
  const emoParts: string[] = [];
  if (happySay?.trim()) emoParts.push(`開心時講「${happySay.trim()}」`);
  if (sadSay?.trim()) emoParts.push(`傷心難過時傾向「${sadSay.trim()}」`);
  if (frustSay?.trim() && frustSay !== sadSay) emoParts.push(`煩躁時傾向「${frustSay.trim()}」`);
  if (comfortNote?.trim()) emoParts.push(`慰藉態度：${comfortNote.trim()}`);

  const careList: string[] = [];
  if (typeof careObj.general === 'string' && careObj.general.trim()) careList.push(careObj.general.trim());
  if (typeof careObj.specific === 'string' && careObj.specific.trim()) careList.push(careObj.specific.trim());

  const influences = (bio.formative_influences as Record<string, unknown> | undefined) ?? {};

  return {
    name: asString(ident.preferred_name, '') || asString(ident.full_name, '') || asString(root.preferred_name, '') || asString(root.name, def.name),
    age: asString(ident.age, '') || asString(root.age, def.age),
    gender: asString(ident.gender, def.gender),
    pronouns: asString(ident.pronouns, def.pronouns),
    nativeLanguage: asString(ident.native_language, def.nativeLanguage),
    otherLanguages: asStringList(ident.other_languages, def.otherLanguages),
    culturalAffiliations: asString(ident.cultural_affiliations, def.culturalAffiliations),

    styleDescription:
      asString(pers.three_word_style_description, '') ||
      asString(pers.style, '') ||
      asString(root.style_description, '') ||
      asString(root.style, def.styleDescription),
    introExtroversion: Number(pers.introversion_extroversion ?? def.introExtroversion),
    formalityCasualness: Number(pers.formality_casualness ?? def.formalityCasualness),
    directness: Number(pers.directness ?? def.directness),
    optimism: Number(pers.optimism ?? def.optimism),
    humorStyle: asStringList(pers.humour_style ?? pers.humor_style, def.humorStyle),
    sarcasm: asString(pers.uses_sarcasm, def.sarcasm),
    swearing: asString(pers.swearing, def.swearing),
    fillerWords: asStringList(pers.filler_words, def.fillerWords),

    avgSentenceLength: asString(comm.average_sentence_length, def.avgSentenceLength),
    catchphrases: asStringList(sig.catchphrases ?? sig.catchphrase, def.catchphrases),
    greetings: asStringList(sig.greetings ?? sig.greeting, def.greetings),
    goodbyes: asStringList(sig.goodbyes ?? sig.goodbye, def.goodbyes),
    yesPhrases: asStringList(sig.yes ?? sig.yes_phrases, def.yesPhrases),
    noPhrases: asStringList(sig.no ?? sig.no_phrases, def.noPhrases),
    thanksPhrases: asStringList(sig.thanks ?? sig.thanks_phrases, def.thanksPhrases),
    apologies: asStringList(sig.apologies ?? sig.apology, def.apologies),
    dislikedPhrases: asStringList(comm.disliked_phrases ?? comm.disliked, def.dislikedPhrases),

    lifeSummary,
    formativeInfluences: asString(influences.people, def.formativeInfluences),
    proudestMoment: asString(influences.proudest_moment, def.proudestMoment),

    foodDrinkLikes: getLove('food_drink', def.foodDrinkLikes),
    musicLikes: getLove('music', def.musicLikes),
    sportsLikes: getLove('sports', def.sportsLikes),
    hobbiesLikes: getLove('hobbies', def.hobbiesLikes),
    placesLikes: getLove('places', def.placesLikes),
    generalDislikes: asStringList(
      (likesDislikes.general_dislike as Record<string, unknown> | undefined)?.dislike,
      def.generalDislikes,
    ),
    lifeMotto: asString(vals.life_motto, '') || asString(vals.strong_opinion, def.lifeMotto),

    relationshipsSummary: Object.keys(relMap).length > 0 ? relMap : def.relationshipsSummary,

    morningRoutine: def.morningRoutine,
    eveningRoutine: def.eveningRoutine,
    weekendRoutine: asString(routines.weekend_differences, def.weekendRoutine),
    morningState: asString((timeVar.morning as Record<string, unknown> | undefined)?.typical_state, def.morningState),
    eveningState: asString((timeVar.evening as Record<string, unknown> | undefined)?.typical_state, def.eveningState),

    painPhrases: asStringList(somatic.pain ?? somatic.pain_expression, def.painPhrases),
    fatiguePhrases: asStringList(somatic.fatigue, def.fatiguePhrases),
    spasmsDescription: asString(specific.spasms, '') || asString(specific.shortness_of_breath, def.spasmsDescription),
    uncomfortableArea: asString(specific.most_uncomfortable_area, def.uncomfortableArea),
    emotionalReactions: emoParts.length > 0 ? `${emoParts.join('；')}。` : def.emotionalReactions,
    careRequests: careList.length > 0 ? careList : def.careRequests,

    whenUnsure: asString(bound.when_ai_unsure, def.whenUnsure),

    sourceFileName: fileName,
    loadedTimestamp: new Date().toLocaleString('zh-HK', { hour12: false }),
  };
}
