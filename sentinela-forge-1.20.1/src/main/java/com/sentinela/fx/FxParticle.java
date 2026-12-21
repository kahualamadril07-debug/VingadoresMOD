package com.sentinela.fx;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/**
 * Partícula genérica do pacote FX próprio do mod.
 * Textura branca + cor fixa por tipo (glow dourado, ring turquesa, spark laranja...).
 * Desenvolvimento/queda por configuração do Provider.
 */
public class FxParticle extends TextureSheetParticle {

	private final float growth;

	private FxParticle(ClientLevel level, double x, double y, double z,
			double xd, double yd, double zd, SpriteSet sprites,
			float r, float g, float b, float scale, float gravity, float growth, int life) {
		super(level, x, y, z, xd, yd, zd);
		this.setSprite(sprites.get(this.random));
		this.rCol = r;
		this.gCol = g;
		this.bCol = b;
		this.quadSize = scale;
		this.gravity = gravity;
		this.growth = growth;
		this.lifetime = life;
		this.hasPhysics = false;
	}

	@Override
	public void tick() {
		super.tick();
		this.quadSize *= 1.0f + this.growth;
		this.alpha = 1.0f - (float) this.age / (float) this.lifetime;
	}

	@Override
	public ParticleRenderType getRenderType() {
		return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
	}

	/** Fábrica registrada no cliente (veja SentinelaClient.onRegisterParticles). */
	public record Provider(SpriteSet sprites, float r, float g, float b,
			float scale, float gravity, float growth, int life)
			implements ParticleProvider<SimpleParticleType> {

		@Override
		public Particle createParticle(SimpleParticleType type, ClientLevel level,
				double x, double y, double z, double xd, double yd, double zd) {
			return new FxParticle(level, x, y, z, xd, yd, zd,
					this.sprites, this.r, this.g, this.b,
					this.scale, this.gravity, this.growth, this.life);
		}
	}
}
