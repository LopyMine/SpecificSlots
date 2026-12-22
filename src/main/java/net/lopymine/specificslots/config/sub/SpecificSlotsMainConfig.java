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
public class SpecificSlotsMainConfig {

	public static final Codec<SpecificSlotsMainConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			option("mod_enabled", true, Codec.BOOL, SpecificSlotsMainConfig::isModEnabled),
			option("switch_toasts_enabled", false, Codec.BOOL, SpecificSlotsMainConfig::isSwitchToastsEnabled)
	).apply(instance, SpecificSlotsMainConfig::new));

	private boolean modEnabled;
	private boolean switchToastsEnabled;

	public static Supplier<SpecificSlotsMainConfig> getNewInstance() {
		return () -> CodecUtils.parseNewInstanceHacky(CODEC);
	}
}
