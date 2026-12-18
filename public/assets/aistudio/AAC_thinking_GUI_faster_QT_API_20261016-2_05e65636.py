# -*- coding: utf-8 -*-
"""
Created on Fri Oct 16 17:42:25 2026

@author: Jason YU
"""

# -*- coding: utf-8 -*-
"""
AAC Digital Twin – Qt GUI (Remote LLM Version with Robust Retry)
- 调用远程 LLM API (OpenAI Responses 风格)
- 背景图片、彩色按钮、字体全局缩放
- 强重试机制 + 明确错误提示
"""

import sys, json, os, datetime, time, re, threading, csv
from typing import List, Optional, Dict, Tuple

import requests
from PyQt5.QtWidgets import (
    QApplication, QMainWindow, QWidget, QVBoxLayout, QHBoxLayout,
    QLabel, QPushButton, QLineEdit, QCheckBox, QTextEdit, QTableWidget,
    QTableWidgetItem, QHeaderView, QFrame, QScrollArea, QSplitter,
    QSizePolicy, QMessageBox
)
from PyQt5.QtCore import Qt, pyqtSignal, QObject
from PyQt5.QtGui import QFont, QPixmap, QPalette, QBrush

try:
    import pyttsx3
    HAS_TTS = True
except ImportError:
    HAS_TTS = False

# ---------- 忽略 HTTPS 自签名证书警告 ----------
import urllib3
urllib3.disable_warnings(urllib3.exceptions.InsecureRequestWarning)

# ==================== RESOURCE PATH ====================
def resource_path(relative_path):
    try:
        base_path = sys._MEIPASS
    except AttributeError:
        base_path = os.path.abspath(".")
    return os.path.join(base_path, relative_path)

# ==================== CONFIG ====================
REMOTE_API_URL = "https://crsscatlab.ddns.net:6022/v1/responses"
REMOTE_API_TIMEOUT = 120
REMOTE_API_RETRIES = 3        # 重试次数
REMOTE_API_RETRY_DELAY = 3    # 重试间隔（秒）

USER_PROFILE_PATH = resource_path("test_amos_20260622.json")
LOGO_PATH = resource_path("artlab_logo.jpg")
CRSSC_LOGO_PATH = resource_path("CrsscLogo.png")
BACKGROUND_PATH = resource_path("background.jpg")

if getattr(sys, 'frozen', False):
    BASE_DIR = os.path.dirname(sys.executable)
else:
    BASE_DIR = os.path.dirname(os.path.abspath(__file__))

CSV_LOG_PATH = os.path.join(BASE_DIR, "conversation_log.csv")
ERROR_LOG_PATH = os.path.join(BASE_DIR, "error.log")

USE_LLM_SPEAKER_EXTRACTION = True
TEMPERATURE = 0.6
MAX_TOKENS = 180

COLORS = {
    'bg_main': '#F4F7FC', 'bg_top': '#E8EDF5', 'card_bg': '#FFFFFF',
    'accent': '#6C8EBF', 'accent_light': '#A8C4E0',
    'text_dark': '#2C3E50', 'text_light': '#FFFFFF', 'shadow': '#D0D9E8',
}
REPLY_COLORS = ["#D4EDDA", "#E8F5E9", "#FFF3CD", "#F8D7DA", "#F5C6CB"]
REPLY_BORDER_COLORS = ["#A3C4B5", "#C8E6C9", "#FFE082", "#F5A9A9", "#E88A8A"]

# ==================== REMOTE LLM CALL ====================
def _extract_text_from_response(data) -> str:
    """从 API 返回的 JSON 中提取文本（兼容多种格式）"""
    if data is None:
        return ""
    # 格式 1: Responses API 标准
    try:
        if isinstance(data, dict) and "output" in data and isinstance(data["output"], list):
            for item in data["output"]:
                if isinstance(item, dict) and "content" in item:
                    for c in item["content"]:
                        if isinstance(c, dict) and "text" in c:
                            return str(c["text"])
    except Exception:
        pass
    # 格式 2: output_text
    if isinstance(data, dict) and "output_text" in data:
        return str(data["output_text"])
    # 格式 3: Chat Completions
    try:
        if isinstance(data, dict) and "choices" in data:
            return str(data["choices"][0]["message"]["content"])
    except Exception:
        pass
    # 格式 4: 其他键
    if isinstance(data, dict):
        for key in ["response", "text", "result", "answer", "content"]:
            if key in data and isinstance(data[key], str):
                return data[key]
    if isinstance(data, str):
        return data
    return ""

