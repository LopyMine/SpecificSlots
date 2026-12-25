package net.lopymine.specificslots.shadow;

//? if >=1.21.6 {
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.platform.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.nio.ByteBuffer;
import java.util.*;
import java.util.function.Consumer;
import lombok.Getter;
import net.lopymine.mossylib.logger.MossyLogger;
import net.lopymine.specificslots.SpecificSlots;
import net.lopymine.specificslots.utils.ImagePixels;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.*;
import org.joml.Vector4f;

//? if >=26.3 {
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.*;
import com.mojang.renderpearl.api.commands.*;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.*;
//?} elif >=26.2 {
/*import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.buffers.*;
import com.mojang.blaze3d.systems.*;
import com.mojang.blaze3d.textures.*;
*///?} else {
/*import com.mojang.blaze3d.buffers.*;
import com.mojang.blaze3d.systems.*;
import com.mojang.blaze3d.textures.*;
*///?}

public class ItemSnapshotRenderer implements AutoCloseable {

	private static final MossyLogger LOGGER = SpecificSlots.LOGGER.extend("Snapshots");

	private final int columns;
	@Getter
	private final int cellSize;
	private final int textureSize;
	private final GpuTexture texture;
	private final GpuTextureView textureView;
	private final GpuTexture depthTexture;
	private final GpuTextureView depthTextureView;
	private final SubmitNodeStorage submitNodeStorage = new SubmitNodeStorage();
	//? if >=26.1 {
	private final Projection projection = new Projection();
	private final ProjectionMatrixBuffer projectionMatrixBuffer = new ProjectionMatrixBuffer("specific_slots_items");
	//?} else {
	/*private final CachedOrthoProjectionMatrixBuffer projectionMatrixBuffer = new CachedOrthoProjectionMatrixBuffer("specific_slots_items", -1000.0F, 1000.0F, true);
	*///?}

	public ItemSnapshotRenderer(int columns, int cellSize) {
		this.columns     = columns;
		this.cellSize    = cellSize;
		this.textureSize = columns * cellSize;
		GpuDevice device = RenderSystem.getDevice();
		//? if >=26.2 {
		GpuFormat colorFormat = GpuFormat.RGBA8_UNORM;
		GpuFormat depthFormat = GpuFormat.D32_FLOAT;
		//?} else {
		/*TextureFormat colorFormat = TextureFormat.RGBA8;
		TextureFormat depthFormat = TextureFormat.DEPTH32;
		*///?}
		this.texture          = device.createTexture("Specific Slots item snapshots", GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_COPY_SRC | GpuTexture.USAGE_TEXTURE_BINDING | GpuTexture.USAGE_RENDER_ATTACHMENT, colorFormat, this.textureSize, this.textureSize, 1, 1);
		this.textureView      = device.createTextureView(this.texture);
		this.depthTexture     = device.createTexture("Specific Slots item snapshots depth", GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_RENDER_ATTACHMENT, depthFormat, this.textureSize, this.textureSize, 1, 1);
		this.depthTextureView = device.createTextureView(this.depthTexture);
	}

	public int capacity() {
		return this.columns * this.columns;
	}

