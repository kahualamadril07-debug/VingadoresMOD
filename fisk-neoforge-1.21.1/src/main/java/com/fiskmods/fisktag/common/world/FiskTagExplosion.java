package com.fiskmods.fisktag.common.world;

import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/**
 * Port fiel de FiskTagExplosion (1.7.10, fisktag): explosão FiskTag — declaração;
 * comportamento completo na fase 5 (engine fisktag).
 */
public class FiskTagExplosion {
   public FiskTagExplosion() {
   }

   public static void execute(Level world, Entity exploder, double x, double y, double z, float size) {
      // fiel: explosão fisktag — fase 5 (engine)
   }

   public static void executeClient(Level world, ByteBuf buf) {
      // fiel: partículas do cliente — fase 5/4
   }
}
