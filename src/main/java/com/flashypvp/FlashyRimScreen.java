package com.flashypvp;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** Rim light settings: on/off, colour, size, opacity and range. */
public class FlashyRimScreen extends Screen {
	private final Screen parent;
	private final FlashyConfig cfg = FlashyConfig.get();

	public FlashyRimScreen(Screen parent) {
		super(Component.literal("Rim light"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int w = 200;
		int x = this.width / 2 - w / 2;
		int top = Math.max(40, this.height / 2 - 80);
		int step = 24;

		Button title = Button.builder(Component.literal("Rim light settings"), b -> { })
			.bounds(x, top - 32, w, 20).build();
		title.active = false;
		this.addRenderableWidget(title);

		Button on = Button.builder(onText(cfg.rimLight), b -> {
			cfg.rimLight = !cfg.rimLight;
			b.setMessage(onText(cfg.rimLight));
		}).bounds(x, top, w, 20).build();
		this.addRenderableWidget(on);

		cycle(x, top + step, w, "Colour", FlashyConfig.COLOR_NAMES.length,
			i -> FlashyConfig.COLOR_NAMES[i], () -> cfg.rimColor, v -> cfg.rimColor = v);
		cycle(x, top + step * 2, w, "Size", FlashyConfig.RIM_SIZES.length,
			i -> FlashyConfig.RIM_SIZE_NAMES[i], () -> cfg.rimSize, v -> cfg.rimSize = v);
		cycle(x, top + step * 3, w, "Opacity", FlashyConfig.RIM_OPACITY.length,
			i -> FlashyConfig.RIM_OPACITY[i] + "%", () -> cfg.rimOpacity, v -> cfg.rimOpacity = v);
		cycle(x, top + step * 4, w, "Range", FlashyConfig.RIM_RANGE.length,
			i -> FlashyConfig.RIM_RANGE[i] + " blocks", () -> cfg.rimRange, v -> cfg.rimRange = v);

		this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> this.onClose())
			.bounds(x, top + step * 5 + 6, w, 20).build());
	}

	private interface Namer {
		String name(int index);
	}

	private void cycle(int x, int y, int w, String label, int count, Namer namer, IntSupplier get, IntConsumer set) {
		Button button = Button.builder(Component.literal(label + ": " + namer.name(get.getAsInt())), b -> {
			int next = (get.getAsInt() + 1) % count;
			set.accept(next);
			b.setMessage(Component.literal(label + ": " + namer.name(next)));
		}).bounds(x, y, w, 20).build();
		this.addRenderableWidget(button);
	}

	private static Component onText(boolean value) {
		return Component.literal("Rim light: " + (value ? "ON" : "OFF"));
	}

	@Override
	public void onClose() {
		cfg.save();
		if (this.minecraft != null) {
			this.minecraft.setScreen(parent);
		}
	}
}
