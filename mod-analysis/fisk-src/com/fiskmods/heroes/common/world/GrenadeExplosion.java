package com.fiskmods.heroes.common.world;

import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import com.fiskmods.heroes.common.entity.projectile.EntityGrenade;
import com.fiskmods.heroes.common.event.GrenadeExplodeEvent;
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
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

public class GrenadeExplosion {
   public GrenadeExplosion() {
   }

   public static void execute(
      World world, Entity exploder, EntityGrenade grenade, double x, double y, double z, float size, DamageProfile profile, boolean affectsUser
   ) {
      execute(world, exploder, new GrenadeExplosion.GrenadeInfo(grenade, null), x, y, z, size, profile, affectsUser);
   }

   public static void execute(
      World world, Entity exploder, GrenadeExplosion.GrenadeInfo info, double x, double y, double z, float size, DamageProfile profile, boolean affectsUser
   ) {
      GrenadeExplodeEvent event = new GrenadeExplodeEvent(world, exploder, info, profile, affectsUser, size, x, y, z);
      if (!MinecraftForge.EVENT_BUS.post(event)) {
         x = event.x;
         y = event.y;
         z = event.z;
         size = event.radius;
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
                  if (!(entity instanceof EntityHanging) && profile != null) {
                     profile.apply(
                        entity, exploder, (DamageSource & IExtendedDamage)ModDamageSources.causeGrenadeExplosionDamage(info.grenade), (float)d11, false
                     );
                  }

                  double d8 = EnchantmentProtection.func_92092_a(entity, d11);
                  entity.field_70159_w += d5 * d8;
                  entity.field_70181_x += d6 * d8;
                  entity.field_70179_y += d7 * d8;
                  if (entity instanceof EntityPlayer) {
                     map.put(entity, Vec3.func_72443_a(d5 * d11, d6 * d11, d7 * d11));
                  }
               }
            }
         }

         world.func_72908_a(x, y, z, "random.explode", 4.0F, (1.0F + (world.field_73012_v.nextFloat() - world.field_73012_v.nextFloat()) * 0.2F) * 0.7F);
         float range = 64.0F;

         for (EntityPlayer player : world.field_73010_i) {
            if (player.func_70092_e(x, y, z) < range * range) {
               ByteBuf buf = Unpooled.buffer();
               Vec3 m = map.get(player);
               buf.writeFloat((float)x);
               buf.writeFloat((float)y);
               buf.writeFloat((float)z);
               buf.writeBoolean(size >= 4.0F);
               if (m != null) {
                  buf.writeFloat((float)m.field_72450_a);
                  buf.writeFloat((float)m.field_72449_c);
                  buf.writeFloat((float)m.field_72448_b);
               }

               SHNetworkManager.wrapper.sendTo(new MessageSFX(SFXType.GRENADE_EXPLODE, buf.array()), (EntityPlayerMP)player);
            }
         }
      }
   }

   public static void executeClient(World world, ByteBuf buf) {
      float x = buf.readFloat();
      float y = buf.readFloat();
      float z = buf.readFloat();
      if (buf.readBoolean()) {
         world.func_72869_a("hugeexplosion", x, y, z, 1.0, 0.0, 0.0);
      } else {
         world.func_72869_a("largeexplode", x, y, z, 1.0, 0.0, 0.0);
      }

      if (buf.isReadable()) {
         EntityPlayer player = FiskHeroes.proxy.getPlayer();
         player.field_70159_w = player.field_70159_w + buf.readFloat();
         player.field_70179_y = player.field_70179_y + buf.readFloat();
         if ((player.field_70181_x = player.field_70181_x + buf.readFloat()) >= -0.5) {
            player.field_70143_R = 0.0F;
         }
      }
   }

   public static class GrenadeInfo {
      public static final GrenadeExplosion.GrenadeInfo NONE = new GrenadeExplosion.GrenadeInfo(null, null);
      public final EntityGrenade grenade;
      public final FiskTagWeapon weapon;

      public GrenadeInfo(EntityGrenade grenade, FiskTagWeapon weapon) {
         this.grenade = grenade;
         if (grenade != null && grenade.tempServerData instanceof FiskTagWeapon) {
            this.weapon = (FiskTagWeapon)grenade.tempServerData;
         } else {
            this.weapon = weapon;
         }
      }
   }
}
