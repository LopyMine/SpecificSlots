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
public class SpecificSlotsSortingConfig {

	public static final Codec<SpecificSlotsSortingConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			option("sort_button_mode", SortButtonMode.LARGE, SortButtonMode.CODEC, SpecificSlotsSortingConfig::getSortButtonMode),
			option("sort_button_position", SortButtonPosition.DEFAULT, SortButtonPosition.CODEC, SpecificSlotsSortingConfig::getSortButtonPosition),
			option("sort_button_only_when_needed", true, Codec.BOOL, SpecificSlotsSortingConfig::isSortButtonOnlyWhenNeeded),
			option("hotbar_first", true, Codec.BOOL, SpecificSlotsSortingConfig::isHotbarFirst),
			option("stack_items", true, Codec.BOOL, SpecificSlotsSortingConfig::isStackItems),
			option("auto_sort_mode", AutoSortMode.DISABLED, AutoSortMode.CODEC, SpecificSlotsSortingConfig::getAutoSortMode),
			option("auto_sort_in_inventory", true, Codec.BOOL, SpecificSlotsSortingConfig::isAutoSortInInventory)
	).apply(instance, SpecificSlotsSortingConfig::new));

	private SortButtonMode sortButtonMode;
	private SortButtonPosition sortButtonPosition;
	private boolean sortButtonOnlyWhenNeeded;
	private boolean hotbarFirst;
	private boolean stackItems;
	private AutoSortMode autoSortMode;
	private boolean autoSortInInventory;

	public static Supplier<SpecificSlotsSortingConfig> getNewInstance() {
		return () -> CodecUtils.parseNewInstanceHacky(CODEC);
	}
}
