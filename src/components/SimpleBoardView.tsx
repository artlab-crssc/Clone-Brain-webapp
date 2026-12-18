import React, { useRef, useState } from 'react';
import { Plus, Star, Trash2 } from 'lucide-react';
import {
  BOARD_CATEGORIES,
  CAT_CORE,
  CAT_CUSTOM,
  CAT_EMERGENCY,
  CAT_FAVORITES,
  CLARIFY_PHRASES,
  CORE_STARTER_PHRASES,
  EMERGENCY_PHRASES,
  FEELINGS_PHRASES,
  getAllDefaultPhrases,
  MEDICAL_PHRASES,
  PHYSICAL_PHRASES,
} from '../data/simpleBoardData';
import type { BoardPhrase } from '../types/aac';
import { BoardIcon } from './BoardIcon';
import { HeaderBar } from './HeaderBar';

interface SimpleBoardViewProps {
  boardScale: number;
  favorites: string[];
  customPhrases: BoardPhrase[];
  statusMessage: string;
  onChangeBoardScale: (delta: number) => void;
  onToggleFavorite: (phraseId: string) => void;
  onDeleteCustomPhrase: (phraseId: string) => void;
  onPhraseClick: (phrase: BoardPhrase, categoryName: string) => void;
  onOpenAddCustom: () => void;
  onOpenProfile: () => void;
  onOpenSettings: () => void;
  onOpenHistory: () => void;
  onOpenDisclaimer: () => void;
  onBackToModules: () => void;
}

const QUICK_ACCESS_ITEMS: Array<{
  phrase: BoardPhrase;
  label: string;
  bg: string;
  border: string;
}> = [
  {
    phrase: {
      id: 'quick_yes',
      text: '係',
      category: '即時應答',
      iconKey: 'thumb_up',
      cardColor: '#DCFCE7',
      borderColor: '#15803D',
    },
    label: '望右 · 係',
    bg: '#DCFCE7',
    border: '#15803D',
  },
  {
    phrase: {
      id: 'quick_no',
      text: '唔係',
      category: '即時應答',
      iconKey: 'thumb_down',
      cardColor: '#FEE2E2',
      borderColor: '#DC2626',
    },
    label: '望左 · 唔係',
    bg: '#FEE2E2',
    border: '#DC2626',
  },
  {
    phrase: {
      id: 'quick_dont_know',
      text: '我唔知',
      category: '即時應答',
      iconKey: 'help_outline',
      cardColor: '#F8FAFC',
      borderColor: '#334155',
    },
    label: '望上 · 我唔知',
    bg: '#F8FAFC',
    border: '#334155',
  },
  {
    phrase: {
      id: 'quick_pain',
      text: '痛',
      category: '即時應答',
      iconKey: 'warning',
      cardColor: '#FFEDD5',
      borderColor: '#C2410C',
    },
    label: '痛！',
    bg: '#FFEDD5',
    border: '#C2410C',
  },
  {
    phrase: {
      id: 'quick_help',
      text: '幫我',
      category: '即時應答',
      iconKey: 'pan_tool',
      cardColor: '#E0F2FE',
      borderColor: '#0284C7',
    },
    label: '幫我',
    bg: '#E0F2FE',
    border: '#0284C7',
  },
];

