package com.sentinela.registry;

import com.sentinela.SentinelaMod;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Partículas com TEXTURAS PRÓPRIAS do mod (assets/sentinela/textures/particle/fx_*).
 * Nada de partícula genérica do Minecraft nos efeitos dos heróis.
 */
public final class ModParticles {
	private ModParticles() {}

	public static final DeferredRegister<ParticleType<?>> PARTICLES =
			DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, SentinelaMod.MOD_ID);

	/** Brilho radial suave (dourado). */
	public static final RegistryObject<SimpleParticleType> FX_GLOW =
			PARTICLES.register("fx_glow", () -> new SimpleParticleType(false));
	/** Anel de choque/ondas (água-turquesa). */
	public static final RegistryObject<SimpleParticleType> FX_RING =
			PARTICLES.register("fx_ring", () -> new SimpleParticleType(false));
	/** Faixa/rastro de tiro (dourado). */
	public static final RegistryObject<SimpleParticleType> FX_STREAK =
			PARTICLES.register("fx_streak", () -> new SimpleParticleType(false));
	/** Faísca em estrela (laranja). */
	public static final RegistryObject<SimpleParticleType> FX_SPARK =
			PARTICLES.register("fx_spark", () -> new SimpleParticleType(false));
	/** Nuvem de fumaça fofa (lavanda). */
	public static final RegistryObject<SimpleParticleType> FX_SMOKE =
			PARTICLES.register("fx_smoke", () -> new SimpleParticleType(false));
}
