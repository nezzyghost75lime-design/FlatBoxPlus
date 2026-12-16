package com.flashypvp;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * All the particle effects. Everything is client side and every particle goes through
 * {@link #spawn}, which enforces a per-tick budget so the mod can never flood the game.
 */
public final class FlashyFx {
	private FlashyFx() {}

	/** The kinds of attack we can tell apart on the client. */
	public enum AttackType {
		CRIT("CRITICAL", 0xFFC933),
		SPRINT_HIT("SPRINT HIT", 0x33E6FF),
		SLASH("HIT", 0xFFFFFF),
		MACE("SMASH", 0xFF3344),
		PROJECTILE("PROJECTILE", 0x44FF66),
		MAGIC("MAGIC", 0xB04DFF),
		FIRE("FIRE", 0xFF8A1F),
		EXPLOSION("EXPLOSION", 0xFF5533),
		MOB("MOB HIT", 0xCC2222);

		final String label;
		final int color;

		AttackType(String label, int color) {
			this.label = label;
			this.color = color;
		}
	}

	/** Small bit of memory per player, so we can tell falling / landing / moving. */
	private static final class Track {
		double lastX, lastY, lastZ;
		double dx, dz;
		boolean falling;
		boolean wasOnGround = true;
		double peakY;

		void update(AbstractClientPlayer p) {
			dx = p.getX() - lastX;
			dz = p.getZ() - lastZ;
			falling = !p.onGround() && p.getY() < lastY - 0.01;
			lastX = p.getX();
			lastY = p.getY();
			lastZ = p.getZ();
		}
	}

	private static final Map<UUID, Track> TRACKS = new HashMap<>();
	private static int budget;
	private static int tickCount;
	private static int soundBudget;

	// ------------------------------------------------------------------ tick

	public static void tick(Minecraft mc) {
		FlashyConfig cfg = FlashyConfig.get();
		ClientLevel level = mc.level;
		LocalPlayer me = mc.player;
		if (level == null || me == null || !cfg.enabled) {
			TRACKS.clear();
			return;
		}
		tickCount++;
		soundBudget = 3;
		budget = FlashyConfig.BUDGET[cfg.quality];
		double maxDist = FlashyConfig.MAX_DIST[cfg.quality];
		double maxDistSq = maxDist * maxDist;
		double rimDist = FlashyConfig.RIM_RANGE[cfg.rimRange];
		double rimDistSq = rimDist * rimDist;
		// the loop has to reach as far as the rim light range, the other effects keep their own limit
		double loopDistSq = cfg.rimLight ? Math.max(maxDistSq, rimDistSq) : maxDistSq;
		boolean firstPerson = mc.options.getCameraType().isFirstPerson();

		Set<UUID> seen = new HashSet<>();
		for (AbstractClientPlayer p : level.players()) {
			double distSq = p.distanceToSqr(me);
			if (p.isSpectator() || distSq > loopDistSq) {
				continue;
			}
			boolean near = distSq <= maxDistSq;
			seen.add(p.getUUID());
			Track t = TRACKS.get(p.getUUID());
			if (t == null) {
				t = new Track();
				t.lastX = p.getX();
				t.lastY = p.getY();
				t.lastZ = p.getZ();
				t.peakY = p.getY();
				TRACKS.put(p.getUUID(), t);
			}
			t.update(p);

			if (near && cfg.eating) {
				eating(p);
			}
			if (near && cfg.sprintTrail) {
				sprint(p, t, cfg);
			}
			if (near && cfg.landing) {
				landing(p, t, cfg);
			}
			if (cfg.rimLight && distSq <= rimDistSq && !(p == me && firstPerson)) {
				rim(p, me, cfg);
			}
		}
		if (tickCount % 100 == 0) {
			TRACKS.keySet().retainAll(seen);
		}
	}

	// --------------------------------------------------------------- effects

	/** Sparkles at the mouth while eating or drinking. */
	private static void eating(AbstractClientPlayer p) {
		if (!p.isUsingItem() || !p.getUseItem().has(DataComponents.CONSUMABLE)) {
			return;
		}
		if (tickCount % 2 != 0) {
			return;
		}
		ThreadLocalRandom r = ThreadLocalRandom.current();
		Vec3 mouth = p.getEyePosition().add(p.getLookAngle().scale(0.35)).subtract(0, 0.22, 0);
		ParticleOptions sparkle = new DustColorTransitionOptions(0xFFD54A, 0x66FF88, 0.7f);
		for (int i = 0; i < 2; i++) {
			spawn(sparkle,
				mouth.x + (r.nextDouble() - 0.5) * 0.25,
				mouth.y + (r.nextDouble() - 0.5) * 0.15,
				mouth.z + (r.nextDouble() - 0.5) * 0.25,
				(r.nextDouble() - 0.5) * 0.04, 0.04 + r.nextDouble() * 0.04, (r.nextDouble() - 0.5) * 0.04);
		}
		if (tickCount % 6 == 0) {
			spawn(ParticleTypes.HAPPY_VILLAGER, mouth.x, mouth.y + 0.1, mouth.z, 0, 0.03, 0);
		}
	}

	/** A coloured streak behind a sprinting player. */
	private static void sprint(AbstractClientPlayer p, Track t, FlashyConfig cfg) {
		if (!p.isSprinting()) {
			return;
		}
		double speed = Math.sqrt(t.dx * t.dx + t.dz * t.dz);
		if (speed < 0.05) {
			return;
		}
		double bx = -t.dx / speed;
		double bz = -t.dz / speed;
		int c = FlashyConfig.COLORS[cfg.sprintColor];
		ParticleOptions streak = new DustColorTransitionOptions(c, 0xFFFFFF, 0.9f);
		ThreadLocalRandom r = ThreadLocalRandom.current();
		int count = cfg.quality == 0 ? 1 : 2;
		for (int i = 0; i < count; i++) {
			double back = 0.3 + r.nextDouble() * 0.3;
			double h = i == 0 ? 0.1 : 0.7 + r.nextDouble() * 0.5;
			spawn(streak,
				p.getX() + bx * back + (r.nextDouble() - 0.5) * 0.2,
				p.getY() + h,
				p.getZ() + bz * back + (r.nextDouble() - 0.5) * 0.2,
				bx * 0.04, 0.01, bz * 0.04);
		}
		if (cfg.quality == 2 && tickCount % 3 == 0) {
			spawn(ParticleTypes.CLOUD, p.getX() + bx * 0.4, p.getY() + 0.05, p.getZ() + bz * 0.4, bx * 0.03, 0.02, bz * 0.03);
		}
	}

	/** A ring of dust bursts out when a player lands from a big fall. */
	private static void landing(AbstractClientPlayer p, Track t, FlashyConfig cfg) {
		if (p.onGround()) {
			double fall = t.peakY - p.getY();
			if (!t.wasOnGround && fall >= 3.0) {
				int n = FlashyConfig.RING[cfg.quality] + 4;
				ParticleOptions dust = new DustParticleOptions(FlashyConfig.COLORS[cfg.sprintColor], 1.0f);
				for (int i = 0; i < n; i++) {
					double a = (Math.PI * 2 * i) / n;
					double vx = Math.cos(a) * 0.22;
					double vz = Math.sin(a) * 0.22;
					spawn(dust, p.getX(), p.getY() + 0.1, p.getZ(), vx, 0.02, vz);
					if (i % 2 == 0) {
						spawn(ParticleTypes.CLOUD, p.getX(), p.getY() + 0.1, p.getZ(), vx * 0.8, 0.03, vz * 0.8);
					}
				}
			}
			t.peakY = p.getY();
		} else if (p.getY() > t.peakY) {
			t.peakY = p.getY();
		}
		t.wasOnGround = p.onGround();
	}

	/**
	 * Cheap "rim light": a few glowing specks along the left and right edge of the player as seen
	 * from you. It's only a handful of particles per player (no shader, no extra model rendering),
	 * so it costs almost nothing.
	 */
	private static void rim(AbstractClientPlayer p, LocalPlayer me, FlashyConfig cfg) {
		if (tickCount % 2 != 0) {
			return;
		}
		double vx = p.getX() - me.getX();
		double vz = p.getZ() - me.getZ();
		double len = Math.sqrt(vx * vx + vz * vz);
		if (len < 0.5) {
			return;
		}
		// sideways direction relative to the viewer
		double px = -vz / len;
		double pz = vx / len;
		ParticleOptions glow = new DustParticleOptions(FlashyConfig.COLORS[cfg.rimColor], FlashyConfig.RIM_SIZES[cfg.rimSize]);
		ThreadLocalRandom r = ThreadLocalRandom.current();
		int n = FlashyConfig.RIM_COUNT[cfg.quality];
		double chance = FlashyConfig.RIM_OPACITY[cfg.rimOpacity] / 100.0;
		double height = p.getBbHeight();
		for (int i = 0; i < n; i++) {
			if (chance < 1.0 && r.nextDouble() > chance) {
				continue;
			}
			double side = r.nextBoolean() ? 0.34 : -0.34;
			spawn(glow,
				p.getX() + px * side,
				p.getY() + 0.1 + r.nextDouble() * (height - 0.2),
				p.getZ() + pz * side,
				0, 0.003, 0);
		}
	}

	// ---------------------------------------------------------------- damage

	/** Called from the mixin whenever any entity takes damage. */
	public static void onDamage(LivingEntity victim, DamageSource source) {
		FlashyConfig cfg = FlashyConfig.get();
		if (!cfg.enabled) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer me = mc.player;
		if (me == null || mc.level == null || victim.level() != mc.level) {
			return;
		}
		Entity attacker = source.getEntity();
		if (attacker != null && attacker != victim) {
			louder(victim, attacker, source, me, cfg);
		}
		if (!cfg.hitIndicators) {
			return;
		}
		budget = Math.max(budget, FlashyConfig.BUDGET[cfg.quality]);

		if (victim == me && attacker != null && attacker != me) {
			// I got hit: mark the opponent with the type of attack they used
			AttackType type = classify(attacker, source);
			if (type != null) {
				burst(attacker, type, cfg);
				if (cfg.actionBarLabel) {
					me.displayClientMessage(Component.literal(type.label), true);
				}
			}
		} else if (attacker == me && victim != me && cfg.showOnMyHits) {
			// I hit someone: sparks on them
			AttackType type = classify(me, source);
			if (type != null) {
				burst(victim, type, cfg);
			}
		}
	}

	private static AttackType classify(Entity attacker, DamageSource src) {
		if (src.is(DamageTypes.MACE_SMASH)) {
			return AttackType.MACE;
		}
		if (src.is(DamageTypes.ARROW) || src.is(DamageTypes.TRIDENT) || src.is(DamageTypes.THROWN)
			|| src.is(DamageTypes.WIND_CHARGE)) {
			return AttackType.PROJECTILE;
		}
		if (src.is(DamageTypes.FIREBALL) || src.is(DamageTypes.UNATTRIBUTED_FIREBALL)
			|| src.is(DamageTypes.ON_FIRE) || src.is(DamageTypes.IN_FIRE)) {
			return AttackType.FIRE;
		}
		if (src.is(DamageTypes.MAGIC) || src.is(DamageTypes.INDIRECT_MAGIC) || src.is(DamageTypes.SONIC_BOOM)) {
			return AttackType.MAGIC;
		}
		if (src.is(DamageTypes.EXPLOSION) || src.is(DamageTypes.PLAYER_EXPLOSION)) {
			return AttackType.EXPLOSION;
		}
		if (src.is(DamageTypes.PLAYER_ATTACK)) {
			Track t = TRACKS.get(attacker.getUUID());
			boolean sprinting = attacker.isSprinting();
			if (t != null && t.falling && !attacker.onGround() && !sprinting) {
				return AttackType.CRIT;
			}
			return sprinting ? AttackType.SPRINT_HIT : AttackType.SLASH;
		}
		if (src.is(DamageTypes.MOB_ATTACK)) {
			return AttackType.MOB;
		}
		return null;
	}

	/**
	 * Makes attacks louder by playing an extra copy of a matching hit sound on top of the normal
	 * one. Works for every attack (players, mobs, modded attackers) because it hooks all damage events.
	 */
	private static void louder(LivingEntity victim, Entity attacker, DamageSource source, LocalPlayer me, FlashyConfig cfg) {
		float volume = FlashyConfig.LOUD_VOLUME[cfg.attackVolume];
		if (volume <= 0f || soundBudget <= 0 || victim.distanceToSqr(me) > 24 * 24) {
			return;
		}
		AttackType type = classify(attacker, source);
		SoundEvent sound = SoundEvents.PLAYER_ATTACK_STRONG;
		if (type != null) {
			sound = switch (type) {
				case CRIT -> SoundEvents.PLAYER_ATTACK_CRIT;
				case SPRINT_HIT -> SoundEvents.PLAYER_ATTACK_KNOCKBACK;
				case MACE -> SoundEvents.MACE_SMASH_GROUND;
				case PROJECTILE -> SoundEvents.ARROW_HIT_PLAYER;
				default -> SoundEvents.PLAYER_ATTACK_STRONG;
			};
		}
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) {
			return;
		}
		soundBudget--;
		float pitch = 0.95f + ThreadLocalRandom.current().nextFloat() * 0.1f;
		level.playLocalSound(victim.getX(), victim.getY(), victim.getZ(), sound, SoundSource.PLAYERS, volume, pitch, false);
	}

	/** Coloured ring around the entity plus a signature particle for the attack type. */
	private static void burst(Entity target, AttackType type, FlashyConfig cfg) {
		int n = FlashyConfig.RING[cfg.quality];
		ParticleOptions dust = new DustParticleOptions(type.color, 1.1f);
		double cx = target.getX();
		double cy = target.getY() + target.getBbHeight() * 0.5;
		double cz = target.getZ();
		for (int i = 0; i < n; i++) {
			double a = (Math.PI * 2 * i) / n;
			double ox = Math.cos(a) * 0.7;
			double oz = Math.sin(a) * 0.7;
			spawn(dust, cx + ox, cy + (i % 2 == 0 ? 0.35 : -0.25), cz + oz, ox * 0.05, 0.03, oz * 0.05);
		}
		ParticleOptions sig = switch (type) {
			case CRIT -> ParticleTypes.CRIT;
			case SPRINT_HIT -> ParticleTypes.CLOUD;
			case SLASH -> ParticleTypes.SWEEP_ATTACK;
			case MACE -> ParticleTypes.EXPLOSION;
			case PROJECTILE -> ParticleTypes.ELECTRIC_SPARK;
			case MAGIC -> ParticleTypes.WITCH;
			case FIRE -> ParticleTypes.FLAME;
			case EXPLOSION -> ParticleTypes.POOF;
			case MOB -> ParticleTypes.ANGRY_VILLAGER;
		};
		int sigCount = (type == AttackType.CRIT || type == AttackType.MAGIC || type == AttackType.FIRE) ? 6 : 1;
		ThreadLocalRandom r = ThreadLocalRandom.current();
		for (int i = 0; i < sigCount; i++) {
			spawn(sig, cx + (r.nextDouble() - 0.5) * 0.5, cy + (r.nextDouble() - 0.2) * 0.6,
				cz + (r.nextDouble() - 0.5) * 0.5, (r.nextDouble() - 0.5) * 0.2, r.nextDouble() * 0.2, (r.nextDouble() - 0.5) * 0.2);
		}
	}

	// ----------------------------------------------------------------- spawn

	/** The only place particles are created: respects the per-tick budget. */
	private static void spawn(ParticleOptions options, double x, double y, double z, double vx, double vy, double vz) {
		if (budget <= 0) {
			return;
		}
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) {
			return;
		}
		budget--;
		level.addParticle(options, x, y, z, vx, vy, vz);
	}
}
