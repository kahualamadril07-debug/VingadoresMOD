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
import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class FiskTagExplosion {
   public FiskTagExplosion() {
   }

   public static void execute(
      World world,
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
      int minX = MathHelper.func_76128_c(x - size - 1.0);
      int maxX = MathHelper.func_76128_c(x + size + 1.0);
      int minY = MathHelper.func_76128_c(y - size - 1.0);
      int maxY = MathHelper.func_76128_c(y + size + 1.0);
      int minZ = MathHelper.func_76128_c(z - size - 1.0);
      int maxZ = MathHelper.func_76128_c(z + size + 1.0);
      List<Entity> list = world.func_72839_b(affectsUser ? null : exploder, AxisAlignedBB.func_72330_a(minX, minY, minZ, maxX, maxY, maxZ));
      Vec3 vec3 = Vec3.func_72443_a(x, y, z);

      for (Entity entity : list) {
         double dist = entity.func_70011_f(x, y, z) / size;
         if (dist <= 1.0) {
            double dx = entity.field_70165_t - x;
            double dy = entity.field_70163_u + entity.func_70047_e() - y;
            double dz = entity.field_70161_v - z;
            double d = MathHelper.func_76133_a(dx * dx + dy * dy + dz * dz);
            if (d != 0.0) {
               int samples = MathHelper.func_76125_a(Math.round(entity.field_70130_N * entity.field_70130_N * entity.field_70131_O * 100.0F), 1, 200);
               int result = 0;
               float f = Math.min(samples / 400.0F, 0.25F);

               for (int i = 0; i < samples; i++) {
                  Vec3 src = vec3;
                  Vec3 dst = Vec3.func_72443_a(
                     entity.field_70121_D.field_72340_a + entity.field_70130_N * world.field_73012_v.nextFloat(),
                     entity.field_70121_D.field_72338_b + entity.field_70131_O * world.field_73012_v.nextFloat(),
                     entity.field_70121_D.field_72339_c + entity.field_70130_N * world.field_73012_v.nextFloat()
                  );
                  if (samples > 10) {
                     src = src.func_72441_c(
                        (world.field_73012_v.nextFloat() * 2.0F - 1.0F) * f,
                        (world.field_73012_v.nextFloat() * 2.0F - 1.0F) * f,
                        (world.field_73012_v.nextFloat() * 2.0F - 1.0F) * f
                     );
                  }

                  if (world.func_147447_a(src, dst, false, true, false) == null) {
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

                  double density = world.func_72842_a(vec3, entity.field_70121_D);
                  double d1 = (1.0 - dist) * density;
                  double d2 = EnchantmentProtection.func_92092_a(entity, d1);
                  entity.field_70159_w += dx * d2;
                  entity.field_70181_x += dy * d2;
                  entity.field_70179_y += dz * d2;
                  if (entity instanceof EntityPlayer) {
                     map.put(entity, Vec3.func_72443_a(dx * d1, dy * d1, dz * d1));
                  }
               }
            }
         }
      }

      world.func_72908_a(
         x, y, z, FiskTagSounds.EXPLODE.toString(), 4.0F, (1.0F + (world.field_73012_v.nextFloat() - world.field_73012_v.nextFloat()) * 0.2F) * 0.7F
      );
      float range = 256.0F;

      for (EntityPlayer player : world.field_73010_i) {
         if (player.func_70092_e(x, y, z) < range * range) {
            ByteBuf buf = Unpooled.buffer();
            Vec3 m = map.get(player);
            buf.writeInt(exploder != null ? exploder.func_145782_y() : -1);
            buf.writeFloat((float)x);
            buf.writeFloat((float)y);
            buf.writeFloat((float)z);
            buf.writeFloat(size);
            if (m != null) {
               buf.writeFloat((float)m.field_72450_a);
               buf.writeFloat((float)m.field_72449_c);
               buf.writeFloat((float)m.field_72448_b);
            }

            SHNetworkManager.wrapper.sendTo(new MessageSFX(SFXType.FISKTAG_EXPLODE, buf.array()), (EntityPlayerMP)player);
         }
      }
   }

   public static void executeClient(World world, ByteBuf buf) {
      int id = buf.readInt();
      float x = buf.readFloat();
      float y = buf.readFloat();
      float z = buf.readFloat();
      float radius = buf.readFloat();
      world.func_72869_a("largeexplode", x, y, z, 2.0F - radius * 0.9F, 0.0, 0.0);
      FTExplosionRenderer.addExplosion(x, y, z, radius, world.func_73045_a(id));
      if (buf.isReadable()) {
         EntityPlayer player = FiskHeroes.proxy.getPlayer();
         player.field_70159_w = player.field_70159_w + buf.readFloat();
         player.field_70179_y = player.field_70179_y + buf.readFloat();
         if ((player.field_70181_x = player.field_70181_x + buf.readFloat()) >= -0.5) {
            player.field_70143_R = 0.0F;
         }
      }
   }
}