def call_remote_llm(prompt: str, system_prompt: str = None,
                    enable_thinking: bool = True,
                    retries: int = REMOTE_API_RETRIES) -> Tuple[str, bool]:
    """
    调用远程 LLM API。
    返回 (文本, 是否成功)。
    失败时文本为空，bool 为 False。
    """
    full_input = prompt
    if system_prompt:
        full_input = f"{system_prompt}\n\n{prompt}"
    payload = {
        "input": full_input,
        "chat_template_kwargs": {
            "reasoning_effort": "low" if enable_thinking else "none",
            "enable_thinking": enable_thinking
        }
    }

    last_error = ""
    for attempt in range(retries + 1):
        t0 = time.time()
        try:
            r = requests.post(REMOTE_API_URL, json=payload,
                              verify=False, timeout=REMOTE_API_TIMEOUT)
            r.raise_for_status()
            data = r.json()
            elapsed = time.time() - t0
            text = _extract_text_from_response(data)
            if text and text.strip():
                print(f"[API] thinking={enable_thinking} 用時 {elapsed:.1f}s (嘗試 {attempt+1})")
                return text, True
            else:
                last_error = f"空回應 ({elapsed:.1f}s)"
                print(f"[API] {last_error}，重試... ({attempt+1}/{retries+1})")
        except requests.exceptions.Timeout:
            last_error = f"超時 ({REMOTE_API_TIMEOUT}s)"
            print(f"[API] {last_error} (嘗試 {attempt+1})")
        except requests.exceptions.ConnectionError as e:
            last_error = f"連線錯誤: {e}"
            print(f"[API] {last_error} (嘗試 {attempt+1})")
        except Exception as e:
            last_error = f"錯誤: {e}"
            print(f"[API] {last_error} (嘗試 {attempt+1})")

        if attempt < retries:
            time.sleep(REMOTE_API_RETRY_DELAY)

    # 全部失败
    print(f"[API] 全部 {retries+1} 次嘗試失敗：{last_error}")
    return "", False

# ==================== BACKEND FUNCTIONS ====================
def summarize_profile(profile: dict) -> str:
    ident = profile.get("domain_1_identity", {})
    name = ident.get("preferred_name", "小明")
    pers = profile.get("domain_2_personality", {})
    style_desc = pers.get("three_word_style_description", "")
    phrases = profile.get("domain_3_communication_style", {}).get("signature_phrases", {})
    catchphrases = phrases.get("catchphrases", [])
    pain = phrases.get("pain_expression", [])
    greetings = phrases.get("greetings", [])
    yes_phrases = phrases.get("yes", [])
    no_phrases = phrases.get("no", [])
    thanks = phrases.get("thanks", [])
    routines = profile.get("domain_7_routines_environments", {})
    morning_phrases = routines.get("time_of_day_variations", {}).get("morning", {}).get("phrases", [])
    evening_phrases = routines.get("time_of_day_variations", {}).get("evening", {}).get("phrases", [])
    social = profile.get("domain_6_social_map", {}).get("relationships", [])
    rel_info = {r["id"]: f"叫{r['name']}做{r['nickname']}，同佢講嘢語氣{r['formality']}" for r in social}
    summary = f"{name}，{ident.get('age','')}歲。性格：{style_desc}。口頭禪：{'、'.join(catchphrases)}。"
    summary += f"痛會講：{'、'.join(pain)}。打招呼用：{'、'.join(greetings)}。"
    summary += f"應承常用：{'、'.join(yes_phrases)}。拒絕講：{'、'.join(no_phrases)}。多謝講：{'、'.join(thanks)}。"
    summary += f"朝早通常：{'、'.join(morning_phrases)}。夜晚會講：{'、'.join(evening_phrases)}。"
    important_rels = [rel_info[k] for k in ["阿媽", "老婆", "照顧者"] if k in rel_info]
    if important_rels:
        summary += "。".join(important_rels)
    return summary

def get_time_context() -> Dict[str, str]:
    now = datetime.datetime.now()
    hour = now.hour
    if hour < 10: time_label = "morning"
    elif hour < 12: time_label = "late_morning"
    elif hour < 14: time_label = "afternoon"
    elif hour < 18: time_label = "evening"
    else: time_label = "night"
    month = now.month
    season = "spring" if 3 <= month <= 5 else "summer" if 6 <= month <= 8 else "autumn" if 9 <= month <= 11 else "winter"
    return {"current_time": now.strftime("%H:%M"), "day_of_week": now.strftime("%A"),
            "time_of_day_label": time_label, "season": season, "special_date": None}

