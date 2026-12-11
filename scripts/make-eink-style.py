#!/usr/bin/env python3
"""Builds app/src/main/assets/styles/eink.json, the E-ink map look, from the bundled Liberty style.

One ink on white, drawn for a 16-gray E Ink panel (Mudita Kompakt, 4.3 in, 800x480):

  * every color is a multiple of 0x11, one of the panel's sixteen levels;
  * roads are black outlines around a white lane, so a street reads as a line, not a gray;
  * land is white, water and buildings are one light gray, nothing is tinted;
  * labels are black with a white halo and a step larger than Liberty's;
  * no shading, no 3D buildings, no raster relief.

The layer ids and filters are Liberty's own, so the app's runtime passes (labels in the reader's
language, house numbers, Vela's route and place layers) find what they expect.

    python3 scripts/make-eink-style.py            # writes the asset
    python3 scripts/make-eink-style.py --check    # exits 1 when the asset is out of date
"""
import json
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "app/src/main/assets/styles/liberty-roboto.json")
DST = os.path.join(ROOT, "app/src/main/assets/styles/eink.json")

# The panel's sixteen levels, darkest first. Only these are used.
INK = "#000000"
WATER = "#CCCCCC"
BUILDING = "#DDDDDD"
GREEN = "#EEEEEE"
PAPER = "#FFFFFF"

# Road widths in px by zoom, per class: the white lane. The black casing is the lane plus an edge.
LANE = {
    "motorway": [(5, 1.0), (8, 1.6), (11, 2.4), (14, 4.4), (16, 7), (18, 11), (20, 18)],
    "trunk_primary": [(6, 0.9), (9, 1.3), (12, 2.2), (14, 4), (16, 6.5), (18, 10), (20, 16)],
    "secondary_tertiary": [(8, 0.8), (11, 1.2), (13, 2.0), (14, 3.0), (16, 5.5), (18, 9), (20, 14)],
    "minor": [(13, 0.8), (14, 1.7), (16, 4.0), (18, 7), (20, 11)],
    "service_track": [(14, 0.9), (16, 2.2), (18, 4.2), (20, 7)],
    "link": [(12, 0.8), (14, 2.2), (16, 4.6), (18, 8), (20, 13)],
}
# 2026-12-11: "the thin lines just don't cut it". Every lane is a quarter wider and the black edge is
# thicker (see edge()), so a road reads as a bold outlined road on the 217 ppi panel.
LANE = {k: [(z, round(w * 1.25, 2)) for z, w in v] for k, v in LANE.items()}
# Glyphs: the Noto Sans stacks Vela serves with Roboto over the Latin range (MapFonts.kt). The bundled
# Liberty names a Roboto stack on a host that no longer serves glyphs.
GLYPHS = "https://pimpinpumpkin.github.io/Vela/fonts/{fontstack}/{range}.pbf"
GLYPH_BOLD = "Noto Sans Bold"
GLYPH_ITALIC = "Noto Sans Italic"
TEXT_SCALE = 1.1
HALO = 2.0


def interp(stops):
    expr = ["interpolate", ["linear"], ["zoom"]]
    for z, w in stops:
        expr += [z, round(w, 2)]
    return expr


def edge(w):
    # Half the black line on each side of the lane. Up to 1.5 dp a side on a wide lane, 0.5 on a thin one
    # (it was 0.8 at most: about one pixel, which the 16 grays turned lopsided).
    return min(3.0, max(1.0, 0.5 * w))


def casing(stops):
    return [(z, w + edge(w)) for z, w in stops]


def road_class(layer_id):
    m = re.match(r"^(tunnel|road|bridge)_(.+?)(_casing|_hatching)?$", layer_id)
    if not m:
        return None, None
    name = m.group(2)
    kind = (m.group(3) or "").lstrip("_")
    if name in ("motorway_link", "link"):
        return "link", kind
    if name in ("street", "minor"):
        return "minor", kind
    if name in LANE:
        return name, kind
    return None, kind


def scale_sizes(expr, k):
    """Scales the outputs of a zoom function, which is how Liberty writes text-size."""
    if isinstance(expr, (int, float)):
        return round(expr * k, 2)
    if isinstance(expr, list) and expr:
        head = expr[0]
        if head == "interpolate":
            out = list(expr)
            for i in range(4, len(out), 2):
                out[i] = scale_sizes(out[i], k)
            return out
        if head == "step":
            out = list(expr)
            for i in range(2, len(out), 2):
                out[i] = scale_sizes(out[i], k)
            return out
    return expr


def glyph_stack(fonts):
    # A font stack is a list of names; the look has two faces, bold and italic.
    if isinstance(fonts, list) and fonts and isinstance(fonts[0], str):
        return GLYPH_ITALIC if "Italic" in fonts[0] else GLYPH_BOLD
    return GLYPH_BOLD


def hide(layer):
    layer.setdefault("layout", {})["visibility"] = "none"


