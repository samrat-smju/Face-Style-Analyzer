# Face Style Analyzer

An Android-first face-shape and hairstyle guidance app, built with Kotlin, Jetpack Compose, and Google ML Kit Face Detection. The visual direction is premium and dark, with mint accents and a facial-landmark overlay.

## Current implementation

- Import a face photo from the Android system picker.
- Detect a face using on-device ML Kit face detection.
- Draw detected facial contour and feature landmark points over the photo.
- Produce a rough face-shape estimate from the detected face bounding box.
- Show a heuristic confidence indicator and shape-oriented haircut suggestions.
- Keep processing on-device; this starter does not upload photos.

## Important capability boundaries

This is the first implementation slice, not a finished UMAX/Lux Max-style product. The face-shape classifier is a transparent geometric heuristic with low confidence, not a validated facial-measurement model. The confidence percentage describes only the heuristic's internal confidence and must not be read as an attractiveness rating. Hairline position, hair density, hair texture, medical hair-loss conditions, true 3D reconstruction, and generated hairstyle previews are **not** implemented in this version. The landmark overlay is 2D.

## Requirements

- Android Studio Ladybug or newer
- JDK 17
- Android SDK 35
- Gradle 8.9+ (Android Gradle Plugin 8.7.3)

Open the repository in Android Studio and sync Gradle. Then run:

```bash
gradle :app:testDebugUnitTest
gradle :app:assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Privacy

The app uses Android's system photo picker and processes the selected image locally with ML Kit. It does not request broad storage access, send images to a server, or persist selected photos. You can close the app to clear the current in-memory scan.

## Roadmap

1. Add a dedicated camera capture flow with capture guidance and quality checks.
2. Replace the face-box heuristic with a validated contour-based shape model and confidence calibration.
3. Add hairline/hair segmentation using an explicitly documented on-device model.
4. Add hairstyle previews with clear disclosure when a preview is synthetic.
5. Add scan history only with explicit opt-in and local encryption.
6. Add screenshot/UI tests and device-level testing across Android versions.

## License

MIT (see LICENSE).
