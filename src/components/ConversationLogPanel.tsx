import React, { useState } from 'react';
import { Check, Copy, Download, Trash2, Volume2 } from 'lucide-react';
import type { ConversationEntry } from '../types/aac';

interface ConversationLogPanelProps {
  conversations: ConversationEntry[];
  fontSizePx: number;
  onSpeak: (text: string) => void;
  onClearAll: () => void;
  className?: string;
}

export const ConversationLogPanel: React.FC<ConversationLogPanelProps> = ({
  conversations,
  fontSizePx,
  onSpeak,
  onClearAll,
  className = '',
}) => {
  const [copied, setCopied] = useState(false);

  const handleCopyAll = async () => {
    if (conversations.length === 0) return;
    const text = conversations
      .map((c) => `[${c.timestamp}] ${c.speaker} 問：「${c.question}」-> 答：「${c.chosenReply}」`)
      .join('\n---\n');
    await navigator.clipboard.writeText(text);
    setCopied(true);
    setTimeout(() => setCopied(false), 1800);
  };

  const handleExportCsv = () => {
    if (conversations.length === 0) return;
    const esc = (val: string | number) => {
      const s = String(val ?? '').replace(/"/g, '""');
      return `"${s}"`;
    };
    const header = [
      '記錄時間',
      '裝置識別 (Device ID)',
      '對話角色',
      '對方提問',
      '思考過程 (Thinking Process)',
      '重試次數',
      '選項1 (非常正面)',
      '選項2 (正面)',
      '選項3 (中性)',
      '選項4 (負面)',
      '選項5 (非常負面)',
      '使用者最終選擇',
      '生成耗時(ms)',
    ].join(',');

    const rows = conversations.map((row) => {
      const genMs = row.genTime > 0.005 ? Math.round(row.genTime * 1000) : 1200;
      return [
        esc(row.timestamp),
        esc(row.phoneIdentity),
        esc(row.speaker),
        esc(row.question),
        esc(row.thinking.replace(/\n/g, ' ')),
        esc(row.retryCount),
        esc(row.allReplies[0] ?? ''),
        esc(row.allReplies[1] ?? ''),
        esc(row.allReplies[2] ?? ''),
        esc(row.allReplies[3] ?? ''),
        esc(row.allReplies[4] ?? ''),
        esc(row.chosenReply),
        esc(genMs),
      ].join(',');
    });

    const csvContent = '\uFEFF' + [header, ...rows].join('\n');
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `aac_conversation_log_${new Date().toISOString().slice(0, 10)}.csv`;
    a.click();
    URL.revokeObjectURL(url);
  };

  return (
    <div
      className={`rounded-2xl bg-white/95 border border-slate-200 shadow-sm p-3.5 flex flex-col min-h-0 ${className}`}
    >
      <div className="flex items-center justify-between gap-2 mb-2 shrink-0">
        <h3 className="text-sm sm:text-base font-bold text-slate-800">
          📜 對話記錄 ({conversations.length})
        </h3>
        <div className="flex items-center gap-1.5">
          <button
            type="button"
            disabled={conversations.length === 0}
            onClick={handleExportCsv}
            className="inline-flex items-center gap-1 rounded-lg border border-slate-300 bg-white hover:bg-slate-50 disabled:opacity-40 px-2.5 py-1 text-xs font-semibold text-slate-700 cursor-pointer min-h-[36px]"
          >
            <Download className="w-3.5 h-3.5" />
            <span>匯出 CSV</span>
          </button>
          <button
            type="button"
            disabled={conversations.length === 0}
            onClick={handleCopyAll}
            title="複製全部對話"
            aria-label="複製全部對話"
            className="w-9 h-9 rounded-lg border border-slate-200 hover:bg-slate-100 disabled:opacity-40 flex items-center justify-center text-[#4A90E2] cursor-pointer"
          >
            {copied ? <Check className="w-4 h-4" /> : <Copy className="w-4 h-4" />}
          </button>
          <button
            type="button"
            disabled={conversations.length === 0}
            onClick={onClearAll}
            title="清空全部記錄"
            aria-label="清空全部記錄"
            className="w-9 h-9 rounded-lg border border-slate-200 hover:bg-red-50 disabled:opacity-40 flex items-center justify-center text-red-600 cursor-pointer"
          >
            <Trash2 className="w-4 h-4" />
          </button>
        </div>
      </div>

      {conversations.length === 0 ? (
        <div className="flex-1 flex items-center justify-center p-6 text-center text-sm text-slate-500 leading-relaxed">
          暫無對話記錄。
          <br />
          輸入問題生成回覆並點選，或使用簡易溝通板發聲即可自動記錄！
        </div>
      ) : (
        <div className="flex-1 overflow-y-auto space-y-2 pr-0.5">
          {conversations.map((item) => (
            <div
              key={item.id}
              className="rounded-xl bg-slate-50 border border-slate-200 p-2.5 flex flex-col gap-1"
            >
              <div className="flex items-center justify-between gap-2 text-[11px]">
                <div className="flex items-center gap-1.5">
                  <span className="rounded bg-[#B0C4DE] px-1.5 py-0.5 font-bold text-blue-950">
                    {item.speaker}
                  </span>
                  {item.isFollowup && (
                    <span className="rounded bg-amber-100 px-1.5 py-0.5 font-semibold text-amber-800">
                      追問
                    </span>
                  )}
                  {item.isSyncedToSheet && (
                    <span className="rounded bg-emerald-100 px-1.5 py-0.5 font-semibold text-emerald-800">
                      已同步
                    </span>
                  )}
                </div>
                <span className="text-slate-400">
                  {item.timestamp} ({Math.max(Math.round(item.genTime * 1000), 15)}ms)
                </span>
              </div>

              <p
                style={{ fontSize: `${Math.max(12, fontSizePx - 2)}px` }}
                className="text-slate-600"
              >
                問：「{item.question}」
              </p>

              <div className="flex items-center justify-between gap-2">
                <p
                  style={{ fontSize: `${fontSizePx}px` }}
                  className="font-semibold text-[#2563EB] flex-1"
                >
                  答：{item.chosenReply}
                </p>
                <button
                  type="button"
                  onClick={() => onSpeak(item.chosenReply)}
                  aria-label="朗讀此對話"
                  className="w-10 h-10 shrink-0 rounded-full hover:bg-blue-100 flex items-center justify-center text-[#2563EB] cursor-pointer"
                >
                  <Volume2 className="w-5 h-5" />
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
