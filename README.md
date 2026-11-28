<div align="center">
<img src="pics/logo.jpg" width="150" height="150" alt="My Passwords Locker">

<h1>My Passwords Locker</h1>

*一個極致安全、簡潔美觀、完全離線的 Android 中文密碼保管庫程式。*
<br><br>
[![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://)
![GitHub repo size](https://img.shields.io/github/repo-size/kongjjj2k3/My-Passwords-Locker?&style=for-the-badge)
[![Last Commit](https://img.shields.io/github/last-commit/kongjjj2k3/My-Passwords-Locker?style=for-the-badge)](https://github.com/kongjjj2k3/My-Passwords-Locker/commits)
<br>
![GitHub language count](https://img.shields.io/github/languages/count/kongjjj2k3/My-Passwords-Locker?&style=for-the-badge)
![GitHub top language](https://img.shields.io/github/languages/top/kongjjj2k3/My-Passwords-Locker?&style=for-the-badge)
[![Release](https://img.shields.io/github/release/kongjjj2k3/My-Passwords-Locker?color=0000FF&label=Release&style=for-the-badge&logo=android&logoColor=white)](https://github.com/kongjjj2k3/My-Passwords-Locker/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/kongjjj2k3/My-Passwords-Locker/total?label=Downloads&style=for-the-badge&color=lightgreen)](https://github.com/kongjjj2k3/My-Passwords-Locker/releases)


</div>

---

## 📌 專案簡介

**My Passwords Locker** 是一款專為 Android 打造的高安全性離線密碼管理工具。本程式完全**無網路權限**（不將任何資料上傳至雲端），採用頂級加密標準（BCrypt 雜湊驗證與 Android KeyStore 硬體級 AES-256 GCM 欄位加密），搭配極致緊湊美觀的 Material 3 介面，讓您安心管理所有個人帳號與敏感資訊。

---

## ✨ 核心特色與功能列表

### 🔒 頂級安全性防護 (Security Architecture)
- ✔️ **BCrypt 主密碼驗證**：採用 12 輪加鹽雜湊 (Cost Factor = 12) 比對登入，主密碼明文絕不儲存於本機。
- ✔️ **Android KeyStore + AES-256 GCM 欄位級加密**：秘密金鑰由硬體級 KeyStore Vault 保管，帳號、密碼、網站與備註存入 Room 資料庫前皆使用獨立 12-byte IV 強效加密。
- ✔️ **防止截圖與螢幕錄影防護 (FLAG_SECURE)**：全域啟用 `FLAG_SECURE`，阻擋螢幕截圖、錄影及最近開啟應用程式 (App Switcher) 視窗預覽洩漏。
- ✔️ **生物認證快速解鎖 (Biometric Unlock)**：支援指紋辨識與面容辨識，啟用後開檔即刻感應解鎖。
- ✔️ **完全離線自主**：無任何網路傳輸權限，徹底杜絕遠端洩密風險。

### 🎨 靈活個人化與自訂分類 (Customization)
- ✔️ **自訂分類管理**：預設社交、金融、工作、郵件、購物、娛樂、Wi-Fi、筆記、其他 9 大類別，並支援自由新增、修改與刪除自訂分類。
- ✔️ **分類動態計數 Chips**：頂部標籤列即時顯示各分類下的密碼數量（如 `社交 (4)`）。
- ✔️ **10 種自訂卡片背景色彩**：新增或編輯密碼時，可自由選擇馬卡龍淡色系卡片背景色（淡藍、淡綠、淡橘、淡紫、淡紅、淡青、淡黃、淡棕、淺灰與預設白）。
- ✔️ **高辨識度一鍵複製 Icon**：複製密碼按鈕內嵌醒目藍色 **「P」** 字樣，複製帳號按鈕搭配灰色頭像 Icon，快速區分不混淆。

### ⚡ 便捷操作與實用工具 (Productivity)
- ✔️ **強密碼產生器 (Password Generator)**：支援 6~32 位元長度調整、四種字元集選取（大小寫、數字、符號）與即時強度評估（弱/中/強/非常強）。
- ✔️ **極致緊湊清單 (Compact Card Layout)**：約 60dp 超薄卡片設計，單一畫面可瀏覽更多記錄。
- ✔️ **即時搜尋與多重排序**：支援輸入關鍵字搜尋，以及依標題 A-Z、Z-A 與最近修改時間排序。
- ✔️ **加密備份匯出與還原**：透過 Android SAF 選擇器匯出儲存 JSON 備份檔（密碼欄位維持強加密狀態），輕鬆進行跨裝置移轉與復原。

---

## 🛠️ 技術架構與開發技術棧

| 元件層級 | 使用技術 / 函式庫 |
| :--- | :--- |
| **開發語言** | Kotlin 2.0+ |
| **最低支援版本** | Android 7.0 (API Level 24+) |
| **目標 SDK 版本** | Android 15 (API Level 35/37) |
| **架構模式** | MVVM (Model-View-ViewModel) + Repository Pattern |
| **主密碼雜湊** | `at.favre.lib:bcrypt` (BCrypt v0.10.2) |
| **資料庫** | Android Room Database (v2.8.5) + Google KSP |
| **硬體金鑰加解密** | Android KeyStore (`AES/GCM/NoPadding` - 256 bits) |
| **生物辨識** | `androidx.biometric:biometric` (v1.1.0) |
| **UI 框架與視圖** | Material 3 Components, ViewBinding, ViewModels & StateFlow |

---

## 🚀 專案目錄結構 (Project Architecture)

```
app/src/main/java/com/kongjjj/mypasswordslocker/
├── security/
│   ├── BcryptHasher.kt          # BCrypt 主密碼加鹽雜湊與比對
│   ├── KeystoreManager.kt       # KeyStore AES-256-GCM 硬體加解密
│   └── SecurityManager.kt        # 登入狀態與生物認證開關管理
├── data/
│   ├── PasswordEntity.kt        # Room 密碼實體 (AES 加密欄位)
│   ├── CategoryEntity.kt        # Room 自訂分類實體
│   ├── PasswordDao.kt           # 密碼存取 DAO
│   ├── CategoryDao.kt           # 分類存取 DAO
│   ├── AppDatabase.kt           # Room Database (v3)
│   ├── PasswordRepository.kt    # 自動加解密數據倉庫
│   ├── CategoryRepository.kt    # 分類數據倉庫
│   └── BackupManager.kt         # JSON 加密備份匯出/匯入管理
├── model/
│   ├── VaultItem.kt             # 解密後 UI 明文模型
│   ├── Category.kt              # 分類模型與圖示/顏色對應
│   └── PasswordStrength.kt      # 密碼強度模型
├── utils/
│   ├── PasswordGenerator.kt     # 隨機強密碼生成與強度演算法
│   └── ClipboardHelper.kt       # 複製至剪貼簿與 Toast 提示
└── ui/
    ├── login/LoginFragment.kt   # BCrypt / 指紋解鎖登入頁面
    ├── vault/
    │   ├── VaultFragment.kt     # 主畫面 (搜尋/Chips/排序/選單)
    │   └── VaultAdapter.kt      # 緊湊卡片列表 Adapter
    ├── dialog/
    │   ├── AddEditEntryDialogFragment.kt     # 新增/編輯密碼對話框 (含卡片選色)
    │   ├── AddEditCategoryDialogFragment.kt  # 新增/編輯分類對話框
    │   ├── ManageCategoriesDialogFragment.kt # 分類管理對話框
    │   ├── PasswordGeneratorDialogFragment.kt# 強密碼產生器對話框
    │   ├── ChangeMasterPasswordDialogFragment.kt# 修改主密碼對話框
    │   └── SettingsDialogFragment.kt         # 設置對話框 (安全/生物解鎖/備份)
    └── viewmodel/VaultViewModel.kt  # 全局 UI 狀態與 Flow 數據流
```

---

## 📥 安裝與使用

1. 前往本專案的 [Releases 頁面](https://github.com/kongjjj2k3/My-Passwords-Locker/releases) 下載最新的 APK 檔案。
2. 在 Android 裝置上點擊安裝。
3. **初次啟動**：輸入並確認您要設定的主密碼（Master Password）。
4. **登入進入**：解鎖後點擊右下角 `+ 新增密碼` 開始添加您的個人帳號記錄！

---

## 📄 開源授權 (License)

本專案採用 [MIT License](LICENSE) 授權釋出。歡迎自由 Fork、學習與貢獻！
