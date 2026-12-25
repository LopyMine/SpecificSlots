package net.lopymine.specificslots.shadow;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.InputStream;
import java.util.*;
import lombok.Getter;
import net.lopymine.mossylib.logger.MossyLogger;
import net.lopymine.specificslots.SpecificSlots;
import net.lopymine.specificslots.config.*;
import net.lopymine.specificslots.config.sub.SpecificSlotsPaletteConfig;
import net.lopymine.specificslots.shadow.ItemSnapshotRenderer.Snapshot;
import net.lopymine.specificslots.shadow.OutlineGenerator.OutlineTones;
import net.lopymine.specificslots.shadow.ShadowGenerator.ItemTones;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

public class ShadowTextures {

	private static final MossyLogger LOGGER = SpecificSlots.LOGGER.extend("Shadows");
	private static final ShadowTextures INSTANCE = new ShadowTextures();

	private final Map<Item, ShadowSprite> sprites = new IdentityHashMap<>();
	private final Map<Item, ItemTones> tones = new IdentityHashMap<>();
	private final Set<Item> empty = Collections.newSetFromMap(new IdentityHashMap<>());
	private final Set<Item> overridden = Collections.newSetFromMap(new IdentityHashMap<>());
	private final Set<Item> queue = new LinkedHashSet<>();
	private final Set<Item> inFlight = Collections.newSetFromMap(new IdentityHashMap<>());
	private final List<ShadowAtlasPage> pages = new ArrayList<>();
	private final Map<Item, ShadowSprite> outlineSprites = new IdentityHashMap<>();
	private final Map<Item, OutlineTones> outlineTones = new IdentityHashMap<>();
	private final List<ShadowAtlasPage> outlinePages = new ArrayList<>();
	//? if <1.21.6 {
	/*private final Map<Item, NativeImage> snapshots = new IdentityHashMap<>();
	private final Map<GhostStyle, Map<Item, ShadowSprite>> ghostSprites = new EnumMap<>(GhostStyle.class);
	private final Map<GhostStyle, List<ShadowAtlasPage>> ghostPages = new EnumMap<>(GhostStyle.class);
	*///?}
	@Nullable
	private ItemSnapshotRenderer renderer;
	@Getter
	private int epoch;
	private int resolution;
	@Nullable
	private ShadowSettings settings;

	public static ShadowTextures getInstance() {
		return INSTANCE;
	}

	@Nullable
	public ShadowSprite get(Item item) {
		return this.getOrRequest(this.sprites, item);
	}

	public int getTint(Item item) {
		SpecificSlotsPaletteConfig palette = SpecificSlotsConfig.getInstance().getShadowsConfig().getPaletteConfig();
		return palette.isTintable() || this.overridden.contains(item) ? palette.getShade(palette.getShadeCount() - 1) : 0xFFFFFF;
	}

	@Nullable
	public ShadowSprite getOutline(Item item) {
		return this.getOrRequest(this.outlineSprites, item);
	}

	@Nullable
	private ShadowSprite getOrRequest(Map<Item, ShadowSprite> source, Item item) {
		ShadowSprite sprite = source.get(item);
		if (sprite == null && !this.empty.contains(item) && !this.inFlight.contains(item)) {
			this.queue.add(item);
		}
		return sprite;
	}

	//? if <1.21.6 {
	/*@Nullable
	public ShadowSprite getGhost(Item item, GhostStyle style) {
		Map<Item, ShadowSprite> styleSprites = this.ghostSprites.computeIfAbsent(style, key -> new IdentityHashMap<>());
		ShadowSprite sprite = styleSprites.get(item);
		if (sprite != null) {
			return sprite;
		}
		NativeImage snapshot = this.snapshots.get(item);
		if (snapshot == null) {
			this.getOrRequest(styleSprites, item);
			return null;
		}
		List<ShadowAtlasPage> stylePages = this.ghostPages.computeIfAbsent(style, key -> new ArrayList<>());
		try (NativeImage ghost = ShadowGenerator.ghost(snapshot, style)) {
			ShadowAtlasPage page = stylePages.isEmpty() ? null : stylePages.get(stylePages.size() - 1);
			if (page == null || page.isFull()) {
				page = new ShadowAtlasPage("ghosts/" + style.getSerializedName(), stylePages.size(), this.resolution);
				stylePages.add(page);
			}
			sprite = page.put(ghost);
			page.uploadIfDirty();
		}
		styleSprites.put(item, sprite);
		return sprite;
	}
	*///?}

