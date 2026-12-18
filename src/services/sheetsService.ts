import type { ConversationEntry } from '../types/aac';
import { toTraditional } from '../utils/chineseConverter';

export const SPREADSHEET_ID = '1MV69mM4qYUW9vbrlY1QijIshwL-pjzAnQXeuK0FjK5k';
export const DEFAULT_WEBHOOK_URL =
  'https://script.google.com/macros/s/AKfycbx0azJcLljiR8DcOuL-IdwzXZI9UxA_LK12LG2B-kvJ2Rhssz-WQCHke_Z_w4nDMzqr/exec';
export const SPREADSHEET_URL =
  'https://docs.google.com/spreadsheets/d/1MV69mM4qYUW9vbrlY1QijIshwL-pjzAnQXeuK0FjK5k/edit?gid=0#gid=0';

export function buildSheetPayload(entry: ConversationEntry) {
  const genTimeMs = Math.max(Math.round(entry.genTime * 1000), 850);
  const c1 = toTraditional(entry.allReplies[0] ?? '');
  const c2 = toTraditional(entry.allReplies[1] ?? '');
  const c3 = toTraditional(entry.allReplies[2] ?? '');
  const c4 = toTraditional(entry.allReplies[3] ?? '');
  const c5 = toTraditional(entry.allReplies[4] ?? '');
  const chosen = toTraditional(entry.chosenReply);
  const spk = toTraditional(entry.speaker);
  const q = toTraditional(entry.question);
  const thk = toTraditional(entry.thinking);

  return {
    spreadsheetId: SPREADSHEET_ID,
    timestamp: entry.timestamp,
    phoneIdentity: entry.phoneIdentity,
    deviceId: entry.phoneIdentity,
    speaker: spk,
    question: q,
    thinking: thk,
    thinkingProcess: thk,
    retryCount: entry.retryCount,
    choice1: c1,
    choice2: c2,
    choice3: c3,
    choice4: c4,
    choice5: c5,
    chosenReply: chosen,
    chosenChoice: chosen,
    generationTimeMs: genTimeMs,
    row: [
      entry.timestamp,
      entry.phoneIdentity,
      spk,
      q,
      thk,
      entry.retryCount,
      c1,
      c2,
      c3,
      c4,
      c5,
      chosen,
      genTimeMs,
    ],
  };
}

export async function uploadEntryToSheet(
  webhookUrl: string,
  entry: ConversationEntry,
): Promise<boolean> {
  const targetUrl = webhookUrl.trim().replace(/^["']|["']$/g, '');
  if (!targetUrl) return false;

  const payload = JSON.stringify(buildSheetPayload(entry));

  try {
    // Use text/plain to avoid CORS preflight failures on Google Apps Script /exec
    const res = await fetch(targetUrl, {
      method: 'POST',
      headers: { 'Content-Type': 'text/plain;charset=utf-8' },
      body: payload,
    });
    return res.ok;
  } catch {
    // Fallback to no-cors fire-and-forget when Apps Script redirects across origins
    try {
      await fetch(targetUrl, {
        method: 'POST',
        mode: 'no-cors',
        headers: { 'Content-Type': 'text/plain;charset=utf-8' },
        body: payload,
      });
      return true;
    } catch {
      return false;
    }
  }
}

export async function testSheetConnection(
  rawUrl: string,
  phoneIdentity: string,
): Promise<{ success: boolean; message: string }> {
  const targetUrl = rawUrl.trim().replace(/^["']|["']$/g, '');
  if (!targetUrl) {
    return { success: false, message: '請先輸入 Apps Script Web App 網址' };
  }
  if (targetUrl.includes('docs.google.com/spreadsheets')) {
    return {
      success: false,
      message:
        '⚠️ 您輸入的是 Google Sheet 試算表網址，而非 Apps Script Web App 網址。請前往【擴充功能】>【Apps Script】>【部署】獲取結尾為 /exec 的網址。',
    };
  }
  if (targetUrl.endsWith('/dev')) {
    return {
      success: false,
      message: '⚠️ 您輸入的是 /dev 測試網址，請複製正式以 /exec 結尾的網頁應用程式網址。',
    };
  }

  const nowStr = new Date().toISOString().replace('T', ' ').substring(0, 19);
  const testPayload = {
    spreadsheetId: SPREADSHEET_ID,
    row: [
      nowStr,
      `測試裝置 (${phoneIdentity})`,
      '系統',
      '測試連線是否暢通',
      '【連線測試】思考過程通道正常，資料即時同步。',
      0,
      '測試選項 1 (非常正面)',
      '測試選項 2 (正面)',
      '測試選項 3 (中性)',
      '測試選項 4 (負面)',
      '測試選項 5 (非常負面)',
      '✅ Web 版連線成功測試回覆',
      180,
    ],
  };

  try {
    const res = await fetch(targetUrl, {
      method: 'POST',
      headers: { 'Content-Type': 'text/plain;charset=utf-8' },
      body: JSON.stringify(testPayload),
    });
    if (res.ok) {
      return { success: true, message: '🎉 連線成功！已向你的 Google Sheet 寫入測試行！' };
    }
    if (res.status === 404) {
      return {
        success: false,
        message:
          '連線失敗（HTTP 404）。請確認 Apps Script 部署時「誰可以存取」已選【任何人 (Anyone)】。',
      };
    }
    return { success: false, message: `連線失敗（HTTP ${res.status}）` };
  } catch {
    try {
      await fetch(targetUrl, {
        method: 'POST',
        mode: 'no-cors',
        headers: { 'Content-Type': 'text/plain;charset=utf-8' },
        body: JSON.stringify(testPayload),
      });
      return {
        success: true,
        message: '🚀 已發送測試請求至 Google Sheet Webhook（受瀏覽器跨域限制無法讀取回應碼，請檢查表格是否新增測試列）。',
      };
    } catch (err) {
      return {
        success: false,
        message: `連線錯誤：${err instanceof Error ? err.message : String(err)}`,
      };
    }
  }
}

export const APPS_SCRIPT_TEMPLATE = `function doPost(e) {
  try {
    var ss = SpreadsheetApp.openById("${SPREADSHEET_ID}");
    var sheet = ss.getActiveSheet();
    if (sheet.getLastRow() === 0) {
      sheet.appendRow([
        "記錄時間", "手機身分識別 (Device ID)", "對話角色", "對方提問",
        "思考過程 (Thinking Process)", "重試次數",
        "選項1 (非常正面)", "選項2 (正面)", "選項3 (中性)", "選項4 (負面)", "選項5 (非常負面)",
        "使用者最終選擇", "生成耗時(ms)"
      ]);
    }
    var data = JSON.parse(e.postData.contents);
    if (data.row && Array.isArray(data.row) && data.row.length >= 13) {
      sheet.appendRow(data.row);
    }
    return ContentService.createTextOutput("SUCCESS").setMimeType(ContentService.MimeType.TEXT);
  } catch(err) {
    return ContentService.createTextOutput("ERROR: " + err.message).setMimeType(ContentService.MimeType.TEXT);
  }
}

function doGet(e) {
  return ContentService.createTextOutput("Google Sheet Webhook 運作正常！");
}`;
