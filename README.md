# Koi Duo

Two butterfly koi circle a water lily on a round Wear OS watch face. Choose a digital clock with the date or an analog dial with gold hands. Four complications stay visible when the pond fades to black in always-on mode.

<p align="center">
  <a href="docs/digital.png"><img src="docs/koi-duo.webp" width="300" alt="Animated digital face with a red and white koi and a gold and indigo koi swimming around the time"></a>
  <a href="docs/analog.png"><img src="docs/analog.png" width="300" alt="Analog face with four round complications behind the hands"></a>
</p>

<p align="center">
  <a href="docs/digital.png">Digital still</a> · <a href="docs/analog.png">Analog still</a> · <a href="docs/koi-duo.webp">One-minute swim loop</a>
</p>

**Requires Wear OS 7 or later (API 37).** The watch face uses [Watch Face Format 5](https://developer.android.com/training/wearables/wff/release-notes) to give each clock style its own complication layout. The design was tested on a Pixel Watch 4. All previews are local renders with sample values. Fonts, icons and animation speed can vary on the watch.

## Get it on your watch

1. Install JDK 17 or 21, Android SDK Platform 36 and the Android SDK Platform-Tools. Set `ANDROID_HOME` to your SDK directory or open the project in Android Studio and let it locate the SDK.
2. Clone and build the project. Gradle generates the artwork during the build.

   ```sh
   git clone https://github.com/Danmoreng/koi-duo.git
   cd koi-duo
   ./gradlew :watchface:assembleDebug
   ```

   On Windows, use `.\gradlew.bat :watchface:assembleDebug` in PowerShell.

3. [Connect your watch with ADB](https://developer.android.com/training/wearables/get-started/debugging). Copy its serial from `adb devices` and replace `WATCH_SERIAL` below.

   ```sh
   adb -s WATCH_SERIAL install -r watchface/build/outputs/apk/debug/watchface-debug.apk
   ```

4. Press and hold the current watch face, choose **Add watch face**, then select **Koi Duo**. To customize it, press and hold the face and choose **Edit**.

Keep using the same signing key for updates. The package ID is `de.koipond.dial`.

## Customize the face

| Position | Default data | Digital | Analog |
| --- | --- | --- | --- |
| Top left | Steps | Edge bar | Inner circle |
| Top right | Watch battery | Edge bar | Inner circle |
| Bottom left | Heart rate | Edge bar | Inner circle |
| Bottom right | Daily distance | Edge bar | Inner circle |

- **Clock style** switches between digital and analog. Each style remembers its own complication choices.
- **Edge bars (digital)** switches between gold bars on dark arcs and compact icons with values. A bar indicates where the value falls within the range supplied by its provider.
- **Complications** lets you change or clear any slot. If a slot is empty, choose a compatible provider installed on your watch.
- **Add “km” at bottom right** adds a label to a metric distance. Turn it off for miles or for a different complication. The switch does not convert units.

The fitness defaults use Fitbit on Pixel Watch. Wear OS can supply steps and heart rate if the Fitbit providers are unavailable. Distance stays empty until a compatible provider is available. The watch face requests no permissions. The selected providers control data access, units and refresh intervals.

### Always-on display

<p align="center">
  <img src="docs/digital_ambient.png" width="240" alt="Always-on digital time, date and four dimmed edge bars">
  <img src="docs/analog_ambient.png" width="240" alt="Always-on hands with dimmed hour markers and four values">
</p>

The fish, water and decorative backgrounds disappear. Time and complication values remain visible, along with the date and optional bars in digital mode.

## How the fish move

The [artwork generator](artwork/src/main/java/de/koipond/watch/DialArt.java) draws each fish along a [curved spine](artwork/src/main/java/de/koipond/watch/KoiSpine.java). Scales, markings and fins follow the body as it bends. The generator produces two transparent sequences of 120 and 150 frames. At 30 frames per second, the fish complete their tail cycles in four and five seconds.

The [watch face](watchface/src/main/dial/watchface.xml) moves each fish around the center in about 30 seconds. Once per second it sets a new angle and lets Wear OS interpolate the arc clockwise. Both swim cycles and the orbit line up again after a minute. The APK contains only resources. The Java renderer runs on the build machine.

See [Building and checking the artwork](docs/build.md) for preview generation, validation and the project layout.

## Credits and license

The painted koi and their movement were inspired by **[Ripple](https://github.com/dmtrKovalenko/fframes/tree/de31c7c93977161632dc8ce595e6535da1c909ee/examples/ripple)** by [Dmitriy Kovalenko](https://github.com/dmtrKovalenko), contributed to *fframes* in [pull request #328](https://github.com/dmtrKovalenko/fframes/pull/328). Koi Duo draws its own fish and pond in Java2D. The previews above were generated from this repository.

Koi Duo is released under the [MIT License](LICENSE). See the [credits and third-party notices](THIRD_PARTY_NOTICES.md) for the [fframes MIT license](licenses/fframes-MIT.txt) and the Gradle wrapper license.