	public void request(Collection<Item> items) {
		for (Item item : items) {
			this.get(item);
		}
	}

	public int getPendingCount() {
		return this.queue.size() + this.inFlight.size();
	}

	public void tick() {
		Minecraft minecraft = Minecraft.getInstance();
		//? if >=26.2 {
		if (!RenderSystem.isOnRenderThread() || minecraft.gui.overlay() != null) {
		//?} else {
		/*if (!RenderSystem.isOnRenderThread() || minecraft.getOverlay() != null) {
		*///?}
			return;
		}

		int currentResolution = SpecificSlotsConfig.getInstance().getShadowsConfig().getShadowResolution().getSize();
		if (currentResolution != this.resolution) {
			if (!this.inFlight.isEmpty()) {
				return;
			}
			this.invalidate();
			if (this.renderer != null) {
				this.renderer.close();
				this.renderer = null;
			}
			this.resolution = currentResolution;
		}

		ShadowSettings current = ShadowSettings.fromConfig();
		if (this.settings != null && !this.settings.equals(current)) {
			this.settings = current;
			this.requantize();
		}
		this.settings = current;

		if (!this.queue.isEmpty() && this.inFlight.isEmpty()) {
			this.renderBatch();
		}

		this.uploadPages();
	}

	public void invalidate() {
		this.epoch++;
		this.sprites.clear();
		this.tones.clear();
		this.empty.clear();
		this.overridden.clear();
		this.queue.clear();
		this.inFlight.clear();
		this.pages.forEach(ShadowAtlasPage::close);
		this.pages.clear();
		this.outlineSprites.clear();
		this.outlineTones.clear();
		this.outlinePages.forEach(ShadowAtlasPage::close);
		this.outlinePages.clear();
		//? if <1.21.6 {
		/*this.snapshots.values().forEach(NativeImage::close);
		this.snapshots.clear();
		this.ghostSprites.clear();
		this.ghostPages.values().forEach(stylePages -> stylePages.forEach(ShadowAtlasPage::close));
		this.ghostPages.clear();
		*///?}
	}

	private void renderBatch() {
		if (this.renderer == null) {
			this.renderer = new ItemSnapshotRenderer(8, this.resolution);
		}

		List<Item> batch = new ArrayList<>();
		Iterator<Item> iterator = this.queue.iterator();
		while (iterator.hasNext() && batch.size() < this.renderer.capacity()) {
			Item item = iterator.next();
			iterator.remove();
			NativeImage shadow = this.loadOverride("shadow", item, this.resolution);
			if (shadow != null) {
				this.overridden.add(item);
				this.storeShadow(item, shadow);
			}
			NativeImage outline = this.loadOverride("outline", item, OutlineGenerator.SIZE);
			if (outline != null) {
				this.storeOutline(item, outline);
			}
			batch.add(item);
		}

		if (batch.isEmpty()) {
			return;
		}

		this.inFlight.addAll(batch);
		int batchEpoch = this.epoch;
		try {
			this.renderer.capture(batch, snapshots -> this.onRendered(batchEpoch, snapshots));
		} catch (Exception e) {
			LOGGER.error("Failed to render item snapshots", e);
			this.inFlight.clear();
			this.empty.addAll(batch);
		}
	}

