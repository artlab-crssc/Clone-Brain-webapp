import React, { useEffect, useState } from 'react';
import {
  Brain,
  Mic,
  MicOff,
  RefreshCw,
  Send,
  Sparkles,
  Trash2,
  X,
} from 'lucide-react';
import { KNOWN_ROLES, type AppSettings, type CandidateReply, type ConversationEntry, type UserProfile } from '../types/aac';
import { CandidateReplyCard } from './CandidateReplyCard';
import { ConversationLogPanel } from './ConversationLogPanel';
import { HeaderBar } from './HeaderBar';
import { ThinkingProcessPanel } from './ThinkingProcessPanel';

interface SpeechRecognitionEventLike {
  results: ArrayLike<ArrayLike<{ transcript: string }>>;
}

interface SpeechRecognitionLike {
  lang: string;
  continuous: boolean;
  interimResults: boolean;
  onstart: (() => void) | null;
  onresult: ((e: SpeechRecognitionEventLike) => void) | null;
  onerror: (() => void) | null;
  onend: (() => void) | null;
  start: () => void;
  stop: () => void;
}

interface BrainCloningViewProps {
  inputText: string;
  customInputText: string;
  isFollowupMode: boolean;
  isLoading: boolean;
  currentSpeaker: string;
  candidates: CandidateReply[];
  thinkingProcess: string;
  statusMessage: string;
  regenCount: number;
  baseFontSize: number;
  conversations: ConversationEntry[];
  speakingText: string | null;
  settings: AppSettings;
  userProfile: UserProfile;
  onInputTextChange: (val: string) => void;
  onCustomInputTextChange: (val: string) => void;
  onFollowupModeChange: (val: boolean) => void;
  onGenerate: () => void;
  onRegenerate: () => void;
  onSelectCandidate: (candidate: CandidateReply) => void;
  onCustomReply: () => void;
  onSelectRole: (role: string) => void;
  onClearHistory: () => void;
  onChangeFontSize: (delta: number) => void;
  onSpeakText: (text: string) => void;
  onOpenProfile: () => void;
  onOpenSettings: () => void;
  onOpenHistoryModal: () => void;
  onOpenThinkingModal: () => void;
  onOpenDisclaimer: () => void;
  onSwitchModule: () => void;
}