export const SimpleBoardView: React.FC<SimpleBoardViewProps> = ({
  boardScale,
  favorites,
  customPhrases,
  statusMessage,
  onChangeBoardScale,
  onToggleFavorite,
  onDeleteCustomPhrase,
  onPhraseClick,
  onOpenAddCustom,
  onOpenProfile,
  onOpenSettings,
  onOpenHistory,
  onOpenDisclaimer,
  onBackToModules,
}) => {
  const [selectedCategory, setSelectedCategory] = useState<string>(CAT_CORE);
  const [lastClickedId, setLastClickedId] = useState<string | null>(null);
  const longPressTimerRef = useRef<number | null>(null);
  const longPressTriggeredRef = useRef(false);

  const phrasesToDisplay: BoardPhrase[] = (() => {
    switch (selectedCategory) {
      case CAT_CORE:
        return CORE_STARTER_PHRASES;
      case '生理同舒適':
        return PHYSICAL_PHRASES;
      case '醫療同痛楚':
        return MEDICAL_PHRASES;
      case '幫手同澄清':
        return CLARIFY_PHRASES;
      case '感受同社交':
        return FEELINGS_PHRASES;
      case CAT_EMERGENCY:
        return EMERGENCY_PHRASES;
      case CAT_FAVORITES: {
        const all = [...getAllDefaultPhrases(), ...customPhrases];
        return all.filter((p) => favorites.includes(p.id));
      }
      case CAT_CUSTOM:
        return customPhrases;
      default:
        return CORE_STARTER_PHRASES;
    }
  })();

  const startLongPress = (id: string) => {
    longPressTriggeredRef.current = false;
    longPressTimerRef.current = window.setTimeout(() => {
      longPressTriggeredRef.current = true;
      onToggleFavorite(id);
      if (navigator.vibrate) navigator.vibrate(40);
    }, 550);
  };

  const cancelLongPress = () => {
    if (longPressTimerRef.current !== null) {
      clearTimeout(longPressTimerRef.current);
      longPressTimerRef.current = null;
    }
  };

  const cardHeight = Math.min(130, Math.max(72, Math.round(78 * boardScale)));
  const fontSize = Math.min(28, Math.max(15, Math.round(16.5 * boardScale)));
  const iconSize = Math.min(44, Math.max(24, Math.round(28 * boardScale)));
  const iconBoxSize = Math.min(56, Math.max(36, Math.round(42 * boardScale)));

  return (
    <div className="flex-1 flex flex-col gap-2 max-w-6xl w-full mx-auto px-2.5 py-2 min-h-0">
      <HeaderBar
        title="簡易溝通板"
        showSwitchHome
        onOpenProfile={onOpenProfile}
        onOpenSettings={onOpenSettings}
        onOpenHistory={onOpenHistory}
        onOpenDisclaimer={onOpenDisclaimer}
        onSwitchHome={onBackToModules}
        rightExtra={
          <div className="inline-flex items-center rounded-lg bg-slate-100 border border-slate-300 p-0.5 gap-1">
            <button
              type="button"
              onClick={() => onChangeBoardScale(-0.15)}
              className="rounded bg-slate-200 hover:bg-slate-300 px-2 py-0.5 text-[11px] font-bold text-slate-900 cursor-pointer min-h-[28px]"
              aria-label="縮小溝通板"
            >
              A-
            </button>
            <span className="text-[11px] font-bold text-emerald-700 px-1">
              {Math.round(boardScale * 100)}%
            </span>
            <button
              type="button"
              onClick={() => onChangeBoardScale(0.15)}
              className="rounded bg-slate-200 hover:bg-slate-300 px-2 py-0.5 text-[11px] font-bold text-slate-900 cursor-pointer min-h-[28px]"
              aria-label="放大溝通板"
            >
              A+
            </button>
          </div>
        }
      />

      {/* Persistent Quick-Access Bar */}
      <div className="rounded-xl bg-white/95 border-2 border-slate-800 p-1.5 shadow-sm">
        <div className="grid grid-cols-5 gap-1.5">
          {QUICK_ACCESS_ITEMS.map((item) => (
            <button
              key={item.phrase.id}
              type="button"
              onClick={() => {
                setLastClickedId(item.phrase.id);
                onPhraseClick(item.phrase, '即時應答');
              }}
              style={{
                backgroundColor: item.bg,
                borderColor: item.border,
                minHeight: `${Math.min(54, Math.max(40, Math.round(42 * boardScale)))}px`,
                fontSize: `${Math.min(18, Math.max(12, Math.round(13 * boardScale)))}px`,
              }}
              className="rounded-lg border-2 font-black text-black flex items-center justify-center px-1 text-center cursor-pointer active:scale-95 transition-transform"
            >
              {item.label}
            </button>
          ))}
        </div>
      </div>

      {/* Category Selector Tabs */}
      <div className="flex items-center gap-1.5 overflow-x-auto no-scrollbar py-0.5 shrink-0">
        {BOARD_CATEGORIES.map((cat) => {
          const isSelected = cat === selectedCategory;
          const label =
            cat === CAT_FAVORITES
              ? `⭐ 我的最愛 (${favorites.length})`
              : cat === CAT_CUSTOM
                ? `➕ 自訂 (${customPhrases.length})`
                : cat === CAT_CORE
                  ? '🌟 核心首頁'
                  : cat === CAT_EMERGENCY
                    ? '🚨 緊急求助'
                    : cat;

          const activeBg =
            cat === CAT_EMERGENCY
              ? 'bg-red-600 border-red-700 text-white'
              : 'bg-[#4A90E2] border-[#2563EB] text-white';

          return (
            <button
              key={cat}
              type="button"
              onClick={() => setSelectedCategory(cat)}
              className={`shrink-0 rounded-full border-2 px-3 py-1.5 text-xs sm:text-sm font-bold cursor-pointer min-h-[38px] transition-colors ${
                isSelected
                  ? activeBg
                  : 'bg-white border-slate-800 text-slate-900 hover:bg-slate-100'
              }`}
            >
              {label}
            </button>
          );
        })}

        <button
          type="button"
          onClick={onOpenAddCustom}
          className="shrink-0 inline-flex items-center gap-1 rounded-lg bg-emerald-50 hover:bg-emerald-100 border-2 border-emerald-600 px-3 py-1.5 text-xs sm:text-sm font-black text-emerald-800 cursor-pointer min-h-[38px]"
        >
          <Plus className="w-4 h-4" />
          <span>新增詞彙</span>
        </button>
      </div>

      {/* Status Bar */}
      <div className="rounded-lg bg-white/95 border border-slate-200 px-3 py-1 flex items-center justify-between text-xs">
        <span className="font-medium text-slate-800 truncate">{statusMessage}</span>
        <span className="text-slate-500 shrink-0 ml-2">共 {phrasesToDisplay.length} 項</span>
      </div>

      {/* Phrases Grid */}
      <div className="flex-1 overflow-y-auto min-h-0 pb-2">
        {phrasesToDisplay.length === 0 ? (
          <div className="h-full min-h-[200px] flex flex-col items-center justify-center text-center bg-white/85 rounded-2xl border border-slate-200 p-6">
            <p className="text-base font-bold text-slate-800">
              {selectedCategory === CAT_FAVORITES ? '⭐ 暫無最愛項目' : '➕ 暫無自訂項目'}
            </p>
            <p className="mt-1 text-xs sm:text-sm text-slate-500">
              {selectedCategory === CAT_FAVORITES
                ? '在任何詞彙卡右上角點擊星號 ⭐（或長按卡片）即可加入「我的最愛」！'
                : '點擊上方「新增詞彙」即可輸入專屬生活詞彙！'}
            </p>
            {selectedCategory === CAT_CUSTOM && (
              <button
                type="button"
                onClick={onOpenAddCustom}
                className="mt-3 inline-flex items-center gap-1.5 rounded-xl bg-[#4A90E2] hover:bg-blue-600 text-white text-sm font-bold px-4 py-2.5 cursor-pointer"
              >
                <Plus className="w-4 h-4" />
                <span>立即新增自訂詞彙</span>
              </button>
            )}
          </div>
        ) : (
          <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-2">
            {phrasesToDisplay.map((phrase) => {
              const isStarred = favorites.includes(phrase.id);
              const isJustClicked = lastClickedId === phrase.id;
              const strokeColor = isJustClicked ? '#2563EB' : (phrase.borderColor ?? '#1E293B');
              const cardBg = isJustClicked ? '#BAE6FD' : (phrase.cardColor ?? '#FFFFFF');

              return (
                <div
                  key={phrase.id}
                  role="button"
                  tabIndex={0}
                  onClick={() => {
                    if (longPressTriggeredRef.current) return;
                    setLastClickedId(phrase.id);
                    onPhraseClick(phrase, selectedCategory);
                  }}
                  onKeyDown={(e) => {
                    if (e.key === 'Enter' || e.key === ' ') {
                      e.preventDefault();
                      setLastClickedId(phrase.id);
                      onPhraseClick(phrase, selectedCategory);
                    }
                  }}
                  onTouchStart={() => startLongPress(phrase.id)}
                  onTouchEnd={cancelLongPress}
                  onTouchCancel={cancelLongPress}
                  style={{
                    minHeight: `${cardHeight}px`,
                    backgroundColor: cardBg,
                    borderColor: strokeColor,
                  }}
                  className="relative rounded-xl border-[2.5px] shadow-sm flex items-center pl-2.5 pr-12 py-2 cursor-pointer select-none active:scale-[0.98] transition-all"
                >
                  {/* Icon Box */}
                  <div
                    style={{
                      width: `${iconBoxSize}px`,
                      height: `${iconBoxSize}px`,
                      borderColor: strokeColor,
                    }}
                    className="shrink-0 rounded-lg bg-white border-[1.5px] flex items-center justify-center mr-2.5"
                  >
                    <BoardIcon
                      iconKey={phrase.iconKey}
                      size={iconSize}
                      color={phrase.category === CAT_EMERGENCY ? '#B91C1C' : strokeColor}
                    />
                  </div>

                  {/* Pure Black WCAG AAA Text */}
                  <span
                    style={{
                      fontSize: `${fontSize}px`,
                      lineHeight: `${Math.round(fontSize * 1.25)}px`,
                    }}
                    className="font-black text-black break-words flex-1"
                  >
                    {phrase.text}
                  </span>

                  {/* Top-Right Action Controls (48x48px accessible hitboxes) */}
                  <div
                    className="absolute top-0.5 right-0.5 flex items-center"
                    onClick={(e) => e.stopPropagation()}
                  >
                    {phrase.isCustom && (
                      <button
                        type="button"
                        onClick={() => onDeleteCustomPhrase(phrase.id)}
                        aria-label="刪除自訂卡片"
                        className="w-11 h-11 rounded-full hover:bg-red-100 flex items-center justify-center text-red-500 cursor-pointer"
                      >
                        <Trash2 className="w-5 h-5" />
                      </button>
                    )}
                    <button
                      type="button"
                      onClick={() => onToggleFavorite(phrase.id)}
                      aria-label={isStarred ? '從我的最愛移除' : '加到我的最愛'}
                      className="w-12 h-12 rounded-full hover:bg-amber-100/70 flex items-center justify-center cursor-pointer"
                    >
                      <Star
                        className={`w-6 h-6 ${
                          isStarred ? 'fill-amber-500 text-amber-600' : 'text-slate-400'
                        }`}
                      />
                    </button>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </div>
    </div>
  );
};
