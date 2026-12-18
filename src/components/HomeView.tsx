import React from 'react';
import {
  ArrowRight,
  Brain,
  Grid,
  History,
  Info,
  Settings,
  Sparkles,
  UserCircle,
} from 'lucide-react';
import type { AppModule, AppSettings, UserProfile } from '../types/aac';
import { HeaderBar } from './HeaderBar';

interface HomeViewProps {
  onSelectModule: (mod: AppModule) => void;
  onOpenProfile: () => void;
  onOpenSettings: () => void;
  onOpenHistory: () => void;
  onOpenDisclaimer: () => void;
  phoneIdentity: string;
  userProfile: UserProfile;
  settings: AppSettings;
}

export const HomeView: React.FC<HomeViewProps> = ({
  onSelectModule,
  onOpenProfile,
  onOpenSettings,
  onOpenHistory,
  onOpenDisclaimer,
  phoneIdentity,
  userProfile,
  settings,
}) => {
  const isGeminiReady =
    settings.backendType === 'GEMINI_DIRECT' && Boolean(settings.geminiApiKey.trim());

  const engineLabel =
    settings.backendType === 'GEMINI_DIRECT'
      ? isGeminiReady
        ? `Gemini (${settings.geminiModel})`
        : 'Gemini（未輸入 API Key）'
      : settings.backendType === 'CUSTOM_REMOTE_API'
        ? '遠程伺服器 API'
        : '純本機離線引擎';

  return (
    <div className="flex-1 flex flex-col gap-3.5 max-w-4xl w-full mx-auto px-3 py-3">
      <HeaderBar
        title="複製大腦計劃"
        subtitle="廣東話 AAC 輔助溝通系統平台"
        onOpenProfile={onOpenProfile}
        onOpenSettings={onOpenSettings}
        onOpenHistory={onOpenHistory}
        onOpenDisclaimer={onOpenDisclaimer}
        rightExtra={
          <span className="inline-flex items-center gap-1 rounded-full bg-emerald-50 border border-emerald-600/40 px-2 py-0.5 text-[10px] font-bold text-emerald-800">
            👤 {userProfile.name}
          </span>
        }
      />

      {/* Two Large Prominent Module Cards */}
      <div className="flex-1 grid grid-cols-1 md:grid-cols-2 gap-3.5 min-h-0">
        {/* Module 1: 複製大腦計劃 */}
        <button
          type="button"
          onClick={() => onSelectModule('BRAIN_CLONING')}
          className="group rounded-3xl bg-white/95 hover:bg-white border-2 border-[#4A90E2]/70 hover:border-[#4A90E2] shadow-md hover:shadow-xl transition-all p-6 flex flex-col items-center justify-center text-center cursor-pointer min-h-[210px]"
        >
          <div className="w-22 h-22 rounded-3xl bg-gradient-to-br from-blue-600 to-blue-700 flex items-center justify-center shadow-lg group-hover:scale-105 transition-transform">
            <Brain className="w-12 h-12 text-white" />
          </div>
          <h2 className="mt-4 text-2xl sm:text-3xl font-extrabold text-slate-900">
            複製大腦計劃
          </h2>
          <p className="mt-1.5 text-sm text-slate-600 font-medium">
            智能分析語境 ‧ 5 種立場廣東話回覆
          </p>
          <div className="mt-3 inline-flex items-center gap-1.5 rounded-full bg-blue-50 px-4 py-1.5 text-sm font-bold text-[#2563EB]">
            <span>進入 AI 個人化回覆</span>
            <ArrowRight className="w-4 h-4" />
          </div>
        </button>

        {/* Module 2: 簡易溝通板 */}
        <button
          type="button"
          onClick={() => onSelectModule('SIMPLE_BOARD')}
          className="group rounded-3xl bg-white/95 hover:bg-white border-2 border-emerald-500/70 hover:border-emerald-600 shadow-md hover:shadow-xl transition-all p-6 flex flex-col items-center justify-center text-center cursor-pointer min-h-[210px]"
        >
          <div className="w-22 h-22 rounded-3xl bg-gradient-to-br from-emerald-600 to-emerald-500 flex items-center justify-center shadow-lg group-hover:scale-105 transition-transform">
            <Grid className="w-12 h-12 text-white" />
          </div>
          <h2 className="mt-4 text-2xl sm:text-3xl font-extrabold text-slate-900">
            簡易溝通板
          </h2>
          <p className="mt-1.5 text-sm text-slate-600 font-medium">
            8 大生活情境 ‧ 高對比大字即時發音
          </p>
          <div className="mt-3 inline-flex items-center gap-1.5 rounded-full bg-emerald-50 px-4 py-1.5 text-sm font-bold text-emerald-700">
            <span>進入 核心語音圖卡</span>
            <ArrowRight className="w-4 h-4" />
          </div>
        </button>
      </div>

      {/* Gemini API Key quick reminder if not configured */}
      {settings.backendType === 'GEMINI_DIRECT' && !settings.geminiApiKey.trim() && (
        <div className="rounded-xl bg-amber-50/95 border border-amber-300 px-3.5 py-2.5 flex flex-wrap items-center justify-between gap-2 shadow-sm">
          <div className="flex items-center gap-2 text-xs sm:text-sm font-semibold text-amber-900">
            <Sparkles className="w-4 h-4 text-amber-600 shrink-0" />
            <span>
              請先於「系統設定」輸入您的 Gemini API Key 以啟用即時雲端 AI 回覆（未設定時將自動使用本機離線分身引擎）。
            </span>
          </div>
          <button
            type="button"
            onClick={onOpenSettings}
            className="rounded-lg bg-amber-600 hover:bg-amber-700 text-white text-xs font-bold px-3 py-1.5 cursor-pointer min-h-[36px]"
          >
            立即設定 API Key
          </button>
        </div>
      )}

      {/* Caregiver Utility Row */}
      <div className="rounded-xl bg-white/95 border border-slate-200 px-3.5 py-2 flex flex-wrap items-center justify-between gap-2 shadow-sm">
        <div className="flex flex-wrap items-center gap-x-3 gap-y-1 text-xs font-medium text-slate-600">
          <span>📱 裝置識別：{phoneIdentity}</span>
          <span className="text-slate-300">|</span>
          <span>🤖 AI 引擎：{engineLabel}</span>
        </div>

        <div className="flex items-center gap-1">
          <button
            type="button"
            onClick={onOpenHistory}
            title="對話歷史紀錄"
            aria-label="對話歷史紀錄"
            className="w-10 h-10 rounded-lg hover:bg-slate-100 flex items-center justify-center text-sky-600 cursor-pointer"
          >
            <History className="w-5 h-5" />
          </button>
          <button
            type="button"
            onClick={onOpenDisclaimer}
            title="免責聲明與使用條款"
            aria-label="免責聲明與使用條款"
            className="w-10 h-10 rounded-lg hover:bg-slate-100 flex items-center justify-center text-amber-600 cursor-pointer"
          >
            <Info className="w-5 h-5" />
          </button>
          <button
            type="button"
            onClick={onOpenProfile}
            title="人物設定"
            aria-label="人物設定"
            className="w-10 h-10 rounded-lg hover:bg-slate-100 flex items-center justify-center text-[#4A90E2] cursor-pointer"
          >
            <UserCircle className="w-5 h-5" />
          </button>
          <button
            type="button"
            onClick={onOpenSettings}
            title="系統設定"
            aria-label="系統設定"
            className="w-10 h-10 rounded-lg hover:bg-slate-100 flex items-center justify-center text-slate-600 cursor-pointer"
          >
            <Settings className="w-5 h-5" />
          </button>
        </div>
      </div>
    </div>
  );
};
