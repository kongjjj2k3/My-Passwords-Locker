**English** | [繁體中文](README_ZHTW.md)
<div align="center">
<img src="pics/logo.jpg" width="150" height="150" alt="My Passwords Locker">

<h1>𝗠𝘆 𝗣𝗮𝘀𝘀𝘄𝗼𝗿𝗱𝘀 𝗟𝗼𝗰𝗸𝗲𝗿</h1>

*An extremely secure, clean, and beautiful fully offline password vault app for Android.*
<br><br>
[![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://)
![GitHub repo size](https://img.shields.io/github/repo-size/kongjjj2k3/My-Passwords-Locker?&style=for-the-badge)
[![License](https://img.shields.io/badge/License-MIT-orange?style=for-the-badge)](LICENSE.txt)
[![Last Commit](https://img.shields.io/github/last-commit/kongjjj2k3/My-Passwords-Locker?style=for-the-badge)](https://github.com/kongjjj2k3/My-Passwords-Locker/commits)
<br>
![GitHub language count](https://img.shields.io/github/languages/count/kongjjj2k3/My-Passwords-Locker?&style=for-the-badge)
![GitHub top language](https://img.shields.io/github/languages/top/kongjjj2k3/My-Passwords-Locker?&style=for-the-badge)
[![Release](https://img.shields.io/github/release/kongjjj2k3/My-Passwords-Locker?color=0000FF&label=Release&style=for-the-badge&logo=android&logoColor=white)](https://github.com/kongjjj2k3/My-Passwords-Locker/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/kongjjj2k3/My-Passwords-Locker/total?label=Downloads&style=for-the-badge&color=lightgreen)](https://github.com/kongjjj2k3/My-Passwords-Locker/releases)


</div>

---

## 📌 Project Introduction

**My Passwords Locker** is a highly secure offline password management tool built specifically for Android. The app has **no network permission at all** (it does not upload any data to the cloud) and uses top-tier encryption standards (BCrypt hash verification and Android KeyStore hardware-backed AES-256 GCM field-level encryption), paired with an extremely compact and beautiful Material 3 interface, so you can manage all your personal accounts and sensitive information with peace of mind.

---

## ✨ Core Features and Function List

### 🔒 Top-Tier Security Protection (Security Architecture)
- ✔️ **BCrypt Master Password Verification**: Uses 12-round salted hashing (Cost Factor = 12) for login comparison; the plaintext master password is never stored locally.
- ✔️ **Android KeyStore + AES-256 GCM Field-Level Encryption**: Secret keys are kept in the hardware-backed KeyStore Vault. Account, password, website, and notes are strongly encrypted with a unique 12-byte IV before being stored in the Room database.
- ✔️ **Screenshot and Screen Recording Protection (FLAG_SECURE)**: `FLAG_SECURE` is enabled globally to block screenshots, screen recordings, and leaks through App Switcher previews.
- ✔️ **Biometric Quick Unlock**: Supports fingerprint and face recognition; when enabled, biometric unlock is prompted immediately upon opening the app.
- ✔️ **Fully Offline and Self-Contained**: No network transmission permission whatsoever, completely eliminating the risk of remote data leaks.

### 🎨 Flexible Personalization and Custom Categories (Customization)
- ✔️ **Custom Category Management**: Includes 9 default categories—Social, Finance, Work, Email, Shopping, Entertainment, Wi-Fi, Notes, and Other—and supports freely adding, editing, and deleting custom categories.
- ✔️ **Dynamic Category Count Chips**: The top tab bar displays the number of passwords in each category in real time (e.g., `Social (4)`).
- ✔️ **10 Custom Card Background Colors**: When adding or editing a password, you can freely choose a pastel card background color (light blue, light green, light orange, light purple, light red, light cyan, light yellow, light brown, light gray, and default white).
- ✔️ **Highly Recognizable One-Tap Copy Icons**: The copy-password button embeds a prominent blue **"P"**, while the copy-account button uses a gray avatar icon, making them easy to distinguish at a glance.

### ⚡ Convenient Operations and Practical Tools (Productivity)
- ✔️ **Strong Password Generator**: Supports length adjustment from 6 to 32 characters, selection of four character sets (uppercase/lowercase, numbers, symbols), and real-time strength evaluation (Weak / Medium / Strong / Very Strong).
- ✔️ **Ultra-Compact Card Layout**: Approximately 60dp ultra-thin card design, allowing more records to be viewed on a single screen.
- ✔️ **Real-Time Search and Multiple Sorting Options**: Supports keyword search and sorting by title A-Z, Z-A, and most recently modified.
- ✔️ **Encrypted Backup Export and Restore**: Export and save JSON backup files via the Android SAF picker (password fields remain strongly encrypted), making cross-device migration and recovery easy.

---
![My-Passwords-Locker](pics/2.jpg)
---
## 🛠️ Technical Architecture and Development Stack

| Component Layer | Technology / Library Used |
| :--- | :--- |
| **Development Language** | Kotlin 2.0+ |
| **Minimum Supported Version** | Android 7.0 (API Level 24+) |
| **Target SDK Version** | Android 15 (API Level 35/37) |
| **Architecture Pattern** | MVVM (Model-View-ViewModel) + Repository Pattern |
| **Master Password Hashing** | `at.favre.lib:bcrypt` (BCrypt v0.10.2) |
| **Database** | Android Room Database (v2.8.5) + Google KSP |
| **Hardware Key Encryption/Decryption** | Android KeyStore (`AES/GCM/NoPadding` - 256 bits) |
| **Biometrics** | `androidx.biometric:biometric` (v1.1.0) |
| **UI Framework and Views** | Material 3 Components, ViewBinding, ViewModels & StateFlow |

---


## 📥 Installation and Usage

1. Go to the project's [Releases page](https://github.com/kongjjj2k3/My-Passwords-Locker/releases) and download the latest APK file.
2. Tap to install on your Android device.
3. **First launch**: Enter and confirm the Master Password you want to set.
4. **Log in**: After unlocking, tap `+ Add Password` in the bottom-right corner to start adding your personal account records!

---
## 📄 Open Source License (License)
This project is released under the  [MIT License](LICENSE.txt) . You are welcome to freely fork, learn from, and contribute to it!
