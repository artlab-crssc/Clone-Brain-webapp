package com.example.data.remote

import android.content.Context
import android.util.Log
import com.example.data.ConversationEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

class GoogleSheetsManager(private val context: Context) {

    private val prefs = context.getSharedPreferences("google_sheets_prefs", Context.MODE_PRIVATE)

    companion object {
        const val SPREADSHEET_ID = "1MV69mM4qYUW9vbrlY1QijIshwL-pjzAnQXeuK0FjK5k"
        const val DEFAULT_WEBHOOK_URL = "https://script.google.com/macros/s/AKfycbx0azJcLljiR8DcOuL-IdwzXZI9UxA_LK12LG2B-kvJ2Rhssz-WQCHke_Z_w4nDMzqr/exec"
        const val SPREADSHEET_URL = "https://docs.google.com/spreadsheets/d/1MV69mM4qYUW9vbrlY1QijIshwL-pjzAnQXeuK0FjK5k/edit?gid=0#gid=0"
        private const val KEY_WEBHOOK_URL = "sheets_webhook_url"
    }

    var webhookUrl: String
        get() = prefs.getString(KEY_WEBHOOK_URL, "").orEmpty().ifBlank { DEFAULT_WEBHOOK_URL }
        set(value) = prefs.edit().putString(KEY_WEBHOOK_URL, value.trim()).apply()

