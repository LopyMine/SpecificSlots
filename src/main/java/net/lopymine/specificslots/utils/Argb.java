package net.lopymine.specificslots.utils;

public final class Argb {

	private Argb() {
	}

	public static int alpha(int argb) {
		return argb >>> 24;
	}

	public static int red(int argb) {
		return argb >> 16 & 255;
	}

	public static int green(int argb) {
		return argb >> 8 & 255;
	}

	public static int blue(int argb) {
		return argb & 255;
	}

	public static int color(int alpha, int red, int green, int blue) {
		return (alpha & 255) << 24 | (red & 255) << 16 | (green & 255) << 8 | (blue & 255);
	}

	public static int color(int alpha, int rgb) {
		return (alpha & 255) << 24 | (rgb & 0xFFFFFF);
	}

	public static int mix(int first, int second, float progress) {
		if (alpha(first) == 0) {
			first = color(0, second);
		} else if (alpha(second) == 0) {
			second = color(0, first);
		}
		return color(mixChannel(alpha(first), alpha(second), progress), mixChannel(red(first), red(second), progress), mixChannel(green(first), green(second), progress), mixChannel(blue(first), blue(second), progress));
	}

	private static int mixChannel(int first, int second, float progress) {
		return Math.round(first + (second - first) * progress);
	}

	public static int white(float alpha) {
		return color(Math.round(Math.max(0.0F, Math.min(1.0F, alpha)) * 255.0F), 0xFFFFFF);
	}
}
