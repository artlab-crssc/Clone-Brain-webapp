import React, { useMemo, useRef, useState } from 'react';
import {
  CheckCircle2,
  ChevronDown,
  ChevronUp,
  ClipboardPaste,
  Download,
  Info,
  RefreshCw,
  Upload,
  UserCircle,
  X,
} from 'lucide-react';
import {
  createAmosProfile,
  createPatsyProfile,
  parseUserProfileJson,
  summarizeUserProfile,
} from '../../data/profiles';
import type { UserProfile } from '../../types/aac';

interface ProfileModalProps {
  currentProfile: UserProfile;
  onDismiss: () => void;
  onSave: (profile: UserProfile) => void;
}

const splitList = (val: string) =>
  val
    .split(/[、,，]/)
    .map((s) => s.trim())
    .filter(Boolean);

export const ProfileModal: React.FC<ProfileModalProps> = ({
  currentProfile,
  onDismiss,
  onSave,
}) => {
  const [draft, setDraft] = useState<UserProfile>(currentProfile);
  const [catchphrasesText, setCatchphrasesText] = useState(
    currentProfile.catchphrases.join('、'),
  );
  const [yesPhrasesText, setYesPhrasesText] = useState(
    currentProfile.yesPhrases.join('、'),
  );
  const [noPhrasesText, setNoPhrasesText] = useState(
    currentProfile.noPhrases.join('、'),
  );
  const [painPhrasesText, setPainPhrasesText] = useState(
    currentProfile.painPhrases.join('、'),
  );

  const [showPromptPreview, setShowPromptPreview] = useState(false);
  const [showPasteModal, setShowPasteModal] = useState(false);
  const [pasteText, setPasteText] = useState('');
  const [statusBanner, setStatusBanner] = useState<string | null>(null);

  const fileInputRef = useRef<HTMLInputElement>(null);

  const liveProfile = useMemo<UserProfile>(
    () => ({
      ...draft,
      name: draft.name.trim() || 'Patsy',
      styleDescription: draft.styleDescription.trim() || '直率、有愛心、樂於助人',
      catchphrases: splitList(catchphrasesText),
      yesPhrases: splitList(yesPhrasesText),
      noPhrases: splitList(noPhrasesText),
      painPhrases: splitList(painPhrasesText),
    }),
    [draft, catchphrasesText, yesPhrasesText, noPhrasesText, painPhrasesText],
  );

  const applyNewProfile = (p: UserProfile) => {
    setDraft(p);
    setCatchphrasesText(p.catchphrases.join('、'));
    setYesPhrasesText(p.yesPhrases.join('、'));
    setNoPhrasesText(p.noPhrases.join('、'));
    setPainPhrasesText(p.painPhrases.join('、'));
    setStatusBanner(`✅ 已成功載入「${p.sourceFileName}」！預覽已更新。`);
    onSave(p);
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = (ev) => {
      try {
        const text = String(ev.target?.result ?? '');
        const parsed = parseUserProfileJson(text, file.name);
        applyNewProfile(parsed);
      } catch (err) {
        setStatusBanner(
          `❌ JSON 解析失敗：${err instanceof Error ? err.message : String(err)}`,
        );
      }
    };
    reader.readAsText(file);
    e.target.value = '';
  };

  const handleExportProfile = () => {
    const blob = new Blob([JSON.stringify(liveProfile, null, 2)], {
      type: 'application/json;charset=utf-8',
    });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `${liveProfile.name.replace(/\s+/g, '_')}_profile.json`;
    a.click();
    URL.revokeObjectURL(url);
  };

  return (
    <div
      className="fixed inset-0 z-50 bg-black/55 flex items-center justify-center p-3"
      onClick={(e) => {
        if (e.target === e.currentTarget) onDismiss();
      }}
    >
      <div className="bg-white rounded-2xl border border-slate-200 shadow-2xl w-full max-w-xl max-h-[88vh] flex flex-col overflow-hidden">
        {/* Header */}
        <div className="px-4 py-3 border-b border-slate-200 flex items-center justify-between gap-2 bg-slate-50">
          <div className="flex items-center gap-2.5">
            <UserCircle className="w-7 h-7 text-[#4A90E2]" />
            <div>
              <h2 className="text-base sm:text-lg font-bold text-slate-900">
                👤 複製大腦計劃人物檔案
              </h2>
              <p className="text-[11px] text-slate-500">
                載入 .json 檔案設定分身性格與慣用語，點擊可預覽確認
              </p>
            </div>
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

        {/* Scrollable Body */}
        <div className="flex-1 overflow-y-auto p-4 space-y-3">
          {statusBanner && (
            <div className="rounded-xl bg-blue-50 border border-blue-200 p-2.5 flex items-center gap-2 text-xs font-semibold text-blue-900">
              <CheckCircle2 className="w-4 h-4 text-[#4A90E2] shrink-0" />
              <span>{statusBanner}</span>
            </div>
          )}

          {/* Live Preview Card */}
          <div className="rounded-xl bg-slate-100 border border-slate-200 p-3 space-y-2">
            <div className="flex items-center justify-between gap-2 flex-wrap">
              <div className="flex items-center gap-1.5 text-xs font-bold text-[#2563EB]">
                <Info className="w-4 h-4" />
                <span>目前載入的人物檔案預覽</span>
              </div>
              <span className="rounded-full bg-blue-100 px-2.5 py-0.5 text-[11px] font-medium text-blue-800">
                📄 {draft.sourceFileName}
              </span>
            </div>

            {draft.loadedTimestamp && (
              <p className="text-[11px] text-slate-500">🕒 載入時間：{draft.loadedTimestamp}</p>
            )}

            <div className="rounded-lg bg-white p-2.5 text-xs space-y-1 text-slate-700 border border-slate-200/80">
              <div>
                <span className="font-semibold text-slate-900">👤 稱謂/身份：</span>
                <span className="font-bold text-[#2563EB]">
                  {[liveProfile.name, liveProfile.gender, liveProfile.age].filter(Boolean).join('，')}
                </span>
              </div>
              {liveProfile.styleDescription && (
                <div>
                  <span className="font-semibold text-slate-900">🎭 性格風格：</span>
                  <span>{liveProfile.styleDescription}</span>
                </div>
              )}
              {liveProfile.lifeMotto && (
                <div>
                  <span className="font-semibold text-slate-900">🌟 人生座右銘：</span>
                  <span>「{liveProfile.lifeMotto}」</span>
                </div>
              )}
              {(liveProfile.painPhrases.length > 0 || liveProfile.fatiguePhrases.length > 0) && (
                <div>
                  <span className="font-semibold text-slate-900">🩺 身體感知專詞：</span>
                  <span>
                    {[
                      liveProfile.painPhrases.length ? `痛：${liveProfile.painPhrases.join('、')}` : '',
                      liveProfile.fatiguePhrases.length ? `疲憊：${liveProfile.fatiguePhrases.join('、')}` : '',
                    ]
                      .filter(Boolean)
                      .join(' | ')}
                  </span>
                </div>
              )}
              {liveProfile.dislikedPhrases.length > 0 && (
                <div className="text-red-600">
                  <span className="font-semibold">🚫 嚴禁忌諱詞：</span>
                  <span>{liveProfile.dislikedPhrases.join('、')}</span>
                </div>
              )}
              {Object.keys(liveProfile.relationshipsSummary).length > 0 && (
                <div>
                  <span className="font-semibold text-slate-900">👥 親屬對象：</span>
                  <span>
                    {Object.keys(liveProfile.relationshipsSummary).join('、')} (
                    {Object.keys(liveProfile.relationshipsSummary).length} 個設定)
                  </span>
                </div>
              )}
            </div>

            <button
              type="button"
              onClick={() => setShowPromptPreview((v) => !v)}
              className="w-full py-1.5 text-xs font-semibold text-[#2563EB] hover:bg-blue-50 rounded-lg flex items-center justify-center gap-1 cursor-pointer"
            >
              <span>
                {showPromptPreview
                  ? '收合傳給 LLM 的完整 11 領域 Prompt 預覽'
                  : '展開傳給 LLM 的完整 11 領域 Prompt 預覽'}
              </span>
              {showPromptPreview ? <ChevronUp className="w-4 h-4" /> : <ChevronDown className="w-4 h-4" />}
            </button>

            {showPromptPreview && (
              <pre className="rounded-lg bg-white border border-slate-200 p-2.5 text-[11px] font-mono text-slate-700 whitespace-pre-wrap max-h-48 overflow-y-auto">
                {summarizeUserProfile(liveProfile)}
              </pre>
            )}
          </div>

          {/* Import / Paste / Export Actions */}
          <input
            ref={fileInputRef}
            type="file"
            accept=".json,application/json"
            onChange={handleFileChange}
            className="hidden"
          />
          <div className="grid grid-cols-3 gap-2">
            <button
              type="button"
              onClick={() => fileInputRef.current?.click()}
              className="rounded-xl bg-[#4A90E2] hover:bg-blue-600 text-white text-xs font-bold py-2.5 px-2 flex items-center justify-center gap-1.5 cursor-pointer"
            >
              <Upload className="w-4 h-4" />
              <span>載入 .JSON</span>
            </button>
            <button
              type="button"
              onClick={() => {
                setPasteText('');
                setShowPasteModal(true);
              }}
              className="rounded-xl border border-slate-300 bg-white hover:bg-slate-50 text-slate-800 text-xs font-semibold py-2.5 px-2 flex items-center justify-center gap-1.5 cursor-pointer"
            >
              <ClipboardPaste className="w-4 h-4" />
              <span>貼上 JSON</span>
            </button>
            <button
              type="button"
              onClick={handleExportProfile}
              className="rounded-xl border border-slate-300 bg-white hover:bg-slate-50 text-slate-800 text-xs font-semibold py-2.5 px-2 flex items-center justify-center gap-1.5 cursor-pointer"
            >
              <Download className="w-4 h-4" />
              <span>匯出 JSON</span>
            </button>
          </div>

          {/* Presets */}
          <div className="flex items-center justify-between gap-2 text-xs">
            <button
              type="button"
              onClick={() => applyNewProfile(createPatsyProfile())}
              className="inline-flex items-center gap-1 text-[#2563EB] font-semibold hover:underline cursor-pointer py-1"
            >
              <RefreshCw className="w-3.5 h-3.5" />
              <span>載入 Patsy 範例 (11 領域)</span>
            </button>
            <button
              type="button"
              onClick={() => applyNewProfile(createAmosProfile())}
              className="text-slate-500 hover:text-slate-800 hover:underline cursor-pointer py-1"
            >
              恢復 Amos 預設
            </button>
          </div>

          <hr className="border-slate-200" />

          {/* Editable Fields */}
          <p className="text-xs font-bold text-slate-800">✏️ 欄位微調（可直接手動編輯）：</p>

          <div className="grid grid-cols-3 gap-2">
            <label className="col-span-2 block">
              <span className="text-[11px] font-semibold text-slate-600">名稱 / 暱稱</span>
              <input
                type="text"
                value={draft.name}
                onChange={(e) => setDraft({ ...draft, name: e.target.value })}
                className="mt-0.5 w-full rounded-lg border border-slate-300 px-2.5 py-2 text-sm focus:border-[#4A90E2] focus:outline-none"
              />
            </label>
            <label className="block">
              <span className="text-[11px] font-semibold text-slate-600">年齡</span>
              <input
                type="text"
                value={draft.age}
                onChange={(e) => setDraft({ ...draft, age: e.target.value })}
                className="mt-0.5 w-full rounded-lg border border-slate-300 px-2.5 py-2 text-sm focus:border-[#4A90E2] focus:outline-none"
              />
            </label>
          </div>

          <label className="block">
            <span className="text-[11px] font-semibold text-slate-600">性格風格描述</span>
            <input
              type="text"
              value={draft.styleDescription}
              onChange={(e) => setDraft({ ...draft, styleDescription: e.target.value })}
              placeholder="例如：直率、有愛心、樂於助人"
              className="mt-0.5 w-full rounded-lg border border-slate-300 px-2.5 py-2 text-sm focus:border-[#4A90E2] focus:outline-none"
            />
          </label>

          <label className="block">
            <span className="text-[11px] font-semibold text-slate-600">常用口頭禪（頓號分隔）</span>
            <input
              type="text"
              value={catchphrasesText}
              onChange={(e) => setCatchphrasesText(e.target.value)}
              className="mt-0.5 w-full rounded-lg border border-slate-300 px-2.5 py-2 text-sm focus:border-[#4A90E2] focus:outline-none"
            />
          </label>

          <label className="block">
            <span className="text-[11px] font-semibold text-slate-600">應承/同意常用語（頓號分隔）</span>
            <input
              type="text"
              value={yesPhrasesText}
              onChange={(e) => setYesPhrasesText(e.target.value)}
              className="mt-0.5 w-full rounded-lg border border-slate-300 px-2.5 py-2 text-sm focus:border-[#4A90E2] focus:outline-none"
            />
          </label>

          <label className="block">
            <span className="text-[11px] font-semibold text-slate-600">拒絕/反對常用語（頓號分隔）</span>
            <input
              type="text"
              value={noPhrasesText}
              onChange={(e) => setNoPhrasesText(e.target.value)}
              className="mt-0.5 w-full rounded-lg border border-slate-300 px-2.5 py-2 text-sm focus:border-[#4A90E2] focus:outline-none"
            />
          </label>

          <label className="block">
            <span className="text-[11px] font-semibold text-slate-600">身體不適/疼痛表述（頓號分隔）</span>
            <input
              type="text"
              value={painPhrasesText}
              onChange={(e) => setPainPhrasesText(e.target.value)}
              className="mt-0.5 w-full rounded-lg border border-slate-300 px-2.5 py-2 text-sm focus:border-[#4A90E2] focus:outline-none"
            />
          </label>
        </div>

        {/* Footer */}
        <div className="px-4 py-3 border-t border-slate-200 bg-slate-50 flex justify-end gap-2">
          <button
            type="button"
            onClick={onDismiss}
            className="rounded-xl px-4 py-2 text-sm font-semibold text-slate-600 hover:bg-slate-200 cursor-pointer"
          >
            關閉
          </button>
          <button
            type="button"
            onClick={() => {
              onSave(liveProfile);
              onDismiss();
            }}
            className="rounded-xl bg-[#4A90E2] hover:bg-blue-600 px-5 py-2 text-sm font-bold text-white cursor-pointer"
          >
            儲存並套用
          </button>
        </div>
      </div>

      {/* Paste JSON Sub-modal */}
      {showPasteModal && (
        <div className="fixed inset-0 z-[60] bg-black/50 flex items-center justify-center p-4">
          <div className="bg-white rounded-2xl border border-slate-200 shadow-2xl w-full max-w-md p-4 space-y-3">
            <h3 className="text-base font-bold text-slate-900">📋 貼上人物 Profile JSON 文本</h3>
            <p className="text-xs text-slate-500">
              支援完整 11 領域格式（domain_1_identity、domain_2_personality 等）或簡易 JSON：
            </p>
            <textarea
              value={pasteText}
              onChange={(e) => setPasteText(e.target.value)}
              placeholder="請在此貼上 JSON 內容..."
              rows={7}
              className="w-full rounded-xl border border-slate-300 p-2.5 text-xs font-mono focus:border-[#4A90E2] focus:outline-none"
            />
            <div className="flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setShowPasteModal(false)}
                className="rounded-xl px-3.5 py-2 text-xs font-semibold text-slate-600 hover:bg-slate-100 cursor-pointer"
              >
                取消
              </button>
              <button
                type="button"
                onClick={() => {
                  try {
                    const parsed = parseUserProfileJson(pasteText.trim(), '手動貼上之設定.json');
                    applyNewProfile(parsed);
                    setShowPasteModal(false);
                  } catch (err) {
                    alert(`JSON 格式無效: ${err instanceof Error ? err.message : String(err)}`);
                  }
                }}
                className="rounded-xl bg-[#4A90E2] hover:bg-blue-600 px-4 py-2 text-xs font-bold text-white cursor-pointer"
              >
                解析並載入
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
