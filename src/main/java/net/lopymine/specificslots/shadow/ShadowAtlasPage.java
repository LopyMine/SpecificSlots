package net.lopymine.specificslots.shadow;

import com.mojang.blaze3d.platform.NativeImage;
import lombok.Getter;
import net.lopymine.specificslots.SpecificSlots;
import net.lopymine.specificslots.utils.ImagePixels;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

//? if >=26.4 {
/*import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.texture.*;
*///?} else {
import net.minecraft.client.renderer.texture.DynamicTexture;
//?}

public class ShadowAtlasPage {

	private static final int CELLS = 16;

	private final int number;
	private final int cellSize;
	private final int size;
	@Getter
	private final Identifier id;
	//? if >=26.4 {
	/*private final NativeImage pixels;
	private final TextureResources texture;
	*///?} else {
	private final DynamicTexture texture;
	//?}
	private int used;
	private boolean dirty;

	public ShadowAtlasPage(String folder, int number, int cellSize) {
		this.number   = number;
		this.cellSize = cellSize;
		this.size     = CELLS * cellSize;
		this.id       = SpecificSlots.id(folder + "/page_" + number);
		//? if >=26.4 {
		/*this.pixels  = new NativeImage(this.size, this.size, true);
		this.texture = TextureResources.from2dImage(this.id::toString, this.pixels);
		Minecraft.getInstance().getTextureManager().registerProvider(this.id, new ExternalTextureProvider(this.texture));
		*///?} else {
		//? if >=1.21.6 {
		this.texture = new DynamicTexture(this.id::toString, this.size, this.size, true);
		//?} else {
		/*this.texture = new DynamicTexture(this.size, this.size, true);
		*///?}
		Minecraft.getInstance().getTextureManager().register(this.id, this.texture);
		//?}
	}

	public boolean isFull() {
		return this.used >= CELLS * CELLS;
	}

	public ShadowSprite put(NativeImage image) {
		int cell = this.used++;
		ShadowSprite sprite = new ShadowSprite(this.number, this.id, (cell % CELLS) * this.cellSize, (cell / CELLS) * this.cellSize, this.cellSize, this.size);
		this.write(sprite, image);
		return sprite;
	}

	public void write(ShadowSprite sprite, NativeImage image) {
		NativeImage pixels = this.getPixels();
		if (pixels != null) {
			for (int y = 0; y < this.cellSize; y++) {
				for (int x = 0; x < this.cellSize; x++) {
					int color = x < image.getWidth() && y < image.getHeight() ? ImagePixels.get(image, x, y) : 0;
					ImagePixels.set(pixels, sprite.u() + x, sprite.v() + y, color);
				}
			}
		}
		this.dirty = true;
	}

	private NativeImage getPixels() {
		//? if >=26.4 {
		/*return this.pixels;
		*///?} else {
		return this.texture.getPixels();
		//?}
	}

	public void uploadIfDirty() {
		if (this.dirty) {
			//? if >=26.4 {
			/*this.pixels.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), this.texture.texture());
			*///?} else {
			this.texture.upload();
			//?}
			this.dirty = false;
		}
	}

	public void close() {
		Minecraft.getInstance().getTextureManager().release(this.id);
		//? if >=26.4 {
		/*this.texture.close();
		this.pixels.close();
		*///?}
	}
}
