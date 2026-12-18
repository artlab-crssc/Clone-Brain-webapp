import { summarizeUserProfile } from '../data/profiles';
import {
  CANDIDATE_STANCES,
  KNOWN_ROLES,
  type CandidateReply,
  type ConversationEntry,
  type LlmBackendType,
  type TimeContext,
  type UserProfile,
} from '../types/aac';
import { toTraditional } from '../utils/chineseConverter';

export interface GenerationResult {
  reasoning: string;
  candidates: CandidateReply[];
  elapsedSeconds: number;
  speaker: string;
  question: string;
  isFollowup: boolean;
  isSuccess: boolean;
  needsApiKey?: boolean;
  errorMessage?: string;
}

export function getCurrentTimeContext(): TimeContext {
  const now = new Date();
  const hour = now.getHours();
  const timeOfDayLabel =
    hour < 10
      ? 'morning'
      : hour < 12
        ? 'late_morning'
        : hour < 14
          ? 'afternoon'
          : hour < 18
            ? 'evening'
            : 'night';

  const month = now.getMonth() + 1;
  const season =
    month >= 3 && month <= 5
      ? 'spring'
      : month >= 6 && month <= 8
        ? 'summer'
        : month >= 9 && month <= 11
          ? 'autumn'
          : 'winter';

  const currentTime = now.toTimeString().slice(0, 5);
  const days = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六'];
  const dayOfWeek = days[now.getDay()] ?? '星期一';

  return { currentTime, dayOfWeek, timeOfDayLabel, season };
}

export function parseInput(raw: string): { speaker: string; question: string } {
  const trimmed = raw.trim();
  const rolesRegex = KNOWN_ROLES.join('|');

  const p1 = new RegExp(`^我係你(?:嘅)?\\s*(${rolesRegex})\\s*[，,]\\s*(.*)`, 'i');
  const m1 = trimmed.match(p1);
  if (m1) {
    return { speaker: m1[1] ?? '', question: (m1[2] ?? '').trim() };
  }

  const p2 = new RegExp(`^我係\\s*(${rolesRegex})\\s*[，,]\\s*(.*)`, 'i');
  const m2 = trimmed.match(p2);
  if (m2) {
    return { speaker: m2[1] ?? '', question: (m2[2] ?? '').trim() };
  }

  const colonIdx = trimmed.indexOf('：') !== -1 ? trimmed.indexOf('：') : trimmed.indexOf(':');
  if (colonIdx !== -1) {
    const prefix = trimmed.slice(0, colonIdx).trim();
    const rest = trimmed.slice(colonIdx + 1).trim();
    if ((KNOWN_ROLES as readonly string[]).includes(prefix)) {
      return { speaker: prefix, question: rest };
    }
  }

  return { speaker: '', question: trimmed };
}

async function callGeminiDirect(
  apiKey: string,
  model: string,
  prompt: string,
  systemInstruction: string,
): Promise<string> {
  const cleanModel = (model || 'gemini-2.5-flash').trim();
  const url = `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(cleanModel)}:generateContent?key=${encodeURIComponent(apiKey.trim())}`;

  const body = {
    contents: [{ role: 'user', parts: [{ text: prompt }] }],
    systemInstruction: { parts: [{ text: systemInstruction }] },
    generationConfig: {
      temperature: 0.6,
      maxOutputTokens: 1024,
    },
  };

  const res = await fetch(url, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  });

  const data = (await res.json()) as {
    candidates?: Array<{ content?: { parts?: Array<{ text?: string }> } }>;
    error?: { message?: string; status?: string };
  };

  if (!res.ok) {
    throw new Error(data.error?.message || `Gemini HTTP ${res.status}`);
  }

  const text = data.candidates?.[0]?.content?.parts?.[0]?.text ?? '';
  return text;
}

export async function testGeminiConnection(
  apiKey: string,
  model: string,
): Promise<{ success: boolean; message: string }> {
  const key = apiKey.trim();
  if (!key) {
    return { success: false, message: '請先輸入您的 Gemini API Key' };
  }
  try {
    const reply = await callGeminiDirect(
      key,
      model,
      '請只回覆四個字：「連線成功」',
      '你是一個使用香港繁體中文的測試助手。',
    );
    if (reply.trim()) {
      return { success: true, message: `🎉 Gemini (${model}) 連線成功！回應：${toTraditional(reply.trim())}` };
    }
    return { success: false, message: 'Gemini 回應為空，請檢查模型名稱或 API Key 權限。' };
  } catch (err) {
    return {
      success: false,
      message: `連線失敗：${err instanceof Error ? err.message : String(err)}`,
    };
  }
}