	private void requantize() {
		for (Map.Entry<Item, ItemTones> entry : this.tones.entrySet()) {
			ShadowSprite sprite = this.sprites.get(entry.getKey());
			if (sprite == null || sprite.page() >= this.pages.size()) {
				continue;
			}
			try (NativeImage image = ShadowGenerator.quantize(entry.getValue(), this.getSettings())) {
				this.pages.get(sprite.page()).write(sprite, image);
			}
		}
		for (Map.Entry<Item, OutlineTones> entry : this.outlineTones.entrySet()) {
			ShadowSprite sprite = this.outlineSprites.get(entry.getKey());
			if (sprite == null || sprite.page() >= this.outlinePages.size()) {
				continue;
			}
			try (NativeImage image = OutlineGenerator.draw(entry.getValue(), this.getSettings().outlineDetail())) {
				this.outlinePages.get(sprite.page()).write(sprite, image);
			}
		}
	}

	private ShadowSettings getSettings() {
		if (this.settings == null) {
			this.settings = ShadowSettings.fromConfig();
		}
		return this.settings;
	}

	private void onRendered(int batchEpoch, List<Snapshot> snapshots) {
		for (Snapshot snapshot : snapshots) {
			try (NativeImage image = snapshot.image()) {
				if (batchEpoch != this.epoch) {
					continue;
				}
				this.inFlight.remove(snapshot.item());
				//? if <1.21.6 {
				/*NativeImage copy = new NativeImage(image.getWidth(), image.getHeight(), true);
				image.copyRect(copy, 0, 0, 0, 0, image.getWidth(), image.getHeight(), false, false);
				NativeImage previous = this.snapshots.put(snapshot.item(), copy);
				if (previous != null) {
					previous.close();
				}
				*///?}
				Item item = snapshot.item();
				ItemTones itemTones = ShadowGenerator.analyze(image, snapshot.blockLight());
				OutlineTones itemOutlineTones = OutlineGenerator.analyze(image, snapshot.blockLight());
				if (itemTones == null || itemOutlineTones == null) {
					this.empty.add(item);
				}
				if (itemTones != null && !this.sprites.containsKey(item)) {
					this.tones.put(item, itemTones);
					this.storeShadow(item, ShadowGenerator.quantize(itemTones, this.getSettings()));
				}
				if (itemOutlineTones != null && !this.outlineSprites.containsKey(item)) {
					this.outlineTones.put(item, itemOutlineTones);
					this.storeOutline(item, OutlineGenerator.draw(itemOutlineTones, this.getSettings().outlineDetail()));
				}
			} catch (Exception e) {
				LOGGER.error("Failed to generate shadow for {}", BuiltInRegistries.ITEM.getKey(snapshot.item()), e);
				this.empty.add(snapshot.item());
			}
		}
		if (batchEpoch == this.epoch) {
			this.inFlight.clear();
			this.uploadPages();
		}
	}

	private void storeShadow(Item item, NativeImage image) {
		this.sprites.put(item, store(this.pages, "shadows", this.resolution, image));
	}

	private void storeOutline(Item item, NativeImage image) {
		this.outlineSprites.put(item, store(this.outlinePages, "outlines", OutlineGenerator.SIZE, image));
	}

	private static ShadowSprite store(List<ShadowAtlasPage> pages, String folder, int cellSize, NativeImage image) {
		try (image) {
			ShadowAtlasPage page = pages.isEmpty() ? null : pages.get(pages.size() - 1);
			if (page == null || page.isFull()) {
				page = new ShadowAtlasPage(folder, pages.size(), cellSize);
				pages.add(page);
			}
			return page.put(image);
		}
	}

	private void uploadPages() {
		this.pages.forEach(ShadowAtlasPage::uploadIfDirty);
		this.outlinePages.forEach(ShadowAtlasPage::uploadIfDirty);
	}

	@Nullable
	private NativeImage loadOverride(String folder, Item item, int size) {
		Identifier itemId = BuiltInRegistries.ITEM.getKey(item);
		Identifier textureId = SpecificSlots.id("textures/%s/%s/%s.png".formatted(folder, itemId.getNamespace(), itemId.getPath()));
		Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(textureId);
		if (resource.isEmpty()) {
			return null;
		}
		try (InputStream stream = resource.get().open(); NativeImage image = NativeImage.read(stream)) {
			return ShadowGenerator.fromMask(image, size);
		} catch (Exception e) {
			LOGGER.warn("Failed to read texture override {}", textureId, e);
			return null;
		}
	}
}
