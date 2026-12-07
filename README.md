# Welcome #

**TKWeek** is a date and calendaring tool for Android. It is published under the terms of the MIT License. The app was first released in 2010. Want to help improve the app? Contributions are welcome.

## Gradle cheat sheet

- Run tests: `./gradlew testDebugUnitTest connectedDebugAndroidTest`
- Update store screenshots for every device class: `./gradlew :screenshots:generateStoreScreenshots` (starts `Pixel_10`, `Pixel_10_Pro_Fold` and `Pixel_Tablet` in turn, so none of them may already be running)
- Update the baseline profile: `./gradlew :app:generateReleaseBaselineProfile` (plain `generateBaselineProfile` would also build one for the screenshots variant, which does not ship)
