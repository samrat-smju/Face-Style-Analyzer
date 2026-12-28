# Face Style Analyzer

An Android-first face-shape and hairstyle guidance app, built with Kotlin, Jetpack Compose, and Google ML Kit Face Detection. The visual direction is premium and dark, with mint accents and a facial-landmark overlay.

## Current implementation

- Import a face photo from the Android photo picker.
- Detect a face using on-device ML Kit face detection.
- Draw detected facial contour and feature landmark points over the photo.
- Produce an explainable, rough face-shape estimate from the detected face bounding box.
- Offer shape-oriented haircut and styling ideas.
- Keep processing on-device; this starter does not upload photos.

## Important capability boundaries

This is an initial working slice, not a finished UMAX/Lux Max-style product. The face-shape classifier is a transparent geometric heuristic and has low confidence. It is not a validated facial-measurement model. Hairline position, hair density, hair texture, attractiveness, and medical hair-loss conditions are **not** detected in this version. The displayed style score is an experimental placeholder based on analysis confidence, not an attractiveness score. No 3D mesh reconstruction or hairstyle image generation is implemented yet; the overlay is a 2D landmark visualization.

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
