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
import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class DwarfStarExplosion {
   public DwarfStarExplosion() {
   }

   public static void execute(World world, Entity exploder, double x, double y, double z, float size) {
      Map<Entity, Vec3> map = new HashMap<>();
      int minX = MathHelper.func_76128_c(x - size - 1.0);
      int maxX = MathHelper.func_76128_c(x + size + 1.0);
      int minY = MathHelper.func_76128_c(y - size - 1.0);
      int maxY = MathHelper.func_76128_c(y + size + 1.0);
      int minZ = MathHelper.func_76128_c(z - size - 1.0);
      int maxZ = MathHelper.func_76128_c(z + size + 1.0);
      List<Entity> list = world.func_72839_b(exploder, AxisAlignedBB.func_72330_a(minX, minY, minZ, maxX, maxY, maxZ));
      Vec3 vec3 = Vec3.func_72443_a(x, y, z);

      for (Entity entity : list) {
         double dist = entity.func_70011_f(x, y, z) / size;
         if (dist <= 1.0) {
            double d5 = entity.field_70165_t - x;
            double d6 = entity.field_70163_u + entity.func_70047_e() - y;
            double d7 = entity.field_70161_v - z;
            double d9 = MathHelper.func_76133_a(d5 * d5 + d6 * d6 + d7 * d7);
            if (d9 != 0.0) {
               double density = world.func_72842_a(vec3, entity.field_70121_D);
               double d11 = (1.0 - dist) * density;
               d5 /= d9;
               d6 /= d9;
               d7 /= d9;
               if (!(entity instanceof EntityHanging)) {
                  DamageProfiles.DWARF_STAR_EXPLOSION.apply(entity, exploder, ModDamageSources.EXPLOSION.apply(exploder), (float)d11, false);
               }

               if (d6 > 0.5) {
                  d6 = 0.5;
               }

               d5 *= 2.0;
               d7 *= 2.0;
               double d8 = EnchantmentProtection.func_92092_a(entity, d11);
               entity.field_70159_w += d5 * d8;
               entity.field_70179_y += d7 * d8;
               if ((entity.field_70181_x += d6 * d8) >= -0.5) {
                  entity.field_70143_R = 0.0F;
               }

               if (entity instanceof EntityPlayer) {
                  map.put(entity, Vec3.func_72443_a(d5 * d11, d6 * d11, d7 * d11));
               }
            }
         }
      }

      world.func_72908_a(x, y, z, "random.explode", 3.0F, 0.8F + world.field_73012_v.nextFloat() * 0.2F);
      float range = 64.0F;

      for (EntityPlayer player : world.field_73010_i) {
         if (player.func_70092_e(x, y, z) < range * range) {
            ByteBuf buf = Unpooled.buffer();
            Vec3 m = map.get(player);
            buf.writeFloat((float)x);
            buf.writeFloat((float)y);
            buf.writeFloat((float)z);
            if (m != null) {
               buf.writeFloat((float)m.field_72450_a);
               buf.writeFloat((float)m.field_72449_c);
               buf.writeFloat((float)m.field_72448_b);
            }

            SHNetworkManager.wrapper.sendTo(new MessageSFX(SFXType.DWARF_STAR_EXPLODE, buf.array()), (EntityPlayerMP)player);
         }
      }
   }

   public static void executeClient(World world, ByteBuf buf) {
      float x = buf.readFloat();
      float y = buf.readFloat();
      float z = buf.readFloat();
      float f = 1.5F;
      float f1 = 2.0F;

      for (int i = 0; i < 100; i++) {
         SHParticleType.DWARF_STAR_ENERGY
            .spawn(
               x + (world.field_73012_v.nextFloat() - 0.5F) * f,
               y + (world.field_73012_v.nextFloat() - 0.5F) * f,
               z + (world.field_73012_v.nextFloat() - 0.5F) * f,
               (world.field_73012_v.nextFloat() - 0.5F) * f1,
               (world.field_73012_v.nextFloat() - 0.5F) * f1,
               (world.field_73012_v.nextFloat() - 0.5F) * f1
            );
      }

      world.func_72869_a("largeexplode", x, y, z, 0.0, 0.0, 0.0);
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
