package net.lopymine.specificslots.shadow;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.*;
import net.lopymine.specificslots.utils.*;
import org.jetbrains.annotations.Nullable;

public class OutlineGenerator {

	public static final int SIZE = 16;

	private static final int[] NEIGHBORS = {1, -1, SIZE, -SIZE};
	private static final boolean[] CUBE = createCube();
	private static final boolean[] CUBE_EDGES = createCubeEdges();

	@Nullable
	public static OutlineTones analyze(NativeImage source, boolean blockLight) {
		int cell = source.getWidth() / SIZE;
		int minimum = blockLight ? cell * cell / 4 : cell * cell / 2;
		boolean[] mask = new boolean[SIZE * SIZE];
		float[][] colors = new float[SIZE * SIZE][];
		boolean present = false;

		for (int index = 0; index < mask.length; index++) {
			float red = 0.0F;
			float green = 0.0F;
			float blue = 0.0F;
			int count = 0;
			for (int offset = 0; offset < cell * cell; offset++) {
				int argb = ImagePixels.get(source, index % SIZE * cell + offset % cell, index / SIZE * cell + offset / cell);
				int alpha = Argb.alpha(argb);
				if (alpha < 20) {
					continue;
				}
				red += Math.min(1.0F, Argb.red(argb) / (float) alpha);
				green += Math.min(1.0F, Argb.green(argb) / (float) alpha);
				blue += Math.min(1.0F, Argb.blue(argb) / (float) alpha);
				count++;
			}
			if (count > 0 && count >= minimum) {
				mask[index]   = true;
				colors[index] = ShadowGenerator.toOkLab(red / count, green / count, blue / count);
				present       = true;
			}
		}
		return present ? new OutlineTones(mask, colors, blockLight) : null;
	}

	public static NativeImage draw(OutlineTones tones, float detail) {
		boolean[] mask = tones.mask();
		boolean[] shape = tones.blockLight() ? fillHoles(mask) : mask;
		boolean cube = tones.blockLight() && isCube(shape);
		boolean[] border = getBorder(cube ? CUBE : shape);
		boolean[] lines = border.clone();
		if (cube) {
			merge(lines, CUBE_EDGES);
		}
		if (detail > 0.0F) {
			merge(lines, getInnerLines(tones, border, cube, detail));
		}

		NativeImage result = new NativeImage(SIZE, SIZE, true);
		for (int i = 0; i < lines.length; i++) {
			if (lines[i]) {
				ImagePixels.set(result, i % SIZE, i / SIZE, 0xFFFFFFFF);
			}
		}
		return result;
	}

	private static boolean[] getInnerLines(OutlineTones tones, boolean[] border, boolean cube, float detail) {
		boolean[] mask = tones.mask();
		boolean model = tones.blockLight() && !cube;
		float[][] colors = model ? smooth(smooth(tones.colors(), mask), mask) : tones.colors();
		float threshold = cube ? 0.3F - 0.2F * detail : (0.2F - 0.14F * detail) * (model ? 0.5F : 1.0F);

		float[] contrast = new float[mask.length];
		boolean[] lines = new boolean[mask.length];
		for (int i = 0; i < mask.length; i++) {
			if (!mask[i] || border[i] || isOnSide(i) || cube && touchesCubeEdge(i)) {
				continue;
			}
			for (int offset : NEIGHBORS) {
				int neighbor = i + offset;
				if (mask[neighbor] && (cube || !border[neighbor]) && colors[neighbor][0] >= colors[i][0]) {
					contrast[i] = Math.max(contrast[i], getDistance(colors[neighbor], colors[i]));
				}
			}
			lines[i] = contrast[i] > threshold;
		}
		thin(lines, contrast);
		removeSpecks(lines);
		return lines;
	}

	private static float getDistance(float[] first, float[] second) {
		float l = first[0] - second[0];
		float a = first[1] - second[1];
		float b = first[2] - second[2];
		return (float) Math.sqrt(l * l + a * a + b * b);
	}

	private static void thin(boolean[] lines, float[] contrast) {
		for (int y = 0; y < SIZE - 1; y++) {
			for (int x = 0; x < SIZE - 1; x++) {
				int index = x + y * SIZE;
				int[] square = {index, index + 1, index + SIZE, index + SIZE + 1};
				int weakest = index;
				boolean full = true;
				for (int i : square) {
					full &= lines[i];
					if (contrast[i] < contrast[weakest]) {
						weakest = i;
					}
				}
				if (full) {
					lines[weakest] = false;
				}
			}
		}
	}

