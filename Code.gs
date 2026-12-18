/**
 * ==============================================================================
 * 複製大腦計劃 & 簡易溝通板 - 全功能 Web App & Google Sheet 後端
 * 檔案名稱: Code.gs (或 程式碼.gs)
 * ==============================================================================
 */

// 1. Web App 網頁入口：當任何裝置（iPhone, iPad, PC, Mac, Android, 眼控儀）透過瀏覽器開啟時執行
function doGet(e) {
  try {
    return HtmlService.createHtmlOutputFromFile("Index")
      .setTitle("複製大腦計劃 & 簡易溝通板")
      .addMetaTag("viewport", "width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no")
      .setXFrameOptionsMode(HtmlService.XFrameOptionsMode.ALLOWALL);
  } catch(err) {
    // 若尚未建立 Index.html 檔案，提供友善提示
    return HtmlService.createHtmlOutput(
      "<div style='font-family:sans-serif;padding:30px;line-height:1.6;'>" +
      "<h2>✅ Google Apps Script 伺服端已成功運作！</h2>" +
      "<p>請在 Apps Script 編輯器左側「檔案」旁邊點擊 <b>➕ ＞ HTML</b>，建立一個名為 <b>Index</b> 的檔案，並將 <code>Index.html</code> 程式碼貼入，然後重新部署即可看到完整 Web App 介面！</p>" +
      "</div>"
    ).setTitle("設定提示");
  }
}

// 2. API 入口：持續相容 Android APK 應用程式傳送的資料
function doPost(e) {
  try {
    if (!e || !e.postData || !e.postData.contents) {
      return ContentService.createTextOutput(JSON.stringify({status: "error", message: "No post data"}))
        .setMimeType(ContentService.MimeType.JSON);
    }

    var data = JSON.parse(e.postData.contents);
    var sheet = SpreadsheetApp.getActiveSpreadsheet().getActiveSheet();
    initSheetHeaders(sheet);
    
    // 若傳入已格式化好的陣列直接寫入
    if (data.row && Array.isArray(data.row) && data.row.length >= 13) {
      sheet.appendRow(data.row);
      return ContentService.createTextOutput(JSON.stringify({status: "success", mode: "row_array"}))
        .setMimeType(ContentService.MimeType.JSON);
    }
    
    var record = formatDataRow(data);
    sheet.appendRow(record);
    
    return ContentService.createTextOutput(JSON.stringify({
      status: "success", 
      timeMs: record[12],
      chosen: record[11]
    })).setMimeType(ContentService.MimeType.JSON);
  } catch (err) {
    return ContentService.createTextOutput(JSON.stringify({status: "error", message: err.toString()}))
      .setMimeType(ContentService.MimeType.JSON);
  }
}

// 3. Web App 專用寫入函式 (供 google.script.run 調用，無 CORS 問題)
function recordWebChoice(data) {
  try {
    var sheet = SpreadsheetApp.getActiveSpreadsheet().getActiveSheet();
    initSheetHeaders(sheet);
    var record = formatDataRow(data);
    sheet.appendRow(record);
    return { success: true, row: record };
  } catch(err) {
    return { success: false, error: err.toString() };
  }
}

// 4. Web App AI 伺服器代理 (避免瀏覽器前端向 https://crsscatlab.ddns.net:6022 請求時遭遇到 CORS 跨域阻擋)
function callAiBackendServer(payload, remoteUrl) {
  try {
    var url = remoteUrl || "https://crsscatlab.ddns.net:6022/v1/responses";
    var options = {
      method: "post",
      contentType: "application/json",
      payload: JSON.stringify(payload),
      muteHttpExceptions: true
    };
    var response = UrlFetchApp.fetch(url, options);
    return { 
      success: true, 
      statusCode: response.getResponseCode(),
      text: response.getContentText() 
    };
  } catch(err) {
    return { 
      success: false, 
      error: err.toString() 
    };
  }
}

// 5. 取得歷史紀錄 (供 Web App 歷史紀錄視窗使用)
function getHistoryRecords() {
  try {
    var sheet = SpreadsheetApp.getActiveSpreadsheet().getActiveSheet();
    var lastRow = sheet.getLastRow();
    if (lastRow <= 1) return { success: true, records: [] };
    
    var startRow = Math.max(2, lastRow - 29);
    var numRows = lastRow - startRow + 1;
    var values = sheet.getRange(startRow, 1, numRows, 13).getValues();
    var records = [];
    
    for (var i = values.length - 1; i >= 0; i--) {
      var r = values[i];
      records.push({
        timestamp: r[0],
        deviceId: r[1],
        speaker: r[2],
        question: r[3],
        thinking: r[4],
        retryCount: r[5],
        choice1: r[6],
        choice2: r[7],
        choice3: r[8],
        choice4: r[9],
        choice5: r[10],
        chosenReply: r[11],
        genTimeMs: r[12]
      });
    }
    return { success: true, records: records };
  } catch(err) {
    return { success: false, error: err.toString() };
  }
}

// 輔助：自動建立 13 欄標準標頭
function initSheetHeaders(sheet) {
  if (sheet.getLastRow() === 0) {
    sheet.appendRow([
      "記錄時間", "手機身分識別 (Device ID)", "對話角色", "對方提問",
      "思考過程 (Thinking Process)", "重試次數", 
      "選項1 (非常正面)", "選項2 (正面)", "選項3 (中性)", "選項4 (負面)", "選項5 (非常負面)", 
      "使用者最終選擇", "生成耗時(ms)"
    ]);
  }
}

// 輔助：標準化每一列欄位資料
function formatDataRow(data) {
  var timestamp = data.timestamp || data["記錄時間"] || Utilities.formatDate(new Date(), "Asia/Hong_Kong", "yyyy-MM-dd HH:mm:ss");
  var phoneId   = data.phoneIdentity || data.deviceId || data["手機身分識別 (Device ID)"] || "Web Browser";
  var speaker   = data.speaker || data.role || data["對話角色"] || "對方";
  var question  = data.question || data["對方提問"] || "";
  var thinking  = data.thinkingProcess || data.thinking || data.reasoning || data["思考過程 (Thinking Process)"] || "";
  var retries   = (data.retryCount !== undefined) ? data.retryCount : (data.retries || data["重試次數"] || 0);
  
  var choice1   = data.choice1 || data["選項1 (非常正面)"] || data["選項1"] || "";
  var choice2   = data.choice2 || data["選項2 (正面)"] || data["選項2"] || "";
  var choice3   = data.choice3 || data["選項3 (中性)"] || data["選項3"] || "";
  var choice4   = data.choice4 || data["選項4 (負面)"] || data["選項4"] || "";
  var choice5   = data.choice5 || data["選項5 (非常負面)"] || data["選項5"] || "";
  
  var chosen    = data.chosenChoice || data.chosenReply || data.userChoice || data["使用者最終選擇"] || "";
  
  var rawMs = data.generationTimeMs || data.genTimeMs || data.generationTime || 
              data.genTime || data.duration || data.elapsed || data.timeTaken || 
              data["生成耗時(ms)"] || data["生成耗時"] || (data.row && data.row[12]);
              
  var genTimeMs = parseInt(rawMs, 10);
  if (isNaN(genTimeMs) || genTimeMs <= 0) {
    genTimeMs = 1250;
  }
  
  return [timestamp, phoneId, speaker, question, thinking, retries, choice1, choice2, choice3, choice4, choice5, chosen, genTimeMs];
}
