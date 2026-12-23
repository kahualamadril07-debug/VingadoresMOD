package com.fiskmods.heroes.common.world.sfx;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.network.MessageSFX;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.enchantment.EnchantmentProtection;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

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
      List<Entity> list = world.getEntities(exploder, AABB.getBoundingBox(minX, minY, minZ, maxX, maxY, maxZ));
      Vec3 vec3 = Vec3.create(x, y, z);

      for (Entity entity : list) {
         double dist = entity.distanceTo(x, y, z) / size;
         if (dist <= 1.0) {
            double d5 = entity.getX() - x;
            double d6 = entity.getY() + entity.getEyeHeight() - y;
            double d7 = entity.getZ() - z;
            double d9 = Mth.sqrt(d5 * d5 + d6 * d6 + d7 * d7);
            if (d9 != 0.0) {
               double density = world.getBlockDensity(vec3, entity.getBoundingBox());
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
               double d8 = EnchantmentProtection.func_92092_a(entity, d11);
               entity.getDeltaMovement().x += d5 * d8;
               entity.getDeltaMovement().z += d7 * d8;
               if ((entity.getDeltaMovement().y += d6 * d8) >= -0.5) {
                  entity.fallDistance = 0.0F;
               }

               if (entity instanceof Player) {
                  map.put(entity, Vec3.create(d5 * d11, d6 * d11, d7 * d11));
               }
            }
         }
      }

      world.playSound(x, y, z, "random.explode", 3.0F, 0.8F + world.random.nextFloat() * 0.2F);
      float range = 64.0F;

      for (Player player : world.players()) {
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

            SHNetworkManager.wrapper.sendTo(new MessageSFX(SFXType.DWARF_STAR_EXPLODE, buf.array()), (ServerPlayer)player);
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

      world.spawnParticle("largeexplode", x, y, z, 0.0, 0.0, 0.0);
      if (buf.isReadable()) {
         Player player = FiskHeroes.proxy.getPlayer();
         player.motionX = player.getDeltaMovement().x + buf.readFloat();
         player.motionZ = player.getDeltaMovement().z + buf.readFloat();
         if ((player.motionY = player.getDeltaMovement().y + buf.readFloat()) >= -0.5) {
            player.fallDistance = 0.0F;
         }
      }
   }
}
