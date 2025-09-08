# DopaminDetox

Personal project for a Dopamine Detox mobile app. Developed in Kotlin using Android/Gradle stack.

---

## 🚀 Overview

DopaminDetox is an Android app designed to help users reduce dopamine-inducing behaviors by tracking screen time, blocking distracting apps, and promoting healthier digital habits. The app allows you to set usage limits, schedule detox periods, and get reminders/notifications when usage exceeds thresholds.

---

## 📂 Project Structure

- **app/** — Android app module containing source code (UI, logic, activities/fragments).  
- **gradle/** — Build scripts and configuration for setting up the project dependencies.  
- **.idea/** — IDE-specific config (IntelliJ/Android Studio).  
- **build.gradle.kts**, **settings.gradle.kts**, **gradle.properties**, etc. — Project-level Gradle setup and property management.

---

## ⚙ Features

- Set daily usage limits for specific apps.  
- Define detox periods during which distracting apps are blocked or notifications are suppressed.  
- Get alerts/notifications when close to or exceeding usage limits.  
- Clean UI with customizable settings for scheduling and app blocking.

---

## 🛠 Tech Stack

- **Language:** Kotlin  
- **Platform:** Android  
- **Build System:** Gradle (Kotlin DSL)  
- **Tools & Libraries:** Android SDK / Jetpack components (LiveData, ViewModel, etc.), Notification Manager, possibly Alarm / WorkManager for scheduling.

---

## 📋 Requirements

- Android device or emulator (API level compatible)  
- Android Studio with Kotlin support  
- Gradle (as per project)  

---

## 📦 Installation & Running

1. Clone the repo:  
   ```bash
   git clone https://github.com/AVJ125/DopaminDetox.git
   ```
2. Open in Android Studio.  
3. Sync Gradle and download dependencies.  
4. Build and run on emulator or device.

---

## 🔧 Configuration & Customization

- Adjust usage limit thresholds or detox schedules via app settings.  
- Fine-tune notifications or blocking behavior.  
- Add/remove apps to “whitelist” or “blocklist”.  
- Theme / UI customization as needed.

---

## 🧪 Possible Improvements / Future Work

- Analytics dashboard to show usage trends over time.  
- Integration with system-level usage stats (Android’s Digital Wellbeing API) for more accurate tracking.  
- Dark mode / theming.  
- Export/import user settings.  
- A companion widget or home screen shortcut.

---

## 📄 License

This project is open-source (MIT / Apache / your choice) — feel free to use and modify.  

---

## 🤝 Contributing

Contributions are welcome! If you find bugs, want to add features, or have UI/UX suggestions — open an issue or submit a pull request.  

---

## 👤 Author

AVJ125 — personal project for growth and digital wellness.
