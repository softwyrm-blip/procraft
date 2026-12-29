#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Theme contrast check for ProCraft's seven colour themes.

Reads the theme tokens straight out of `android/.../ui/Theme.kt` (so it never drifts from the
app), computes WCAG contrast and OKLab colour difference (Delta E) for the pairs that decide
whether things stay readable, and exits non-zero when any check fails.

Run from the repository root:  python tools/theme_contrast.py
"""

import math
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
THEME_KT = ROOT / "android/app/src/main/java/io/github/artcraftandroid/procraft/ui/Theme.kt"

THEMES = ["BLOSSOM", "BLUEBELL", "MATCHA", "PEACH", "TARO", "RAINBOW", "YUZU"]


def rgb(hexval):
    return ((hexval >> 16) & 0xFF, (hexval >> 8) & 0xFF, hexval & 0xFF)


def luminance(hexval):
    def lin(c):
        c = c / 255.0
        return c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4

    r, g, b = rgb(hexval)
    return 0.2126 * lin(r) + 0.7152 * lin(g) + 0.0722 * lin(b)


def contrast(a, b):
    la, lb = luminance(a), luminance(b)
    hi, lo = max(la, lb), min(la, lb)
    return (hi + 0.05) / (lo + 0.05)


def oklab(hexval):
    def lin(c):
        c = c / 255.0
        return c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4

    r, g, b = (lin(v) for v in rgb(hexval))
    l = 0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b
    m = 0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b
    s = 0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b
    l_, m_, s_ = (math.copysign(abs(v) ** (1 / 3), v) for v in (l, m, s))
    return (
        0.2104542553 * l_ + 0.7936177850 * m_ - 0.0040720468 * s_,
        1.9779984951 * l_ - 2.4285922050 * m_ + 0.4505937099 * s_,
        0.0259040371 * l_ + 0.7827717662 * m_ - 0.8086757660 * s_,
    )


def delta_e(a, b):
    la, lb = oklab(a), oklab(b)
    return math.sqrt(sum((x - y) ** 2 for x, y in zip(la, lb)))


def block(src, name):
    """The text of `val <name>: Color get() = ...` up to the next `val ` declaration."""
    m = re.search(r"val " + name + r":\s*Color\s+get\(\)\s*=\s*", src)
    if not m:
        raise SystemExit(f"could not find val {name} in Theme.kt")
    rest = src[m.end():]
    nxt = re.search(r"\n    (?:/\*\*|//|val )", rest)
    return rest[: nxt.start()] if nxt else rest


def fixed_colors(src, name):
    """`when (theme) { PcTheme.X -> fixed(dark, light) }` -> {theme: (dark, light)}."""
    out = {}
    for theme in THEMES:
        m = re.search(r"PcTheme\." + theme + r"\s*->\s*fixed\(\s*(0x[0-9A-Fa-f]+)\s*,\s*(0x[0-9A-Fa-f]+)\s*\)", block(src, name))
        if not m:
            raise SystemExit(f"{name}: no fixed() branch for {theme}")
        out[theme] = (int(m.group(1), 16) & 0xFFFFFF, int(m.group(2), 16) & 0xFFFFFF)
    return out


def accent_colors(src):
    """ThemeAccent: `if (light) Color(light) else Color(dark)` -> {theme: (dark, light)}."""
    out = {}
    b = block(src, "ThemeAccent")
    for theme in THEMES:
        m = re.search(
            r"PcTheme\." + theme + r"\s*->\s*if \(light\) Color\(\s*(0x[0-9A-Fa-f]+)\s*\) else Color\(\s*(0x[0-9A-Fa-f]+)\s*\)",
            b,
        )
        if not m:
            raise SystemExit(f"ThemeAccent: no branch for {theme}")
        out[theme] = (int(m.group(2), 16) & 0xFFFFFF, int(m.group(1), 16) & 0xFFFFFF)
    return out


def bar_light_colors(src):
    """Bar light branches: `PcTheme.X -> Color(0x...)` -> {theme: rgb}."""
    out = {}
    b = block(src, "Bar")
    for theme in THEMES:
        m = re.search(r"PcTheme\." + theme + r"\s*->\s*Color\(\s*(0x[0-9A-Fa-f]+)\s*\)", b)
        if not m:
            raise SystemExit(f"Bar: no light branch for {theme}")
        out[theme] = int(m.group(1), 16) & 0xFFFFFF
    return out


def ramps(src):
    """themedNow: {theme: (light_ink, light_paper, dark_ink, dark_paper)}."""
    out = {}
    m = re.search(r"val mapped = when \(theme\) \{(.*?)\n        \}", src, re.S)
    if not m:
        raise SystemExit("could not find the themed() ramp table")
    body = m.group(1)
    for theme in THEMES:
        mm = re.search(
            r"PcTheme\." + theme + r"\s*->\s*if \(asLight\) mixed\(\s*(0x[0-9A-Fa-f]+)\s*,\s*(0x[0-9A-Fa-f]+)\s*,\s*t\s*\)\s*else mixed\(\s*(0x[0-9A-Fa-f]+)\s*,\s*(0x[0-9A-Fa-f]+)\s*,\s*t\s*\)",
            body,
        )
        if not mm:
            raise SystemExit(f"ramp: no branch for {theme}")
        out[theme] = tuple(int(x, 16) & 0xFFFFFF for x in mm.groups())
    return out


def ramp_colour(ramp, grey, as_light):
    """Python port of Pc.themed's neutral mapping."""
    low, high = (ramp[0], ramp[1]) if as_light else (ramp[2], ramp[3])
    t = (grey - 0x22) / (0xF2 - 0x22) if as_light else (grey - 0x1C) / (0xED - 0x1C)
    t = max(0.0, min(1.0, t))
    out = 0
    for shift in (16, 8, 0):
        a = (low >> shift) & 0xFF
        b = (high >> shift) & 0xFF
        out = (out << 8) | int(a + (b - a) * t)
    return out


