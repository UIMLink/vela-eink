# E-ink mode

Vela on a 16-gray E Ink panel (built for the Mudita Kompakt: 4.3 in, 800x480). One ink on white.

## What it does

- **App.** Black on white: no teal, no gray surfaces, no ripples (`ui/theme/Theme.kt`, `ui/EinkMode.kt`).
- **Map.** The bundled `MapStyle.EINK` look (`assets/styles/eink.json`): roads are black outlines around white lanes,
  land is white, water / parks / buildings are single light grays, labels are bold black on a white halo,
  no shading, 3D or raster relief. Vela's route, pins and POI icons are drawn black (`ui/map/EinkInk.kt`).
- **Motion.** Camera flights land in one step (`ui/map/EinkCamera.kt`); a glide is a smear of ghost frames on E Ink.
- **Switch.** Settings -> Appearance -> E-ink display mode. On by default on a device that reports itself as Mudita.
  The E-ink map look can also be picked alone under Map look.

## Regenerating the map look

`eink.json` is generated from the bundled Liberty style; edit `scripts/make-eink-style.py`, not the JSON.

    python3 scripts/make-eink-style.py            # writes app/src/main/assets/styles/eink.json
    python3 scripts/make-eink-style.py --check    # exit 1 when the asset is out of date

Every color is a multiple of 0x11 (one of the panel's sixteen levels).

## Previewing on a computer

`tools/eink-preview/` renders the style with MapLibre GL JS in a 480x800 (or 800x480) frame, quantized to 16 grays.

    cd tools/eink-preview && python3 -m http.server 8765    # then open http://127.0.0.1:8765/?lat=37.7749&lon=-122.4194&z=15

It is the map only; the app's own screens need a device or emulator.
