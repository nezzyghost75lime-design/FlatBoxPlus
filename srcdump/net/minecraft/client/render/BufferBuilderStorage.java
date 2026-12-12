package net.minecraft.client.render;

import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.SequencedMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.chunk.BlockBufferAllocatorStorage;
import net.minecraft.client.render.chunk.BlockBufferBuilderPool;
import net.minecraft.client.render.model.ModelBaker;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.util.Util;

@Environment(EnvType.CLIENT)
public class BufferBuilderStorage {
	private final BlockBufferAllocatorStorage blockBufferBuilders = new BlockBufferAllocatorStorage();
	private final BlockBufferBuilderPool blockBufferBuildersPool;
	private final VertexConsumerProvider.Immediate entityVertexConsumers;
	private final VertexConsumerProvider.Immediate effectVertexConsumers;
	private final OutlineVertexConsumerProvider outlineVertexConsumers;

	public BufferBuilderStorage(int maxBlockBuildersPoolSize) {
		this.blockBufferBuildersPool = BlockBufferBuilderPool.allocate(maxBlockBuildersPoolSize);
		SequencedMap<RenderLayer, BufferAllocator> sequencedMap = Util.make(new Object2ObjectLinkedOpenHashMap<>(), map -> {
			map.put(TexturedRenderLayers.getEntitySolid(), this.blockBufferBuilders.get(BlockRenderLayer.SOLID));
			map.put(TexturedRenderLayers.getEntityCutout(), this.blockBufferBuilders.get(BlockRenderLayer.CUTOUT));
			map.put(TexturedRenderLayers.getItemTranslucentCull(), this.blockBufferBuilders.get(BlockRenderLayer.TRANSLUCENT));
			assignBufferBuilder((Object2ObjectLinkedOpenHashMap<RenderLayer, BufferAllocator>)map, TexturedRenderLayers.getBlockTranslucentCull());
			assignBufferBuilder((Object2ObjectLinkedOpenHashMap<RenderLayer, BufferAllocator>)map, TexturedRenderLayers.getShieldPatterns());
			assignBufferBuilder((Object2ObjectLinkedOpenHashMap<RenderLayer, BufferAllocator>)map, TexturedRenderLayers.getBeds());
			assignBufferBuilder((Object2ObjectLinkedOpenHashMap<RenderLayer, BufferAllocator>)map, TexturedRenderLayers.getShulkerBoxes());
			assignBufferBuilder((Object2ObjectLinkedOpenHashMap<RenderLayer, BufferAllocator>)map, TexturedRenderLayers.getSign());
			assignBufferBuilder((Object2ObjectLinkedOpenHashMap<RenderLayer, BufferAllocator>)map, TexturedRenderLayers.getHangingSign());
			map.put(TexturedRenderLayers.getChest(), new BufferAllocator(786432));
			assignBufferBuilder((Object2ObjectLinkedOpenHashMap<RenderLayer, BufferAllocator>)map, RenderLayers.armorEntityGlint());
			assignBufferBuilder((Object2ObjectLinkedOpenHashMap<RenderLayer, BufferAllocator>)map, RenderLayers.glint());
			assignBufferBuilder((Object2ObjectLinkedOpenHashMap<RenderLayer, BufferAllocator>)map, RenderLayers.glintTranslucent());
			assignBufferBuilder((Object2ObjectLinkedOpenHashMap<RenderLayer, BufferAllocator>)map, RenderLayers.entityGlint());
			assignBufferBuilder((Object2ObjectLinkedOpenHashMap<RenderLayer, BufferAllocator>)map, RenderLayers.waterMask());
		});
		this.entityVertexConsumers = VertexConsumerProvider.immediate(sequencedMap, new BufferAllocator(786432));
		this.outlineVertexConsumers = new OutlineVertexConsumerProvider();
		SequencedMap<RenderLayer, BufferAllocator> sequencedMap2 = Util.make(
			new Object2ObjectLinkedOpenHashMap<>(),
			objectMap -> ModelBaker.BLOCK_DESTRUCTION_RENDER_LAYERS
				.forEach(renderLayer -> assignBufferBuilder((Object2ObjectLinkedOpenHashMap<RenderLayer, BufferAllocator>)objectMap, renderLayer))
		);
		this.effectVertexConsumers = VertexConsumerProvider.immediate(sequencedMap2, new BufferAllocator(0));
	}

	private static void assignBufferBuilder(Object2ObjectLinkedOpenHashMap<RenderLayer, BufferAllocator> builderStorage, RenderLayer layer) {
		builderStorage.put(layer, new BufferAllocator(layer.getExpectedBufferSize()));
	}

	public BlockBufferAllocatorStorage getBlockBufferBuilders() {
		return this.blockBufferBuilders;
	}

	public BlockBufferBuilderPool getBlockBufferBuildersPool() {
		return this.blockBufferBuildersPool;
	}

	public VertexConsumerProvider.Immediate getEntityVertexConsumers() {
		return this.entityVertexConsumers;
	}

	public VertexConsumerProvider.Immediate getEffectVertexConsumers() {
		return this.effectVertexConsumers;
	}

	public OutlineVertexConsumerProvider getOutlineVertexConsumers() {
		return this.outlineVertexConsumers;
	}
}
