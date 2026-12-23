package com.fiskmods.heroes.common.projectile;

import com.fiskmods.fisktag.client.render.projectile.FTLaserProjectileRenderer;
import com.fiskmods.heroes.client.render.projectile.BulletProjectileRenderer;
import com.fiskmods.heroes.client.render.projectile.LaserProjectileRenderer;
import com.fiskmods.heroes.client.render.projectile.ProjectileRenderer;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.function.Supplier;

public enum ProjectileRenderType {
   REPULSOR_BLAST(() -> LaserProjectileRenderer.REPULSOR),
   BULLET_SUIT(() -> BulletProjectileRenderer.INSTANCE),
   BULLET_GUN(() -> BulletProjectileRenderer.INSTANCE),
   FISKTAG_LASER(() -> FTLaserProjectileRenderer.INSTANCE),
   FISKTAG_LASER_UNANCHORED(() -> FTLaserProjectileRenderer.UNANCHORED);

   private static final ProjectileRenderType[] TYPES = values();
   private final Supplier<ProjectileRenderer> rendererFactory;
   @SideOnly(Side.CLIENT)
   private ProjectileRenderer renderer;

   ProjectileRenderType(Supplier<ProjectileRenderer> rendererFactory) {
      this.rendererFactory = rendererFactory;
   }

   @SideOnly(Side.CLIENT)
   public ProjectileRenderer getRenderer() {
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
