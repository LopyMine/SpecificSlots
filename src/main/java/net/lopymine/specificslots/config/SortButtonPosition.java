package net.lopymine.specificslots.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import static net.lopymine.mossylib.utils.CodecUtils.option;

public record SortButtonPosition(boolean inventory, boolean right, boolean bottom, int x, int y) {

	public static final SortButtonPosition DEFAULT = new SortButtonPosition(false, false, true, 4, 4);

	public static final Codec<SortButtonPosition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			option("inventory", DEFAULT.inventory(), Codec.BOOL, SortButtonPosition::inventory),
			option("right", DEFAULT.right(), Codec.BOOL, SortButtonPosition::right),
			option("bottom", DEFAULT.bottom(), Codec.BOOL, SortButtonPosition::bottom),
			option("x", DEFAULT.x(), Codec.INT, SortButtonPosition::x),
			option("y", DEFAULT.y(), Codec.INT, SortButtonPosition::y)
	).apply(instance, SortButtonPosition::new));

}
