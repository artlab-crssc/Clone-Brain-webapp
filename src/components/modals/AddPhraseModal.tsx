import React, { useState } from 'react';
import { X } from 'lucide-react';

interface AddPhraseModalProps {
  onDismiss: () => void;
  onAdd: (text: string, speechText: string) => void;
}

export const AddPhraseModal: React.FC<AddPhraseModalProps> = ({ onDismiss, onAdd }) => {
  const [text, setText] = useState('');
  const [speechText, setSpeechText] = useState('');

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!text.trim()) return;
    onAdd(text.trim(), speechText.trim() || text.trim());
    onDismiss();
  };

  return (
    <div
      className="fixed inset-0 z-50 bg-black/55 flex items-center justify-center p-4"
      onClick={(e) => {
        if (e.target === e.currentTarget) onDismiss();
      }}
    >
      <form
        onSubmit={handleSubmit}
        className="bg-white rounded-2xl border border-slate-200 shadow-2xl w-full max-w-md p-4 space-y-3"
      >
        <div className="flex items-center justify-between">
          <h2 className="text-base font-bold text-slate-900">➕ 新增自訂溝通卡片</h2>
          <button
            type="button"
            onClick={onDismiss}
            aria-label="關閉"
            className="w-9 h-9 rounded-full hover:bg-slate-100 flex items-center justify-center text-slate-500 cursor-pointer"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        <p className="text-xs text-slate-500">
          請輸入病友常用口語詞彙（如「我要戴眼鏡」、「拉窗簾」）：
        </p>

        <label className="block">
          <span className="text-xs font-semibold text-slate-700">卡片文字（廣東話）</span>
          <input
            type="text"
            value={text}
            onChange={(e) => setText(e.target.value)}
            placeholder="例如：我要戴眼鏡"
            autoFocus
            className="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:border-[#4A90E2] focus:outline-none"
          />
        </label>

        <label className="block">
          <span className="text-xs font-semibold text-slate-700">發聲讀音（若相同可留空）</span>
          <input
            type="text"
            value={speechText}
            onChange={(e) => setSpeechText(e.target.value)}
            placeholder="留空即按卡片文字朗讀"
            className="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:border-[#4A90E2] focus:outline-none"
          />
        </label>

        <div className="flex justify-end gap-2 pt-1">
          <button
            type="button"
            onClick={onDismiss}
            className="rounded-xl px-4 py-2 text-sm font-semibold text-slate-600 hover:bg-slate-100 cursor-pointer"
          >
            取消
          </button>
          <button
            type="submit"
            disabled={!text.trim()}
            className="rounded-xl bg-[#4A90E2] hover:bg-blue-600 disabled:opacity-45 px-5 py-2 text-sm font-bold text-white cursor-pointer"
          >
            儲存卡片
          </button>
        </div>
      </form>
    </div>
  );
};
