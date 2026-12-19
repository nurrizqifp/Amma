"""Fast deterministic studio-backdrop matting, hole removal, and edge decontamination for WebP assets."""
from pathlib import Path
import sys
import numpy as np
from PIL import Image
from scipy import ndimage

DRAWABLE_DIR = Path(r"D:\.KULIAH\Amma\app\src\main\res\drawable-nodpi")
BACKUP_DIR = Path(sys.argv[1]) if len(sys.argv) > 1 else DRAWABLE_DIR
OUT_CONTACT = Path(sys.argv[2]) if len(sys.argv) > 2 else DRAWABLE_DIR / "assets_audit.png"

TARGETS = [
    "rabbit.webp",
    "royal.webp",
    "happy.webp",
    "nuri_waving.webp",
    "nuri_happy.webp",
    "nuri_thinking.webp",
    "nuri_celebrating.webp",
    "gift.webp",
    "crown.webp",
    "trophy.webp",
    "flowers.webp",
    "fountain.webp",
    "plant.webp",
    "water.webp",
]

ALLOW_INTERIOR_HOLES = {"trophy.webp", "flowers.webp", "fountain.webp", "plant.webp"}


def srgb_to_lab(rgb_float: np.ndarray) -> np.ndarray:
    """Convert [0..1] sRGB array (..., 3) to CIE LAB (D65)."""
    srgb = np.clip(rgb_float, 0.0, 1.0)
    lin = np.where(srgb <= 0.04045, srgb / 12.92, ((srgb + 0.055) / 1.055) ** 2.4)
    # sRGB to XYZ D65
    m = np.array([
        [0.4124564, 0.3575761, 0.1804375],
        [0.2126729, 0.7151522, 0.0721750],
        [0.0193339, 0.1191920, 0.9503041],
    ], dtype=np.float32)
    xyz = lin @ m.T
    xyz = xyz / np.array([0.95047, 1.00000, 1.08883], dtype=np.float32)
    eps = 216.0 / 24389.0
    kappa = 24389.0 / 27.0
    f = np.where(xyz > eps, np.cbrt(xyz), (kappa * xyz + 16.0) / 116.0)
    L = 116.0 * f[..., 1] - 16.0
    a = 500.0 * (f[..., 0] - f[..., 1])
    b = 200.0 * (f[..., 1] - f[..., 2])
    return np.stack([L, a, b], axis=-1)


