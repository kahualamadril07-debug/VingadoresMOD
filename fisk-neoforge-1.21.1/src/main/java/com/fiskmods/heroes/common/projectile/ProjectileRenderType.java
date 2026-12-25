package com.fiskmods.heroes.common.projectile;

import io.netty.buffer.ByteBuf;
import java.util.function.Supplier;

/**
 * Port fiel de ProjectileRenderType (1.7.10): tipos de render de projéteis — mesmos valores originais;
 * renderers (Laser/Bullet/FT) na fase 4 (cliente) e fase 5 (fisktag).
 */
public enum ProjectileRenderType {
   REPULSOR_BLAST(() -> null),
   // fiel: BulletProjectileRenderer cliente (FQCN: classe comum não pode importar o cliente)
   BULLET_SUIT(() -> com.fiskmods.heroes.client.render.projectile.BulletProjectileRenderer.INSTANCE),
   BULLET_GUN(() -> com.fiskmods.heroes.client.render.projectile.BulletProjectileRenderer.INSTANCE),
   FISKTAG_LASER(() -> null),
   FISKTAG_LASER_UNANCHORED(() -> null);

   private static final ProjectileRenderType[] TYPES = values();
   private final Supplier<Object> rendererFactory;
   private Object renderer;

   ProjectileRenderType(Supplier<Object> rendererFactory) {
      this.rendererFactory = rendererFactory;
   }

   // fiel: renderer do tipo — fase 4/5 (render de projéteis)
   public Object getRenderer() {
      if (this.renderer == null) {
         this.renderer = this.rendererFactory.get();
      }

      return this.renderer;
   }

   public void serialize(ByteBuf buf) {
      buf.writeByte(this.ordinal() & 0xFF);
   }

   public static ProjectileRenderType deserialize(ByteBuf buf) {
      int ordinal = buf.readByte() & 255;
      return TYPES[ordinal % TYPES.length];
   }
}