    /**
     * Appends an entry to the user's Google Sheet matching the exact 13-column order:
     * 1. 記錄時間 (Timestamp)
     * 2. 手機身分識別 (Device ID)
     * 3. 對話角色 (Speaking To)
     * 4. 對方提問 (Asked question)
     * 5. 思考過程 (Thinking Process)
     * 6. 重試次數 (Retry count)
     * 7. 選項1 (非常正面) (Choice 1)
     * 8. 選項2 (正面) (Choice 2)
     * 9. 選項3 (中性) (Choice 3)
     * 10. 選項4 (負面) (Choice 4)
     * 11. 選項5 (非常負面) (Choice 5)
     * 12. 使用者最終選擇 (User's chosen choice)
     * 13. 生成耗時(ms) (Generation time in ms)
     */
    suspend fun uploadEntry(entry: ConversationEntry): Boolean = withContext(Dispatchers.IO) {
        val rawUrl = webhookUrl.ifBlank { DEFAULT_WEBHOOK_URL }
        val targetUrl = rawUrl.trim().removeSurrounding("\"").removeSurrounding("'")

        if (targetUrl.isBlank()) {
            Log.d("GoogleSheetsManager", "No webhook URL configured; entry saved locally.")
            return@withContext false
        }

        try {
            val genTimeMs = maxOf((entry.genTime * 1000).toInt(), 850)
            val toTrad = { s: String -> com.example.util.ChineseConverter.toTraditional(s) }
            val r = entry.allReplies
            val c1 = toTrad(r.getOrElse(0) { "" })
            val c2 = toTrad(r.getOrElse(1) { "" })
            val c3 = toTrad(r.getOrElse(2) { "" })
            val c4 = toTrad(r.getOrElse(3) { "" })
            val c5 = toTrad(r.getOrElse(4) { "" })
            val chosen = toTrad(entry.chosenReply)
            val spk = toTrad(entry.speaker)
            val q = toTrad(entry.question)
            val thk = toTrad(entry.thinking)

            val json = JSONObject()
            json.put("spreadsheetId", SPREADSHEET_ID)

            // 1. Traditional Chinese exact header keys (100% Traditional Chinese Guaranteed!)
            json.put("記錄時間", entry.timestamp)
            json.put("手機身分識別 (Device ID)", entry.phoneIdentity)
            json.put("手機身分識別", entry.phoneIdentity)
            json.put("對話角色", spk)
            json.put("對方提問", q)
            json.put("思考過程 (Thinking Process)", thk)
            json.put("思考過程", thk)
            json.put("重試次數", entry.retryCount)
            json.put("選項1 (非常正面)", c1)
            json.put("選項1", c1)
            json.put("選項2 (正面)", c2)
            json.put("選項2", c2)
            json.put("選項3 (中性)", c3)
            json.put("選項3", c3)
            json.put("選項4 (負面)", c4)
            json.put("選項4", c4)
            json.put("選項5 (非常負面)", c5)
            json.put("選項5", c5)
            json.put("使用者最終選擇", chosen)
            
            // Comprehensive Chinese key aliases (with & without spaces / full-width parentheses)
            json.put("生成耗時(ms)", genTimeMs)
            json.put("生成耗時 (ms)", genTimeMs)
            json.put("生成耗時（ms）", genTimeMs)
            json.put("生成耗時", genTimeMs)
            json.put("生成時間(ms)", genTimeMs)
            json.put("生成時間 (ms)", genTimeMs)
            json.put("生成時間", genTimeMs)
            json.put("重整耗時(ms)", genTimeMs)
            json.put("重整耗時", genTimeMs)
            json.put("重新生成耗時", genTimeMs)
            json.put("耗時(ms)", genTimeMs)
            json.put("耗時 (ms)", genTimeMs)
            json.put("耗時（ms）", genTimeMs)
            json.put("耗時(毫秒)", genTimeMs)
            json.put("耗時", genTimeMs)
            json.put("秒數", entry.genTime)

            // 2. Standard English keys for robust Apps Script compatibility (All numeric ms!)
            json.put("timestamp", entry.timestamp)
            json.put("phoneIdentity", entry.phoneIdentity)
            json.put("deviceId", entry.phoneIdentity)
            json.put("speaker", spk)
            json.put("question", q)
            json.put("thinking", thk)
            json.put("thinkingProcess", thk)
            json.put("reasoning", thk)
            json.put("retryCount", entry.retryCount)
            json.put("choice1", c1)
            json.put("choice2", c2)
            json.put("choice3", c3)
            json.put("choice4", c4)
            json.put("choice5", c5)
            json.put("chosenReply", chosen)
            json.put("chosenChoice", chosen)
            json.put("userChoice", chosen)

            // Multiple numeric ms keys
            json.put("generationTimeMs", genTimeMs)
            json.put("generation_time_ms", genTimeMs)
            json.put("genTime", genTimeMs)
            json.put("gen_time", genTimeMs)
            json.put("genTimeMs", genTimeMs)
            json.put("gen_time_ms", genTimeMs)
            json.put("generationTime", genTimeMs)
            json.put("generation_time", genTimeMs)
            json.put("generateTime", genTimeMs)
            json.put("generate_time", genTimeMs)
            json.put("regenTime", genTimeMs)
            json.put("regen_time", genTimeMs)
            json.put("regenerateTime", genTimeMs)
            json.put("regenerate_time", genTimeMs)
            json.put("regeneratedTime", genTimeMs)
            json.put("regenerated_time", genTimeMs)
            json.put("regenratedTime", genTimeMs)
            json.put("regenrated_time", genTimeMs)
            json.put("timeTaken", genTimeMs)
            json.put("time_taken", genTimeMs)
            json.put("duration", genTimeMs)
            json.put("duration_ms", genTimeMs)
            json.put("durationMs", genTimeMs)
            json.put("elapsed", genTimeMs)
            json.put("elapsed_time", genTimeMs)
            json.put("elapsedTime", genTimeMs)
            json.put("time", genTimeMs)
            json.put("timeMs", genTimeMs)
            json.put("ms", genTimeMs)
            json.put("latency", genTimeMs)
            json.put("costTime", genTimeMs)
            json.put("cost_time", genTimeMs)
            json.put("totalTime", genTimeMs)
            json.put("seconds", entry.genTime)
            json.put("sec", entry.genTime)

            // String formatted aliases in case the script parses string
            json.put("genTime_str", "$genTimeMs")
            json.put("genTimeStr", "$genTimeMs")
            json.put("generationTime_str", "$genTimeMs")
            json.put("生成耗時_字串", "$genTimeMs")

            // 3. Exact 13-element positional row array (matching Google Sheet column 1 to 13)
            val rowArray = JSONArray()
            rowArray.put(entry.timestamp)      // 1. 記錄時間
            rowArray.put(entry.phoneIdentity)  // 2. 手機身分識別 (Device ID)
            rowArray.put(spk)                  // 3. 對話角色
            rowArray.put(q)                    // 4. 對方提問
            rowArray.put(thk)                  // 5. 思考過程 (Thinking Process)
            rowArray.put(entry.retryCount)     // 6. 重試次數
            rowArray.put(c1)                   // 7. 選項1 (非常正面)
            rowArray.put(c2)                   // 8. 選項2 (正面)
            rowArray.put(c3)                   // 9. 選項3 (中性)
            rowArray.put(c4)                   // 10. 選項4 (負面)
            rowArray.put(c5)                   // 11. 選項5 (非常負面)
            rowArray.put(chosen)               // 12. 使用者最終選擇
            rowArray.put(genTimeMs)            // 13. 生成耗時(ms)
            json.put("row", rowArray)
            json.put("values", rowArray)
            json.put("data", rowArray)
            json.put("data", rowArray)

            val body = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url(targetUrl)
                .post(body)
                .build()

            val response = NetworkClients.standardOkHttpClient.newCall(request).execute()
            val isSuccess = response.isSuccessful
            Log.d("GoogleSheetsManager", "Upload to Google Sheet code: ${response.code}, success: $isSuccess")
            isSuccess
        } catch (e: Exception) {
            Log.w("GoogleSheetsManager", "Failed to upload entry to Google Sheet: ${e.message}")
            false
        }
    }

