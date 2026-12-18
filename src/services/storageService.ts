import { createPatsyProfile } from '../data/profiles';
import { DEFAULT_FAVORITE_IDS } from '../data/simpleBoardData';
import type { AppSettings, BoardPhrase, ConversationEntry, UserProfile } from '../types/aac';
import { DEFAULT_WEBHOOK_URL } from './sheetsService';

const KEYS = {
  PROFILE: 'aac_user_profile_v1',
  SETTINGS: 'aac_settings_v1',
  CONVERSATIONS: 'aac_conversations_v1',
  FAVORITES: 'aac_board_favorites_v1',
  CUSTOM_PHRASES: 'aac_board_custom_phrases_v1',
  DEVICE_ID: 'aac_device_identity_v1',
};

export function getOrCreateDeviceIdentity(): string {
  const existing = localStorage.getItem(KEYS.DEVICE_ID);
  if (existing) return existing;

  const ua = navigator.userAgent;
  let browser = 'Browser';
  if (/Edg/i.test(ua)) browser = 'Edge';
  else if (/Chrome/i.test(ua)) browser = 'Chrome';
  else if (/Safari/i.test(ua)) browser = 'Safari';
  else if (/Firefox/i.test(ua)) browser = 'Firefox';

  const platform = /iPad|iPhone/i.test(ua)
    ? 'iOS'
    : /Android/i.test(ua)
      ? 'Android'
      : /Mac/i.test(ua)
        ? 'Mac'
        : /Win/i.test(ua)
          ? 'Windows'
          : 'Web';

  const rand = Math.random().toString(36).substring(2, 8);
  const id = `${platform} ${browser} (${rand})`;
  localStorage.setItem(KEYS.DEVICE_ID, id);
  return id;
}

export function loadSavedProfile(): UserProfile {
  try {
    const raw = localStorage.getItem(KEYS.PROFILE);
    if (!raw) return createPatsyProfile();
    return { ...createPatsyProfile(), ...(JSON.parse(raw) as Partial<UserProfile>) };
  } catch {
    return createPatsyProfile();
  }
}

export function saveProfile(profile: UserProfile) {
  localStorage.setItem(KEYS.PROFILE, JSON.stringify(profile));
}

export function loadSettings(): AppSettings {
  const envKey = (import.meta.env.VITE_GEMINI_API_KEY as string | undefined) ?? '';
  const defaults: AppSettings = {
    backendType: 'GEMINI_DIRECT',
    geminiApiKey: envKey,
    geminiModel: 'gemini-2.5-flash',
    customRemoteUrl: 'https://crsscatlab.ddns.net:6022/v1/responses',
    sheetsWebhookUrl: DEFAULT_WEBHOOK_URL,
    sheetsSyncEnabled: false,
    ttsRate: 0.95,
    ttsVoiceName: '',
    baseFontSize: 16,
    boardScale: 1.0,
  };

  try {
    const raw = localStorage.getItem(KEYS.SETTINGS);
    if (!raw) return defaults;
    const parsed = JSON.parse(raw) as Partial<AppSettings>;
    return {
      ...defaults,
      ...parsed,
      geminiApiKey: parsed.geminiApiKey || envKey,
    };
  } catch {
    return defaults;
  }
}

export function saveSettings(settings: AppSettings) {
  localStorage.setItem(KEYS.SETTINGS, JSON.stringify(settings));
}

export function loadConversations(): ConversationEntry[] {
  try {
    const raw = localStorage.getItem(KEYS.CONVERSATIONS);
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? (parsed as ConversationEntry[]) : [];
  } catch {
    return [];
  }
}

export function saveConversations(entries: ConversationEntry[]) {
  localStorage.setItem(KEYS.CONVERSATIONS, JSON.stringify(entries.slice(0, 200)));
}

export function loadFavorites(): string[] {
  try {
    const raw = localStorage.getItem(KEYS.FAVORITES);
    if (!raw) return DEFAULT_FAVORITE_IDS;
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? (parsed as string[]) : DEFAULT_FAVORITE_IDS;
  } catch {
    return DEFAULT_FAVORITE_IDS;
  }
}

export function saveFavorites(ids: string[]) {
  localStorage.setItem(KEYS.FAVORITES, JSON.stringify(ids));
}

export function loadCustomPhrases(): BoardPhrase[] {
  try {
    const raw = localStorage.getItem(KEYS.CUSTOM_PHRASES);
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? (parsed as BoardPhrase[]) : [];
  } catch {
    return [];
  }
}

export function saveCustomPhrases(phrases: BoardPhrase[]) {
  localStorage.setItem(KEYS.CUSTOM_PHRASES, JSON.stringify(phrases));
}
