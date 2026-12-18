import { useEffect, useRef, useState } from 'react';
import { X } from 'lucide-react';
import { BrainCloningView } from './components/BrainCloningView';
import { ConversationLogPanel } from './components/ConversationLogPanel';
import { HomeView } from './components/HomeView';
import { AddPhraseModal } from './components/modals/AddPhraseModal';
import { DisclaimerModal } from './components/modals/DisclaimerModal';
import { ProfileModal } from './components/modals/ProfileModal';
import { SettingsModal } from './components/modals/SettingsModal';
import { SimpleBoardView } from './components/SimpleBoardView';
import { ThinkingProcessPanel } from './components/ThinkingProcessPanel';
import { CAT_CUSTOM } from './data/simpleBoardData';
import { generateCandidates, parseInput } from './services/llmService';
import { uploadEntryToSheet } from './services/sheetsService';
import {
  getOrCreateDeviceIdentity,
  loadConversations,
  loadCustomPhrases,
  loadFavorites,
  loadSavedProfile,
  loadSettings,
  saveConversations,
  saveCustomPhrases,
  saveFavorites,
  saveProfile,
  saveSettings,
} from './services/storageService';
import { ttsService } from './services/ttsService';
import type {
  AppModule,
  AppSettings,
  BoardPhrase,
  CandidateReply,
  ConversationEntry,
  UserProfile,
} from './types/aac';
import { toTraditional } from './utils/chineseConverter';