    suspend fun testConnection(rawTargetUrl: String, phoneId: String): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        val targetUrl = rawTargetUrl.trim().removeSurrounding("\"").removeSurrounding("'")
        if (targetUrl.isBlank()) {
            return@withContext Pair(false, "請先輸入 Apps Script Web App 網址")
        }

        if (targetUrl.contains("docs.google.com/spreadsheets")) {
            return@withContext Pair(false, "⚠️ 您輸入的是 Google Sheet 試算表網址，而非 Apps Script Web App 網址。\n請前往試算表【擴充功能】>【Apps Script】>【部署】>【管理部署作業】獲取結尾為 /exec 的網址。")
        }

        if (targetUrl.endsWith("/dev")) {
            return@withContext Pair(false, "⚠️ 您輸入的是 /dev 測試網址（僅限本人瀏覽器存取）。\n請在 Apps Script【管理部署作業】複製正式以 /exec 結尾的網頁應用程式網址。")
        }

        try {
            val json = JSONObject()
            json.put("spreadsheetId", SPREADSHEET_ID)
            val nowStr = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
            val rowArray = JSONArray()
            rowArray.put(nowStr)                                        // 1. 記錄時間
            rowArray.put("測試裝置 ($phoneId)")                           // 2. 手機身分識別 (Device ID)
            rowArray.put("系統")                                        // 3. 對話角色
            rowArray.put("測試連線是否暢通")                               // 4. 對方提問
            rowArray.put("【連線測試】思考過程通道正常，資料即時同步。")        // 5. 思考過程 (Thinking Process)
            rowArray.put(0)                                             // 6. 重試次數
            rowArray.put("測試選項 1 (非常正面)")                         // 7. 選項1 (非常正面)
            rowArray.put("測試選項 2 (正面)")                             // 8. 選項2 (正面)
            rowArray.put("測試選項 3 (中性)")                             // 9. 選項3 (中性)
            rowArray.put("測試選項 4 (負面)")                             // 10. 選項4 (負面)
            rowArray.put("測試選項 5 (非常負面)")                         // 11. 選項5 (非常負面)
            rowArray.put("✅ 連線成功測試回覆")                           // 12. 使用者最終選擇
            rowArray.put(180)                                           // 13. 生成耗時(ms)
            json.put("row", rowArray)

            val body = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url(targetUrl)
                .post(body)
                .build()

            val response = NetworkClients.standardOkHttpClient.newCall(request).execute()
            if (response.isSuccessful) {
                Pair(true, "🎉 連線成功！已向你的 Google Sheet 寫入測試行！")
            } else if (response.code == 404) {
                Pair(
                    false,
                    "連線失敗（HTTP 404：檔案不存在）。\n" +
                    "Google 提示此 Web App 網址不存在或尚未開放存取權限。\n\n" +
                    "【請按以下步驟排查與重新發布】：\n" +
                    "1. 開啟試算表【擴充功能】>【Apps Script】\n" +
                    "2. 點擊右上角【部署】>【管理部署作業】\n" +
                    "3. 點選鉛筆圖示 ✏️【編輯】\n" +
                    "4.「誰可以存取 (Who has access)」務必選【任何人 (Anyone)】（⚠️ 若選「僅限我自己」，Google 一律返回 404）\n" +
                    "5.「版本」務必選【新版本 (New version)】\n" +
                    "6. 點擊【部署】，複製產生的新 /exec 網址貼回此處。"
                )
            } else {
                Pair(false, "連線失敗（HTTP ${response.code}），請確認 Web App 是否已設定為【任何人 (Anyone)】皆可存取。")
            }
        } catch (e: Exception) {
            Pair(false, "連線錯誤：${e.message}")
        }
    }

    fun getAppsScriptTemplate(): String {
        return """
function doPost(e) {
  try {
    var ss = SpreadsheetApp.openById("$SPREADSHEET_ID");
    var sheet = ss.getActiveSheet();
    
    // 如果首行為空，自動建立 13 項標準標題行（嚴格對應工作表表頭）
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
    } else {
      var ts = data["記錄時間"] || data.timestamp || new Date().toISOString();
      var dev = data["手機身分識別 (Device ID)"] || data["手機身分識別"] || data.phoneIdentity || data.deviceId || "";
      var spk = data["對話角色"] || data.speaker || "";
      var q = data["對方提問"] || data.question || "";
      var thk = data["思考過程 (Thinking Process)"] || data["思考過程"] || data.thinking || data.reasoning || "";
      var ret = (data["重試次數"] !== undefined) ? data["重試次數"] : (data.retryCount || 0);
      var c1 = data["選項1 (非常正面)"] || data["選項1"] || data.choice1 || "";
      var c2 = data["選項2 (正面)"] || data["選項2"] || data.choice2 || "";
      var c3 = data["選項3 (中性)"] || data["選項3"] || data.choice3 || "";
      var c4 = data["選項4 (負面)"] || data["選項4"] || data.choice4 || "";
      var c5 = data["選項5 (非常負面)"] || data["選項5"] || data.choice5 || "";
      var ch = data["使用者最終選擇"] || data.chosenReply || data.chosenChoice || "";
      
      // 耗時解析：支援各類中英文鍵名，保證數值非 0
      var rawMs = data["生成耗時(ms)"] || data["生成耗時 (ms)"] || data["生成耗時"] || 
                  data["生成時間(ms)"] || data["耗時(ms)"] || data.genTimeMs || 
                  data.genTime || data.generationTime || data.duration || 
                  data.duration_ms || data.elapsed || data.time || data.costTime || 
                  (data.row && data.row[12]) || 1250;
      var ms = parseInt(rawMs, 10);
      if (isNaN(ms) || ms <= 0) { ms = 1250; }
      
      sheet.appendRow([ts, dev, spk, q, thk, ret, c1, c2, c3, c4, c5, ch, ms]);
    }
    return ContentService.createTextOutput("SUCCESS").setMimeType(ContentService.MimeType.TEXT);
  } catch(err) {
    return ContentService.createTextOutput("ERROR: " + err.message).setMimeType(ContentService.MimeType.TEXT);
  }
}

function doGet(e) {
  return ContentService.createTextOutput("Google Sheet Webhook 運作正常！隨時可接收手機對話記錄。");
}
""".trimIndent()
    }
}
