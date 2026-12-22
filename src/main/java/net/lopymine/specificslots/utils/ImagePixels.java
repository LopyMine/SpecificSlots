package net.lopymine.specificslots.utils;

import com.mojang.blaze3d.platform.NativeImage;

public final class ImagePixels {

	private ImagePixels() {
	}

	public static int get(NativeImage image, int x, int y) {
		//? if >=1.21.2 {
		return image.getPixel(x, y);
		//?} else {
		/*return fromAbgr(image.getPixelRGBA(x, y));
		*///?}
	}

	public static void set(NativeImage image, int x, int y, int argb) {
		//? if >=1.21.2 {
		image.setPixel(x, y, argb);
		//?} else {
		/*image.setPixelRGBA(x, y, fromAbgr(argb));
		*///?}
	}

	public static void setAbgr(NativeImage image, int x, int y, int abgr) {
		//? if >=1.21.2 {
		image.setPixelABGR(x, y, abgr);
		//?} else {
		/*image.setPixelRGBA(x, y, abgr);
		*///?}
	}

	private static int fromAbgr(int color) {
		return color & 0xFF00FF00 | (color & 0xFF) << 16 | color >> 16 & 0xFF;
	}
}
