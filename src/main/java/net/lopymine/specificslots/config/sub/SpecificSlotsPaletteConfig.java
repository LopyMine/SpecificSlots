package net.lopymine.specificslots.config.sub;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.*;
import lombok.*;
import net.lopymine.mossylib.utils.CodecUtils;
import net.lopymine.specificslots.config.PaletteMode;
import net.lopymine.specificslots.utils.Argb;
import net.minecraft.util.Mth;

import static net.lopymine.mossylib.utils.CodecUtils.option;

@Getter
public class SpecificSlotsPaletteConfig {

	public static final int MAX_SHADES = 9;

	private static final int GRADIENT_ALPHA = 153;
	private static final List<Float> DEFAULT_THRESHOLDS = List.of(0.15F, 0.5F, 0.75F);

	public static final Codec<SpecificSlotsPaletteConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			option("mode", PaletteMode.GRADIENT, PaletteMode.CODEC, SpecificSlotsPaletteConfig::getMode),
			option("color", 0x000000, Codec.INT, SpecificSlotsPaletteConfig::getColor),
			option("start_color", 0x00000000, Codec.INT, SpecificSlotsPaletteConfig::getStartColor),
			option("thresholds", DEFAULT_THRESHOLDS, Codec.FLOAT.listOf(), SpecificSlotsPaletteConfig::getThresholds),
			option("shades", List.<Integer>of(), Codec.INT.listOf(), SpecificSlotsPaletteConfig::getShades)
	).apply(instance, SpecificSlotsPaletteConfig::new));

	private PaletteMode mode;
	@Setter
	private int color;
	@Setter
	private int startColor;
	private List<Float> thresholds;
	private List<Integer> shades;

	public SpecificSlotsPaletteConfig(PaletteMode mode, int color, int startColor, List<Float> thresholds, List<Integer> shades) {
		this.color      = color;
		this.startColor = startColor;
		this.thresholds = thresholds.stream().limit(MAX_SHADES - 1).map(value -> Mth.clamp(value, 0.0F, 1.0F)).sorted().toList();
		this.shades     = List.copyOf(shades);
		this.setMode(mode);
	}

	public static Supplier<SpecificSlotsPaletteConfig> getNewInstance() {
		return () -> CodecUtils.parseNewInstanceHacky(CODEC);
	}

	public SpecificSlotsPaletteConfig copy() {
		return new SpecificSlotsPaletteConfig(this.mode, this.color, this.startColor, this.thresholds, this.shades);
	}

	public void copyFrom(SpecificSlotsPaletteConfig other) {
		this.mode       = other.mode;
		this.color      = other.color;
		this.startColor = other.startColor;
		this.thresholds = other.thresholds;
		this.shades     = other.shades;
	}

	public void setMode(PaletteMode mode) {
		this.mode = mode;
		if (mode == PaletteMode.STATIC && this.shades.size() != this.getShadeCount()) {
			this.shades = this.getGradient();
		}
	}

	public int getShadeCount() {
		return this.thresholds.size() + 1;
	}

	public int getShade(int index) {
		return this.mode == PaletteMode.STATIC ? this.shades.get(index) : this.getGradient().get(index);
	}

	public void setShade(int index, int argb) {
		List<Integer> changed = new ArrayList<>(this.shades);
		changed.set(index, argb);
		this.shades = List.copyOf(changed);
	}

	public boolean isTintable() {
		return this.mode == PaletteMode.GRADIENT && Argb.alpha(this.startColor) == 0;
	}

	public List<Integer> getTextureShades() {
		if (this.mode == PaletteMode.STATIC) {
			return this.shades;
		}
		return this.isTintable() ? this.getGradient(0x00FFFFFF, 0xFFFFFF) : this.getGradient();
	}

	private List<Integer> getGradient() {
		return this.getGradient(Argb.alpha(this.startColor) == 0 ? Argb.color(0, this.color) : this.startColor, this.color);
	}

	private List<Integer> getGradient(int start, int rgb) {
		int end = Argb.color(GRADIENT_ALPHA, rgb);
		int last = this.getShadeCount() - 1;
		List<Integer> gradient = new ArrayList<>();
		for (int i = 0; i < last; i++) {
			gradient.add(Argb.mix(start, end, i / (float) last));
		}
		gradient.add(end);
		return List.copyOf(gradient);
	}

	public float getStart(int index) {
		return index > 0 ? this.thresholds.get(index - 1) : 0.0F;
	}

	public float getEnd(int index) {
		return index < this.thresholds.size() ? this.thresholds.get(index) : 1.0F;
	}

	public int getPercent(int index) {
		return Math.round((this.getEnd(index) - this.getStart(index)) * 100.0F);
	}

	public void setThreshold(int index, float value) {
		List<Float> changed = new ArrayList<>(this.thresholds);
		changed.set(index, Mth.clamp(value, this.getStart(index), this.getEnd(index + 1)));
		this.thresholds = List.copyOf(changed);
	}

	public boolean canAddShade() {
		return this.getShadeCount() < MAX_SHADES && this.getPercent(this.findWidest()) > 1;
	}

	public boolean canRemoveShade() {
		return this.getShadeCount() > 1;
	}

	public void addShade() {
		if (!this.canAddShade()) {
			return;
		}
		int index = this.findWidest();
		int middle = Math.round(this.getStart(index) * 100.0F) + this.getPercent(index) / 2;
		List<Float> changedThresholds = new ArrayList<>(this.thresholds);
		changedThresholds.add(index, middle / 100.0F);
		if (this.shades.size() == this.getShadeCount()) {
			List<Integer> changedShades = new ArrayList<>(this.shades);
			int first = Math.max(0, index - 1);
			int second = Math.min(first + 1, this.shades.size() - 1);
			changedShades.add(first + 1, Argb.mix(this.shades.get(first), this.shades.get(second), 0.5F));
			this.shades = List.copyOf(changedShades);
		}
		this.thresholds = List.copyOf(changedThresholds);
	}

	public void removeNarrowestShade() {
		List<Integer> visible = IntStream.range(0, this.getShadeCount()).filter(index -> Argb.alpha(this.getShade(index)) > 0).boxed().toList();
		Stream<Integer> candidates = visible.size() > 1 ? visible.stream() : IntStream.range(0, this.getShadeCount()).filter(index -> !visible.contains(index)).boxed();
		candidates.min(Comparator.comparingInt(this::getPercent)).ifPresent(this::removeShade);
	}

	public void removeStartColor() {
		if (!this.canRemoveShade()) {
			return;
		}
		int next = this.getGradient().get(1);
		this.removeShade(0);
		this.startColor = next;
	}

	public void removeShade(int index) {
		if (!this.canRemoveShade()) {
			return;
		}
		List<Float> changedThresholds = new ArrayList<>(this.thresholds);
		changedThresholds.remove(Math.min(index, changedThresholds.size() - 1));
		if (this.shades.size() == this.getShadeCount()) {
			List<Integer> changedShades = new ArrayList<>(this.shades);
			changedShades.remove(index);
			this.shades = List.copyOf(changedShades);
		}
		this.thresholds = List.copyOf(changedThresholds);
	}

	private int findWidest() {
		int widest = 0;
		for (int i = 1; i < this.getShadeCount(); i++) {
			if (this.getPercent(i) > this.getPercent(widest)) {
				widest = i;
			}
		}
		return widest;
	}
}