function formatTimestamp(): string {
  const now = new Date();
  const pad = (n: number) => String(n).padStart(2, '0');
  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`;
}

export function App() {
  const [phoneIdentity] = useState(() => getOrCreateDeviceIdentity());
  const [currentModule, setCurrentModule] = useState<AppModule>('SELECTION');

  const [userProfile, setUserProfile] = useState<UserProfile>(() => loadSavedProfile());
  const [settings, setSettings] = useState<AppSettings>(() => loadSettings());
  const [conversations, setConversations] = useState<ConversationEntry[]>(() =>
    loadConversations(),
  );
  const [favorites, setFavorites] = useState<string[]>(() => loadFavorites());
  const [customPhrases, setCustomPhrases] = useState<BoardPhrase[]>(() => loadCustomPhrases());

  // Brain Cloning states
  const [inputText, setInputText] = useState('');
  const [customInputText, setCustomInputText] = useState('');
  const [isFollowupMode, setIsFollowupMode] = useState(false);
  const [isLoading, setIsLoading] = useState(false);
  const [currentSpeaker, setCurrentSpeaker] = useState('陌生人');
  const [candidates, setCandidates] = useState<CandidateReply[]>([]);
  const [thinkingProcess, setThinkingProcess] = useState('');
  const [statusMessage, setStatusMessage] = useState('📁 對話記錄就緒');
  const [regenCount, setRegenCount] = useState(0);
  const [speakingText, setSpeakingText] = useState<string | null>(null);

  const lastRawQuestionRef = useRef('');
  const lastGeneratedRepliesRef = useRef<string[]>([]);
  const lastGenTimeRef = useRef(0);

  // Modals
  const [settingsUnlocked, setSettingsUnlocked] = useState(false);
  const [showProfileModal, setShowProfileModal] = useState(false);
  const [showSettingsModal, setShowSettingsModal] = useState(false);
  const [showDisclaimerModal, setShowDisclaimerModal] = useState(false);
  const [showHistoryModal, setShowHistoryModal] = useState(false);
  const [showThinkingModal, setShowThinkingModal] = useState(false);
  const [showAddPhraseModal, setShowAddPhraseModal] = useState(false);

  useEffect(() => {
    return ttsService.subscribe(setSpeakingText);
  }, []);

  const persistConversations = (next: ConversationEntry[]) => {
    setConversations(next);
    saveConversations(next);
  };

  const speak = (text: string) => {
    ttsService.speak(text, settings.ttsRate, settings.ttsVoiceName);
  };

  const appendAndMaybeSyncEntry = async (entry: ConversationEntry) => {
    const nextList = [entry, ...conversations];
    persistConversations(nextList);

    if (settings.sheetsSyncEnabled && settings.sheetsWebhookUrl.trim()) {
      const ok = await uploadEntryToSheet(settings.sheetsWebhookUrl, entry);
      if (ok) {
        const updated = nextList.map((item) =>
          item.id === entry.id ? { ...item, isSyncedToSheet: true } : item,
        );
        persistConversations(updated);
      }
    }
  };

  const executeGeneration = async (rawQuestion: string, nextRegenCount: number) => {
    const isFollowup = isFollowupMode && conversations.length > 0;
    const lastSpeaker = conversations[0]?.speaker;
    const { speaker: parsedRel } = parseInput(rawQuestion);
    const targetRel = isFollowup && lastSpeaker ? lastSpeaker : parsedRel || '陌生人';

    setCurrentSpeaker(targetRel);
    setIsLoading(true);
    setStatusMessage(`🤖 生成中… (同 ${targetRel} 講緊嘢)`);

    try {
      const result = await generateCandidates({
        profile: userProfile,
        rawInput: rawQuestion,
        isFollowup,
        lastSpeaker,
        history: [...conversations].reverse(),
        backendType: settings.backendType,
        geminiApiKey: settings.geminiApiKey,
        geminiModel: settings.geminiModel,
        customRemoteUrl: settings.customRemoteUrl,
      });

      setCandidates(result.candidates);
      setThinkingProcess(result.reasoning);
      lastGeneratedRepliesRef.current = result.candidates.map((c) => c.text);
      lastGenTimeRef.current = result.elapsedSeconds > 0.05 ? result.elapsedSeconds : 1.25;
      setCurrentSpeaker(result.speaker);

      const genMs = Math.round(lastGenTimeRef.current * 1000);
      const regenTag = nextRegenCount > 0 ? ` [第${nextRegenCount}次重整]` : '';
      const note = result.errorMessage ? ` ${result.errorMessage}` : '';
      setStatusMessage(
        `⏱️ 完成 (${lastGenTimeRef.current.toFixed(1)}s / ${genMs}ms)${regenTag}${note}`,
      );
    } catch (err) {
      setStatusMessage(`❌ 錯誤：${err instanceof Error ? err.message : String(err)}`);
    } finally {
      setIsLoading(false);
    }
  };

  const handleGenerate = () => {
    const raw = inputText.trim();
    if (!raw) {
      setStatusMessage('請輸入問題');
      return;
    }
    lastRawQuestionRef.current = raw;
    setRegenCount(0);
    void executeGeneration(raw, 0);
  };

  const handleRegenerate = () => {
    const target = lastRawQuestionRef.current || inputText.trim();
    if (!target) {
      setStatusMessage('請先輸入或選擇問題');
      return;
    }
    lastRawQuestionRef.current = target;
    const nextCount = regenCount + 1;
    setRegenCount(nextCount);
    setStatusMessage(`🔄 重新生成中… (第 ${nextCount} 次嘗試)`);
    void executeGeneration(target, nextCount);
  };

  const handleSelectCandidate = (candidate: CandidateReply) => {
    if (candidate.isError) return;
    const tradText = toTraditional(candidate.text);
    speak(tradText);

    const speaker = toTraditional(currentSpeaker);
    const question = toTraditional(lastRawQuestionRef.current || inputText);
    const validGenTime = lastGenTimeRef.current > 0.05 ? lastGenTimeRef.current : 1.25;
    const validThinking = toTraditional(
      thinkingProcess ||
        `【對象關係】向「${speaker}」發言\n【角色視角】代表「${userProfile.name}」\n【思考分析】已選擇此回覆作為最終發言`,
    );

    const entry: ConversationEntry = {
      id: `conv_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`,
      phoneIdentity,
      timestamp: formatTimestamp(),
      speaker,
      question,
      chosenReply: tradText,
      allReplies: lastGeneratedRepliesRef.current.map(toTraditional),
      isFollowup: isFollowupMode,
      thinking: validThinking,
      genTime: validGenTime,
      isCustom: false,
      isSyncedToSheet: false,
      retryCount: regenCount,
    };

    setStatusMessage('🗣️ 已發聲');
    void appendAndMaybeSyncEntry(entry);
  };

  const handleCustomReply = () => {
    const text = customInputText.trim();
    if (!text) return;
    const tradCustom = toTraditional(text);
    speak(tradCustom);

    const speaker = toTraditional(currentSpeaker || '陌生人');
    const question = toTraditional(lastRawQuestionRef.current || '手動自訂問題');

    const entry: ConversationEntry = {
      id: `conv_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`,
      phoneIdentity,
      timestamp: formatTimestamp(),
      speaker,
      question,
      chosenReply: tradCustom,
      allReplies: [],
      isFollowup: isFollowupMode,
      thinking: '手動輸入自訂發言',
      genTime: 0.35,
      isCustom: true,
      isSyncedToSheet: false,
      retryCount: 0,
    };

    setCustomInputText('');
    setStatusMessage('🗣️ 已發聲');
    void appendAndMaybeSyncEntry(entry);
  };

  const handleSelectRole = (role: string) => {
    const current = inputText.trim();
    const { question } = parseInput(current);
    const q = question || current;
    setInputText(`我係你${role}，${q}`);
    setCurrentSpeaker(role);
  };

  const handleClearHistory = () => {
    persistConversations([]);
    setCandidates([]);
    setThinkingProcess('');
    setRegenCount(0);
    setStatusMessage('對話歷史已清除');
  };

  const handleChangeFontSize = (delta: number) => {
    const nextSize = Math.min(30, Math.max(12, settings.baseFontSize + delta * 2));
    const nextSettings = { ...settings, baseFontSize: nextSize };
    setSettings(nextSettings);
    saveSettings(nextSettings);
    setStatusMessage(`字體大小已設定為: ${nextSize}pt`);
  };

  const handleChangeBoardScale = (delta: number) => {
    const nextScale = Math.min(1.6, Math.max(0.8, Number((settings.boardScale + delta).toFixed(2))));
    const nextSettings = { ...settings, boardScale: nextScale };
    setSettings(nextSettings);
    saveSettings(nextSettings);
    setStatusMessage(`溝通板縮放比例: ${Math.round(nextScale * 100)}%`);
  };

  const handleToggleFavorite = (phraseId: string) => {
    const next = favorites.includes(phraseId)
      ? favorites.filter((id) => id !== phraseId)
      : [...favorites, phraseId];
    setFavorites(next);
    saveFavorites(next);
  };

  const handleAddCustomPhrase = (text: string, speechText: string) => {
    const newPhrase: BoardPhrase = {
      id: `custom_${Date.now()}`,
      text,
      category: CAT_CUSTOM,
      iconKey: 'touch_app',
      speechText,
      isCustom: true,
    };
    const next = [...customPhrases, newPhrase];
    setCustomPhrases(next);
    saveCustomPhrases(next);
    setStatusMessage(`✅ 已新增自訂卡片：${text}`);
  };

  const handleDeleteCustomPhrase = (phraseId: string) => {
    const nextPhrases = customPhrases.filter((p) => p.id !== phraseId);
    setCustomPhrases(nextPhrases);
    saveCustomPhrases(nextPhrases);

    if (favorites.includes(phraseId)) {
      const nextFavs = favorites.filter((id) => id !== phraseId);
      setFavorites(nextFavs);
      saveFavorites(nextFavs);
    }
    setStatusMessage('🗑️ 已刪除自訂卡片');
  };

  const handleSimpleBoardClick = (phrase: BoardPhrase, categoryName: string) => {
    const speakContent = phrase.speechText?.trim() ? phrase.speechText : phrase.text;
    speak(speakContent);
    setStatusMessage(`🗣️ 已發聲：${phrase.text}`);

    const entry: ConversationEntry = {
      id: `board_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`,
      phoneIdentity,
      timestamp: formatTimestamp(),
      speaker: '簡易溝通板',
      question: `[分類] ${categoryName}`,
      chosenReply: phrase.text,
      allReplies: [],
      isFollowup: false,
      thinking: '按鍵語音發聲',
      genTime: 0.015,
      isCustom: Boolean(phrase.isCustom),
      isSyncedToSheet: false,
      retryCount: 0,
    };

    void appendAndMaybeSyncEntry(entry);
  };

  return (
    <div
      className="min-h-screen h-full w-full flex flex-col bg-cover bg-center bg-fixed"
      style={{ backgroundImage: "url('./assets/app_background.jpg')" }}
    >
      {/* Main Content Area */}
      <main className="flex-1 flex flex-col min-h-0">
        {currentModule === 'SELECTION' && (
          <HomeView
            onSelectModule={setCurrentModule}
            onOpenProfile={() => setShowProfileModal(true)}
            onOpenSettings={() => setShowSettingsModal(true)}
            onOpenHistory={() => setShowHistoryModal(true)}
            onOpenDisclaimer={() => setShowDisclaimerModal(true)}
            phoneIdentity={phoneIdentity}
            userProfile={userProfile}
            settings={settings}
          />
        )}

        {currentModule === 'BRAIN_CLONING' && (
          <BrainCloningView
            inputText={inputText}
            customInputText={customInputText}
            isFollowupMode={isFollowupMode}
            isLoading={isLoading}
            currentSpeaker={currentSpeaker}
            candidates={candidates}
            thinkingProcess={thinkingProcess}
            statusMessage={statusMessage}
            regenCount={regenCount}
            baseFontSize={settings.baseFontSize}
            conversations={conversations}
            speakingText={speakingText}
            settings={settings}
            userProfile={userProfile}
            onInputTextChange={setInputText}
            onCustomInputTextChange={setCustomInputText}
            onFollowupModeChange={setIsFollowupMode}
            onGenerate={handleGenerate}
            onRegenerate={handleRegenerate}
            onSelectCandidate={handleSelectCandidate}
            onCustomReply={handleCustomReply}
            onSelectRole={handleSelectRole}
            onClearHistory={handleClearHistory}
            onChangeFontSize={handleChangeFontSize}
            onSpeakText={speak}
            onOpenProfile={() => setShowProfileModal(true)}
            onOpenSettings={() => setShowSettingsModal(true)}
            onOpenHistoryModal={() => setShowHistoryModal(true)}
            onOpenThinkingModal={() => setShowThinkingModal(true)}
            onOpenDisclaimer={() => setShowDisclaimerModal(true)}
            onSwitchModule={() => setCurrentModule('SELECTION')}
          />
        )}

        {currentModule === 'SIMPLE_BOARD' && (
          <SimpleBoardView
            boardScale={settings.boardScale}
            favorites={favorites}
            customPhrases={customPhrases}
            statusMessage={statusMessage}
            onChangeBoardScale={handleChangeBoardScale}
            onToggleFavorite={handleToggleFavorite}
            onDeleteCustomPhrase={handleDeleteCustomPhrase}
            onPhraseClick={handleSimpleBoardClick}
            onOpenAddCustom={() => setShowAddPhraseModal(true)}
            onOpenProfile={() => setShowProfileModal(true)}
            onOpenSettings={() => setShowSettingsModal(true)}
            onOpenHistory={() => setShowHistoryModal(true)}
            onOpenDisclaimer={() => setShowDisclaimerModal(true)}
            onBackToModules={() => setCurrentModule('SELECTION')}
          />
        )}
      </main>

      {/* Persistent ARTLab Footer Clause */}
      <footer className="w-full bg-white/95 border-t border-slate-200 py-1.5 px-3 text-center text-[11px] font-semibold text-slate-600 shrink-0">
        © 2026 ARTLab. All Rights Reserved. 本程式由 ARTLab 研發及擁有。
      </footer>

      {/* Modals */}
      {showProfileModal && (
        <ProfileModal
          currentProfile={userProfile}
          onDismiss={() => setShowProfileModal(false)}
          onSave={(next) => {
            setUserProfile(next);
            saveProfile(next);
            setStatusMessage(`💾 人物檔案已更新 (${next.name})`);
          }}
        />
      )}

      {showSettingsModal && (
        <SettingsModal
          settings={settings}
          phoneIdentity={phoneIdentity}
          isUnlocked={settingsUnlocked}
          onUnlock={() => setSettingsUnlocked(true)}
          onDismiss={() => setShowSettingsModal(false)}
          onSave={(next) => {
            setSettings(next);
            saveSettings(next);
            setStatusMessage('⚙️ 系統設定已更新');
          }}
          onOpenProfile={() => setShowProfileModal(true)}
        />
      )}

      {showDisclaimerModal && (
        <DisclaimerModal onDismiss={() => setShowDisclaimerModal(false)} />
      )}

      {showAddPhraseModal && (
        <AddPhraseModal
          onDismiss={() => setShowAddPhraseModal(false)}
          onAdd={handleAddCustomPhrase}
        />
      )}

      {showHistoryModal && (
        <div
          className="fixed inset-0 z-50 bg-black/55 flex items-center justify-center p-3"
          onClick={(e) => {
            if (e.target === e.currentTarget) setShowHistoryModal(false);
          }}
        >
          <div className="bg-white rounded-2xl border border-slate-200 shadow-2xl w-full max-w-2xl h-[80vh] flex flex-col overflow-hidden">
            <div className="px-4 py-2.5 border-b border-slate-200 flex items-center justify-between bg-slate-50">
              <span className="text-sm font-bold text-slate-800">對話歷史紀錄</span>
              <button
                type="button"
                onClick={() => setShowHistoryModal(false)}
                aria-label="關閉"
                className="w-9 h-9 rounded-full hover:bg-slate-200 flex items-center justify-center text-slate-500 cursor-pointer"
              >
                <X className="w-5 h-5" />
              </button>
            </div>
            <ConversationLogPanel
              conversations={conversations}
              fontSizePx={settings.baseFontSize}
              onSpeak={speak}
              onClearAll={handleClearHistory}
              className="flex-1 rounded-none border-0 shadow-none"
            />
          </div>
        </div>
      )}

      {showThinkingModal && (
        <div
          className="fixed inset-0 z-50 bg-black/55 flex items-center justify-center p-3"
          onClick={(e) => {
            if (e.target === e.currentTarget) setShowThinkingModal(false);
          }}
        >
          <div className="bg-white rounded-2xl border border-slate-200 shadow-2xl w-full max-w-xl h-[75vh] flex flex-col overflow-hidden">
            <div className="px-4 py-2.5 border-b border-slate-200 flex items-center justify-between bg-slate-50">
              <span className="text-sm font-bold text-slate-800">思考過程分析</span>
              <button
                type="button"
                onClick={() => setShowThinkingModal(false)}
                aria-label="關閉"
                className="w-9 h-9 rounded-full hover:bg-slate-200 flex items-center justify-center text-slate-500 cursor-pointer"
              >
                <X className="w-5 h-5" />
              </button>
            </div>
            <ThinkingProcessPanel
              thinkingText={thinkingProcess}
              fontSizePx={settings.baseFontSize}
              className="flex-1 rounded-none border-0 shadow-none"
            />
          </div>
        </div>
      )}
    </div>
  );
}

export default App;
