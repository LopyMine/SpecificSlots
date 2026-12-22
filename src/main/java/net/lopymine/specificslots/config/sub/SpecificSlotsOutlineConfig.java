package net.lopymine.specificslots.config.sub;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Supplier;
import lombok.*;
import net.lopymine.mossylib.utils.CodecUtils;

import static net.lopymine.mossylib.utils.CodecUtils.option;

@Getter
@Setter
@AllArgsConstructor
public class SpecificSlotsOutlineConfig {

	public static final Codec<SpecificSlotsOutlineConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			option("color", 0x6A6A6A, Codec.INT, SpecificSlotsOutlineConfig::getColor),
			option("opacity", 1.0F, Codec.FLOAT, SpecificSlotsOutlineConfig::getOpacity),
			option("detail", 0.0F, Codec.FLOAT, SpecificSlotsOutlineConfig::getDetail)
	).apply(instance, SpecificSlotsOutlineConfig::new));

	private int color;
	private float opacity;
	private float detail;

	public static Supplier<SpecificSlotsOutlineConfig> getNewInstance() {
		return () -> CodecUtils.parseNewInstanceHacky(CODEC);
	}
}