def main():
    src = THEME_KT.read_text(encoding="utf-8")
    selected = fixed_colors(src, "SelectedRow")
    picked = fixed_colors(src, "PickedRow")
    sel_ink = fixed_colors(src, "SelectedRowInk")
    glyph = fixed_colors(src, "BarGlyph")
    ring = fixed_colors(src, "ColorRing")
    accent = accent_colors(src)
    bar = bar_light_colors(src)
    ramp = ramps(src)

    checks = []  # (name, theme, look, ratio, delta, level, note)

    def check(name, theme, look, fg, bg, minimum, kind="wcag", warn_below=None):
        if kind == "wcag":
            value = contrast(fg, bg)
            ok = value >= minimum
            level = "PASS" if ok else ("WARN" if warn_below is not None and value >= warn_below else "FAIL")
            note = f"{value:.2f}:1 (min {minimum})"
            checks.append((name, theme, look, level, note))
        else:  # delta
            value = delta_e(fg, bg)
            ok = value >= minimum
            level = "PASS" if ok else "FAIL"
            checks.append((name, theme, look, level, f"ΔE {value:.3f} (min {minimum})"))

    for theme in THEMES:
        d_sel, l_sel = selected[theme]
        d_pick, l_pick = picked[theme]
        d_ink, l_ink = sel_ink[theme]
        d_acc, l_acc = accent[theme]
        for look, sel, pick, ink, acc in (("light", l_sel, l_pick, l_ink, l_acc), ("dark", d_sel, d_pick, d_ink, d_acc)):
            r = ramp[theme]
            light = look == "light"
            panel = ramp_colour(r, 0xE6 if light else 0x26, light)
            if light:
                layer = ramp_colour(r, 0xD8, True)
            else:
                # dark LayerRow is a 5% white wash over the dark panel (0x0DFFFFFF)
                a = 0x0D / 255.0
                layer = sum(int(((panel >> sh) & 0xFF) * (1 - a) + 255 * a) << sh for sh in (16, 8, 0))
            text = ramp_colour(r, 0x22 if light else 0xFF, light)
            title = ramp_colour(r, 0x39 if light else 0xC7, light)
            check("SelectedRowInk on SelectedRow", theme, look, ink, sel, 4.5)
            check("SelectedRowInk on PickedRow", theme, look, ink, pick, 4.5)
            check("PanelTitle on Panel", theme, look, title, panel, 4.5)
            check("Text on Panel", theme, look, text, panel, 4.5)
            check("SelectedRow vs LayerRow", theme, look, sel, layer, 1.35)
            check("SelectedRow vs LayerRow", theme, look, sel, layer, 0.10, kind="delta")
            check("PickedRow vs LayerRow", theme, look, pick, layer, 1.12)
            check("PickedRow vs LayerRow", theme, look, pick, layer, 0.045, kind="delta")
            check("Accent on Panel", theme, look, acc, panel, 3.0)
            # The lit modify square is a solid accent fill on the side bar. Its state is
            # carried by filled-vs-hollow, so this only has to prove the fill itself reads
            # on the bar in every theme and look (dark bar approximated over white).
            sidebar = bar[theme] if light else ramp_colour(r, 0x17, False)
            check("Modify lit fill on SideBar", theme, look, acc, sidebar, 2.2)
            if look == "light":
                bg = bar[theme]
                check("BarGlyph on Bar", theme, look, glyph[theme][1], bg, 3.0)
                check("Accent on Bar", theme, look, acc, bg, 3.0)
                check("ColorRing on Bar", theme, look, ring[theme][1], bg, 2.2)
                check("White on Accent (fills)", theme, look, 0xFFFFFF, acc, 3.0, warn_below=2.6)
            else:
                # dark accents are pastel: white text on a solid accent fill is a known soft spot
                check("White on Accent (fills)", theme, look, 0xFFFFFF, acc, 3.0, warn_below=2.0)

    width = max(len(c[0]) for c in checks)
    failed = 0
    warned = 0
    for name, theme, look, level, note in checks:
        if level == "FAIL":
            failed += 1
        elif level == "WARN":
            warned += 1
        print(f"{level:4}  {name:<{width}}  {theme:<8} {look:<5}  {note}")
    print()
    print(f"{len(checks)} checks · {failed} failed · {warned} warnings")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
