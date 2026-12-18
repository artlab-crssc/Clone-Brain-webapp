import React from 'react';
import { Volume2 } from 'lucide-react';
import type { CandidateReply } from '../types/aac';

interface CandidateReplyCardProps {
  candidate: CandidateReply;
  fontSizePx: number;
  isSpeakingThis: boolean;
  onSelect: (candidate: CandidateReply) => void;
}

const STANCE_STYLES: Array<{ bg: string; border: string; text: string; pill: string }> = [
  { bg: '#D4EDDA', border: '#A3C4B5', text: '#155724', pill: 'rgba(163, 196, 181, 0.55)' },
  { bg: '#E8F5E9', border: '#C8E6C9', text: '#2E7D32', pill: 'rgba(200, 230, 201, 0.65)' },
  { bg: '#FFF3CD', border: '#FFE082', text: '#856404', pill: 'rgba(255, 224, 130, 0.65)' },
  { bg: '#F8D7DA', border: '#F5A9A9', text: '#721C24', pill: 'rgba(245, 169, 169, 0.55)' },
  { bg: '#F5C6CB', border: '#E88A8A', text: '#491217', pill: 'rgba(232, 138, 138, 0.55)' },
];

export const CandidateReplyCard: React.FC<CandidateReplyCardProps> = ({
  candidate,
  fontSizePx,
  isSpeakingThis,
  onSelect,
}) => {
  const palette = candidate.isError
    ? { bg: '#E8E8E8', border: '#B0B0B0', text: '#555555', pill: 'rgba(176,176,176,0.45)' }
    : (STANCE_STYLES[candidate.index] ?? STANCE_STYLES[2]);

  const badgeSize = Math.max(10, fontSizePx - 5);

  return (
    <button
      type="button"
      disabled={candidate.isError}
      onClick={() => onSelect(candidate)}
      style={{
        backgroundColor: palette.bg,
        borderColor: isSpeakingThis ? '#2563EB' : palette.border,
        color: palette.text,
      }}
      className={`w-full flex-1 rounded-xl border-2 px-3 py-1.5 text-left flex items-center justify-between gap-2 shadow-xs transition-transform active:scale-[0.99] cursor-pointer disabled:cursor-not-allowed ${
        isSpeakingThis ? 'ring-2 ring-blue-500/60' : 'hover:brightness-[0.98]'
      }`}
    >
      <div className="flex-1 min-w-0">
        <div className="flex items-center gap-2 mb-0.5">
          <span
            style={{ backgroundColor: palette.pill, fontSize: `${badgeSize}px` }}
            className="inline-block rounded px-1.5 py-0.5 font-bold leading-none"
          >
            {candidate.stanceLabel}
          </span>
          {isSpeakingThis && (
            <span
              style={{ fontSize: `${badgeSize}px` }}
              className="font-bold text-blue-700 animate-pulse"
            >
              🔊 播放中…
            </span>
          )}
        </div>
        <p
          style={{
            fontSize: `${fontSizePx}px`,
            lineHeight: `${Math.round(fontSizePx * 1.28)}px`,
          }}
          className="font-semibold break-words"
        >
          {candidate.text}
        </p>
      </div>

      <span
        aria-hidden="true"
        className="w-10 h-10 shrink-0 rounded-full flex items-center justify-center hover:bg-black/5"
      >
        <Volume2 className={`w-5 h-5 ${isSpeakingThis ? 'text-blue-700' : ''}`} />
      </span>
    </button>
  );
};