	public void capture(List<Item> items, Consumer<List<Snapshot>> consumer) {
		Minecraft minecraft = Minecraft.getInstance();
		GpuDevice device = RenderSystem.getDevice();
		CommandEncoder encoder = device.createCommandEncoder();
		//? if >=26.2 {
		encoder.clearColorAndDepthTextures(this.texture, new Vector4f(0.0F), this.depthTexture, 0.0);
		//?} else {
		/*encoder.clearColorAndDepthTextures(this.texture, 0, this.depthTexture, 1.0);
		*///?}

		RenderSystem.backupProjectionMatrix();
		//? if >=26.1 {
		this.projection.setupOrtho(-1000.0F, 1000.0F, this.textureSize, this.textureSize, true);
		RenderSystem.setProjectionMatrix(this.projectionMatrixBuffer.getBuffer(this.projection), ProjectionType.ORTHOGRAPHIC);
		//?} else {
		/*RenderSystem.setProjectionMatrix(this.projectionMatrixBuffer.getBuffer(this.textureSize, this.textureSize), ProjectionType.ORTHOGRAPHIC);
		*///?}

		//? if >=26.2 {
		FeatureRenderDispatcher dispatcher = minecraft.gameRenderer.featureRenderDispatcher();
		SubmitNodeStorage storage = this.submitNodeStorage;
		Lighting lighting = minecraft.gameRenderer.lighting();
		//?} else {
		/*FeatureRenderDispatcher dispatcher = minecraft.gameRenderer.getFeatureRenderDispatcher();
		SubmitNodeStorage storage = dispatcher.getSubmitNodeStorage();
		Lighting lighting = minecraft.gameRenderer.getLighting();
		*///?}
		boolean[] blockLight = new boolean[items.size()];

		for (int i = 0; i < items.size() && i < this.capacity(); i++) {
			try {
				ItemStack stack = new ItemStack(items.get(i));
				stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, false);

				TrackingItemStackRenderState state = new TrackingItemStackRenderState();
				minecraft.getItemModelResolver().updateForTopItem(state, stack, ItemDisplayContext.GUI, minecraft.level, minecraft.player, 0);
				blockLight[i] = state.usesBlockLight();

				int left = (i % this.columns) * this.cellSize;
				int top = (i / this.columns) * this.cellSize;
				int bottom = top + this.cellSize;

				PoseStack poseStack = new PoseStack();
				poseStack.translate(left + this.cellSize / 2.0F, top + this.cellSize / 2.0F, 0.0F);
				poseStack.scale(this.cellSize, -this.cellSize, this.cellSize);
				//? if >=26.4 {
				/*RenderPass.RenderArea area = new RenderPass.RenderArea(left, this.textureSize - bottom, this.cellSize, this.cellSize);
				*///?} else {
				RenderSystem.enableScissorForRenderTypeDraws(left, this.textureSize - bottom, this.cellSize, this.cellSize);
				//?}
				lighting.setupFor(state.usesBlockLight() ? Lighting.Entry.ITEMS_3D : Lighting.Entry.ITEMS_FLAT);
				state.submit(poseStack, storage, 15728880, OverlayTexture.NO_OVERLAY, 0);

				//? if >=26.3 {
				try (
						FeatureRenderDispatcher.PreparedFrame frame = dispatcher.prepareFrame(storage);
						//? if >=26.4 {
						/*RenderPass renderPass = encoder.createRenderPass(() -> "Specific Slots item snapshot", RenderPassLayouts.COLOR_DEPTH, this.textureView, Optional.empty(), this.depthTextureView, OptionalDouble.empty(), area)
						*///?} else {
						RenderPass renderPass = encoder.createRenderPass(() -> "Specific Slots item snapshot", this.textureView, Optional.empty(), this.depthTextureView, OptionalDouble.empty())
						//?}
				) {
					RenderSystem.bindDefaultUniforms(renderPass);
					FeatureRenderDispatcher.renderAllFeatures(renderPass, frame);
				}
				//?} else {
				/*RenderSystem.outputColorTextureOverride = this.textureView;
				RenderSystem.outputDepthTextureOverride = this.depthTextureView;
				//? if >=26.2 {
				dispatcher.renderAllFeatures(storage);
				//?} else {
				/^dispatcher.renderAllFeatures();
				minecraft.renderBuffers().bufferSource().endBatch();
				^///?}
				*///?}
			} catch (Exception e) {
				LOGGER.error("Failed to render {}", BuiltInRegistries.ITEM.getKey(items.get(i)), e);
			} finally {
				//? if <26.3 {
				/*RenderSystem.outputColorTextureOverride = null;
				RenderSystem.outputDepthTextureOverride = null;
				*///?}
				//? if <26.4 {
				RenderSystem.disableScissorForRenderTypeDraws();
				//?}
			}
		}

		RenderSystem.restoreProjectionMatrix();