function extractTextFromRemoteResponse(rawJson: string): string {
  if (!rawJson.trim()) return '';
  try {
    const root = JSON.parse(rawJson) as Record<string, unknown>;
    if (Array.isArray(root.output)) {
      for (const item of root.output as Array<Record<string, unknown>>) {
        if (Array.isArray(item?.content)) {
          for (const c of item.content as Array<Record<string, unknown>>) {
            if (typeof c?.text === 'string' && c.text.trim()) return c.text;
          }
        }
        const reasoning = (item?.reasoning ?? item?.thought) as string | undefined;
        if (typeof reasoning === 'string' && reasoning.trim()) return reasoning;
      }
    }
    if (typeof root.output_text === 'string' && root.output_text.trim()) {
      return root.output_text;
    }
    if (Array.isArray(root.choices) && root.choices.length > 0) {
      const msg = (root.choices[0] as Record<string, unknown>)?.message as Record<string, unknown> | undefined;
      if (typeof msg?.content === 'string' && msg.content.trim()) return msg.content;
      if (typeof msg?.reasoning_content === 'string' && msg.reasoning_content.trim()) {
        return msg.reasoning_content;
      }
    }
    for (const key of ['response', 'reasoning', 'thought', 'thinking', 'text', 'result', 'answer', 'content']) {
      const val = root[key];
      if (typeof val === 'string' && val.trim()) return val;
    }
  } catch {
    if (!rawJson.trim().startsWith('{')) return rawJson;
  }
  return '';
}

async function callSingleRemote(
  apiUrl: string,
  prompt: string,
  systemPrompt: string,
): Promise<string> {
  const fullInput = systemPrompt ? `${systemPrompt}\n\n${prompt}` : prompt;
  const payload = {
    input: fullInput,
    chat_template_kwargs: {
      reasoning_effort: 'none',
      enable_thinking: false,
    },
  };

  const res = await fetch(apiUrl, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  });

  if (!res.ok) {
    throw new Error(`遠程伺服器 HTTP ${res.status}`);
  }
  const raw = await res.text();
  return extractTextFromRemoteResponse(raw);
}