def paint_road(layer):
    cls, kind = road_class(layer["id"])
    paint = layer.setdefault("paint", {})
    layout = layer.setdefault("layout", {})
    if kind == "hatching":
        hide(layer)
        return
    if cls is None:
        return
    stops = LANE[cls]
    if kind == "casing":
        paint["line-color"] = INK
        paint["line-width"] = interp(casing(stops))
    else:
        paint["line-color"] = PAPER
        paint["line-width"] = interp(stops)
    paint.pop("line-opacity", None)
    # Casings and lanes keep their own filters; a tunnel stays dashed so it reads as underground.
    if layer["id"].startswith("tunnel_") and kind == "casing":
        paint["line-dasharray"] = [2, 1.5]
    layout["line-cap"] = "butt" if layer["id"].startswith("tunnel_") else "round"
    layout["line-join"] = "round"


def build(src):
    style = json.loads(json.dumps(src))
    # The tile path in the bundled file is one snapshot of OpenFreeMap's; the TileJSON follows them.
    style["sources"] = {"openmaptiles": {"type": "vector", "url": "https://tiles.openfreemap.org/planet"}}
    style["name"] = "Vela E-ink"
    style["glyphs"] = GLYPHS
    layers = []
    for layer in style["layers"]:
        lid, kind = layer["id"], layer["type"]
        paint = layer.setdefault("paint", {})

        if lid == "natural_earth" or kind in ("raster", "fill-extrusion", "hillshade", "heatmap"):
            continue

        if kind == "background":
            paint["background-color"] = PAPER

        elif kind == "fill":
            if lid == "water":
                paint["fill-color"] = WATER
                paint.pop("fill-opacity", None)
            elif lid.startswith("landcover_wood") or lid in ("park", "landcover_grass", "landcover_wetland"):
                paint["fill-color"] = GREEN
                paint["fill-opacity"] = 1
                paint.pop("fill-outline-color", None)
            elif lid == "building":
                paint["fill-color"] = BUILDING
                paint.pop("fill-outline-color", None)
                layer["minzoom"] = 16
                layer["maxzoom"] = 24
            elif lid == "aeroway_fill":
                paint["fill-color"] = BUILDING
            else:
                hide(layer)  # landuse tints and landcover: white land carries no shading

        elif kind == "line":
            if lid.startswith(("tunnel_", "road_", "bridge_")):
                if re.search(r"(rail|path_pedestrian)", lid):
                    if lid.endswith("hatching"):
                        hide(layer)
                    elif "rail" in lid:
                        paint["line-color"] = INK
                        paint["line-width"] = interp([(13, 1.2), (16, 2.0), (20, 3.2)])
                        paint["line-dasharray"] = [3, 3]
                    else:
                        paint["line-color"] = INK
                        paint["line-width"] = interp([(14, 1.4), (18, 3.0), (20, 4.0)])
                        paint["line-dasharray"] = [1, 1.6]
                else:
                    paint_road(layer)
            elif lid.startswith("waterway"):
                paint["line-color"] = INK
                paint["line-opacity"] = 1
                paint["line-width"] = interp([(8, 0.6), (13, 1.2), (20, 3.5)])
            elif lid.startswith("boundary"):
                paint["line-color"] = INK
                paint["line-opacity"] = 1
                paint["line-width"] = interp([(2, 1.0), (6, 1.6), (12, 2.4)])
                paint["line-dasharray"] = [4, 2.5] if lid == "boundary_2" else [1.5, 2.5]
            elif lid == "park_outline":
                hide(layer)
            else:
                paint["line-color"] = INK

        elif kind == "symbol":
            layout = layer.setdefault("layout", {})
            if "shield" in lid:
                hide(layer)  # the shield sprites are colored; the road name carries the road
            else:
                if "text-size" in layout:
                    layout["text-size"] = scale_sizes(layout["text-size"], TEXT_SCALE)
                if "text-font" in layout:
                    layout["text-font"] = [glyph_stack(layout["text-font"])]
                # Atlas draws a sparse map: later POIs, more air around every label, road names far apart.
                if lid.startswith("poi"):
                    layer["minzoom"] = max(layer.get("minzoom", 0), 16)
                layout["text-padding"] = max(layout.get("text-padding", 2) if isinstance(layout.get("text-padding", 2), (int, float)) else 2, 6)
                if lid.startswith("highway-name"):
                    layout["symbol-spacing"] = 450
                paint["text-color"] = INK
                paint["text-halo-color"] = PAPER
                paint["text-halo-width"] = HALO
                paint["text-halo-blur"] = 0
                paint.pop("text-opacity", None)
                if "icon-image" in layout:
                    paint["icon-opacity"] = 1
        layers.append(layer)
    style["layers"] = layers
    return style


def main():
    src = json.load(open(SRC))
    out = json.dumps(build(src), indent=1, ensure_ascii=False) + "\n"
    if "--check" in sys.argv:
        cur = open(DST).read() if os.path.exists(DST) else ""
        sys.exit(0 if cur == out else 1)
    with open(DST, "w") as f:
        f.write(out)
    print("wrote", DST, len(out), "bytes")


if __name__ == "__main__":
    main()
