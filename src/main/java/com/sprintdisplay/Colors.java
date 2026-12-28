package com.sprintdisplay;

public final class Colors {
	public static int rgbAt(Config c, HudText.State state, int index, int total, long now) {
		int base = base(c, state) & 0xFFFFFF;
		double time = (now % 1_000_000L) / 1000.0 * c.speed;
		switch (c.colorMode) {
			case GRADIENT:
				return mix(base, c.secondColor, total <= 1 ? 0f : index / (float) (total - 1));
			case WAVE: {
				float t = (float) (0.5 - 0.5 * Math.cos((time * 0.5 - index * 0.06) * Math.PI * 2));
				return mix(base, c.secondColor, t);
			}
			case RAINBOW:
				return hsv(frac(time * 0.2), 1f, 1f);
			case RAINBOW_WAVE:
				return hsv(frac(time * 0.3 - index * 0.05), 1f, 1f);
			default:
				return base;
		}
	}

	public static int base(Config c, HudText.State state) {
		if (!c.perStateColors) return c.textColor;
		return switch (state) {
			case TOGGLED -> c.toggledColor;
			case HELD -> c.heldColor;
			case VANILLA -> c.vanillaColor;
		};
	}

	public static int fade(int argb, float alpha) {
		int a = Math.round((argb >>> 24) * alpha);
		return (a << 24) | (argb & 0xFFFFFF);
	}

	public static int mix(int from, int to, float t) {
		int r = Math.round(((from >> 16) & 255) * (1 - t) + ((to >> 16) & 255) * t);
		int g = Math.round(((from >> 8) & 255) * (1 - t) + ((to >> 8) & 255) * t);
		int b = Math.round((from & 255) * (1 - t) + (to & 255) * t);
		return (r << 16) | (g << 8) | b;
	}

	private static float frac(double v) {
		return (float) (v - Math.floor(v));
	}

	public static int hsv(float h, float s, float v) {
		float scaled = (h - (float) Math.floor(h)) * 6f;
		int sector = (int) scaled;
		float f = scaled - sector;
		float p = v * (1 - s);
		float q = v * (1 - s * f);
		float t = v * (1 - s * (1 - f));
		float r, g, b;
		switch (sector % 6) {
			case 0 -> { r = v; g = t; b = p; }
			case 1 -> { r = q; g = v; b = p; }
			case 2 -> { r = p; g = v; b = t; }
			case 3 -> { r = p; g = q; b = v; }
			case 4 -> { r = t; g = p; b = v; }
			default -> { r = v; g = p; b = q; }
		}
		return (Math.round(r * 255) << 16) | (Math.round(g * 255) << 8) | Math.round(b * 255);
	}

	public static float[] toHsv(int rgb) {
		float r = ((rgb >> 16) & 255) / 255f;
		float g = ((rgb >> 8) & 255) / 255f;
		float b = (rgb & 255) / 255f;
		float max = Math.max(r, Math.max(g, b));
		float min = Math.min(r, Math.min(g, b));
		float d = max - min;
		float h = 0;
		if (d > 0) {
			if (max == r) h = (g - b) / d;
			else if (max == g) h = (b - r) / d + 2;
			else h = (r - g) / d + 4;
			h /= 6;
			if (h < 0) h += 1;
		}
		return new float[] {h, max == 0 ? 0 : d / max, max};
	}
}