export const BrainCloningView: React.FC<BrainCloningViewProps> = ({
  inputText,
  customInputText,
  isFollowupMode,
  isLoading,
  currentSpeaker,
  candidates,
  thinkingProcess,
  statusMessage,
  regenCount,
  baseFontSize,
  conversations,
  speakingText,
  settings,
  userProfile,
  onInputTextChange,
  onCustomInputTextChange,
  onFollowupModeChange,
  onGenerate,
  onRegenerate,
  onSelectCandidate,
  onCustomReply,
  onSelectRole,
  onClearHistory,
  onChangeFontSize,
  onSpeakText,
  onOpenProfile,
  onOpenSettings,
  onOpenHistoryModal,
  onOpenThinkingModal,
  onOpenDisclaimer,
  onSwitchModule,
}) => {
  const [isRecording, setIsRecording] = useState(false);
  const [elapsedMs, setElapsedMs] = useState(0);

  useEffect(() => {
    if (!isLoading) {
      setElapsedMs(0);
      return;
    }
    const start = performance.now();
    const id = window.setInterval(() => {
      setElapsedMs(Math.round(performance.now() - start));
    }, 80);
    return () => clearInterval(id);
  }, [isLoading]);

  const speechApi =
    typeof window !== 'undefined'
      ? ((window as unknown as { SpeechRecognition?: new () => SpeechRecognitionLike; webkitSpeechRecognition?: new () => SpeechRecognitionLike }).SpeechRecognition ??
          (window as unknown as { webkitSpeechRecognition?: new () => SpeechRecognitionLike }).webkitSpeechRecognition)
      : undefined;

  const handleVoiceInput = () => {
    if (!speechApi) {
      alert('此瀏覽器未支援語音轉文字功能，請直接使用鍵盤輸入。');
      return;
    }
    if (isRecording) return;
    const recognition = new speechApi();
    recognition.lang = 'zh-HK';
    recognition.continuous = false;
    recognition.interimResults = false;
    recognition.onstart = () => setIsRecording(true);
    recognition.onresult = (event) => {
      const transcript = event.results[0]?.[0]?.transcript ?? '';
      if (transcript) {
        onInputTextChange(transcript);
      }
    };
    recognition.onerror = () => setIsRecording(false);
    recognition.onend = () => setIsRecording(false);
    recognition.start();
  };

  return (
    <div className="flex-1 flex flex-col lg:grid lg:grid-cols-12 gap-2.5 max-w-7xl w-full mx-auto px-2.5 py-2 min-h-0">
      {/* Left / Main Pane */}
      <div className="lg:col-span-7 flex flex-col gap-1.5 min-h-0 flex-1">
        <HeaderBar
          title="複製大腦計劃"
          subtitle={`數碼分身：${userProfile.name} · ${
            settings.backendType === 'GEMINI_DIRECT'
              ? settings.geminiApiKey.trim()
                ? `Gemini (${settings.geminiModel})`
                : 'Gemini（未設定 Key）'
              : settings.backendType === 'CUSTOM_REMOTE_API'
                ? '遠程 API'
                : '本機離線引擎'
          }`}
          showThinkingOption
          showSwitchHome
          onOpenProfile={onOpenProfile}
          onOpenSettings={onOpenSettings}
          onOpenHistory={onOpenHistoryModal}
          onOpenThinking={onOpenThinkingModal}
          onOpenDisclaimer={onOpenDisclaimer}
          onSwitchHome={onSwitchModule}
        />

        {/* Status + Font Size + Follow-up Toggle Row */}
        <div className="flex items-center justify-between gap-1.5 flex-wrap sm:flex-nowrap">
          <div className="flex-1 min-w-[140px] rounded-lg bg-slate-200/90 px-2.5 py-1 text-xs font-medium text-slate-700 truncate">
            {isLoading ? `⏳ 思考中… (${elapsedMs} ms)` : statusMessage}
          </div>

          <div className="flex items-center gap-1.5 shrink-0">
            <div className="inline-flex items-center rounded-lg bg-slate-100 border border-slate-300 p-0.5 gap-1">
              <button
                type="button"
                onClick={() => onChangeFontSize(-1)}
                className="rounded bg-slate-200 hover:bg-slate-300 px-2 py-0.5 text-xs font-bold text-slate-900 cursor-pointer min-h-[28px]"
                aria-label="縮小字體"
              >
                A-
              </button>
              <span className="text-xs font-bold text-[#4A90E2] px-1">{baseFontSize}pt</span>
              <button
                type="button"
                onClick={() => onChangeFontSize(1)}
                className="rounded bg-slate-200 hover:bg-slate-300 px-2 py-0.5 text-xs font-bold text-slate-900 cursor-pointer min-h-[28px]"
                aria-label="放大字體"
              >
                A+
              </button>
            </div>

            <button
              type="button"
              onClick={() => onFollowupModeChange(!isFollowupMode)}
              className={`rounded-lg border px-2.5 py-1 text-xs font-semibold cursor-pointer min-h-[30px] transition-colors ${
                isFollowupMode
                  ? 'bg-[#4A90E2] border-[#2563EB] text-white'
                  : 'bg-white border-slate-300 text-slate-700 hover:bg-slate-50'
              }`}
            >
              {isFollowupMode ? '✓ 追問模式' : '追問模式'}
            </button>
          </div>
        </div>

        {/* Question Input + Mic + Clear */}
        <div className="flex items-center gap-1.5">
          <div className="relative flex-1">
            <input
              type="text"
              value={inputText}
              onChange={(e) => onInputTextChange(e.target.value)}
              onKeyDown={(e) => {
                if (e.key === 'Enter' && !isLoading) onGenerate();
              }}
              placeholder="輸入問題（例如：我係你阿媽，加唔加辣？）"
              style={{ fontSize: `${Math.max(14, baseFontSize - 1)}px` }}
              className="w-full h-12 rounded-xl bg-white border-2 border-slate-300 focus:border-[#4A90E2] focus:outline-none pl-3 pr-10 font-medium text-slate-900 shadow-xs"
            />
            {inputText && (
              <button
                type="button"
                onClick={() => onInputTextChange('')}
                aria-label="清除輸入"
                className="absolute right-1.5 top-1/2 -translate-y-1/2 w-9 h-9 rounded-lg hover:bg-slate-100 flex items-center justify-center text-slate-400 cursor-pointer"
              >
                <X className="w-4 h-4" />
              </button>
            )}
          </div>

          {speechApi && (
            <button
              type="button"
              onClick={handleVoiceInput}
              title="廣東話語音輸入"
              aria-label="語音輸入"
              className={`w-12 h-12 shrink-0 rounded-xl border-2 flex items-center justify-center text-white cursor-pointer transition-colors ${
                isRecording
                  ? 'bg-red-600 border-red-800 animate-pulse'
                  : 'bg-orange-500 hover:bg-orange-600 border-orange-700'
              }`}
            >
              {isRecording ? <MicOff className="w-5 h-5" /> : <Mic className="w-5 h-5" />}
            </button>
          )}
        </div>

        {/* Generate & Regenerate Buttons */}
        <div className="grid grid-cols-2 gap-2">
          <button
            type="button"
            disabled={isLoading}
            onClick={onGenerate}
            className="h-10 rounded-xl bg-[#4A90E2] hover:bg-blue-600 disabled:opacity-60 text-white font-bold text-sm flex items-center justify-center gap-1.5 shadow-sm cursor-pointer"
          >
            <Sparkles className="w-4 h-4" />
            <span>{isLoading ? '生成中…' : '生成回覆'}</span>
          </button>

          <button
            type="button"
            disabled={isLoading}
            onClick={onRegenerate}
            className="h-10 rounded-xl bg-amber-500 hover:bg-amber-600 disabled:opacity-60 text-white font-bold text-sm flex items-center justify-center gap-1.5 shadow-sm cursor-pointer"
          >
            <RefreshCw className={`w-4 h-4 ${isLoading ? 'animate-spin' : ''}`} />
            <span>{regenCount > 0 ? `重新生成 (${regenCount})` : '重新生成'}</span>
          </button>
        </div>

        {/* Quick Role Chips Row */}
        <div className="flex items-center gap-1.5 overflow-x-auto no-scrollbar py-0.5">
          <button
            type="button"
            onClick={onClearHistory}
            className="shrink-0 inline-flex items-center gap-1 rounded-lg border border-red-300 bg-white hover:bg-red-50 px-2.5 py-1 text-xs font-semibold text-red-600 cursor-pointer min-h-[30px]"
          >
            <Trash2 className="w-3.5 h-3.5" />
            <span>清除</span>
          </button>
          {KNOWN_ROLES.map((role) => {
            const isSelected = role === currentSpeaker;
            return (
              <button
                key={role}
                type="button"
                onClick={() => onSelectRole(role)}
                className={`shrink-0 rounded-full border px-2.5 py-1 text-xs font-semibold cursor-pointer min-h-[30px] transition-colors ${
                  isSelected
                    ? 'bg-[#4A90E2] border-[#4A90E2] text-white'
                    : 'bg-[#B0C4DE]/45 border-[#B0C4DE] text-slate-800 hover:bg-[#B0C4DE]/70'
                }`}
              >
                {role}
              </button>
            );
          })}
        </div>

        {/* 5 Candidate Reply Cards + Left Speaker Badge */}
        <div className="flex-1 min-h-[240px] flex gap-1.5">
          {candidates.length === 0 ? (
            <div className="flex-1 rounded-2xl bg-white/95 border border-[#D0D9E8] flex items-center justify-center p-5 text-center text-sm text-slate-500 leading-relaxed">
              💡 請輸入問題並點擊「生成回覆」，
              <br />
              五種態度傾向的廣東話陳述句將即時顯示於此！
              <br />
              （若回覆不理想可隨時點擊【重新生成】）
            </div>
          ) : (
            <>
              {/* Left vertical speaker badge */}
              <div className="w-9 sm:w-10 shrink-0 rounded-xl bg-[#B0C4DE] border-2 border-[#8A9BB0] flex flex-col items-center justify-center px-1 py-2 text-blue-950 font-black text-center leading-tight">
                <span className="text-xs">對</span>
                <span className="text-xs sm:text-sm my-1 break-all">{currentSpeaker}</span>
                <span className="text-xs">說</span>
              </div>

              {/* 5 Candidates Stack */}
              <div className="flex-1 flex flex-col gap-1.5 min-w-0">
                {candidates.map((cand) => (
                  <CandidateReplyCard
                    key={cand.index}
                    candidate={cand}
                    fontSizePx={baseFontSize}
                    isSpeakingThis={speakingText === cand.text}
                    onSelect={onSelectCandidate}
                  />
                ))}
              </div>
            </>
          )}
        </div>

        {/* Custom Reply Bar */}
        <div className="rounded-xl bg-white/95 border border-slate-200 px-2.5 py-1.5 flex items-center gap-2 shadow-xs">
          <span className="text-xs sm:text-sm font-bold text-slate-800 shrink-0">自訂：</span>
          <input
            type="text"
            value={customInputText}
            onChange={(e) => onCustomInputTextChange(e.target.value)}
            onKeyDown={(e) => {
              if (e.key === 'Enter' && customInputText.trim()) onCustomReply();
            }}
            placeholder="輸入自訂回覆..."
            style={{ fontSize: `${Math.max(13, baseFontSize - 2)}px` }}
            className="flex-1 h-10 rounded-lg bg-slate-50 border border-slate-300 focus:border-[#4A90E2] focus:outline-none px-2.5 font-medium text-slate-900"
          />
          <button
            type="button"
            disabled={!customInputText.trim()}
            onClick={onCustomReply}
            className="h-10 rounded-lg bg-[#4A90E2] hover:bg-blue-600 disabled:opacity-45 text-white font-bold text-xs sm:text-sm px-3 inline-flex items-center gap-1 cursor-pointer shrink-0"
          >
            <Send className="w-3.5 h-3.5" />
            <span>發送</span>
          </button>
        </div>

        {/* Mobile Thinking Process Trigger Banner */}
        {thinkingProcess && (
          <button
            type="button"
            onClick={onOpenThinkingModal}
            className="lg:hidden w-full h-8 rounded-full bg-blue-50 border border-[#4A90E2] text-[#2563EB] text-xs font-semibold flex items-center justify-center gap-1.5 cursor-pointer"
          >
            <Brain className="w-3.5 h-3.5" />
            <span>🧠 查看思考過程</span>
          </button>
        )}
      </div>

      {/* Right Pane (Desktop Dual-Pane): Thinking Process + Conversation Log */}
      <div className="hidden lg:flex lg:col-span-5 flex-col gap-2.5 min-h-0">
        <ThinkingProcessPanel
          thinkingText={thinkingProcess}
          fontSizePx={baseFontSize}
          className="flex-1"
        />
        <ConversationLogPanel
          conversations={conversations}
          fontSizePx={baseFontSize}
          onSpeak={onSpeakText}
          onClearAll={onClearHistory}
          className="flex-1"
        />
      </div>
    </div>
  );
};
