import React, { useEffect, useRef, useState } from 'react';
import {
  ChevronDown,
  History,
  Home,
  Info,
  Menu,
  Brain,
  Settings,
  UserCircle,
} from 'lucide-react';

interface HeaderBarProps {
  title: string;
  subtitle?: string;
  showThinkingOption?: boolean;
  showSwitchHome?: boolean;
  onOpenProfile: () => void;
  onOpenSettings: () => void;
  onOpenHistory: () => void;
  onOpenThinking?: () => void;
  onOpenDisclaimer: () => void;
  onSwitchHome?: () => void;
  rightExtra?: React.ReactNode;
}

export const HeaderBar: React.FC<HeaderBarProps> = ({
  title,
  subtitle,
  showThinkingOption = false,
  showSwitchHome = false,
  onOpenProfile,
  onOpenSettings,
  onOpenHistory,
  onOpenThinking,
  onOpenDisclaimer,
  onSwitchHome,
  rightExtra,
}) => {
  const [menuOpen, setMenuOpen] = useState(false);
  const menuRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const handleOutside = (e: MouseEvent) => {
      if (menuRef.current && !menuRef.current.contains(e.target as Node)) {
        setMenuOpen(false);
      }
    };
    document.addEventListener('mousedown', handleOutside);
    return () => document.removeEventListener('mousedown', handleOutside);
  }, []);

  return (
    <header className="w-full rounded-xl bg-white/95 shadow-sm border border-slate-200 px-3 py-2 flex items-center justify-between gap-2 relative z-30">
      {/* Left: CRSSC Logo + Dropdown Menu */}
      <div className="flex flex-col items-start gap-1 relative" ref={menuRef}>
        <img
          src="./assets/logo_crssc.png"
          alt="CRSSC Logo"
          className="h-9 w-9 rounded-lg object-contain"
        />
        <button
          type="button"
          onClick={() => setMenuOpen((prev) => !prev)}
          className="inline-flex items-center gap-1 rounded-md bg-slate-100 hover:bg-slate-200 border border-slate-300 px-2 py-0.5 text-[11px] font-bold text-slate-700 cursor-pointer min-h-[26px]"
          aria-expanded={menuOpen}
          aria-label="功能選單"
        >
          <Menu className="w-3 h-3" />
          <span>選單</span>
          <ChevronDown className="w-3 h-3" />
        </button>

        {menuOpen && (
          <div className="absolute left-0 top-full mt-1.5 w-56 rounded-xl bg-white border border-slate-200 shadow-xl py-1 z-50">
            <button
              type="button"
              onClick={() => {
                setMenuOpen(false);
                onOpenProfile();
              }}
              className="w-full px-3.5 py-2.5 text-left text-sm font-medium text-slate-800 hover:bg-blue-50 flex items-center gap-2.5 cursor-pointer"
            >
              <UserCircle className="w-4 h-4 text-[#4A90E2]" />
              <span>個人檔案 (人物設定)</span>
            </button>
            <button
              type="button"
              onClick={() => {
                setMenuOpen(false);
                onOpenSettings();
              }}
              className="w-full px-3.5 py-2.5 text-left text-sm font-medium text-slate-800 hover:bg-blue-50 flex items-center gap-2.5 cursor-pointer"
            >
              <Settings className="w-4 h-4 text-slate-500" />
              <span>系統設定 (API / 語音)</span>
            </button>
            <button
              type="button"
              onClick={() => {
                setMenuOpen(false);
                onOpenHistory();
              }}
              className="w-full px-3.5 py-2.5 text-left text-sm font-medium text-slate-800 hover:bg-blue-50 flex items-center gap-2.5 cursor-pointer"
            >
              <History className="w-4 h-4 text-sky-600" />
              <span>對話歷史紀錄</span>
            </button>
            {showThinkingOption && onOpenThinking && (
              <button
                type="button"
                onClick={() => {
                  setMenuOpen(false);
                  onOpenThinking();
                }}
                className="w-full px-3.5 py-2.5 text-left text-sm font-medium text-slate-800 hover:bg-blue-50 flex items-center gap-2.5 cursor-pointer"
              >
                <Brain className="w-4 h-4 text-[#4A90E2]" />
                <span>思考過程分析</span>
              </button>
            )}
            <button
              type="button"
              onClick={() => {
                setMenuOpen(false);
                onOpenDisclaimer();
              }}
              className="w-full px-3.5 py-2.5 text-left text-sm font-medium text-slate-800 hover:bg-blue-50 flex items-center gap-2.5 cursor-pointer"
            >
              <Info className="w-4 h-4 text-amber-600" />
              <span>免責聲明與使用條款</span>
            </button>
            {showSwitchHome && onSwitchHome && (
              <>
                <div className="my-1 border-t border-slate-100" />
                <button
                  type="button"
                  onClick={() => {
                    setMenuOpen(false);
                    onSwitchHome();
                  }}
                  className="w-full px-3.5 py-2.5 text-left text-sm font-medium text-emerald-700 hover:bg-emerald-50 flex items-center gap-2.5 cursor-pointer"
                >
                  <Home className="w-4 h-4 text-emerald-600" />
                  <span>返回主頁／切換模組</span>
                </button>
              </>
            )}
          </div>
        )}
      </div>

      {/* Center: Title */}
      <div className="flex-1 text-center px-1 min-w-0">
        <h1 className="text-lg sm:text-xl font-extrabold text-slate-900 truncate">{title}</h1>
        {subtitle && (
          <p className="text-[11px] font-medium text-slate-500 truncate">{subtitle}</p>
        )}
      </div>

      {/* Right: ARTLAB Logo + optional controls */}
      <div className="flex flex-col items-end gap-1">
        <img
          src="./assets/logo_artlab.png"
          alt="ARTLAB Logo"
          className="h-9 w-9 sm:h-10 sm:w-10 rounded-lg object-contain"
        />
        {rightExtra}
      </div>
    </header>
  );
};