def parse_input(raw: str) -> Tuple[str, str]:
    patterns = [
        r'我係你(?:嘅)?\s*(' + '|'.join(KNOWN_ROLES) + r')\s*[，,]\s*(.*)',
        r'我係\s*(' + '|'.join(KNOWN_ROLES) + r')\s*[，,]\s*(.*)',
    ]
    for pat in patterns:
        m = re.match(pat, raw, re.IGNORECASE)
        if m: return m.group(1), m.group(2).strip()
    if '：' in raw: sep = '：'
    elif ':' in raw: sep = ':'
    else: return ("", raw.strip())
    parts = raw.split(sep, 1)
    rel = parts[0].strip() if parts[0].strip() else ""
    question = parts[1].strip() if len(parts) > 1 else raw
    return (rel, question)

def extract_relationship_with_llm(question: str) -> str:
    prompt = f"""你聽到有人講：「{question}」
你認為講呢句說話嘅人最可能係以下邊個角色？
請淨係回答一個詞：{", ".join(KNOWN_ROLES)}"""
    content, ok = call_remote_llm(prompt, enable_thinking=False, retries=1)
    if ok and content:
        for role in KNOWN_ROLES:
            if role in content:
                return role
    return "陌生人"

def build_environment_sheet(question: str, speaker_rel: str, history=None) -> Dict:
    return {"partner_utterance": question,
            "social": {"speaker_voice_id": speaker_rel, "relationship": speaker_rel},
            "temporal": get_time_context(),
            "location": {"type": "home"}, "conversation_history": history}

def generate_candidates(profile: dict, env_sheet: Dict) -> Tuple[str, List[str]]:
    profile_str = summarize_profile(profile)
    question = env_sheet['partner_utterance']
    speaker = env_sheet['social']['relationship']
    time_label = env_sheet['temporal']['time_of_day_label']
    day_of_week = env_sheet['temporal']['day_of_week']
    season = env_sheet['temporal']['season']
    history = env_sheet.get('conversation_history')

    history_block = ""
    if history and len(history) > 0:
        recent = history[-3:] if len(history) > 3 else history
        history_block = "對話歷史（最近3輪）：\n"
        for i, t in enumerate(recent, 1):
            if t.get("question") and t.get("reply"):
                history_block += f"{i}. [{t.get('speaker','？')}] 問：「{t['question']}」\n   你答：「{t['reply']}」\n"
    else:
        history_block = "（對話開始，未有歷史）\n"

    analysis_prompt = f"""你係以下人物嘅數碼分身。請分析應該點樣回應對方。

==================== 人物檔案 ====================
{profile_str}
================================================

【時空】而家係 {time_label}（{day_of_week}，{season}季）。
【對話歷史】
{history_block}
【問題】「{speaker}」問：「{question}」

請用**廣東話**分析（3-5 句）：
1. 「{speaker}」同你嘅關係，應該用咩語氣？
2. 你嘅性格、價值觀、口頭禪點樣影響你嘅反應？
3. 你應該從咩角度回應？"""

    reply_prompt = f"""你係以下人物嘅數碼分身。

==================== 人物檔案 ====================
{profile_str}
================================================

【時空】而家係 {time_label}。
【對話歷史】
{history_block}
【問題】「{speaker}」問：「{question}」

請生成五個**廣東話**直接陳述句，分別對應：
1. 非常正面（積極接受）
2. 正面（同意支持）
3. 中性（客觀陳述）
4. 負面（表達顧慮）
5. 非常負面（強烈反對）

每個回覆必須：
- 用「我」開頭
- 直接陳述，唔可以係問題
- 符合人物性格（溫柔、詳細、友善）
- 針對「{speaker}」調整用詞

只輸出以下格式（5行，不要其他文字）：
Line 1: 第一個回覆
Line 2: 第二個回覆
Line 3: 第三個回覆
Line 4: 第四個回覆
Line 5: 第五個回覆"""

    # ---------- 并行调用两个 API ----------
    import concurrent.futures
    reasoning = ""
    reply_text = ""
    reasoning_ok = False
    reply_ok = False

    def call_analysis():
        return call_remote_llm(
            analysis_prompt,
            system_prompt="你係用戶嘅數碼分身，用廣東話深入分析。",
            enable_thinking=True
        )

    def call_reply():
        return call_remote_llm(reply_prompt, enable_thinking=False)

    with concurrent.futures.ThreadPoolExecutor(max_workers=2) as executor:
        future_analysis = executor.submit(call_analysis)
        future_reply = executor.submit(call_reply)
        try:
            reasoning, reasoning_ok = future_analysis.result(timeout=REMOTE_API_TIMEOUT + 60)
        except Exception as e:
            print(f"Analysis call failed: {e}")
        try:
            reply_text, reply_ok = future_reply.result(timeout=REMOTE_API_TIMEOUT + 60)
        except Exception as e:
            print(f"Reply call failed: {e}")

    reasoning = (reasoning or "").strip()
    reply_text = (reply_text or "").strip()

    # ---------- 解析 5 行回复 ----------
    replies = []
    if reply_text:
        # 优先匹配 Line X: 格式
        for match in re.finditer(r'Line\s*(\d+)\s*[:：]\s*(.+)', reply_text, re.IGNORECASE):
            text = match.group(2).strip().strip('"').strip("'")
            text = re.sub(r'^[*\-\s]+', '', text)
            text = re.sub(r'^[\[【(（].*?[\]】)）]\s*', '', text)
            if text and len(text) > 3:
                replies.append((int(match.group(1)), text))
        if replies:
            replies.sort(key=lambda x: x[0])
            replies = [t for _, t in replies]
        else:
            for line in reply_text.splitlines():
                line = line.strip()
                line = re.sub(r'^[*\-\s]+', '', line)
                line = re.sub(r'^\d+[\.\)、]\s*', '', line)
                line = re.sub(r'^[\[【(（].*?[\]】)）]\s*', '', line)
                line = line.strip().strip('"').strip("'")
                if line.startswith("我") and 5 <= len(line) <= 120:
                    replies.append(line)

    # 去重
    unique_replies = []
    for r in replies:
        if r not in unique_replies:
            unique_replies.append(r)
    replies = unique_replies[:5]

    # ---------- 决定失败时的显示信息 ----------
    if not replies:
        if not reply_ok:
            # API 完全没回应
            error_msg = "⚠️ API 無回應（已重試多次），請稍後重試"
        elif not reply_text:
            error_msg = "⚠️ API 返回空白，請重新生成"
        else:
            error_msg = "⚠️ 無法解析回覆，請重新生成"
        replies = [error_msg] * 5

    if not reasoning:
        if not reasoning_ok:
            reasoning = "（思考過程：API 無回應）"
        else:
            reasoning = "（思考過程為空）"

    # ---- 调试日志 ----
    try:
        debug_path = os.path.join(BASE_DIR, "debug_llm.log")
        with open(debug_path, "a", encoding="utf-8") as f:
            f.write(f"\n===== {datetime.datetime.now()} =====\n")
            f.write(f"reasoning_ok={reasoning_ok}, reply_ok={reply_ok}\n")
            f.write(f"REASONING:\n{reasoning}\n")
            f.write(f"REPLY_RAW:\n{reply_text}\n")
    except Exception:
        pass

    return reasoning, replies

