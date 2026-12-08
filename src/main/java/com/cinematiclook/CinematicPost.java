package com.cinematiclook;

import com.cinematiclook.mixin.ShaderLoaderAccessor;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.PostEffectPipeline;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.render.DefaultFramebufferSet;
import net.minecraft.util.Identifier;

import java.util.Locale;

/** Builds the full-screen effect from the current settings. */
public final class CinematicPost {
	public static final Identifier ID = Identifier.of("cinematiclook", "main");

	private static PostEffectProcessor processor;
	private static int builtVersion = -1;
	public static volatile String lastError = null;
	public static volatile int buildCount = 0;
	public static volatile int frames = 0;

	private CinematicPost() {
	}

	public static PostEffectProcessor get(MinecraftClient mc) {
		if (builtVersion != CinematicConfig.version || processor == null && lastError == null) {
			rebuild(mc);
		}
		if (processor != null) {
			frames++;
		}
		return processor;
	}

	public static void invalidate() {
		builtVersion = -1;
	}

	private static void rebuild(MinecraftClient mc) {
		if (processor != null) {
			processor.close();
			processor = null;
		}
		builtVersion = CinematicConfig.version;
		lastError = null;
		try {
			JsonElement json = JsonParser.parseString(buildJson(CinematicConfig.get()));
			PostEffectPipeline pipeline = PostEffectPipeline.CODEC.parse(JsonOps.INSTANCE, json).result()
				.orElseThrow(() -> new IllegalStateException("Could not read the effect definition"));
			processor = PostEffectProcessor.parseEffect(
				pipeline,
				mc.getTextureManager(),
				DefaultFramebufferSet.MAIN_ONLY,
				ID,
				((ShaderLoaderAccessor) mc.getShaderLoader()).cinematiclook$getProjectionMatrix()
			);
			buildCount++;
		} catch (Exception e) {
			lastError = e.toString();
			CinematicLookClient.LOGGER.error("Could not build the cinematic effect", e);
		}
	}

	private static String f(double v) {
		return String.format(Locale.ROOT, "%.4f", v);
	}

	static String buildJson(CinematicConfig c) {
		double warm = c.warmth / 100.0;
		double tr = 1.0 + warm * 0.30;
		double tb = 1.0 - warm * 0.30;
		String a = "[" + f(c.aberration / 100.0) + "," + f(c.vignette / 100.0) + "," + f(c.grain / 100.0) + "," + f(c.bloom / 100.0) + "]";
		String b = "[" + f(c.bloomThreshold / 100.0) + "," + f(Math.max(1, c.bloomRadius)) + "," + f(c.saturation / 100.0) + "," + f(c.contrast / 100.0) + "]";
		String t = "[" + f(tr) + ",1.0," + f(tb) + "," + f(c.glintGlow / 100.0) + "]";
		return """
			{
			  "targets": { "swap": {} },
			  "passes": [
			    {
			      "vertex_shader": "minecraft:core/screenquad",
			      "fragment_shader": "cinematiclook:post/cinematic",
			      "inputs": [ { "sampler_name": "In", "target": "minecraft:main", "bilinear": true } ],
			      "output": "swap",
			      "uniforms": {
			        "CinematicConfig": [
			          { "name": "A", "type": "vec4", "value": %s },
			          { "name": "B", "type": "vec4", "value": %s },
			          { "name": "C", "type": "vec4", "value": %s }
			        ]
			      }
			    },
			    {
			      "vertex_shader": "minecraft:core/screenquad",
			      "fragment_shader": "minecraft:post/blit",
			      "inputs": [ { "sampler_name": "In", "target": "swap" } ],
			      "output": "minecraft:main",
			      "uniforms": {
			        "BlitConfig": [ { "name": "ColorModulate", "type": "vec4", "value": [1.0, 1.0, 1.0, 1.0] } ]
			      }
			    }
			  ]
			}
			""".formatted(a, b, t);
	}
}