	private static void removeSpecks(boolean[] lines) {
		boolean[] source = lines.clone();
		for (int i = 0; i < lines.length; i++) {
			if (!source[i]) {
				continue;
			}
			boolean alone = true;
			for (int dy = -SIZE; dy <= SIZE; dy += SIZE) {
				for (int dx = -1; dx <= 1; dx++) {
					alone &= dx == 0 && dy == 0 || !source[i + dx + dy];
				}
			}
			if (alone) {
				lines[i] = false;
			}
		}
	}

	private static float[][] smooth(float[][] colors, boolean[] mask) {
		float[][] result = new float[colors.length][];
		List<float[]> around = new ArrayList<>();
		for (int i = 0; i < mask.length; i++) {
			if (!mask[i]) {
				continue;
			}
			around.clear();
			for (int y = Math.max(0, i / SIZE - 1); y <= Math.min(SIZE - 1, i / SIZE + 1); y++) {
				for (int x = Math.max(0, i % SIZE - 1); x <= Math.min(SIZE - 1, i % SIZE + 1); x++) {
					if (mask[x + y * SIZE]) {
						around.add(colors[x + y * SIZE]);
					}
				}
			}
			around.sort(Comparator.comparingDouble(color -> color[0]));
			result[i] = around.get(around.size() / 2);
		}
		return result;
	}

	private static boolean[] getBorder(boolean[] mask) {
		boolean[] result = new boolean[mask.length];
		for (int i = 0; i < mask.length; i++) {
			result[i] = mask[i] && (isOnSide(i) || !mask[i - 1] || !mask[i + 1] || !mask[i - SIZE] || !mask[i + SIZE]);
		}
		return result;
	}

	private static boolean[] fillHoles(boolean[] mask) {
		boolean[] outside = new boolean[mask.length];
		Deque<Integer> queue = new ArrayDeque<>();
		for (int i = 0; i < mask.length; i++) {
			if (isOnSide(i) && !mask[i]) {
				outside[i] = true;
				queue.add(i);
			}
		}
		while (!queue.isEmpty()) {
			int index = queue.poll();
			for (int offset : NEIGHBORS) {
				int next = index + offset;
				boolean wraps = Math.abs(offset) == 1 && index / SIZE != Math.floorDiv(next, SIZE);
				if (next < 0 || next >= mask.length || wraps || mask[next] || outside[next]) {
					continue;
				}
				outside[next] = true;
				queue.add(next);
			}
		}
		boolean[] result = new boolean[mask.length];
		for (int i = 0; i < mask.length; i++) {
			result[i] = !outside[i];
		}
		return result;
	}

	private static boolean isCube(boolean[] shape) {
		int common = 0;
		int total = 0;
		for (int i = 0; i < shape.length; i++) {
			common += shape[i] && CUBE[i] ? 1 : 0;
			total += shape[i] || CUBE[i] ? 1 : 0;
		}
		return common >= total * 0.94F;
	}

	private static boolean isOnSide(int index) {
		int x = index % SIZE;
		int y = index / SIZE;
		return x == 0 || y == 0 || x == SIZE - 1 || y == SIZE - 1;
	}

	private static boolean touchesCubeEdge(int index) {
		return CUBE_EDGES[index] || CUBE_EDGES[index - 1] || CUBE_EDGES[index + 1] || CUBE_EDGES[index - SIZE] || CUBE_EDGES[index + SIZE];
	}

	private static void merge(boolean[] target, boolean[] source) {
		for (int i = 0; i < target.length; i++) {
			target[i] |= source[i];
		}
	}

	private static boolean[] createCube() {
		float halfWidth = 7.07F;
		float halfHeight = 7.87F;
		boolean[] result = new boolean[SIZE * SIZE];
		for (int i = 0; i < result.length; i++) {
			float x = Math.abs(i % SIZE + 0.5F - SIZE / 2.0F);
			float y = Math.abs(i / SIZE + 0.5F - SIZE / 2.0F);
			result[i] = x <= halfWidth && y <= halfHeight - x / 2.0F;
		}
		return result;
	}

	private static boolean[] createCubeEdges() {
		int middle = SIZE / 2;
		boolean[] result = new boolean[SIZE * SIZE];
		for (int i = 1; i < middle - 1; i++) {
			int y = middle - 1 - (i + 1) / 2;
			result[middle - i + y * SIZE]     = true;
			result[middle - 1 + i + y * SIZE] = true;
		}
		for (int y = middle - 1; y < SIZE; y++) {
			result[middle + y * SIZE] = true;
		}
		return result;
	}

	public record OutlineTones(boolean[] mask, float[][] colors, boolean blockLight) {

	}
}
