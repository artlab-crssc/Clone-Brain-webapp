import React, { useState } from 'react';
import { Brain, Check, Copy } from 'lucide-react';

interface ThinkingProcessPanelProps {
  thinkingText: string;
  fontSizePx: number;
  className?: string;
}

export const ThinkingProcessPanel: React.FC<ThinkingProcessPanelProps> = ({
  thinkingText,
  fontSizePx,
  className = '',
}) => {
  const [copied, setCopied] = useState(false);

  const handleCopy = async () => {
    if (!thinkingText) return;
    await navigator.clipboard.writeText(thinkingText);
    setCopied(true);
    setTimeout(() => setCopied(false), 1800);
  };

  return (
    <div
      className={`rounded-2xl bg-white/95 border border-slate-200 shadow-sm p-3.5 flex flex-col min-h-0 ${className}`}
    >
      <div className="flex items-center justify-between gap-2 mb-2 shrink-0">
        <div className="flex items-center gap-2">
          <Brain className="w-5 h-5 text-[#4A90E2]" />
          <h3 className="text-sm sm:text-base font-bold text-slate-800">
            🧠 思考過程 (廣東話數碼分身分析)
          </h3>
        </div>
        {thinkingText && (
          <button
            type="button"
            onClick={handleCopy}
            className="inline-flex items-center gap-1 rounded-lg border border-slate-200 bg-slate-50 hover:bg-slate-100 px-2.5 py-1 text-xs font-semibold text-[#4A90E2] cursor-pointer min-h-[36px]"
          >
            {copied ? <Check className="w-3.5 h-3.5" /> : <Copy className="w-3.5 h-3.5" />}
            <span>{copied ? '已複製' : '複製'}</span>
          </button>
        )}
      </div>

      {!thinkingText ? (
        <div className="flex-1 flex items-center justify-center p-4 text-center text-sm text-slate-500 leading-relaxed">
          點擊「生成回覆」後，AI 數碼分身將喺呢度展示深入嘅廣東話思維分析鏈（包括關係語氣、性格取向、回覆視角策略）。
        </div>
      ) : (
        <div
          style={{
            fontSize: `${Math.max(13, fontSizePx - 1)}px`,
            lineHeight: `${Math.max(20, fontSizePx + 6)}px`,
          }}
          className="flex-1 overflow-y-auto rounded-xl bg-slate-50 border border-slate-200/80 p-3 text-slate-700 whitespace-pre-wrap"
        >
          {thinkingText}
        </div>
      )}
    </div>
  );
};
