package net.lopymine.specificslots.config;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.File;
import java.util.concurrent.CompletableFuture;
import lombok.*;
import net.lopymine.mossylib.loader.MossyLoader;
import net.lopymine.mossylib.utils.*;
import net.lopymine.specificslots.SpecificSlots;
import net.lopymine.specificslots.config.sub.*;
import org.slf4j.*;

import static net.lopymine.mossylib.utils.CodecUtils.option;

@Getter
@Setter
@AllArgsConstructor
public class SpecificSlotsConfig {

	public static final Codec<SpecificSlotsConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			option("main", SpecificSlotsMainConfig.getNewInstance(), SpecificSlotsMainConfig.CODEC, SpecificSlotsConfig::getMainConfig),
			option("shadows", SpecificSlotsShadowsConfig.getNewInstance(), SpecificSlotsShadowsConfig.CODEC, SpecificSlotsConfig::getShadowsConfig),
			option("highlight", SpecificSlotsHighlightConfig.getNewInstance(), SpecificSlotsHighlightConfig.CODEC, SpecificSlotsConfig::getHighlightConfig),
			option("sorting", SpecificSlotsSortingConfig.getNewInstance(), SpecificSlotsSortingConfig.CODEC, SpecificSlotsConfig::getSortingConfig)
	).apply(instance, SpecificSlotsConfig::new));

	private static final File CONFIG_FILE = MossyLoader.getConfigDir().resolve(SpecificSlots.MOD_ID + ".json5").toFile();
	private static final Logger LOGGER = LoggerFactory.getLogger(SpecificSlots.MOD_NAME + "/Config");
	private static SpecificSlotsConfig INSTANCE;

	private SpecificSlotsMainConfig mainConfig;
	private SpecificSlotsShadowsConfig shadowsConfig;
	private SpecificSlotsHighlightConfig highlightConfig;
	private SpecificSlotsSortingConfig sortingConfig;

	private SpecificSlotsConfig() {
		throw new IllegalArgumentException();
	}

	public static SpecificSlotsConfig getInstance() {
		return INSTANCE == null ? reload() : INSTANCE;
	}

	public static SpecificSlotsConfig reload() {
		return INSTANCE = SpecificSlotsConfig.read();
	}

	public static SpecificSlotsConfig getNewInstance() {
		return CodecUtils.parseNewInstanceHacky(CODEC);
	}

	private static SpecificSlotsConfig read() {
		return ConfigUtils.readConfig(CODEC, CONFIG_FILE, LOGGER);
	}

	public void saveAsync() {
		CompletableFuture.runAsync(this::save);
	}

	public synchronized void save() {
		ConfigUtils.saveConfig(this, CODEC, CONFIG_FILE, LOGGER);
	}
}
