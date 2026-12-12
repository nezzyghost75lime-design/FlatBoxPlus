package net.minecraft.client.render.model;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBlockModelPart;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.math.Direction;
import org.jspecify.annotations.Nullable;

/**
 * <p>Interface {@link net.fabricmc.fabric.api.renderer.v1.model.FabricBlockModelPart} injected by mod fabric-renderer-api-v1</p>
 */
@Environment(EnvType.CLIENT)
public interface BlockModelPart extends FabricBlockModelPart {
	List<BakedQuad> getQuads(@Nullable Direction side);

	boolean useAmbientOcclusion();

	Sprite particleSprite();

	@Environment(EnvType.CLIENT)
	interface Unbaked extends ResolvableModel {
		BlockModelPart bake(Baker baker);
	}
}
