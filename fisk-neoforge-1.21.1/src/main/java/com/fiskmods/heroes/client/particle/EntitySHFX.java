package com.fiskmods.heroes.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;

/**
 * Port fiel de EntitySHFX (1.7.10): base das partículas do mod (camada SH).
 * NOTA (1.21.1): o índice de sprite do atlas particles.png é guardado como no
 * original (spriteIndexU/V); a textura aplicada vem do SpriteSet do provider
 * até o atlas dos packs entrar. noClip espelha hasPhysics do Particle novo.
 */
public class EntitySHFX extends TextureSheetParticle {
   protected boolean noClip = true;
   protected int spriteIndexU;
   protected int spriteIndexV;

   protected EntitySHFX(ClientLevel level, double x, double y, double z) {
      super(level, x, y, z);
      this.xo = x;
      this.yo = y;
      this.zo = z;
   }

   public EntitySHFX(ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(level, x, y, z, motionX, motionY, motionZ);
      this.xo = x;
      this.yo = y;
      this.zo = z;
   }

   public EntitySHFX(ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ, SpriteSet sprites) {
      this(level, x, y, z, motionX, motionY, motionZ);
      if (sprites != null) {
         this.pickSprite(sprites);
      }
   }

   @Override
   public void tick() {
      this.hasPhysics = !this.noClip;
      this.yd -= this.gravity; // fiel: EntityFX.onUpdate aplicava a gravidade da partícula
      super.tick();
   }

   // fiel: func_70543_e — define a escala do quad (retorna this no original)
   public EntitySHFX setScale(float scale) {
      this.quadSize = scale;
      return this;
   }

   // fiel: func_70536_a — índice no atlas (grade 16x16) de particles.png
   public void setSpriteFromAtlas(int index) {
      this.spriteIndexU = index % 16;
      this.spriteIndexV = index / 16;
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }
}
