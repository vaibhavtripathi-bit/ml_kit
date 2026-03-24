# ML Kit Android Sample

An Android application demonstrating Google ML Kit features and implementations.

## Features

ML Kit provides on-device machine learning capabilities including:

- **Text Recognition** - Extract text from images
- **Face Detection** - Detect faces and facial landmarks
- **Barcode Scanning** - Scan various barcode formats
- **Image Labeling** - Identify objects in images
- **Object Detection** - Detect and track objects
- **Pose Detection** - Detect body pose landmarks

## Tech Stack

- **Language**: Kotlin
- **Build System**: Gradle with Kotlin DSL
- **ML Framework**: Google ML Kit
- **Platform**: Android

## Project Structure

```
ml_kit/
├── app/
│   └── src/main/java/com/vaibhav/
│       └── mlkit/           # ML Kit implementations
├── feedback/                # User feedback module
├── build.gradle.kts
└── settings.gradle.kts
```

## Requirements

- Android Studio Hedgehog or newer
- Android SDK 24+
- Kotlin 1.9+

## Getting Started

1. Clone the repository
2. Open in Android Studio
3. Sync Gradle files
4. Run on a device or emulator

## Dependencies

The project uses Google ML Kit libraries for various ML features. Check `app/build.gradle.kts` for specific versions.

## Usage

Each ML Kit feature is implemented as a separate module/screen demonstrating:
- Camera integration
- Image processing
- Result visualization
- Best practices for on-device ML

## License

MIT License