		//? if >=26.2 {
		int blockSize = this.texture.getFormat().blockSize();
		//?} else {
		/*int blockSize = this.texture.getFormat().pixelSize();
		*///?}
		GpuBuffer buffer = device.createBuffer(() -> "Specific Slots item snapshots readback", GpuBuffer.USAGE_MAP_READ | GpuBuffer.USAGE_COPY_DST, (long) this.textureSize * this.textureSize * blockSize);
		Runnable onCopied = () -> {
			List<Snapshot> snapshots = new ArrayList<>(items.size());
			//? if >=26.2 {
			try (GpuBufferSlice.MappedView view = buffer.map(true, false)) {
			//?} else {
			/*try (GpuBuffer.MappedView view = RenderSystem.getDevice().createCommandEncoder().mapBuffer(buffer, true, false)) {
			*///?}
				ByteBuffer data = view.data();
				for (int i = 0; i < items.size() && i < this.capacity(); i++) {
					snapshots.add(new Snapshot(items.get(i), this.readCell(data, i, blockSize), blockLight[i]));
				}
			} finally {
				buffer.close();
			}
			consumer.accept(snapshots);
		};
		//? if >=26.4 {
		/*encoder.copyTextureToBuffer(this.texture, buffer, 0L, 0);
		RenderSystem.queueFencedTask(onCopied);
		*///?} else {
		encoder.copyTextureToBuffer(this.texture, buffer, 0L, onCopied, 0);
		//?}
	}

	private NativeImage readCell(ByteBuffer data, int index, int blockSize) {
		NativeImage image = new NativeImage(this.cellSize, this.cellSize, true);
		int left = (index % this.columns) * this.cellSize;
		int top = (index / this.columns) * this.cellSize;
		for (int y = 0; y < this.cellSize; y++) {
			int row = this.textureSize - 1 - (top + y);
			for (int x = 0; x < this.cellSize; x++) {
				ImagePixels.setAbgr(image, x, y, data.getInt((left + x + row * this.textureSize) * blockSize));
			}
		}
		return image;
	}

	@Override
	public void close() {
		this.texture.close();
		this.textureView.close();
		this.depthTexture.close();
		this.depthTextureView.close();
		this.projectionMatrixBuffer.close();
	}

	public record Snapshot(Item item, NativeImage image, boolean blockLight) {

	}
}
//?} else {
/*import com.mojang.blaze3d.pipeline.*;
import com.mojang.blaze3d.platform.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.util.*;
import java.util.function.Consumer;
import lombok.Getter;
import net.lopymine.mossylib.logger.MossyLogger;
import net.lopymine.specificslots.SpecificSlots;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.*;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

public class ItemSnapshotRenderer implements AutoCloseable {

	private static final MossyLogger LOGGER = SpecificSlots.LOGGER.extend("Snapshots");

	@Nullable
	private static RenderTarget capturingTarget;

	private final int columns;
	@Getter
	private final int cellSize;
	private final int textureSize;
	private final TextureTarget target;

	public ItemSnapshotRenderer(int columns, int cellSize) {
		this.columns     = columns;
		this.cellSize    = cellSize;
		this.textureSize = columns * cellSize;
		this.target      = new TextureTarget(this.textureSize, this.textureSize, true, Minecraft.ON_OSX);
		this.target.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
	}

	@Nullable
	public static RenderTarget getCapturingTarget() {
		return capturingTarget;
	}

	public int capacity() {
		return this.columns * this.columns;
	}

	public void capture(List<Item> items, Consumer<List<Snapshot>> consumer) {
		Minecraft minecraft = Minecraft.getInstance();
		MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();
		bufferSource.endBatch();

		RenderSystem.backupProjectionMatrix();
		RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0.0F, this.textureSize, this.textureSize, 0.0F, -1000.0F, 1000.0F), VertexSorting.ORTHOGRAPHIC_Z);
		//? if >=1.20.5 {
		org.joml.Matrix4fStack modelView = RenderSystem.getModelViewStack();
		modelView.pushMatrix();
		modelView.identity();
		//?} else {
		/^PoseStack modelView = RenderSystem.getModelViewStack();
		modelView.pushPose();
		modelView.setIdentity();
		^///?}
		RenderSystem.applyModelViewMatrix();

		this.target.clear(Minecraft.ON_OSX);
		this.target.bindWrite(true);
		capturingTarget = this.target;

		boolean[] blockLight = new boolean[items.size()];
		for (int i = 0; i < items.size() && i < this.capacity(); i++) {
			try {
				ItemStack stack = new ItemStack(items.get(i));
				BakedModel model = minecraft.getItemRenderer().getModel(stack, minecraft.level, minecraft.player, 0);
				blockLight[i] = model.usesBlockLight();

				int left = (i % this.columns) * this.cellSize;
				int top = (i / this.columns) * this.cellSize;

				PoseStack poseStack = new PoseStack();
				poseStack.translate(left + this.cellSize / 2.0F, top + this.cellSize / 2.0F, 0.0F);
				//? if >=1.20.5 {
				/^poseStack.mulPose(new Matrix4f().scaling(1.0F, -1.0F, 1.0F));
				^///?} else {
				/^poseStack.mulPoseMatrix(new Matrix4f().scaling(1.0F, -1.0F, 1.0F));
				^///?}
				poseStack.scale(this.cellSize, this.cellSize, this.cellSize);
				if (blockLight[i]) {
					Lighting.setupFor3DItems();
				} else {
					Lighting.setupForFlatItems();
				}
				RenderSystem.enableScissor(left, this.textureSize - top - this.cellSize, this.cellSize, this.cellSize);
				minecraft.getItemRenderer().extractRenderState(stack, ItemDisplayContext.GUI, false, poseStack, bufferSource, 15728880, OverlayTexture.NO_OVERLAY, model);
				bufferSource.endBatch();
			} catch (Exception e) {
				LOGGER.error("Failed to render {}", BuiltInRegistries.ITEM.getKey(items.get(i)), e);
			} finally {
				RenderSystem.disableScissor();
			}
		}

		Lighting.setupFor3DItems();
		capturingTarget = null;
		//? if >=1.20.5 {
		modelView.popMatrix();
		//?} else {
		/^modelView.popPose();
		^///?}
		RenderSystem.applyModelViewMatrix();
		RenderSystem.restoreProjectionMatrix();
		minecraft.getMainRenderTarget().bindWrite(true);

		List<Snapshot> snapshots = new ArrayList<>(items.size());
		try (NativeImage atlas = new NativeImage(this.textureSize, this.textureSize, false)) {
			RenderSystem.bindTexture(this.target.getColorTextureId());
			atlas.downloadTexture(0, false);
			atlas.flipY();
			for (int i = 0; i < items.size() && i < this.capacity(); i++) {
				NativeImage image = new NativeImage(this.cellSize, this.cellSize, true);
				atlas.copyRect(image, (i % this.columns) * this.cellSize, (i / this.columns) * this.cellSize, 0, 0, this.cellSize, this.cellSize, false, false);
				snapshots.add(new Snapshot(items.get(i), image, blockLight[i]));
			}
		}
		consumer.accept(snapshots);
	}

	@Override
	public void close() {
		this.target.destroyBuffers();
	}

	public record Snapshot(Item item, NativeImage image, boolean blockLight) {

	}
}
*///?}
