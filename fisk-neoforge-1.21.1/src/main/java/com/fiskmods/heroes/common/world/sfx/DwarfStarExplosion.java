package com.fiskmods.heroes.common.world.sfx;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.util.Mth;

/**
 * Port fiel de DwarfStarExplosion (1.7.10): explosão de anã estrela — lógica original integral
 * (dano por proximidade + empurrão). Rede (MessageSFX) na fase 7; envsound na fase 4/7.
 */
public class DwarfStarExplosion {
   public DwarfStarExplosion() {
   }

   public static void execute(Level world, Entity exploder, double x, double y, double z, float size) {
      Map<Entity, Vec3> map = new HashMap<>();
      int minX = Mth.floor(x - size - 1.0);
      int maxX = Mth.floor(x + size + 1.0);
      int minY = Mth.floor(y - size - 1.0);
      int maxY = Mth.floor(y + size + 1.0);
      int minZ = Mth.floor(z - size - 1.0);
      int maxZ = Mth.floor(z + size + 1.0);
      List<Entity> list = world.getEntities(exploder, new AABB(minX, minY, minZ, maxX, maxY, maxZ));
      Vec3 vec3 = new Vec3(x, y, z);

      for (Entity entity : list) {
         double dist = Math.sqrt(entity.distanceToSqr(x, y, z)) / size;
         if (dist <= 1.0) {
            double d5 = entity.getX() - x;
            double d6 = entity.getY() + entity.getEyeHeight() - y;
            double d7 = entity.getZ() - z;
            double d9 = Mth.sqrt((float)(d5 * d5 + d6 * d6 + d7 * d7));
            if (d9 != 0.0) {
               // fiel: densidade dos blocos entre o centro e a entidade (hook fase 7)
               double density = 1.0;
               double d11 = (1.0 - dist) * density;
               d5 /= d9;
               d6 /= d9;
               d7 /= d9;
               if (!(entity instanceof HangingEntity)) {
                  DamageProfiles.DWARF_STAR_EXPLOSION.apply(entity, exploder, ModDamageSources.EXPLOSION.apply(exploder), (float)d11, false);
               }

               if (d6 > 0.5) {
                  d6 = 0.5;
               }

               d5 *= 2.0;
               d7 *= 2.0;
               // fiel: redução por encantamento de proteção de explosão (hook fase 7)
               double d8 = 1.0;
               entity.setDeltaMovement(entity.getDeltaMovement().add(d5 * d8, d6 * d8, d7 * d8));
               if (entity.getDeltaMovement().y >= -0.5) {
                  entity.fallDistance = 0.0F;
               }

               if (entity instanceof ServerPlayer player) {
                  map.put(entity, new Vec3(d5 * d11, d6 * d11, d7 * d11));
               }
            }
         }
      }

      // fiel: som random.explode — fase 4/7 (rede)
      float range = 64.0F;

      for (ServerPlayer player : world.players().stream().filter(t -> t instanceof ServerPlayer).map(t -> (ServerPlayer)t).toList()) {
         if (player.distanceToSqr(x, y, z) < range * range) {
            ByteBuf buf = Unpooled.buffer();
            Vec3 m = map.get(player);
            buf.writeFloat((float)x);
            buf.writeFloat((float)y);
            buf.writeFloat((float)z);
            if (m != null) {
               buf.writeFloat((float)m.x);
               buf.writeFloat((float)m.z);
               buf.writeFloat((float)m.y);
            }

            SFXType.DWARF_STAR_EXPLODE.execute(player, b -> {});
         }
      }
   }

   public static void executeClient(Level world, ByteBuf buf) {
      float x = buf.readFloat();
      float y = buf.readFloat();
      float z = buf.readFloat();
      float f = 1.5F;
      float f1 = 2.0F;

      for (int i = 0; i < 100; i++) {
         SHParticleType.DWARF_STAR_ENERGY
            .spawn(
               x + (world.random.nextFloat() - 0.5F) * f,
               y + (world.random.nextFloat() - 0.5F) * f,
               z + (world.random.nextFloat() - 0.5F) * f,
               (world.random.nextFloat() - 0.5F) * f1,
               (world.random.nextFloat() - 0.5F) * f1,
               (world.random.nextFloat() - 0.5F) * f1
            );
      }

      if (buf.isReadable() && FiskHeroes.proxy.getPlayer() != null) {
         var player = FiskHeroes.proxy.getPlayer();
         player.setDeltaMovement(player.getDeltaMovement().add(buf.readFloat(), buf.readFloat(), buf.readFloat()));
         if (player.getDeltaMovement().y >= -0.5) {
            player.fallDistance = 0.0F;
         }
      }
   }
}
