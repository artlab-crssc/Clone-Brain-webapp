import { toTraditional } from '../utils/chineseConverter';

export interface TtsVoiceInfo {
  name: string;
  lang: string;
}

class TtsService {
  private listeners = new Set<(speakingText: string | null) => void>();
  private currentText: string | null = null;

  subscribe(listener: (speakingText: string | null) => void): () => void {
    this.listeners.add(listener);
    return () => {
      this.listeners.delete(listener);
    };
  }

  private notify(text: string | null) {
    this.currentText = text;
    this.listeners.forEach((fn) => fn(this.currentText));
  }

  isSupported(): boolean {
    return typeof window !== 'undefined' && 'speechSynthesis' in window;
  }

  getAvailableVoices(): TtsVoiceInfo[] {
    if (!this.isSupported()) return [];
    const voices = window.speechSynthesis.getVoices();
    const chineseVoices = voices.filter((v) =>
      /^(zh|yue|cmn)/i.test(v.lang) ||
      /Hong Kong|Cantonese|廣東話|粵語|Chinese/i.test(v.name),
    );
    const list = chineseVoices.length > 0 ? chineseVoices : voices;
    return list.map((v) => ({ name: v.name, lang: v.lang }));
  }

  speak(rawText: string, rate = 0.95, preferredVoiceName = ''): boolean {
    if (!this.isSupported()) return false;
    const text = toTraditional(rawText.trim());
    if (!text) return false;

    window.speechSynthesis.cancel();
    const utterance = new SpeechSynthesisUtterance(text);
    utterance.lang = 'zh-HK';
    utterance.rate = rate;
    utterance.pitch = 1.0;

    const voices = window.speechSynthesis.getVoices();
    let chosenVoice = preferredVoiceName
      ? voices.find((v) => v.name === preferredVoiceName)
      : undefined;

    if (!chosenVoice) {
      chosenVoice =
        voices.find((v) => v.lang === 'yue-Hant-HK' || v.lang === 'yue-HK') ??
        voices.find((v) => v.lang === 'zh-HK' || /Hong Kong|Cantonese|粵|廣東/i.test(v.name)) ??
        voices.find((v) => v.lang.startsWith('zh-TW')) ??
        voices.find((v) => v.lang.startsWith('zh'));
    }

    if (chosenVoice) {
      utterance.voice = chosenVoice;
      utterance.lang = chosenVoice.lang;
    }

    utterance.onstart = () => this.notify(text);
    utterance.onend = () => this.notify(null);
    utterance.onerror = () => this.notify(null);

    this.notify(text);
    window.speechSynthesis.speak(utterance);
    return true;
  }

  stop() {
    if (this.isSupported()) {
      window.speechSynthesis.cancel();
    }
    this.notify(null);
  }
}

export const ttsService = new TtsService();