def append_to_csv(timestamp, speaking_to, question, chosen_reply, all_replies, is_followup, thinking, gen_time):
    try:
        file_exists = os.path.isfile(CSV_LOG_PATH)
        with open(CSV_LOG_PATH, 'a', newline='', encoding='utf-8-sig') as csvfile:
            writer = csv.writer(csvfile)
            if not file_exists:
                writer.writerow(["Date & Time", "Speaking To", "Question", "Chosen Reply",
                                 "Generated Reply 1", "Generated Reply 2", "Generated Reply 3",
                                 "Generated Reply 4", "Generated Reply 5", "Follow-up?", "Thinking Process"])
            clean_thinking = thinking.replace('\n', ' ').replace('\r', ' ').strip()
            replies_padded = all_replies + [""] * (5 - len(all_replies))
            row = [timestamp, speaking_to, question, chosen_reply] + replies_padded[:5] + [
                "是" if is_followup else "否", clean_thinking, f"{gen_time:.1f}"]
            writer.writerow(row)
        return True
    except Exception as e:
        try:
            with open(ERROR_LOG_PATH, 'a', encoding='utf-8') as f:
                f.write(f"{datetime.datetime.now()} - CSV write error: {e}\n")
        except: pass
        return False

# ==================== LOAD PROFILE ====================
if not os.path.exists(USER_PROFILE_PATH):
    print(f"❌ Profile not found: {USER_PROFILE_PATH}")
    sys.exit(1)
with open(USER_PROFILE_PATH, 'r', encoding='utf-8') as f:
    profile_json = json.load(f)

KNOWN_ROLES = ["阿媽", "媽咪", "老婆", "丈夫", "仔", "女", "細妹", "哥哥", "姐姐", "照顧者",
               "醫生", "護士", "治療師", "老師", "朋友", "同事", "老闆", "陌生人"]

# ==================== WORKER ====================
class WorkerSignals(QObject):
    finished = pyqtSignal(object, object, float, str, str, bool)
    error = pyqtSignal(str)

class GenerationWorker(threading.Thread):
    def __init__(self, profile, env_sheet, rel, question, is_followup):
        super().__init__()
        self.profile, self.env_sheet = profile, env_sheet
        self.rel, self.question, self.is_followup = rel, question, is_followup
        self.signals = WorkerSignals()
        self.daemon = True
    def run(self):
        start = time.time()
        try:
            reasoning, replies = generate_candidates(self.profile, self.env_sheet)
            self.signals.finished.emit(reasoning, replies, time.time()-start, self.rel, self.question, self.is_followup)
        except Exception as e:
            self.signals.error.emit(str(e))