def matte_studio_asset(img_pil: Image.Image, allow_holes: bool) -> Image.Image:
    rgb = np.array(img_pil.convert("RGB")).astype(np.float32)
    h, w, _ = rgb.shape

    top_corners = np.concatenate([rgb[0:8, 0:8], rgb[0:8, w - 8:w]], axis=0).reshape(-1, 3)
    bg_rgb = np.median(top_corners, axis=0).astype(np.float32)

    lab = srgb_to_lab(rgb / 255.0)
    bg_lab = srgb_to_lab((bg_rgb / 255.0).reshape(1, 1, 3))[0, 0]

    dL = (lab[:, :, 0] - bg_lab[0]) * 0.65
    da = (lab[:, :, 1] - bg_lab[1]) * 1.35
    db = (lab[:, :, 2] - bg_lab[2]) * 1.35
    delta = np.sqrt(dL * dL + da * da + db * db)

    # C flood-fill from image border using scipy.ndimage.label
    bg_candidate = delta < 9.2
    bg_labels, _ = ndimage.label(bg_candidate)
    border_labels = np.unique(
        np.concatenate([bg_labels[0, :], bg_labels[h - 1, :], bg_labels[:, 0], bg_labels[:, w - 1]])
    )
    border_labels = border_labels[border_labels > 0]
    visited = np.isin(bg_labels, border_labels)

    bg_mask = visited.copy()
    if allow_holes:
        holes = (delta < 5.2) & (~bg_mask)
        bg_mask = bg_mask | holes

    # Remove tiny isolated specks
    fg_labels, n_fg = ndimage.label(~bg_mask, structure=np.ones((3, 3), dtype=int))
    clean_fg = np.zeros((h, w), dtype=bool)
    if n_fg > 0:
        counts = np.bincount(fg_labels.ravel())
        keep = np.where(counts >= (h * w) * 0.002)[0]
        keep = keep[keep > 0]
        clean_fg = np.isin(fg_labels, keep)

    # Smooth boundary alpha matte
    struct = ndimage.generate_binary_structure(2, 2)
    eroded = ndimage.binary_erosion(clean_fg, structure=struct, iterations=2)
    dilated = ndimage.binary_dilation(clean_fg, structure=struct, iterations=2)
    edge_band = dilated & (~eroded)

    alpha = clean_fg.astype(np.float32)
    soft = np.clip((delta - 6.8) / (13.5 - 6.8), 0.0, 1.0)
    alpha = np.where(edge_band & clean_fg, np.maximum(soft, 0.25), alpha)
    alpha = np.where(edge_band & (~clean_fg), np.minimum(soft * 0.5, alpha), alpha)

    aa = ndimage.gaussian_filter(alpha, sigma=0.65)
    alpha = np.where(edge_band, 0.45 * alpha + 0.55 * aa, alpha)
    alpha = np.where(alpha < 0.04, 0.0, np.where(alpha > 0.96, 1.0, alpha))

    # Color decontamination on semi-transparent boundary pixels
    semi = (alpha > 0.04) & (alpha < 0.98)
    fg_rgb = rgb.copy()
    a_safe = np.maximum(alpha[:, :, None], 0.14)
    decon = np.clip((rgb - (1.0 - alpha[:, :, None]) * bg_rgb[None, None, :]) / a_safe, 0.0, 255.0)
    fg_rgb = np.where(semi[:, :, None], decon, fg_rgb)

    out_rgba = np.dstack([fg_rgb, np.clip(alpha * 255.0, 0, 255)]).astype(np.uint8)
    out_rgba[out_rgba[:, :, 3] == 0, :3] = 0
    return Image.fromarray(out_rgba, mode="RGBA")


def main():
    tiles = []
    bgs = [(32, 59, 96, 255), (255, 255, 255, 255), (234, 246, 255, 255)]
    processed_rabbit = None
    for name in TARGETS:
        src_path = BACKUP_DIR / name
        im = Image.open(src_path)
        tight = 4.6 if name in {"happy.webp", "crown.webp", "fountain.webp"} else 8.8
        res = matte_studio_asset(im, allow_holes=(name in ALLOW_INTERIOR_HOLES), tight_delta=tight)
        res.save(DRAWABLE_DIR / name, format="WEBP", quality=92, method=6)
        if name == "rabbit.webp":
            processed_rabbit = res
        transp = ((np.array(res)[:, :, 3] < 250).mean() * 100.0)
        print(f"Processed {name:22s} {res.size} transp={transp:5.1f}%", flush=True)

        thumb = res.resize((160, 160), Image.Resampling.LANCZOS)
        row_strip = Image.new("RGBA", (160 * 3, 160))
        for idx, col in enumerate(bgs):
            bg_tile = Image.new("RGBA", (160, 160), col)
            bg_tile.alpha_composite(thumb)
            row_strip.paste(bg_tile, (idx * 160, 0))
        tiles.append((name, row_strip))

    if processed_rabbit is not None:
        nuri_clean = processed_rabbit.resize((400, 400), Image.Resampling.LANCZOS)
        nuri_clean.save(DRAWABLE_DIR / "nuri.webp", format="WEBP", quality=92, method=6)
        print("Updated nuri.webp (400x400) from transparent rabbit.", flush=True)

    cols = 2
    rows = (len(tiles) + cols - 1) // cols
    sheet = Image.new("RGBA", (cols * 480, rows * 160), (245, 248, 252, 255))
    for i, (_, strip) in enumerate(tiles):
        r, c = divmod(i, cols)
        sheet.paste(strip, (c * 480, r * 160))
    OUT_CONTACT.parent.mkdir(parents=True, exist_ok=True)
    sheet.save(OUT_CONTACT)
    print(f"Saved audit contact sheet: {OUT_CONTACT}", flush=True)


if __name__ == "__main__":
    main()
