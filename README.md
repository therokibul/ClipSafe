# ClipSafe

**ClipSafe** is a secure, local-only clipboard manager for Android, built with Flutter and native Kotlin. It features a custom Android keyboard extension that allows you to easily paste your saved clips into any application.

## 🚀 Features

### 📋 Smart Clipboard Manager
*   **Automatic Capture**: Monitors your clipboard in the background (while the app is running) and saves copied text automatically.
*   **Local Storage**: All data is stored securely on your device using SQLite. No cloud sync, ensuring your data remains private.
*   **Organize**: Pin important clips to keep them at the top.
*   **Search**: Instantly find clips with a built-in search bar.
*   **Edit & Title**: Edit clip content and assign custom titles (e.g., "Home Address") for easy identification.
*   **Sort by Recent**: Recently added or edited clips automatically move to the top.

### ⌨️ Native Android Keyboard
*   **Custom Extension**: A dedicated keyboard (`ClipSafe Input Service`) to access your clipboard history from any app.
*   **One-Tap Paste**: Tap any clip in the keyboard list to insert it immediately.
*   **Dynamic Height**: Adjust the keyboard height from the App Settings to match your preference.
*   **Theme Sync**: The keyboard automatically adapts to your app's theme (Dark/Light/System).

### 🎨 Modern UI/UX
*   **Material 3 Design**: Built with the latest Material 3 Expressive design capability.
*   **Theme Selection**: Choose between System, Light, and Dark modes.
*   **Safety**: Confirmation dialogs prevent accidental deletion of clips.

## 🛠️ Setup & Usage

1.  **Install**: Build and install the APK on your Android device.
2.  **Enable Keyboard**: 
    *   Open the app and grant necessary permissions.
    *   Go to **System Settings > System > Languages & input > On-screen keyboard**.
    *   Toggle on **ClipSafe**.
3.  **Usage**:
    *   Copy text normally; ClipSafe saves it.
    *   When typing in another app, switch your keyboard (using the globe icon or keyboard switcher) to **ClipSafe**.
    *   Tap a clip to paste it.

## 🏗️ Built With

*   **Flutter**: Cross-platform UI framework.
*   **Kotlin**: Native Android InputMethodService.
*   **SQLite (sqflite)**: Local database.
*   **Riverpod**: State management.
*   **Material 3**: UI Design system.

## 🔒 Privacy

ClipSafe is designed with privacy as the #1 priority. It does not have Internet permissions (`android.permission.INTERNET` is not used), so your clipboard data **never** leaves your device.
