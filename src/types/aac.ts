export type AppModule = 'SELECTION' | 'BRAIN_CLONING' | 'SIMPLE_BOARD';

export type LlmBackendType = 'GEMINI_DIRECT' | 'CUSTOM_REMOTE_API' | 'OFFLINE_SYNTHESIZER';

export const KNOWN_ROLES = [
  '阿媽', '媽咪', '老婆', '丈夫', '仔', '女',
  '細妹', '哥哥', '姐姐', '照顧者', '醫生', '護士',
  '治療師', '老師', '朋友', '同事', '老闆', '陌生人',
] as const;

export const CANDIDATE_STANCES = [
  '非常正面（積極接受）',
  '正面（同意支持）',
  '中性（客觀陳述）',
  '負面（表達顧慮）',
  '非常負面（強烈反對）',
] as const;

export interface CandidateReply {
  index: number;
  stanceLabel: string;
  text: string;
  isError?: boolean;
}

export interface ConversationEntry {
  id: string;
  phoneIdentity: string;
  timestamp: string;
  speaker: string;
  question: string;
  chosenReply: string;
  allReplies: string[];
  isFollowup: boolean;
  thinking: string;
  genTime: number; // seconds
  isCustom: boolean;
  isSyncedToSheet: boolean;
  retryCount: number;
}

export interface TimeContext {
  currentTime: string;
  dayOfWeek: string;
  timeOfDayLabel: string;
  season: string;
}

export interface UserProfile {
  name: string;
  age: string;
  gender: string;
  pronouns: string;
  nativeLanguage: string;
  otherLanguages: string[];
  culturalAffiliations: string;

  // Domain 2: Personality
  styleDescription: string;
  introExtroversion: number;
  formalityCasualness: number;
  directness: number;
  optimism: number;
  humorStyle: string[];
  sarcasm: string;
  swearing: string;
  fillerWords: string[];

  // Domain 3: Communication Style
  avgSentenceLength: string;
  catchphrases: string[];
  greetings: string[];
  goodbyes: string[];
  yesPhrases: string[];
  noPhrases: string[];
  thanksPhrases: string[];
  apologies: string[];
  dislikedPhrases: string[];

  // Domain 4: Biography
  lifeSummary: string;
  formativeInfluences: string;
  proudestMoment: string;

  // Domain 5: Preferences & Values
  foodDrinkLikes: string[];
  musicLikes: string[];
  sportsLikes: string[];
  hobbiesLikes: string[];
  placesLikes: string[];
  generalDislikes: string[];
  lifeMotto: string;

  // Domain 6: Relationships
  relationshipsSummary: Record<string, string>;

  // Domain 7: Routines & Environment
  morningRoutine: string;
  eveningRoutine: string;
  weekendRoutine: string;
  morningState: string;
  eveningState: string;

  // Domain 8: Emotional & Somatic
  painPhrases: string[];
  fatiguePhrases: string[];
  spasmsDescription: string;
  uncomfortableArea: string;
  emotionalReactions: string;
  careRequests: string[];

  // Domain 11: Boundaries
  whenUnsure: string;

  // Metadata
  sourceFileName: string;
  loadedTimestamp: string;
}

export interface BoardPhrase {
  id: string;
  text: string;
  category: string;
  iconKey: string;
  speechText?: string;
  cardColor?: string;
  borderColor?: string;
  isCustom?: boolean;
}

export interface AppSettings {
  backendType: LlmBackendType;
  geminiApiKey: string;
  geminiModel: string;
  customRemoteUrl: string;
  sheetsWebhookUrl: string;
  sheetsSyncEnabled: boolean;
  ttsRate: number;
  ttsVoiceName: string;
  baseFontSize: number;
  boardScale: number;
}
