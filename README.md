# Derma · Skin Disease Mobile

Derma is a mobile application developed to support skin disease image classification research as part of a graduation thesis. Clinical skin photographs are classified into 23 DermNet categories, while dermoscopic images are classified into 7 HAM10000 classes.

The application is built using Kotlin Multiplatform, Compose Multiplatform, and Ktor. A FastAPI backend runs the machine learning models and returns prediction results along with Grad-CAM visualizations.

| Home | Prediction and Grad-CAM | History |
| :---: | :---: | :---: |
| <img src="docs/images/home.png" width="230" alt="Home screen"> | <img src="docs/images/result.png" width="230" alt="Prediction result with Grad-CAM comparison"> | <img src="docs/images/history.png" width="230" alt="Saved history"> |

<sub>The dermoscopic image in the result screen comes from [HAM10000](https://doi.org/10.7910/DVN/DBW86T) (Tschandl et al., 2018), CC BY-NC 4.0.</sub>

## System Architecture

```mermaid
flowchart LR
    U([User]) -->|Camera or Photo Picker| APP["Derma Android app"]
    APP -->|"Image + mode<br/>POST /v1/explain"| API["FastAPI backend"]
    API -->|clinical| C["DINOv2-Base 392 px<br/>+ RBF SVM<br/>23 DermNet groups"]
    API -->|dermoscopy| D["DINOv2-Base 448 px<br/>+ linear head<br/>7 HAM10000 classes"]
    C --> G["Top-3 scores<br/>Grad-CAM<br/>Recommendation"]
    D --> G
    G -->|JSON| APP
```

The complete project is split into three repositories:

| Repository | Contents |
| --- | --- |
| **skin-disease-mobile** (this repository) | Android app (Kotlin Multiplatform, Compose) |
| [skin-disease-backend](https://github.com/VoTrungKien-23520809/skin-disease-backend) | FastAPI service with the two DINOv2 models and Grad-CAM |
| [skin-disease-research](https://github.com/VoTrungKien-23520809/skin-disease-research) | Notebooks, experiment results and evaluation scripts |

## Current Features

- **Android:** Select images using the Photo Picker or capture them with the camera. Images are normalized to JPEG format (EXIF orientation correction, size limitation, and metadata removal), with support for 90-degree rotation and free-form cropping before previewing and uploading. The app also warns (without blocking) when a photo looks too dark or blurry.
- **iOS:** Shared UI, PhotosPicker, camera, image normalization, and basic image editing have been implemented in the source code.

  **iOS has not yet been built or tested on macOS/Xcode.**
- **Prediction Results:** Displays the predicted category, the top 3 ranked categories, dynamic model confidence scores, and the original image alongside the Grad-CAM overlay. Drag the divider on the image to compare the two. Users can also save, share, or re-analyze images.

  Model confidence scores do not represent the probability of having a disease.
- **Input Check:** When the server judges that a photo is not skin, or not a dermoscopic image in dermoscopy mode, the app shows a notice instead of the result. The check can be wrong, so users can still open the result. When the result carries a cancer alert, the notice shows that alert and makes the result the main button. It does not detect healthy skin.
- **Lesion Tracking (Android):** Users can add an analyzed photo to a named lesion, view earlier photos side by side, and save or share a PDF summary for a doctor. Photos are stored in app-private storage only when the user chooses this, and can be deleted. The app does not measure lesion size or change.
- **History:** Optional history functionality stores only summarized information locally on the device, without saving images. History entries can be deleted within the app.
- **Search and Categories:** Users can search their analysis history and browse the label categories retrieved directly from the API.
- **About Screen:** Displays the research scope, terms of use, and privacy information.

  In the **Android debug build**, users can long-press the `Derma` title to access server settings. The Android release build does not include this settings UI. The iOS version currently has no server settings screen.
- **Image Introduction Screen:** Displayed when the app is used for the first time. Android Photo Picker and iOS PhotosPicker only grant access to user-selected images, so the application does not request full photo library access.
- **Backend Inference:** Machine learning models run on the FastAPI backend and are not embedded directly in the mobile application.

## Architecture and Performance

- `shared/.../domain`: Contains repository contracts and use cases for image validation, image analysis requests, server health checks, category retrieval, history management, and URL normalization.
- `shared/.../data`: Handles Ktor API communication and preference storage.

  `shared/.../presentation`: Contains shared Android/iOS ViewModels that manage screen states using `StateFlow`. Composables are responsible only for rendering states and dispatching events.
- `androidApp/.../di`: Uses Hilt for Android dependency injection. iOS initializes the same dependencies in `MainViewController`, since Hilt is Android-only.
- Android image reading and editing operations run on `Dispatchers.IO` and `Dispatchers.Default`. Preview image and Grad-CAM decoding also run on `Dispatchers.Default`. Ktor network requests use suspend functions within `viewModelScope` and can be cancelled when navigating away from a screen or selecting another image.
- When switching tabs, the screen title and content update simultaneously. The navigation indicator moves accordingly, while the Home screen preserves its scroll position.
- The Android Derma app icon has a vector source file at `assets/derma.svg`.

The project uses Kotlin 2.3.21 and Hilt 2.58 with AGP 8.12.1, ensuring compatibility with the current Android Studio setup.

**Do not upgrade Hilt to version 2.59 or later without first upgrading AGP/Android Studio**, as those versions require AGP 9.

## Running Android

Set up [skin-disease-backend](https://github.com/VoTrungKien-23520809/skin-disease-backend) first. Its README covers the dependencies and the private model bundle. Then start it on your Windows machine, adjusting the path to your clone:

```powershell
cd "D:\Khóa Luận\skin-disease-backend"
uv run --locked uvicorn skin_disease.api.main:app --app-dir src --host 127.0.0.1 --port 8000
```

Then open the `D:\Khóa Luận\skin-disease-mobile\` directory in Android Studio. Wait for Gradle Sync to complete, then run the `androidApp` configuration on a Pixel 9a device or an Android Emulator.

The emulator accesses the host machine through:

`http://10.0.2.2:8000`

The application asks for user confirmation before uploading an image.

To test on a **physical Android device** over USB:

1. Enable USB debugging on your device.
2. Connect the device to your computer.
3. Run the following command when only one device is connected:

```bash
adb reverse tcp:8000 tcp:8000
```

4. In the debug build, long-press the Derma title and set the server address to:

`http://127.0.0.1:8000`

Production builds require a separately configured HTTPS server. A hosted server also needs its access key, entered on the same settings screen. See the [hosting guide](https://github.com/VoTrungKien-23520809/skin-disease-backend/blob/main/deploy/README.md).

You can also verify the Android build from PowerShell using the following command (the script automatically handles paths containing Vietnamese characters):

```powershell
powershell -ExecutionPolicy Bypass -File "D:\Khóa Luận\skin-disease-mobile\build-android.ps1"
```

## Running iOS on macOS

Open `iosApp/iosApp.xcodeproj` in Xcode, allow Xcode to execute the Gradle scripts, and select an iPhone Simulator.

Start the backend on your Mac at `127.0.0.1:8000` before testing image analysis.

The camera is unavailable in the Simulator. Use PhotosPicker to test image selection, or use a physical iPhone to test the camera workflow.

The iOS build process, camera and photo library permissions, and API connectivity still need to be verified on macOS before the iOS implementation can be considered complete.

## Limitations

This application is a research demonstration, not a medical device, and is not intended to replace professional medical advice or diagnosis.

Each model only ranks labels within its corresponding trained classification categories. Currently, neither model includes a normal skin class. Therefore, even an image of healthy skin may still be assigned a disease label with a high confidence score.

Grad-CAM only highlights image regions that influence the model's predictions. It does not identify or confirm actual diseased areas.
