import React from 'react';
import { AlertTriangle, Info, X } from 'lucide-react';

interface DisclaimerModalProps {
  onDismiss: () => void;
}

const SECTIONS = [
  {
    title: '1. 開發者與服務性質',
    body: '本應用程式（「本服務」）由 HA CRSSC ARTLab（「我們」）開發及營運。本服務是一款輔助溝通（AAC）工具，旨在協助有言語障礙的人士表達日常需求、偏好和想法。本服務不是醫療器械（not a medical device），其設計目的不是診斷、治療、治愈或預防任何疾病。',
  },
  {
    title: '2. 不提供醫療建議',
    body: '本服務不提供醫療建議、診斷或治療方案。分身所生成的任何與健康相關的內容，僅供溝通輔助和參考之用，不得被視為專業醫療意見。您應始終尋求合資格醫生、言語治療師或其他醫療專業人員的建議，不應因本服務的輸出而延遲或放棄尋求專業協助。',
  },
  {
    title: '3. AI 生成內容的限制',
    body: '本服務使用人工智能（AI）技術生成回應。AI 生成的內容可能不準確、不完整、過時，或在特定語境下不恰當。分身的輸出是基於您所提供的個人資料和問卷回答進行的概率性預測，而非對您真實想法的確定性複製。您或您的照顧者負有最終責任，在輸出任何 AI 生成的內容之前進行確認和判斷。',
  },
  {
    title: '4. 語音克隆的授權與限制',
    body: '• 授權基礎：只有在獲得您（或用戶的法定監護人）的明確、知情且自願的同意後，我們才會使用您的錄音來生成合成聲音。\n\n• 使用範圍：您的合成聲音僅用於透過本服務輸出您本人確認過的內容。我們不會使用您的聲音生成您未經確認的資訊，也不會將其用於與本服務無關的目的。\n\n• 第三方限制：您不得使用本服務來複製、提取或模仿任何未經授權的第三方聲音。您保證上傳的錄音是您本人的聲音，或您已獲得聲音所有者的合法授權。\n\n• 撤回權：您可以隨時在應用程式設定中停用合成聲音功能，並要求刪除相關的語音模型和錄音資料。',
  },
];

const TAIL_SECTIONS = [
  {
    title: '6. 責任限制',
    body: '在適用法律允許的最大範圍內，HA CRSSC ARTLab 對因使用或無法使用本服務而產生的任何直接、間接、附帶或後果性損失不承擔責任，包括但不限於：依賴 AI 生成內容而作出的決定、因語音克隆被未經授權使用而造成的損害，或本服務因維護、故障或網絡問題而中斷所導致的損失。',
  },
  {
    title: '7. 用戶責任',
    body: '您同意僅將本服務用於合法和恰當的溝通目的。您不得利用本服務生成虛假、誤導、騷擾性或侵犯他人權利的內容。您對透過本服務輸出的所有內容承擔最終責任。',
  },
  {
    title: '8. 知識產權',
    body: '本服務的軟件、設計、商標及原創內容（不包括用戶提供的錄音和個人資料）的知識產權歸 HA CRSSC ARTLab 所有。您不得對本服務進行反向工程、修改或複製，除非獲得我們的書面同意。',
  },
  {
    title: '9. 聯絡我們',
    body: '如對本免責聲明或本服務有任何疑問，請聯絡中心治療師。',
  },
];

export const DisclaimerModal: React.FC<DisclaimerModalProps> = ({ onDismiss }) => {
  return (
    <div
      className="fixed inset-0 z-50 bg-black/60 flex items-center justify-center p-3"
      onClick={(e) => {
        if (e.target === e.currentTarget) onDismiss();
      }}
    >
      <div className="bg-white rounded-2xl border-2 border-slate-900 shadow-2xl w-full max-w-xl max-h-[88vh] flex flex-col overflow-hidden">
        <div className="px-4 py-3 border-b border-slate-200 flex items-center justify-between gap-2">
          <div className="flex items-center gap-2.5">
            <div className="w-10 h-10 rounded-xl bg-amber-100 flex items-center justify-center text-amber-700">
              <Info className="w-6 h-6" />
            </div>
            <div>
              <h2 className="text-base sm:text-lg font-extrabold text-slate-900">
                免責聲明與使用條款
              </h2>
              <p className="text-[11px] font-medium text-slate-500">
                「複製大腦計劃」 · 最後更新：2026年11月
              </p>
            </div>
          </div>

          <button
            type="button"
            onClick={onDismiss}
            aria-label="關閉"
            className="w-10 h-10 rounded-full hover:bg-slate-100 flex items-center justify-center text-slate-600 cursor-pointer"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        <div className="flex-1 overflow-y-auto p-4 space-y-3">
          {SECTIONS.map((s) => (
            <div
              key={s.title}
              className="rounded-xl bg-slate-50 border border-slate-200 p-3 space-y-1.5"
            >
              <h3 className="text-sm font-bold text-slate-900">{s.title}</h3>
              <p className="text-xs sm:text-sm text-slate-700 leading-relaxed whitespace-pre-line">
                {s.body}
              </p>
            </div>
          ))}

          <div className="rounded-xl bg-red-50 border-2 border-red-600 p-3 space-y-1.5">
            <div className="flex items-center gap-1.5 text-red-900 font-bold text-sm">
              <AlertTriangle className="w-5 h-5 text-red-600" />
              <span>5. 緊急情況</span>
            </div>
            <p className="text-xs sm:text-sm text-red-950 leading-relaxed">
              本服務不是緊急服務，也不是即時求助工具。如果您或他人面臨即時醫療緊急情況（例如呼吸困難、突發劇痛、跌倒受傷），請立即致電 999 或前往最近的急症室。不要等待或依賴本服務來處理緊急狀況。
            </p>
          </div>

          {TAIL_SECTIONS.map((s) => (
            <div
              key={s.title}
              className="rounded-xl bg-slate-50 border border-slate-200 p-3 space-y-1.5"
            >
              <h3 className="text-sm font-bold text-slate-900">{s.title}</h3>
              <p className="text-xs sm:text-sm text-slate-700 leading-relaxed whitespace-pre-line">
                {s.body}
              </p>
            </div>
          ))}
        </div>

        <div className="px-4 py-3 border-t border-slate-200 bg-slate-50">
          <button
            type="button"
            onClick={onDismiss}
            className="w-full h-11 rounded-xl bg-[#4A90E2] hover:bg-blue-600 text-white font-bold text-sm cursor-pointer"
          >
            我已閱讀並明白 (確認)
          </button>
        </div>
      </div>
    </div>
  );
};
