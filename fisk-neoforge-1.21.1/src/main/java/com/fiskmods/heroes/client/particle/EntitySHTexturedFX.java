package com.fiskmods.heroes.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.resources.ResourceLocation;

/**
 * Port fiel de EntitySHTexturedFX (1.7.10): partícula com textura própria e UVs livres.
 * NOTA (1.21.1): o pipeline de folhas de partículas desenha pelo SpriteSet do provider;
 * a textura/UVs próprios ficam guardados fiéis até o lote de render definitivo
 * (renderização por material), sem o bindTexture manual do GL imediato.
 */
public abstract class EntitySHTexturedFX extends TextureSheetParticle {
   protected float minU;
   protected float minV;
   protected float maxU = 1.0F;
   protected float maxV = 1.0F;

   public EntitySHTexturedFX(ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(level, x, y, z, motionX, motionY, motionZ);
   }

   public EntitySHTexturedFX(ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ, SpriteSet sprites) {
      this(level, x, y, z, motionX, motionY, motionZ);
      if (sprites != null) {
         this.pickSprite(sprites);
      }
   }

   public abstract ResourceLocation getTexture();
}
