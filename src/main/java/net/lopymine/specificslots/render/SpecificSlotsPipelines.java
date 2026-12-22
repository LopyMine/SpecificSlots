package net.lopymine.specificslots.render;

import net.lopymine.specificslots.SpecificSlots;

//? if >=26.4 {
/*import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.variant.GuiRenderPipelineVariant;
*///?} elif >=26.3 {
import com.mojang.renderpearl.api.pipeline.*;
//?} elif >=1.21.6 {
/*import com.mojang.blaze3d.pipeline.*;
*///?}

public class SpecificSlotsPipelines {

	//? if >=26.4 {
	/*public static final GuiPipeline GHOST_ITEM = GuiPipeline.of(() -> net.minecraft.client.renderer.pipeline.RenderPipelines.dynamicPipeline(null, SpecificSlots.id("ghost_item").toString(), parameters -> RenderPipeline.builder(net.minecraft.client.renderer.pipeline.RenderPipelines.GLOBALS_SNIPPET)
			.withBindGroupLayout(BindGroupLayouts.PROJECTION)
			.withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
			.withBindGroupLayout(BindGroupLayouts.SAMPLER0)
			.withColorTargetState(GuiRenderPipelineVariant.TEXTURED_PREMULTIPLIED_ALPHA.colorTargetState())
			.withPrimitiveTopology(PrimitiveTopology.QUADS)
			.withVertexShader("core/position_tex_color")
			.withFragmentShader(SpecificSlots.id("core/ghost_item"))
			.withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
			.withLocation(SpecificSlots.id("pipeline/ghost_item"))
			.build()
	));
	*///?} elif >=1.21.6 {
	public static final RenderPipeline GHOST_ITEM = RenderPipeline.builder(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED_SNIPPET)
			.withLocation(SpecificSlots.id("pipeline/ghost_item"))
			.withFragmentShader(SpecificSlots.id("core/ghost_item"))
			//? if >=26.1 {
			.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA))
			//?} else {
			/*.withBlend(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA)
			*///?}
			.build();
	//?}

	public static void init() {
		//? if fabric && >=1.21.6 && <26.4 {
		net.minecraft.client.renderer.RenderPipelines.register(GHOST_ITEM);
		//?}
	}

	//? if neoforge && >=1.21.6 && <26.4 {
	/*public static void register(net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent event) {
		event.registerPipeline(GHOST_ITEM);
	}
	*///?}
}