# ==================== MAIN APP ====================
class AACApp(QMainWindow):
    def __init__(self):
        super().__init__()
        self.setWindowTitle("複製大腦計劃")
        self.setGeometry(100, 100, 1300, 950)
        self.setMinimumSize(1100, 800)

        if os.path.exists(BACKGROUND_PATH):
            palette = QPalette()
            pixmap = QPixmap(BACKGROUND_PATH)
            if not pixmap.isNull():
                palette.setBrush(QPalette.Window, QBrush(pixmap.scaled(self.size(), Qt.IgnoreAspectRatio, Qt.SmoothTransformation)))
                self.setPalette(palette)
                self.setAutoFillBackground(True)
        self.setStyleSheet(self.get_stylesheet())

        self.conversation_history = []
        self.followup_mode = False
        self.last_reasoning = ""
        self.last_gen_time = 0.0
        self.last_all_replies = []
        self.regen_count = 0
        self.base_font_size = 13
        self.current_rel = "陌生人"
        self.candidate_widgets = []
        self.buttons = []

        self.init_ui()
        self.status.setText(f"📁 CSV: {CSV_LOG_PATH}")
        self.update_log_table()

    def init_ui(self):
        central = QWidget()
        central.setAttribute(Qt.WA_TranslucentBackground)
        self.setCentralWidget(central)
        main_layout = QVBoxLayout(central)
        main_layout.setContentsMargins(10, 10, 10, 10)
        main_layout.setSpacing(10)

        upper_widget = QWidget()
        upper_widget.setStyleSheet("background-color: rgba(255,255,255,120); border-radius: 10px;")
        upper_layout = QVBoxLayout(upper_widget)
        upper_layout.setContentsMargins(15, 15, 15, 15)
        upper_layout.setSpacing(10)

        # Top bar
        top_bar = QFrame()
        top_bar.setFixedHeight(100)
        top_bar.setStyleSheet("background-color: rgba(232,237,245,150); border-radius: 10px;")
        top_layout = QHBoxLayout(top_bar)
        self.logo_label = QLabel()
        if os.path.exists(LOGO_PATH):
            self.logo_label.setPixmap(QPixmap(LOGO_PATH).scaled(120, 120, Qt.KeepAspectRatio, Qt.SmoothTransformation))
        top_layout.addWidget(self.logo_label)
        self.title_label = QLabel("複製大腦計劃")
        self.title_label.setAlignment(Qt.AlignCenter)
        top_layout.addWidget(self.title_label, alignment=Qt.AlignCenter)
        self.crssc_logo_label = QLabel()
        if os.path.exists(CRSSC_LOGO_PATH):
            self.crssc_logo_label.setPixmap(QPixmap(CRSSC_LOGO_PATH).scaled(80, 80, Qt.KeepAspectRatio, Qt.SmoothTransformation))
        top_layout.addWidget(self.crssc_logo_label, alignment=Qt.AlignRight)
        upper_layout.addWidget(top_bar)

        self.instruction = QLabel("請輸入說話者嘅問題（例如：「我係你阿媽，加唔加辣？」）\n若已選追問模式，會沿用上一輪嘅說話者。")
        self.instruction.setAlignment(Qt.AlignCenter)
        upper_layout.addWidget(self.instruction)

        input_layout = QHBoxLayout()
        self.entry = QLineEdit()
        self.entry.setPlaceholderText("輸入問題...")
        self.entry.setMinimumHeight(40)
        self.entry.returnPressed.connect(self.on_generate)
        input_layout.addWidget(self.entry)
        self.followup_check = QCheckBox("追問模式")
        self.followup_check.stateChanged.connect(lambda s: setattr(self, 'followup_mode', s == Qt.Checked))
        input_layout.addWidget(self.followup_check)
        upper_layout.addLayout(input_layout)

        btn_layout = QHBoxLayout()
        self.gen_btn = QPushButton("生成回覆")
        self.gen_btn.setMinimumHeight(40)
        self.gen_btn.clicked.connect(self.on_generate)
        self.gen_btn.setStyleSheet("QPushButton{background-color:#4A90E2;color:white;border:none;border-radius:5px;font-weight:bold;padding:8px 16px;} QPushButton:hover{background-color:#6CB4EE;} QPushButton:pressed{background-color:#2C6B9E;} QPushButton:disabled{background-color:#8CB0D8;color:#D0E0F0;}")
        btn_layout.addWidget(self.gen_btn)

        self.regen_btn = QPushButton("重新生成")
        self.regen_btn.setMinimumHeight(40)
        self.regen_btn.setEnabled(False)
        self.regen_btn.clicked.connect(self.on_regenerate)
        self.regen_btn.setStyleSheet("QPushButton{background-color:#F5A623;color:white;border:none;border-radius:5px;font-weight:bold;padding:8px 16px;} QPushButton:hover{background-color:#F7C948;} QPushButton:pressed{background-color:#C47D10;} QPushButton:disabled{background-color:#E8C88A;color:#F0E0C0;}")
        btn_layout.addWidget(self.regen_btn)

        self.clear_btn = QPushButton("清除對話")
        self.clear_btn.setMinimumHeight(40)
        self.clear_btn.clicked.connect(self.clear_history)
        self.clear_btn.setStyleSheet("QPushButton{background-color:#E74C3C;color:white;border:none;border-radius:5px;font-weight:bold;padding:8px 16px;} QPushButton:hover{background-color:#EC7063;} QPushButton:pressed{background-color:#B03A2E;}")
        btn_layout.addWidget(self.clear_btn)

        font_ctrl = QHBoxLayout()
        self.font_label = QLabel("字體大小:")
        font_ctrl.addWidget(self.font_label)
        self.font_size_label = QLabel(str(self.base_font_size))
        self.font_size_label.setFixedWidth(30)
        self.font_size_label.setAlignment(Qt.AlignCenter)
        font_ctrl.addWidget(self.font_size_label)
        self.font_minus_btn = QPushButton("A-")
        self.font_minus_btn.setFixedSize(40, 30)
        self.font_minus_btn.clicked.connect(lambda: self.change_font_size(-1))
        font_ctrl.addWidget(self.font_minus_btn)
        self.font_plus_btn = QPushButton("A+")
        self.font_plus_btn.setFixedSize(40, 30)
        self.font_plus_btn.clicked.connect(lambda: self.change_font_size(1))
        font_ctrl.addWidget(self.font_plus_btn)
        btn_layout.addLayout(font_ctrl)

        self.regen_label = QLabel("重新生成次數: 0")
        btn_layout.addWidget(self.regen_label)
        btn_layout.addStretch()
        upper_layout.addLayout(btn_layout)

        self.status = QLabel("")
        upper_layout.addWidget(self.status)

        self.candidate_scroll = QScrollArea()
        self.candidate_scroll.setWidgetResizable(True)
        self.candidate_scroll.setStyleSheet("border:none; background-color:transparent;")
        self.candidate_container = QWidget()
        self.candidate_container.setStyleSheet("background-color: transparent;")
        self.candidate_layout = QVBoxLayout(self.candidate_container)
        self.candidate_scroll.setWidget(self.candidate_container)
        upper_layout.addWidget(self.candidate_scroll, stretch=3)

        custom_layout = QHBoxLayout()
        self.custom_label = QLabel("自訂回覆：")
        custom_layout.addWidget(self.custom_label)
        self.custom_entry = QLineEdit()
        self.custom_entry.setMinimumHeight(35)
        custom_layout.addWidget(self.custom_entry)
        self.custom_btn = QPushButton("使用此回覆")
        self.custom_btn.setMinimumHeight(35)
        self.custom_btn.clicked.connect(self.on_custom_reply)
        custom_layout.addWidget(self.custom_btn)
        upper_layout.addLayout(custom_layout)

        bottom_h = QSplitter(Qt.Horizontal)
        bottom_h.setChildrenCollapsible(False)

        log_frame = QFrame()
        log_frame.setStyleSheet("background-color: rgba(255,255,255,120); border:2px solid #D0D9E8; border-radius:5px;")
        log_layout = QVBoxLayout(log_frame)
        self.log_label = QLabel("📜 對話記錄")
        log_layout.addWidget(self.log_label)
        self.table = QTableWidget()
        self.table.setColumnCount(5)
        self.table.setHorizontalHeaderLabels(["Date & Time","Speaking To","Question","Reply","Follow‑up?"])
        self.table.horizontalHeader().setSectionResizeMode(QHeaderView.Stretch)
        self.table.verticalHeader().setVisible(False)
        self.table.setAlternatingRowColors(True)
        log_layout.addWidget(self.table)
        bottom_h.addWidget(log_frame)

        think_frame = QFrame()
        think_frame.setStyleSheet("background-color: rgba(255,255,255,120); border:2px solid #D0D9E8; border-radius:5px;")
        think_layout = QVBoxLayout(think_frame)
        self.think_label = QLabel("🧠 思考過程")
        think_layout.addWidget(self.think_label)
        self.thinking_text = QTextEdit()
        self.thinking_text.setReadOnly(True)
        think_layout.addWidget(self.thinking_text)
        bottom_h.addWidget(think_frame)
        bottom_h.setSizes([600, 400])

        main_splitter = QSplitter(Qt.Vertical)
        main_splitter.setChildrenCollapsible(False)
        main_splitter.addWidget(upper_widget)
        main_splitter.addWidget(bottom_h)
        main_splitter.setSizes([600, 400])
        main_layout.addWidget(main_splitter)

        self.buttons = [self.gen_btn, self.regen_btn, self.clear_btn, self.custom_btn]
        self.apply_font_size()

    def get_stylesheet(self):
        return """
            QMainWindow { background-color: transparent; }
            QPushButton { background-color: #6C8EBF; color: white; border: none; border-radius: 5px; font-weight: bold; padding: 8px 16px; }
            QPushButton:hover { background-color: #A8C4E0; }
            QPushButton:pressed { background-color: #4A6F99; }
            QPushButton:disabled { background-color: #B0B0B0; color: #D0D0D0; }
            QCheckBox { spacing: 5px; }
            QLineEdit:focus { border: 2px solid #6C8EBF; }
            QHeaderView::section { background-color: #6C8EBF; color: white; padding: 5px; border: none; font-weight: bold; }
        """

    def apply_font_size(self):
        bs = self.base_font_size
        self.title_label.setFont(QFont("Segoe UI", bs + 8, QFont.Bold))
        self.instruction.setFont(QFont("Segoe UI", bs))
        self.entry.setFont(QFont("Segoe UI", bs + 1))
        self.followup_check.setFont(QFont("Segoe UI", bs))
        self.font_label.setFont(QFont("Segoe UI", bs))
        self.font_size_label.setFont(QFont("Segoe UI", bs, QFont.Bold))
        self.regen_label.setFont(QFont("Segoe UI", bs))
        self.status.setFont(QFont("Segoe UI", bs))
        self.custom_label.setFont(QFont("Segoe UI", bs))
        self.custom_entry.setFont(QFont("Segoe UI", bs + 1))
        self.log_label.setFont(QFont("Segoe UI", bs + 1, QFont.Bold))
        self.think_label.setFont(QFont("Segoe UI", bs + 1, QFont.Bold))
        self.thinking_text.setFont(QFont("Segoe UI", bs))
        self.table.setFont(QFont("Segoe UI", bs))
        self.table.horizontalHeader().setFont(QFont("Segoe UI", bs, QFont.Bold))
        for b in self.buttons + [self.font_minus_btn, self.font_plus_btn]:
            b.setFont(QFont("Segoe UI", bs, QFont.Bold))
            b.adjustSize()
        for c in self.candidate_widgets:
            for lbl in c.findChildren(QLabel):
                lbl.setFont(QFont("Segoe UI", bs))

    def change_font_size(self, delta):
        new_size = self.base_font_size + delta
        if new_size < 8 or new_size > 30:
            return
        self.base_font_size = new_size
        self.font_size_label.setText(str(new_size))
        self.apply_font_size()

    def on_generate(self):
        self.regen_count = 0
        self.regen_label.setText(f"重新生成次數: {self.regen_count}")
        raw = self.entry.text().strip()
        if not raw:
            self.status.setText("請輸入問題")
            return
        is_followup = self.followup_mode and len(self.conversation_history) > 0
        if is_followup:
            rel = self.conversation_history[-1].get("speaker", "陌生人")
            question = raw
        else:
            rel, question = parse_input(raw)
            if not rel and USE_LLM_SPEAKER_EXTRACTION:
                self.status.setText("🤔 判斷說話者中…")
                rel = extract_relationship_with_llm(raw)
                question = raw
            elif not rel:
                rel = "陌生人"
        if not question:
            question = raw
            if not rel: rel = "陌生人"
        self.current_rel = rel
        self.gen_btn.setEnabled(False)
        self.regen_btn.setEnabled(False)
        self.status.setText(f"🤖 生成中… (同 {rel} 講緊嘢)")
        env = build_environment_sheet(question, rel, history=self.conversation_history)
        self.worker = GenerationWorker(profile_json, env, rel, question, is_followup)
        self.worker.signals.finished.connect(self.on_result)
        self.worker.signals.error.connect(self.on_error)
        self.worker.start()

    def on_result(self, reasoning, replies, elapsed, rel, question, is_followup):
        self.status.setText(f"⏱️ 完成 ({elapsed:.1f}s)")
        self.gen_btn.setEnabled(True)
        self.regen_btn.setEnabled(True)
        self.last_reasoning = reasoning
        self.last_gen_time = elapsed
        self.last_all_replies = replies
        self.thinking_text.setText(reasoning)
        self.clear_candidates()
        container = QWidget()
        container_layout = QHBoxLayout(container)
        container_layout.setContentsMargins(0,0,0,0)
        role_frame = QFrame()
        role_frame.setFixedWidth(120)
        role_frame.setStyleSheet("background-color: rgba(176,196,222,200); border:2px solid #8A9BB0; border-radius:5px;")
        rl = QVBoxLayout(role_frame)
        self.role_label = QLabel(f"對\n{rel}\n說")
        self.role_label.setAlignment(Qt.AlignCenter)
        self.role_label.setFont(QFont("Segoe UI", self.base_font_size + 3, QFont.Bold))
        rl.addWidget(self.role_label)
        container_layout.addWidget(role_frame)
        right = QWidget()
        rlayout = QVBoxLayout(right)
        rlayout.setContentsMargins(10,0,0,0)
        for i, reply in enumerate(replies):
            card = QFrame()
            # 如果这条回复是错误提示，用灰色
            if reply.startswith("⚠️"):
                card.setStyleSheet("background-color:#E8E8E8; border:3px solid #B0B0B0; border-radius:8px;")
            else:
                card.setStyleSheet(f"background-color:{REPLY_COLORS[i]}; border:3px solid {REPLY_BORDER_COLORS[i]}; border-radius:8px;")
            cl = QHBoxLayout(card)
            lbl = QLabel(reply)
            lbl.setWordWrap(True)
            lbl.setFont(QFont("Segoe UI", self.base_font_size))
            # 只有非错误提示才可点击
            if not reply.startswith("⚠️"):
                lbl.setCursor(Qt.PointingHandCursor)
                lbl.mousePressEvent = lambda e, r=reply, q=question, sp=rel, fw=is_followup: self.on_select(r, q, sp, fw)
            cl.addWidget(lbl)
            rlayout.addWidget(card)
        container_layout.addWidget(right)
        self.candidate_layout.addWidget(container)
        self.candidate_widgets.append(container)

    def clear_candidates(self):
        for w in self.candidate_widgets:
            self.candidate_layout.removeWidget(w)
            w.deleteLater()
        self.candidate_widgets.clear()

    def on_error(self, msg):
        self.status.setText(f"❌ 錯誤：{msg}")
        self.gen_btn.setEnabled(True)
        self.regen_btn.setEnabled(False)

    def on_select(self, reply, question, speaker, is_followup):
        if HAS_TTS:
            try:
                engine = pyttsx3.init()
                for v in engine.getProperty('voices'):
                    if 'chinese' in v.name.lower() or 'cantonese' in v.name.lower():
                        engine.setProperty('voice', v.id); break
                engine.say(reply); engine.runAndWait()
            except: pass
        now = datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S")
        self.conversation_history.append({"timestamp": now, "speaker": speaker, "question": question, "reply": reply, "is_followup": is_followup})
        ok = append_to_csv(now, speaker, question, reply, self.last_all_replies, is_followup, self.last_reasoning, self.last_gen_time)
        self.status.setText("✅ 已記錄對話" if ok else "❌ 儲存失敗")
        self.update_log_table()

    def on_custom_reply(self):
        txt = self.custom_entry.text().strip()
        if not txt: return
        if not self.conversation_history: return
        last = self.conversation_history[-1]
        now = datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S")
        self.conversation_history.append({"timestamp": now, "speaker": last.get("speaker","陌生人"),
                                          "question": last.get("question",""), "reply": txt,
                                          "is_followup": last.get("is_followup", False), "is_custom": True})
        append_to_csv(now, last.get("speaker","陌生人"), last.get("question",""), txt, [], last.get("is_followup", False), "手動輸入", 0.0)
        self.custom_entry.clear()
        self.update_log_table()

    def clear_history(self):
        self.conversation_history = []
        self.regen_count = 0
        self.regen_label.setText("重新生成次數: 0")
        self.update_log_table()
        self.clear_candidates()
        self.thinking_text.clear()

    def on_regenerate(self):
        self.regen_count += 1
        self.regen_label.setText(f"重新生成次數: {self.regen_count}")
        self.on_generate()

    def update_log_table(self):
        self.table.setRowCount(len(self.conversation_history))
        for row, t in enumerate(self.conversation_history):
            for col, key in enumerate(["timestamp","speaker","question","reply"]):
                self.table.setItem(row, col, QTableWidgetItem(t.get(key, "")))
            self.table.setItem(row, 4, QTableWidgetItem("是" if t.get("is_followup") else "否"))
        self.table.resizeRowsToContents()

if __name__ == "__main__":
    app = QApplication(sys.argv)
    window = AACApp()
    window.show()
    sys.exit(app.exec_())