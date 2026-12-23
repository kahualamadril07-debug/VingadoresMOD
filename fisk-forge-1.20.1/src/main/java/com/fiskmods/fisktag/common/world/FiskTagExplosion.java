package com.fiskmods.fisktag.common.world;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.FiskTagSounds;
import com.fiskmods.fisktag.client.render.world.FTExplosionRenderer;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.network.MessageSFX;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.world.sfx.SFXType;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.enchantment.EnchantmentProtection;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.EntityHanging;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

public class FiskTagExplosion {
   public FiskTagExplosion() {
   }

   public static void execute(
      Level world,
      Entity exploder,
      FTPlayerData.FTDamageType damageType,
      FiskTagWeapon weapon,
      double x,
      double y,
      double z,
      float size,
      DamageProfile profile,
      boolean affectsUser,
      int damage
   ) {
      Map<Entity, Vec3> map = new HashMap<>();
      int minX = Mth.floor_double(x - size - 1.0);
      int maxX = Mth.floor_double(x + size + 1.0);
      int minY = Mth.floor_double(y - size - 1.0);
      int maxY = Mth.floor_double(y + size + 1.0);
      int minZ = Mth.floor_double(z - size - 1.0);
      int maxZ = Mth.floor_double(z + size + 1.0);
      List<Entity> list = world.getEntitiesWithinAABBExcludingEntity(affectsUser ? null : exploder, AABB.getBoundingBox(minX, minY, minZ, maxX, maxY, maxZ));
      Vec3 vec3 = Vec3.createVectorHelper(x, y, z);

      for (Entity entity : list) {
         double dist = entity.getDistance(x, y, z) / size;
         if (dist <= 1.0) {
            double dx = entity.posX - x;
            double dy = entity.posY + entity.getEyeHeight() - y;
            double dz = entity.posZ - z;
            double d = Mth.sqrt_double(dx * dx + dy * dy + dz * dz);
            if (d != 0.0) {
               int samples = Mth.clamp_int(Math.round(entity.width * entity.width * entity.height * 100.0F), 1, 200);
               int result = 0;
               float f = Math.min(samples / 400.0F, 0.25F);

               for (int i = 0; i < samples; i++) {
                  Vec3 src = vec3;
                  Vec3 dst = Vec3.createVectorHelper(
                     entity.boundingBox.minX + entity.width * world.rand.nextFloat(),
                     entity.boundingBox.minY + entity.height * world.rand.nextFloat(),
                     entity.boundingBox.minZ + entity.width * world.rand.nextFloat()
                  );
                  if (samples > 10) {
                     src = src.addVector(
                        (world.rand.nextFloat() * 2.0F - 1.0F) * f,
                        (world.rand.nextFloat() * 2.0F - 1.0F) * f,
                        (world.rand.nextFloat() * 2.0F - 1.0F) * f
                     );
                  }

                  if (world.rayTraceBlocks(src, dst, false, true, false) == null) {
                     result++;
                  }
               }

               if (result != 0) {
                  if (!(entity instanceof EntityHanging)) {
                     if (damage > 0) {
                        FTHelper.damageEntity(entity, exploder, damageType, weapon, damage, ModDamageSources.EXPLOSION);
                     } else if (profile != null) {
                        profile.apply(entity, exploder, ModDamageSources.EXPLOSION.apply(exploder), false);
                     }
                  }

                  double density = world.getBlockDensity(vec3, entity.boundingBox);
                  double d1 = (1.0 - dist) * density;
                  double d2 = EnchantmentProtection.func_92092_a(entity, d1);
                  entity.motionX += dx * d2;
                  entity.motionY += dy * d2;
                  entity.motionZ += dz * d2;
                  if (entity instanceof Player) {
                     map.put(entity, Vec3.createVectorHelper(dx * d1, dy * d1, dz * d1));
                  }
               }
            }
         }
      }

      world.playSoundEffect(
         x, y, z, FiskTagSounds.EXPLODE.toString(), 4.0F, (1.0F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.2F) * 0.7F
      );
      float range = 256.0F;

      for (Player player : world.playerEntities) {
         if (player.getDistanceSq(x, y, z) < range * range) {
            ByteBuf buf = Unpooled.buffer();
            Vec3 m = map.get(player);
            buf.writeInt(exploder != null ? exploder.getEntityId() : -1);
            buf.writeFloat((float)x);
            buf.writeFloat((float)y);
            buf.writeFloat((float)z);
            buf.writeFloat(size);
            if (m != null) {
               buf.writeFloat((float)m.xCoord);
               buf.writeFloat((float)m.zCoord);
               buf.writeFloat((float)m.yCoord);
            }

            SHNetworkManager.wrapper.sendTo(new MessageSFX(SFXType.FISKTAG_EXPLODE, buf.array()), (ServerPlayer)player);
         }
      }
   }

   public static void executeClient(Level world, ByteBuf buf) {
      int id = buf.readInt();
      float x = buf.readFloat();
      float y = buf.readFloat();
      float z = buf.readFloat();
      float radius = buf.readFloat();
      world.spawnParticle("largeexplode", x, y, z, 2.0F - radius * 0.9F, 0.0, 0.0);
      FTExplosionRenderer.addExplosion(x, y, z, radius, world.getEntityByID(id));
      if (buf.isReadable()) {
         Player player = FiskHeroes.proxy.getPlayer();
         player.motionX = player.motionX + buf.readFloat();
         player.motionZ = player.motionZ + buf.readFloat();
         if ((player.motionY = player.motionY + buf.readFloat()) >= -0.5) {
            player.fallDistance = 0.0F;
         }
      }
   }
}
