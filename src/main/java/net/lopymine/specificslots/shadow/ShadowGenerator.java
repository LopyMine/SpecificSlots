package net.lopymine.specificslots.shadow;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.Arrays;
import net.lopymine.specificslots.config.*;
import net.lopymine.specificslots.utils.Argb;
import net.lopymine.specificslots.utils.ImagePixels;
import org.jetbrains.annotations.Nullable;

public class ShadowGenerator {

	public static final int LIGHT = 51;
	public static final int MEDIUM = 102;
	public static final int DARK = 153;

	@Nullable
	public static ItemTones analyze(NativeImage source, boolean blockLight) {
		int width = source.getWidth();
		int height = source.getHeight();
		boolean[] mask = new boolean[width * height];
		float[] lightness = new float[width * height];
		int filled = 0;

		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				int argb = ImagePixels.get(source, x, y);
				int alpha = Argb.alpha(argb);
				if (alpha < 20) {
					continue;
				}
				int index = x + y * width;
				mask[index]      = true;
				lightness[index] = lightness(argb, alpha / 255.0F);
				filled++;
			}
		}

		return filled == 0 ? null : new ItemTones(width, height, mask, lightness, blockLight);
	}

	public static NativeImage quantize(ItemTones tones, ShadowSettings settings) {
		int width = tones.width();
		int height = tones.height();
		boolean[] mask = tones.mask();
		float[] values = settings.smoothBlocks() && tones.blockLight() ? smooth(tones.lightness(), mask, width, height) : tones.lightness();
		float[] positions = settings.splitMode() == ShadowSplitMode.PIXELS ? rankPositions(values, mask) : rangePositions(values, mask);

		NativeImage result = new NativeImage(width, height, true);
		for (int i = 0; i < mask.length; i++) {
			if (!mask[i]) {
				continue;
			}
			int level = settings.levelOf(positions[i]);
			if (level > 0) {
				ImagePixels.set(result, i % width, i / width, Argb.color(level, 255, 255, 255));
			}
		}
		return result;
	}

	public static NativeImage fromMask(NativeImage source, int size) {
		NativeImage result = new NativeImage(size, size, true);
		for (int y = 0; y < size; y++) {
			for (int x = 0; x < size; x++) {
				int alpha = Argb.alpha(ImagePixels.get(source, x * source.getWidth() / size, y * source.getHeight() / size));
				if (alpha > 0) {
					ImagePixels.set(result, x, y, Argb.color(alpha, 255, 255, 255));
				}
			}
		}
		return result;
	}

	public static float lightness(int argb, float opacity) {
		float red = Math.min(1.0F, Argb.red(argb) / 255.0F / opacity);
		float green = Math.min(1.0F, Argb.green(argb) / 255.0F / opacity);
		float blue = Math.min(1.0F, Argb.blue(argb) / 255.0F / opacity);
		return toOkLab(red, green, blue)[0];
	}

	public static float[] toOkLab(float red, float green, float blue) {
		float r = toLinear(red);
		float g = toLinear(green);
		float b = toLinear(blue);
		float l = (float) Math.cbrt(0.4122214708F * r + 0.5363325363F * g + 0.0514459929F * b);
		float m = (float) Math.cbrt(0.2119034982F * r + 0.6806995451F * g + 0.1073969566F * b);
		float s = (float) Math.cbrt(0.0883024619F * r + 0.2817188376F * g + 0.6299787005F * b);
		return new float[]{
				0.2104542553F * l + 0.7936177850F * m - 0.0040720468F * s,
				1.9779984951F * l - 2.4285922050F * m + 0.4505937099F * s,
				0.0259040371F * l + 0.7827717662F * m - 0.8086757660F * s
		};
	}

	private static float toLinear(float channel) {
		return channel <= 0.04045F ? channel / 12.92F : (float) Math.pow((channel + 0.055F) / 1.055F, 2.4F);
	}

	private static float[] rankPositions(float[] values, boolean[] mask) {
		float[] sorted = collect(values, mask);
		float[] positions = new float[values.length];
		int count = sorted.length;
		if (isFlat(sorted)) {
			Arrays.fill(positions, 0.5F);
			return positions;
		}
		float epsilon = 0.0005F;
		for (int i = 0; i < values.length; i++) {
			if (!mask[i]) {
				continue;
			}
			int darkerOrEqual = upperBound(sorted, values[i] + epsilon);
			int darker = upperBound(sorted, values[i] - epsilon);
			int brighter = count - darkerOrEqual;
			int equal = darkerOrEqual - darker;
			positions[i] = (brighter + equal / 2.0F) / count;
		}
		return positions;
	}

	private static float[] rangePositions(float[] values, boolean[] mask) {
		float[] sorted = collect(values, mask);
		float[] positions = new float[values.length];
		if (isFlat(sorted)) {
			Arrays.fill(positions, 0.5F);
			return positions;
		}
		float darkest = sorted[0];
		float brightest = sorted[sorted.length - 1];
		for (int i = 0; i < values.length; i++) {
			if (mask[i]) {
				positions[i] = (brightest - values[i]) / (brightest - darkest);
			}
		}
		return positions;
	}

	private static boolean isFlat(float[] sorted) {
		return sorted.length == 0 || sorted[sorted.length - 1] - sorted[0] < 0.04F;
	}

	private static float[] collect(float[] values, boolean[] mask) {
		float[] result = new float[values.length];
		int count = 0;
		for (int i = 0; i < values.length; i++) {
			if (mask[i]) {
				result[count++] = values[i];
			}
		}
		result = Arrays.copyOf(result, count);
		Arrays.sort(result);
		return result;
	}

	private static int upperBound(float[] sorted, float value) {
		int low = 0;
		int high = sorted.length;
		while (low < high) {
			int middle = (low + high) >>> 1;
			if (sorted[middle] <= value) {
				low = middle + 1;
			} else {
				high = middle;
			}
		}
		return low;
	}

	private static float[] smooth(float[] values, boolean[] mask, int width, int height) {
		float[] result = new float[values.length];
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				int index = x + y * width;
				if (!mask[index]) {
					continue;
				}
				float sum = 0.0F;
				int count = 0;
				for (int dy = -1; dy <= 1; dy++) {
					for (int dx = -1; dx <= 1; dx++) {
						int nx = x + dx;
						int ny = y + dy;
						if (nx < 0 || ny < 0 || nx >= width || ny >= height || !mask[nx + ny * width]) {
							continue;
						}
						int weight = dx == 0 && dy == 0 ? 2 : 1;
						sum += values[nx + ny * width] * weight;
						count += weight;
					}
				}
				result[index] = sum / count;
			}
		}
		return result;
	}

	public record ItemTones(int width, int height, boolean[] mask, float[] lightness, boolean blockLight) {

	}

	public static NativeImage ghost(NativeImage snapshot, GhostStyle style) {
		int width = snapshot.getWidth();
		int height = snapshot.getHeight();
		NativeImage result = new NativeImage(width, height, true);
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				int argb = ImagePixels.get(snapshot, x, y);
				int alpha = Argb.alpha(argb);
				if (alpha == 0) {
					ImagePixels.set(result, x, y, 0);
					continue;
				}
				float scale = 255.0F / alpha;
				float red = Math.min(1.0F, Argb.red(argb) * scale / 255.0F);
				float green = Math.min(1.0F, Argb.green(argb) * scale / 255.0F);
				float blue = Math.min(1.0F, Argb.blue(argb) * scale / 255.0F);
				float luma = red * 0.299F + green * 0.587F + blue * 0.114F;
				float gray = (0.5F + (luma - 0.5F) * style.getContrast()) * style.getBrightness() * 2.0F;
				ImagePixels.set(result, x, y, Argb.color(alpha, toByte(gray + (red - gray) * style.getSaturation()), toByte(gray + (green - gray) * style.getSaturation()), toByte(gray + (blue - gray) * style.getSaturation())));
			}
		}
		return result;
	}

	private static int toByte(float value) {
		return Math.round(Math.max(0.0F, Math.min(1.0F, value)) * 255.0F);
	}
}
