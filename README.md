Here is a professional, plain-text `README.md` file suitable for a standard engineering repository. It removes all iconography and focuses strictly on technical documentation.

---

```markdown
# Maharaj Touchpad

Maharaj Touchpad is a Bluetooth remote control application that converts an Android device into a peripheral input device for Windows PCs. It functions as a trackpad, keyboard, and media controller, utilizing RFCOMM sockets for low-latency communication.

## Features

- **Touchpad Control:** Supports cursor movement, left/right clicks, scrolling, and tap-to-click functionality.
- **Full Keyboard:** Implements a standard QWERTY layout with support for function keys, Windows shortcuts, and special characters.
- **Productivity Tools:** Dedicated controls for text selection, copy, paste, and volume adjustment.
- **Media Support:** Integrated playback controls (Play, Pause, Mute) and volume management.
- **Orientation Lock:** Fixed portrait interface to ensure connection stability during handling.

## Project Structure

The repository is divided into two distinct modules:

Maharaj-Touchpad/
├── android_app/        # Android Studio Project (Kotlin)
│   ├── app/
│   └── build.gradle
├── pc_server/          # PC Receiver Script (Python)
│   ├── main.py
│   ├── executor.py
│   └── requirements.txt
└── README.md

## Installation

### 1. PC Server Setup (Windows)

The PC server listens for Bluetooth commands from the Android device and executes them using the `pyautogui` library.

**Prerequisites:**
- Python 3.8 or higher
- Bluetooth hardware enabled

**Steps:**
1. Navigate to the server directory:
   ```bash
   cd pc_server

```

2. Install the required dependencies:
```bash
pip install pyautogui pynput

```


3. Start the server:
```bash
python main.py

```



### 2. Android App Setup

**Prerequisites:**

* Android Studio Koala or newer
* Android device with Bluetooth enabled

**Steps:**

1. Open Android Studio.
2. Select **File > Open** and choose the `android_app` directory from this repository.
3. Allow Gradle to sync the project dependencies.
4. Connect an Android device via USB debugging or Wireless Debugging.
5. Build and run the application.

## Usage Guide

### Connection

1. Pair the Android device with the Windows PC via system Bluetooth settings.
2. Ensure the Python script is running on the PC.
3. Launch the app and select the target PC from the paired devices list.

### Controls

| Action | Method |
| --- | --- |
| **Move Cursor** | Drag single finger on the trackpad area |
| **Left Click** | Single tap |
| **Right Click** | Two-finger tap |
| **Scroll** | Two-finger drag (Up/Down) |
| **Text Selection** | Toggle "Select" button, drag on trackpad, toggle off |
| **New Line** | Press the return arrow button (Shift+Enter) |

## Troubleshooting

**Connection Failed**
Ensure the devices are paired at the system level before launching the app. Verify that no firewall is blocking the Python process.

**Application Closes on Rotation**
The application is strictly locked to portrait mode to maintain the Bluetooth socket connection. Do not force rotation.

**Input Lag**
Input sensitivity can be adjusted within the application settings menu. Ensure the PC is not under heavy load, as this affects the execution speed of the Python script.

## License

This project is licensed under the MIT License.

```

```