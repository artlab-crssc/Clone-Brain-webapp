import React, { useEffect, useState } from 'react';
import {
  Check,
  Copy,
  ExternalLink,
  Eye,
  EyeOff,
  Lock,
  Settings,
  Table,
  UserCircle,
  Volume2,
  X,
} from 'lucide-react';
import { testGeminiConnection } from '../../services/llmService';
import {
  APPS_SCRIPT_TEMPLATE,
  SPREADSHEET_ID,
  SPREADSHEET_URL,
  testSheetConnection,
} from '../../services/sheetsService';
import { ttsService, type TtsVoiceInfo } from '../../services/ttsService';
import type { AppSettings, LlmBackendType } from '../../types/aac';

interface SettingsModalProps {
  settings: AppSettings;
  phoneIdentity: string;
  isUnlocked: boolean;
  onUnlock: () => void;
  onDismiss: () => void;
  onSave: (next: AppSettings) => void;
  onOpenProfile: () => void;
}

export const SettingsModal: React.FC<SettingsModalProps> = ({
  settings,
  phoneIdentity,
  isUnlocked,
  onUnlock,
  onDismiss,
  onSave,
  onOpenProfile,
}) => {
  const [passwordInput, setPasswordInput] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [passwordError, setPasswordError] = useState(false);

  const [draft, setDraft] = useState<AppSettings>(settings);
  const [showApiKey, setShowApiKey] = useState(false);
  const [voices, setVoices] = useState<TtsVoiceInfo[]>([]);

  const [geminiTesting, setGeminiTesting] = useState(false);
  const [geminiTestRes, setGeminiTestRes] = useState<{ success: boolean; message: string } | null>(
    null,
  );

  const [sheetTesting, setSheetTesting] = useState(false);
  const [sheetTestRes, setSheetTestRes] = useState<{ success: boolean; message: string } | null>(
    null,
  );
  const [copiedScript, setCopiedScript] = useState(false);

  useEffect(() => {
    const load = () => setVoices(ttsService.getAvailableVoices());
    load();
    if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
      window.speechSynthesis.onvoiceschanged = load;
    }
  }, []);

  const verifyPassword = () => {
    if (passwordInput === 'Pass2462') {
      setPasswordError(false);
      onUnlock();
    } else {
      setPasswordError(true);
    }
  };

  if (!isUnlocked) {
    return (
      <div
        className="fixed inset-0 z-50 bg-black/55 flex items-center justify-center p-4"
        onClick={(e) => {
          if (e.target === e.currentTarget) onDismiss();
        }}
      >
        <div className="bg-white rounded-2xl border border-slate-200 shadow-2xl w-full max-w-sm p-5 space-y-3">
          <div className="flex flex-col items-center text-center gap-1.5">
            <div className="w-12 h-12 rounded-2xl bg-blue-50 flex items-center justify-center text-[#4A90E2]">
              <Lock className="w-6 h-6" />
            </div>
            <h2 className="text-lg font-bold text-slate-900">🔒 系統設定驗證</h2>
            <p className="text-xs text-slate-500">
              進入「系統設定」需要管理員權限，請輸入密碼以繼續：
            </p>
          </div>

          <div className="relative">
            <input
              type={showPassword ? 'text' : 'password'}
              value={passwordInput}
              onChange={(e) => {
                setPasswordInput(e.target.value);
                setPasswordError(false);
              }}
              onKeyDown={(e) => {
                if (e.key === 'Enter') verifyPassword();
              }}
              placeholder="請輸入管理員密碼"
              autoFocus
              className={`w-full rounded-xl border px-3 py-2.5 pr-10 text-sm focus:outline-none ${
                passwordError
                  ? 'border-red-500 focus:border-red-600'
                  : 'border-slate-300 focus:border-[#4A90E2]'
              }`}
            />
            <button
              type="button"
              onClick={() => setShowPassword((v) => !v)}
              aria-label={showPassword ? '隱藏密碼' : '顯示密碼'}
              className="absolute right-1.5 top-1/2 -translate-y-1/2 w-9 h-9 flex items-center justify-center text-slate-400 hover:text-slate-700 cursor-pointer"
            >
              {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
            </button>
          </div>

          {passwordError && (
            <p className="text-xs font-semibold text-red-600">❌ 密碼錯誤，請重新輸入</p>
          )}

          <div className="flex justify-end gap-2 pt-1">
            <button
              type="button"
              onClick={onDismiss}
              className="rounded-xl px-4 py-2 text-sm font-semibold text-slate-600 hover:bg-slate-100 cursor-pointer"
            >
              取消
            </button>
            <button
              type="button"
              onClick={verifyPassword}
              className="rounded-xl bg-[#4A90E2] hover:bg-blue-600 px-5 py-2 text-sm font-bold text-white cursor-pointer"
            >
              確認
            </button>
          </div>
        </div>
      </div>
    );
  }

  const handleBackendSelect = (type: LlmBackendType) => {
    setDraft({ ...draft, backendType: type });
  };

  return (
    <div
      className="fixed inset-0 z-50 bg-black/55 flex items-center justify-center p-3"
      onClick={(e) => {
        if (e.target === e.currentTarget) onDismiss();
      }}
    >
      <div className="bg-white rounded-2xl border border-slate-200 shadow-2xl w-full max-w-xl max-h-[90vh] flex flex-col overflow-hidden">
        {/* Header */}
        <div className="px-4 py-3 border-b border-slate-200 flex items-center justify-between bg-slate-50">
          <div className="flex items-center gap-2">
            <Settings className="w-5 h-5 text-[#4A90E2]" />
            <h2 className="text-base sm:text-lg font-bold text-slate-900">⚙️ 系統設定</h2>
          </div>
          <button
            type="button"
            onClick={onDismiss}
            aria-label="關閉"
            className="w-10 h-10 rounded-full hover:bg-slate-200 flex items-center justify-center text-slate-500 cursor-pointer"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Body */}
        <div className="flex-1 overflow-y-auto p-4 space-y-4">
          {/* Section 1: Profile */}
          <div className="space-y-1.5">
            <h3 className="text-xs font-bold text-slate-700">👤 個人檔案 (人物設定)：</h3>
            <div className="rounded-xl bg-blue-50 border border-blue-200 p-3 space-y-2">
              <div className="flex items-center gap-2 text-blue-900 font-bold text-sm">
                <UserCircle className="w-5 h-5 text-[#4A90E2]" />
                <span>複製大腦計劃人物檔案</span>
              </div>
              <p className="text-xs text-slate-600">
                設定及載入 .json 人物性格、親疏關係、口頭禪與五級傾向回應範本。
              </p>
              <button
                type="button"
                onClick={() => {
                  onDismiss();
                  onOpenProfile();
                }}
                className="w-full rounded-xl bg-[#4A90E2] hover:bg-blue-600 text-white text-xs font-bold py-2.5 flex items-center justify-center gap-1.5 cursor-pointer"
              >
                <UserCircle className="w-4 h-4" />
                <span>開啟「複製大腦計劃人物檔案」管理</span>
              </button>
            </div>
          </div>

          <hr className="border-slate-200" />

          {/* Section 2: AI Engine */}
          <div className="space-y-2.5">
            <h3 className="text-xs font-bold text-slate-700">🤖 選擇數碼分身 AI 思考與生成引擎：</h3>

            {/* Option 1: Gemini Direct */}
            <div
              className={`rounded-xl border p-3 space-y-2.5 ${
                draft.backendType === 'GEMINI_DIRECT'
                  ? 'border-[#4A90E2] bg-blue-50/40'
                  : 'border-slate-200 bg-white'
              }`}
            >
              <label className="flex items-start gap-2.5 cursor-pointer">
                <input
                  type="radio"
                  name="backend"
                  checked={draft.backendType === 'GEMINI_DIRECT'}
                  onChange={() => handleBackendSelect('GEMINI_DIRECT')}
                  className="mt-1 accent-[#4A90E2]"
                />
                <div>
                  <div className="text-sm font-bold text-slate-900">
                    Gemini 雲端引擎（瀏覽器前端直連）
                  </div>
                  <div className="text-xs text-slate-500">
                    直接從前端呼叫 Google Gemini API，適合 GitHub Pages 靜態託管（Key 僅儲存於本機瀏覽器）
                  </div>
                </div>
              </label>

              {draft.backendType === 'GEMINI_DIRECT' && (
                <div className="pl-6 space-y-2">
                  <div>
                    <label className="block text-xs font-semibold text-slate-700 mb-1">
                      Gemini API Key
                    </label>
                    <div className="relative">
                      <input
                        type={showApiKey ? 'text' : 'password'}
                        value={draft.geminiApiKey}
                        onChange={(e) => setDraft({ ...draft, geminiApiKey: e.target.value })}
                        placeholder="AIzaSy..."
                        className="w-full rounded-lg border border-slate-300 bg-white px-2.5 py-2 pr-10 text-xs font-mono focus:border-[#4A90E2] focus:outline-none"
                      />
                      <button
                        type="button"
                        onClick={() => setShowApiKey((v) => !v)}
                        aria-label="顯示或隱藏 API Key"
                        className="absolute right-1.5 top-1/2 -translate-y-1/2 w-8 h-8 flex items-center justify-center text-slate-400 hover:text-slate-700 cursor-pointer"
                      >
                        {showApiKey ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                      </button>
                    </div>
                  </div>

                  <div>
                    <label className="block text-xs font-semibold text-slate-700 mb-1">
                      Gemini 模型版本
                    </label>
                    <select
                      value={draft.geminiModel}
                      onChange={(e) => setDraft({ ...draft, geminiModel: e.target.value })}
                      className="w-full rounded-lg border border-slate-300 bg-white px-2.5 py-2 text-xs font-semibold focus:border-[#4A90E2] focus:outline-none"
                    >
                      <option value="gemini-2.5-flash">gemini-2.5-flash（推薦：極速廣東話）</option>
                      <option value="gemini-2.5-pro">gemini-2.5-pro（深度推理）</option>
                      <option value="gemini-2.0-flash">gemini-2.0-flash</option>
                    </select>
                  </div>

                  <button
                    type="button"
                    disabled={geminiTesting || !draft.geminiApiKey.trim()}
                    onClick={async () => {
                      setGeminiTesting(true);
                      setGeminiTestRes(null);
                      const res = await testGeminiConnection(draft.geminiApiKey, draft.geminiModel);
                      setGeminiTestRes(res);
                      setGeminiTesting(false);
                    }}
                    className="w-full rounded-lg border border-blue-300 bg-white hover:bg-blue-50 disabled:opacity-50 py-2 text-xs font-bold text-blue-700 cursor-pointer"
                  >
                    {geminiTesting ? '測試 Gemini 連線中…' : '✨ 測試 Gemini API 連線'}
                  </button>

                  {geminiTestRes && (
                    <div
                      className={`rounded-lg p-2 text-xs ${
                        geminiTestRes.success
                          ? 'bg-emerald-50 text-emerald-800 border border-emerald-200'
                          : 'bg-red-50 text-red-800 border border-red-200'
                      }`}
                    >
                      {geminiTestRes.message}
                    </div>
                  )}
                </div>
              )}
            </div>

            {/* Option 2: Custom Remote API */}
            <div
              className={`rounded-xl border p-3 space-y-2 ${
                draft.backendType === 'CUSTOM_REMOTE_API'
                  ? 'border-[#4A90E2] bg-blue-50/40'
                  : 'border-slate-200 bg-white'
              }`}
            >
              <label className="flex items-start gap-2.5 cursor-pointer">
                <input
                  type="radio"
                  name="backend"
                  checked={draft.backendType === 'CUSTOM_REMOTE_API'}
                  onChange={() => handleBackendSelect('CUSTOM_REMOTE_API')}
                  className="mt-1 accent-[#4A90E2]"
                />
                <div>
                  <div className="text-sm font-bold text-slate-900">
                    自訂遠程 LLM API（crsscatlab 伺服器）
                  </div>
                  <div className="text-xs text-[#4A90E2] break-all">
                    https://crsscatlab.ddns.net:6022/v1/responses
                  </div>
                </div>
              </label>
              {draft.backendType === 'CUSTOM_REMOTE_API' && (
                <div className="pl-6">
                  <input
                    type="text"
                    value={draft.customRemoteUrl}
                    onChange={(e) => setDraft({ ...draft, customRemoteUrl: e.target.value })}
                    placeholder="https://crsscatlab.ddns.net:6022/v1/responses"
                    className="w-full rounded-lg border border-slate-300 bg-white px-2.5 py-2 text-xs focus:border-[#4A90E2] focus:outline-none"
                  />
                </div>
              )}
            </div>

            {/* Option 3: Offline */}
            <label
              className={`flex items-start gap-2.5 rounded-xl border p-3 cursor-pointer ${
                draft.backendType === 'OFFLINE_SYNTHESIZER'
                  ? 'border-[#4A90E2] bg-blue-50/40'
                  : 'border-slate-200 bg-white'
              }`}
            >
              <input
                type="radio"
                name="backend"
                checked={draft.backendType === 'OFFLINE_SYNTHESIZER'}
                onChange={() => handleBackendSelect('OFFLINE_SYNTHESIZER')}
                className="mt-1 accent-[#4A90E2]"
              />
              <div>
                <div className="text-sm font-bold text-slate-900">純本機離線分身引擎</div>
                <div className="text-xs text-slate-500">
                  無須聯網，依據人物檔案規則瞬間生成五級廣東話回覆
                </div>
              </div>
            </label>
          </div>

          <hr className="border-slate-200" />

          {/* Section 3: TTS Speech Settings */}
          <div className="space-y-2">
            <h3 className="text-xs font-bold text-slate-700 flex items-center gap-1.5">
              <Volume2 className="w-4 h-4 text-[#4A90E2]" />
              <span>廣東話語音朗讀 (Web Speech TTS) 設定：</span>
            </h3>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
              <label className="block">
                <span className="text-[11px] font-semibold text-slate-600">語音朗讀速度</span>
                <select
                  value={draft.ttsRate}
                  onChange={(e) => setDraft({ ...draft, ttsRate: Number(e.target.value) })}
                  className="mt-0.5 w-full rounded-lg border border-slate-300 bg-white px-2.5 py-2 text-xs font-semibold"
                >
                  <option value={0.8}>慢速 (0.8x)</option>
                  <option value={0.95}>標準舒適 (0.95x)</option>
                  <option value={1.0}>正常 (1.0x)</option>
                  <option value={1.2}>稍快 (1.2x)</option>
                </select>
              </label>

              <label className="block">
                <span className="text-[11px] font-semibold text-slate-600">選擇瀏覽器語音</span>
                <select
                  value={draft.ttsVoiceName}
                  onChange={(e) => setDraft({ ...draft, ttsVoiceName: e.target.value })}
                  className="mt-0.5 w-full rounded-lg border border-slate-300 bg-white px-2.5 py-2 text-xs font-semibold"
                >
                  <option value="">自動優先粵語 (zh-HK / yue-HK)</option>
                  {voices.map((v) => (
                    <option key={`${v.name}_${v.lang}`} value={v.name}>
                      {v.name} ({v.lang})
                    </option>
                  ))}
                </select>
              </label>
            </div>
            <button
              type="button"
              onClick={() =>
                ttsService.speak('早晨，今日天氣幾好呀！', draft.ttsRate, draft.ttsVoiceName)
              }
              className="rounded-lg border border-slate-300 bg-slate-50 hover:bg-slate-100 px-3 py-1.5 text-xs font-semibold text-slate-700 cursor-pointer"
            >
              🔊 試聽粵語發音
            </button>
          </div>

          <hr className="border-slate-200" />

          {/* Section 4: Google Sheets Sync */}
          <div className="space-y-2">
            <h3 className="text-xs font-bold text-slate-700">📊 Google Sheet 對話同步設定：</h3>
            <div className="rounded-xl bg-slate-100 border border-slate-200 p-3 space-y-2">
              <label className="flex items-center justify-between gap-2 cursor-pointer">
                <span className="inline-flex items-center gap-1.5 text-xs font-bold text-slate-800">
                  <Table className="w-4 h-4 text-emerald-600" />
                  <span>啟用自動同步對話至 Google Sheet</span>
                </span>
                <input
                  type="checkbox"
                  checked={draft.sheetsSyncEnabled}
                  onChange={(e) => setDraft({ ...draft, sheetsSyncEnabled: e.target.checked })}
                  className="w-4 h-4 accent-emerald-600"
                />
              </label>

              <p className="text-[11px] text-slate-500">表格 ID: {SPREADSHEET_ID}</p>

              <a
                href={SPREADSHEET_URL}
                target="_blank"
                rel="noreferrer"
                className="w-full rounded-lg border border-slate-300 bg-white hover:bg-slate-50 py-2 text-xs font-semibold text-slate-800 flex items-center justify-center gap-1.5"
              >
                <ExternalLink className="w-3.5 h-3.5" />
                <span>開啟指定 Google Sheet</span>
              </a>

              <label className="block">
                <span className="text-[11px] font-semibold text-slate-600">
                  Apps Script Web App 接收端網址 (/exec)
                </span>
                <input
                  type="text"
                  value={draft.sheetsWebhookUrl}
                  onChange={(e) => setDraft({ ...draft, sheetsWebhookUrl: e.target.value })}
                  placeholder="https://script.google.com/macros/s/.../exec"
                  className="mt-0.5 w-full rounded-lg border border-slate-300 bg-white px-2.5 py-2 text-xs focus:border-[#4A90E2] focus:outline-none"
                />
              </label>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                <button
                  type="button"
                  onClick={async () => {
                    await navigator.clipboard.writeText(APPS_SCRIPT_TEMPLATE);
                    setCopiedScript(true);
                    setTimeout(() => setCopiedScript(false), 2000);
                  }}
                  className="rounded-lg border border-slate-300 bg-white hover:bg-slate-50 py-2 px-2 text-xs font-semibold text-slate-700 flex items-center justify-center gap-1 cursor-pointer"
                >
                  {copiedScript ? <Check className="w-3.5 h-3.5 text-emerald-600" /> : <Copy className="w-3.5 h-3.5" />}
                  <span>{copiedScript ? '已複製 Apps Script' : '複製 Apps Script 範本'}</span>
                </button>

                <button
                  type="button"
                  disabled={!draft.sheetsWebhookUrl.trim() || sheetTesting}
                  onClick={async () => {
                    setSheetTesting(true);
                    setSheetTestRes(null);
                    const res = await testSheetConnection(draft.sheetsWebhookUrl, phoneIdentity);
                    setSheetTestRes(res);
                    setSheetTesting(false);
                  }}
                  className="rounded-lg border border-emerald-300 bg-emerald-50 hover:bg-emerald-100 disabled:opacity-50 py-2 px-2 text-xs font-bold text-emerald-800 cursor-pointer"
                >
                  {sheetTesting ? '連線測試中…' : '🚀 測試 Sheet 連線'}
                </button>
              </div>

              {sheetTestRes && (
                <div
                  className={`rounded-lg p-2 text-xs ${
                    sheetTestRes.success
                      ? 'bg-emerald-50 text-emerald-800 border border-emerald-200'
                      : 'bg-red-50 text-red-800 border border-red-200'
                  }`}
                >
                  {sheetTestRes.message}
                </div>
              )}
            </div>
          </div>
        </div>

        {/* Footer */}
        <div className="px-4 py-3 border-t border-slate-200 bg-slate-50 flex justify-end gap-2">
          <button
            type="button"
            onClick={onDismiss}
            className="rounded-xl px-4 py-2 text-sm font-semibold text-slate-600 hover:bg-slate-200 cursor-pointer"
          >
            取消
          </button>
          <button
            type="button"
            onClick={() => {
              onSave({
                ...draft,
                customRemoteUrl:
                  draft.customRemoteUrl.trim() || 'https://crsscatlab.ddns.net:6022/v1/responses',
              });
              onDismiss();
            }}
            className="rounded-xl bg-[#4A90E2] hover:bg-blue-600 px-5 py-2 text-sm font-bold text-white cursor-pointer"
          >
            套用設定
          </button>
        </div>
      </div>
    </div>
  );
};