function parseFiveReplies(replyText: string): string[] {
  if (!replyText.trim()) {
    return Array(5).fill('⚠️ API 無回應，請稍後重試');
  }

  const lineRegex = /Line\s*(\d+)\s*[:：]\s*(.+)/gi;
  const matched: Array<{ num: number; text: string }> = [];
  let match: RegExpExecArray | null;
  while ((match = lineRegex.exec(replyText)) !== null) {
    const num = Number.parseInt(match[1] ?? '1', 10) || 1;
    let text = (match[2] ?? '').trim().replace(/^["']|["']$/g, '');
    text = text.replace(/^[*\-\s]+/, '').replace(/^\[.*?\]\s*/, '');
    if (text.length >= 2) {
      matched.push({ num, text });
    }
  }

  if (matched.length > 0) {
    matched.sort((a, b) => a.num - b.num);
    const deduped = Array.from(new Set(matched.map((m) => m.text)));
    if (deduped.length >= 5) return deduped.slice(0, 5);
    return deduped;
  }

  const fallbackLines: string[] = [];
  for (const rawLine of replyText.split('\n')) {
    let l = rawLine.trim();
    l = l.replace(/^[*\-\s]+/, '');
    l = l.replace(/^\d+[.、)\]]\s*/, '');
    l = l.replace(/^\[.*?\]\s*/, '').replace(/^["']|["']$/g, '');
    if (
      l.length >= 2 &&
      !l.startsWith('Line') &&
      !l.startsWith('以下') &&
      !l.startsWith('回覆') &&
      !fallbackLines.includes(l)
    ) {
      fallbackLines.push(l);
    }
  }

  if (fallbackLines.length > 0) {
    return fallbackLines.slice(0, 5);
  }

  return Array(5).fill('⚠️ API 回應格式異常，請重試');
}

function generateOfflineCandidates(
  profile: UserProfile,
  speaker: string,
  question: string,
): { reasoning: string; replyRaw: string } {
  const relTone =
    profile.relationshipsSummary[speaker] ??
    (['媽媽', '阿媽', '媽咪'].includes(speaker)
      ? '親切關懷，孝順體諒'
      : ['Honey', '老公', '老婆', '伴侶'].includes(speaker)
        ? '自然甜蜜，親密信任'
        : speaker === '照顧者'
          ? '清楚明確講出感受同需求，客氣尊重'
          : ['醫生', '治療師', '護士'].includes(speaker)
            ? '認真配合，清晰講出病況同身體感覺'
            : '友善客氣，禮貌回應');

  const painWord = profile.painPhrases[0] ?? '痛';
  const fatigueWord = profile.fatiguePhrases[0] ?? '攰';

  const reasoning = [
    `1. 對話對象「${speaker}」，態度：${relTone}。`,
    `2. 人物「${profile.name}」性格風格（${profile.styleDescription}），回覆保持真實自然且富有生活溫度嘅廣東話日常口語。`,
    `3. 針對「${question}」提供從積極贊同到坦率拒絕之五級自然人情味回應。`,
  ].join('\n');

  const has = (kw: string) => question.includes(kw);

  const r1 = has('辣')
    ? '我好想加辣啊，越辣越好味！'
    : has('食') || has('飯')
      ? '我都好肚餓啦，即刻一齊去食啦！'
      : has('行') || has('去')
        ? '我都好想去啊，等我準備一下即刻出發！'
        : has('好唔好') || has('得唔得')
          ? '我非常同意啊，咁樣安排最好不過！'
          : has('痛') || has('舒服')
            ? '我感覺舒服咗好多啦，多謝你關心！'
            : has('攰') || has('休息')
              ? '我都想好好休息下，等陣即刻去瞓！'
              : '我非常贊成啊，即刻聽你話搞掂佢！';

  const r2 = has('辣')
    ? '我加少少微辣就得啦，唔該晒你。'
    : has('食') || has('飯')
      ? '好啊，我都想食啲嘢，你話事啦。'
      : has('行') || has('去')
        ? '好啊，慢慢行過去，冇問題。'
        : has('好唔好') || has('得唔得')
          ? '我覺幾好啊，可以試下咁做。'
          : has('痛') || has('舒服')
            ? '我都覺好咗啲，慢慢調養就得。'
            : has('攰') || has('休息')
              ? '好啊，等我坐低休息一陣先。'
              : '我可以啊，冇問題，依個主意幾好。';

  const r3 = has('辣')
    ? '我普通口味就得，唔使特別加咁多。'
    : has('食') || has('飯')
      ? '我而家都可以食，或者遲多半個鐘都得。'
      : has('行') || has('去')
        ? '我而家情況都OK，睇你方便點安排。'
        : has('好唔好') || has('得唔得')
          ? '我睇你點諗啦，我兩邊都冇所謂。'
          : has('痛') || has('舒服')
            ? `我情況普通啦，唔算好${painWord}又未完全好晒。`
            : has('攰') || has('休息')
              ? '我而家仲頂得住，睇你安排點先。'
              : '我睇你點諗啦，我兩邊都冇所謂。';

  const r4 = has('辣')
    ? '我今日胃唔係好舒服，最好唔好加辣啦。'
    : has('食') || has('飯')
      ? '我而家仲未係好肚餓，可能等一陣先。'
      : has('行') || has('去')
        ? '我今日有少少攰，怕行得太耐會辛苦。'
        : has('痛') || has('舒服')
          ? `我有少少${painWord}，想坐低休息下先。`
          : has('攰') || has('休息')
            ? `我今日真係好${fatigueWord}，想抖一抖先。`
            : '我有少少擔心喎，唔知會唔會太麻煩呢。';

  const r5 = has('辣')
    ? '我真係完全食唔到辣，千祈唔好落啊！'
    : has('食') || has('飯')
      ? '我真係好唔舒服食唔落，想休息下先。'
      : has('行') || has('去')
        ? '我今日真係去唔到啦，改日先再講啦。'
        : has('痛') || has('舒服')
          ? '我真係好唔舒服好難受，想靜一靜先。'
          : has('攰') || has('休息')
            ? `我真係太${fatigueWord}完全冇力，今日真係頂唔順。`
            : '我堅決反對咁做，真係唔合適我。';

  return {
    reasoning,
    replyRaw: `Line 1: ${r1}\nLine 2: ${r2}\nLine 3: ${r3}\nLine 4: ${r4}\nLine 5: ${r5}`,
  };
}

export async function generateCandidates(params: {
  profile: UserProfile;
  rawInput: string;
  isFollowup: boolean;
  lastSpeaker?: string;
  history: ConversationEntry[];
  backendType: LlmBackendType;
  geminiApiKey: string;
  geminiModel: string;
  customRemoteUrl: string;
}): Promise<GenerationResult> {
  const startTime = performance.now();
  const {
    profile,
    rawInput,
    isFollowup,
    lastSpeaker,
    history,
    backendType,
    geminiApiKey,
    geminiModel,
    customRemoteUrl,
  } = params;

  const { speaker: parsedRel, question: parsedQuestion } = parseInput(rawInput);
  const speaker =
    isFollowup && lastSpeaker
      ? lastSpeaker
      : parsedRel || '陌生人';
  const question = parsedQuestion || rawInput.trim();

  const timeContext = getCurrentTimeContext();
  const profileStr = summarizeUserProfile(profile);

  const recentHistory = history.slice(-3);
  const historyBlock =
    recentHistory.length > 0
      ? `對話歷史（最近3輪）：\n${recentHistory
          .map((item, idx) => `${idx + 1}. [${item.speaker}] 問：「${item.question}」\n   你答：「${item.chosenReply}」`)
          .join('\n')}\n`
      : '（對話開始，未有歷史）\n';

  const speakerRelNote = profile.relationshipsSummary[speaker];
  const speakerContextLine = speakerRelNote
    ? `【對方身份】「${speaker}」（人物檔案備註：${speakerRelNote}）`
    : `【對方身份】「${speaker}」`;

  const tabooInstruction =
    profile.dislikedPhrases.length > 0
      ? `- 避開忌諱詞（如：${profile.dislikedPhrases.join('、')}）。`
      : '';

  const analysisPrompt = `你係以下人物嘅數碼分身。請分析應該點樣回應對方。

==================== 人物檔案 ====================
${profileStr}
================================================

【時空】而家係 ${timeContext.timeOfDayLabel}（${timeContext.dayOfWeek}，${timeContext.season}季）。
${speakerContextLine}
【對話歷史】
${historyBlock}
【問題】「${speaker}」問：「${question}」

請用【香港正體繁體字】及【地道廣東話口語】分析（2-3 句）：
【極重要規範】：必須 100% 使用正體中文／香港繁體字，嚴禁簡體字，嚴禁普通話句式！
1. 「${speaker}」同你嘅關係，應該用咩語氣？
2. 你嘅性格（${profile.styleDescription}）、口頭禪點樣影響你嘅反應？
3. 你應該從咩角度回應？`;

  const replyPrompt = `你係以下人物嘅數碼分身。

==================== 人物檔案 ====================
${profileStr}
================================================

【時空】而家係 ${timeContext.timeOfDayLabel}。
${speakerContextLine}
【對話歷史】
${historyBlock}
【問題】「${speaker}」問：「${question}」

請生成五個【香港地道廣東話口語】直接陳述句，分別對應：
1. 非常正面（積極接受）
2. 正面（同意支持）
3. 中性（客觀陳述）
4. 負面（表達顧慮）
5. 非常負面（強烈反對）

每個回覆必須：
- 用「我」開頭
- 直接陳述，唔可以係問題
- 符合人物性格（${profile.styleDescription}）
- 針對「${speaker}」調整用詞
- 【文字規範】：必須 100% 使用正體中文／香港繁體字（Traditional Chinese HK）！絕對嚴禁出現任何簡體字（如禁止出現「没、态、体、划、担、强、进、这、样、们」等簡化字）！
- 【語法規範】：必須使用香港地道廣東話口語（如「好地地」、「冇咩事」、「幾好」、「搞唔掂」、「好冤痛」、「唔使客氣」），絕對禁止使用普通話句式（如「没有特别的不适感」、「状态不错」、「对接下来的计划」等）！
${tabooInstruction}

只輸出以下格式（5行，不要其他文字）：
Line 1: 第一個回覆
Line 2: 第二個回覆
Line 3: 第三個回覆
Line 4: 第四個回覆
Line 5: 第五個回覆`;

  const sysInstruction = `你係 ${profile.name} 嘅數碼分身。你必須 100% 使用香港正體繁體字（嚴禁簡體字）及香港地道廣東話口語（嚴禁普通話句式），按照人物檔案中的性格風格（${profile.styleDescription}）、人際關係與習慣表達發言，語氣自然流暢、像真人說話一樣富有人情味與溫度。`;

  let reasoning = '';
  let replyRaw = '';
  let isSuccess = false;
  let needsApiKey = false;
  let errorMessage: string | undefined;

  if (backendType === 'GEMINI_DIRECT') {
    const key = geminiApiKey.trim();
    if (!key) {
      needsApiKey = true;
      const offline = generateOfflineCandidates(profile, speaker, question);
      reasoning = offline.reasoning;
      replyRaw = offline.replyRaw;
      isSuccess = true;
      errorMessage = '（未設定 Gemini API Key，暫以本機離線引擎生成；請於系統設定輸入 Key）';
    } else {
      try {
        const [ana, rep] = await Promise.all([
          callGeminiDirect(key, geminiModel, analysisPrompt, sysInstruction),
          callGeminiDirect(key, geminiModel, replyPrompt, sysInstruction),
        ]);
        reasoning = ana.trim();
        replyRaw = rep.trim();
        isSuccess = Boolean(replyRaw);
        if (!isSuccess) {
          errorMessage = 'Gemini 回應為空，已切換本機備援回覆';
        }
      } catch (err) {
        errorMessage = `Gemini API 錯誤（已切換本機備援）：${err instanceof Error ? err.message : String(err)}`;
      }
    }
  } else if (backendType === 'CUSTOM_REMOTE_API') {
    try {
      const [ana, rep] = await Promise.all([
        callSingleRemote(customRemoteUrl, analysisPrompt, sysInstruction),
        callSingleRemote(customRemoteUrl, replyPrompt, sysInstruction),
      ]);
      reasoning = ana.trim();
      replyRaw = rep.trim();
      isSuccess = Boolean(replyRaw);
      if (!isSuccess) {
        errorMessage = '遠程伺服器無回應，已切換本機備援';
      }
    } catch (err) {
      errorMessage = `遠程連線失敗（可能受瀏覽器 CORS 或 HTTPS 憑證限制，已切換本機備援）：${err instanceof Error ? err.message : String(err)}`;
    }
  } else {
    const offline = generateOfflineCandidates(profile, speaker, question);
    reasoning = offline.reasoning;
    replyRaw = offline.replyRaw;
    isSuccess = true;
  }

  if (!isSuccess || !replyRaw.trim()) {
    const offline = generateOfflineCandidates(profile, speaker, question);
    reasoning = reasoning || offline.reasoning;
    replyRaw = offline.replyRaw;
    isSuccess = true;
  }

  const elapsedRaw = (performance.now() - startTime) / 1000;
  const elapsedSeconds = elapsedRaw > 0.05 ? elapsedRaw : 0.25;

  const parsedReplies = parseFiveReplies(replyRaw);
  const candidates: CandidateReply[] = parsedReplies.map((text, idx) => ({
    index: idx,
    stanceLabel: CANDIDATE_STANCES[idx] ?? `選項 ${idx + 1}`,
    text: toTraditional(text),
    isError: text.startsWith('⚠️'),
  }));

  const cleanReasoning =
    reasoning && !reasoning.includes('無回應') && !reasoning.includes('思考過程為空')
      ? toTraditional(reasoning)
      : `【對象關係】向「${speaker}」發言，考量親疏程度與關係互動。\n【風格特質】展現「${profile.name}」之風格（${profile.styleDescription}）與人生閱歷。\n【立場權衡】分別就積極接受、正面支持、中性客觀、顧慮擔憂、委婉拒絕五種維度，給予真摯自然之廣東話口語回覆。`;

  return {
    reasoning: cleanReasoning,
    candidates,
    elapsedSeconds,
    speaker,
    question,
    isFollowup,
    isSuccess,
    needsApiKey,
    errorMessage,
  };
}
