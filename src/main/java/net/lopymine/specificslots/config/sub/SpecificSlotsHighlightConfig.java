package net.lopymine.specificslots.config.sub;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Supplier;
import lombok.*;
import net.lopymine.mossylib.utils.CodecUtils;
import net.lopymine.specificslots.config.*;

import static net.lopymine.mossylib.utils.CodecUtils.option;

@Getter
@Setter
@AllArgsConstructor
public class SpecificSlotsHighlightConfig {

	public static final Codec<SpecificSlotsHighlightConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			option("highlight_enabled", true, Codec.BOOL, SpecificSlotsHighlightConfig::isHighlightEnabled),
			option("highlight_style", HighlightStyle.FILL, HighlightStyle.CODEC, SpecificSlotsHighlightConfig::getHighlightStyle),
			option("highlight_color", 0xFF3F3F, Codec.INT, SpecificSlotsHighlightConfig::getHighlightColor),
			option("highlight_opacity", 0.35F, Codec.FLOAT, SpecificSlotsHighlightConfig::getHighlightOpacity),
			option("expected_item_tooltip_enabled", true, Codec.BOOL, SpecificSlotsHighlightConfig::isExpectedItemTooltipEnabled),
			option("expected_item_text", ExpectedItemText.ITEM_NAME, ExpectedItemText.CODEC, SpecificSlotsHighlightConfig::getExpectedItemText)
	).apply(instance, SpecificSlotsHighlightConfig::new));

	private boolean highlightEnabled;
	private HighlightStyle highlightStyle;
	private int highlightColor;
	private float highlightOpacity;
	private boolean expectedItemTooltipEnabled;
	private ExpectedItemText expectedItemText;

	public static Supplier<SpecificSlotsHighlightConfig> getNewInstance() {
		return () -> CodecUtils.parseNewInstanceHacky(CODEC);
	}
}
