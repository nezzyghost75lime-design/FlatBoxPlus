package com.flashypvp;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** Plain vanilla-widget config screen (no extra libraries needed). */
public class FlashyConfigScreen extends Screen {
	private final Screen parent;
	private final FlashyConfig cfg = FlashyConfig.get();

	public FlashyConfigScreen(Screen parent) {
		super(Component.literal("Flashy PvP"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int colW = 150;
		int gap = 10;
		int left = this.width / 2 - colW - gap / 2;
		int right = this.width / 2 + gap / 2;
		int top = Math.max(40, this.height / 2 - 95);
		int step = 24;

		Button title = Button.builder(Component.literal("Flashy PvP settings"), b -> { })
			.bounds(this.width / 2 - 100, top - 32, 200, 20).build();
		title.active = false;
		this.addRenderableWidget(title);

		toggle(left, top, colW, "Mod enabled", () -> cfg.enabled, v -> cfg.enabled = v);
		toggle(left, top + step, colW, "Eating sparkles", () -> cfg.eating, v -> cfg.eating = v);
		toggle(left, top + step * 2, colW, "Sprint trail", () -> cfg.sprintTrail, v -> cfg.sprintTrail = v);
		toggle(left, top + step * 3, colW, "Attack indicators", () -> cfg.hitIndicators, v -> cfg.hitIndicators = v);
		toggle(left, top + step * 4, colW, "Sparks on my hits", () -> cfg.showOnMyHits, v -> cfg.showOnMyHits = v);
		toggle(left, top + step * 5, colW, "Landing shockwave", () -> cfg.landing, v -> cfg.landing = v);

		toggle(right, top, colW, "Attack name label", () -> cfg.actionBarLabel, v -> cfg.actionBarLabel = v);
		cycle(right, top + step, colW, "Quality", FlashyConfig.QUALITY_NAMES, () -> cfg.quality, v -> cfg.quality = v);
		cycle(right, top + step * 2, colW, "Sprint colour", FlashyConfig.COLOR_NAMES, () -> cfg.sprintColor, v -> cfg.sprintColor = v);
		cycle(right, top + step * 4, colW, "Attack volume", FlashyConfig.LOUD_NAMES, () -> cfg.attackVolume, v -> cfg.attackVolume = v);
		this.addRenderableWidget(Button.builder(Component.literal("Rim light settings..."), b -> {
			cfg.save();
			if (this.minecraft != null) {
				this.minecraft.setScreen(new FlashyRimScreen(this));
			}
		}).bounds(right, top + step * 3, colW, 20).build());

		this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> this.onClose())
			.bounds(this.width / 2 - 100, top + step * 6 + 6, 200, 20).build());
	}

	private void toggle(int x, int y, int w, String name, BooleanSupplier get, Consumer<Boolean> set) {
		Button button = Button.builder(toggleText(name, get.getAsBoolean()), b -> {
			boolean next = !get.getAsBoolean();
			set.accept(next);
			b.setMessage(toggleText(name, next));
		}).bounds(x, y, w, 20).build();
		this.addRenderableWidget(button);
	}

	private void cycle(int x, int y, int w, String name, String[] options, IntSupplier get, IntConsumer set) {
		Button button = Button.builder(cycleText(name, options[get.getAsInt()]), b -> {
			int next = (get.getAsInt() + 1) % options.length;
			set.accept(next);
			b.setMessage(cycleText(name, options[next]));
		}).bounds(x, y, w, 20).build();
		this.addRenderableWidget(button);
	}

	private static Component toggleText(String name, boolean value) {
		return Component.literal(name + ": " + (value ? "ON" : "OFF"));
	}

	private static Component cycleText(String name, String value) {
		return Component.literal(name + ": " + value);
	}

	@Override
	public void onClose() {
		cfg.save();
		if (this.minecraft != null) {
			this.minecraft.setScreen(parent);
		}
	}
}
