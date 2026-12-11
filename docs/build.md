# Building and checking the artwork

The [main build instructions](../README.md#get-it-on-your-watch) cover installation. Run these commands from the repository root. In PowerShell, replace `./gradlew` with `.\gradlew.bat`.

## Where to make changes

| File | What it controls |
| --- | --- |
| [watchface.xml](../watchface/src/main/dial/watchface.xml) | Clock styles, time, date, hand pivots, animation timing and always-on behavior |
| [PaintedKoi.java](../artwork/src/main/java/de/koipond/watch/PaintedKoi.java) | Body outlines, markings, fins and reflections |
| [PaintedGarden.java](../artwork/src/main/java/de/koipond/watch/PaintedGarden.java) | Water, lily pads and flowers |
| [DialSlots.java](../artwork/src/main/java/de/koipond/watch/DialSlots.java) | Slot geometry, provider defaults, units and layout selection |
| [Edge labels](../watchface/src/main/dial/edge.xml), [bars](../watchface/src/main/dial/bars.xml) and [circles](../watchface/src/main/dial/complication.xml) | Complication appearance |
| [DialSample.java](../artwork/src/main/java/de/koipond/watch/DialSample.java) | Sample values and icons used in preview images |

Keep slot IDs 1–4 for the digital layout and 5–8 for the analog layout when updating an existing installation. The same digital slots serve both the compact and bar settings. The [gold icon template](../watchface/src/main/dial/gold-icon.xml) uses the provider image as a mask.

## Generate stills

```sh
./gradlew :watchface:generateArtwork
```

Look in `watchface/build/dial-previews/` for the two styles and their ambient variants. Files ending in `_passing.png` show the fish at a different point in the orbit. To refresh the images in this guide, copy the four main previews into `docs/`. The watch reads the generated resources under `watchface/build/generated/dial/res/`.

## Render the animation

This optional step needs FFmpeg with the `libwebp_anim` encoder. The normal watch face build does not use FFmpeg. The renderer writes 900 PNGs to `watchface/build/loop/`. The WebP file shows a full minute at 15 fps. Its sample clock stays at 10:10.

```sh
./gradlew :watchface:renderLoop
ffmpeg -y -v error -framerate 15 -i watchface/build/loop/frame%03d.png -vf scale=320:320:flags=lanczos -an -c:v libwebp_anim -loop 0 -quality 83 -compression_level 3 -pix_fmt yuva420p docs/koi-duo.webp
```

## Verify a build

```sh
./gradlew :watchface:assembleDebug :watchface:lintDebug
```

The build uses Android SDK Platform 36 to package the resources and sets the minimum and target API levels to 37 for Watch Face Format 5. R8 may warn about API 37 while stripping generated classes. The finished APK should contain no DEX files. Android lint may flag resources as unused because Wear OS resolves their names from the watch face XML. Keep resource shrinking disabled.

For the two additional checks, download the validator and memory tool from [Google's watchface releases](https://github.com/google/watchface/releases/tag/latest) and save them in the ignored `build/tools/` directory using the filenames below. Validate the generated XML, which includes the full image sequences and complication definitions.

```sh
java -jar build/tools/wff-validator.jar 5 watchface/build/generated/dial/res/raw/watchface.xml
java -jar build/tools/memory-footprint.jar --watch-face watchface/build/outputs/apk/debug/watchface-debug.apk --schema-version 5 --ambient-limit-mb 10 --active-limit-mb 100 --estimate-optimization
```

On a watch, check both styles with empty and populated slots. Check zero progress, full progress, a five-digit step count and a long distance label. The bars should stop before the numbers. Let the display enter ambient mode and check that the pond disappears and the time and values stay legible.
