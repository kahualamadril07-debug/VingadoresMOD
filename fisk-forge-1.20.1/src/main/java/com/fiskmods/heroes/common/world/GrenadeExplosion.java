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
import com.fiskmods.heroes.common.compat.EnchantmentProtection;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.compat.MinecraftForge;

public class GrenadeExplosion {
   public GrenadeExplosion() {
   }

   public static void execute(
      Level world, Entity exploder, EntityGrenade grenade, double x, double y, double z, float size, DamageProfile profile, boolean affectsUser
   ) {
      execute(world, exploder, new GrenadeExplosion.GrenadeInfo(grenade, null), x, y, z, size, profile, affectsUser);
   }

   public static void execute(
      Level world, Entity exploder, GrenadeExplosion.GrenadeInfo info, double x, double y, double z, float size, DamageProfile profile, boolean affectsUser
   ) {
      GrenadeExplodeEvent event = new GrenadeExplodeEvent(world, exploder, info, profile, affectsUser, size, x, y, z);
      if (!MinecraftForge.EVENT_BUS.post(event)) {
         x = event.x;
         y = event.y;
         z = event.z;
         size = event.radius;
         Map<Entity, Vec3> map = new HashMap<>();
         int minX = Mth.floor(x - size - 1.0);
         int maxX = Mth.floor(x + size + 1.0);
         int minY = Mth.floor(y - size - 1.0);
         int maxY = Mth.floor(y + size + 1.0);
         int minZ = Mth.floor(z - size - 1.0);
         int maxZ = Mth.floor(z + size + 1.0);
         List<Entity> list = world.getEntities(affectsUser ? null : exploder, AABB.getBoundingBox(minX, minY, minZ, maxX, maxY, maxZ));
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
                  if (!(entity instanceof HangingEntity) && profile != null) {
                     profile.apply(
                        entity, exploder, (DamageSource & IExtendedDamage)ModDamageSources.causeGrenadeExplosionDamage(info.grenade), (float)d11, false
                     );
                  }

                  double d8 = EnchantmentProtection.func_92092_a(entity, d11);
                  entity.getDeltaMovement().x += d5 * d8;
                  entity.getDeltaMovement().y += d6 * d8;
                  entity.getDeltaMovement().z += d7 * d8;
                  if (entity instanceof Player) {
                     map.put(entity, Vec3.create(d5 * d11, d6 * d11, d7 * d11));
                  }
               }
            }
         }

         world.playSound(x, y, z, "random.explode", 4.0F, (1.0F + (world.random.nextFloat() - world.random.nextFloat()) * 0.2F) * 0.7F);
         float range = 64.0F;

         for (Player player : world.players()) {
            if (player.distanceToSqr(x, y, z) < range * range) {
               ByteBuf buf = Unpooled.buffer();
               Vec3 m = map.get(player);
               buf.writeFloat((float)x);
               buf.writeFloat((float)y);
               buf.writeFloat((float)z);
               buf.writeBoolean(size >= 4.0F);
               if (m != null) {
                  buf.writeFloat((float)m.x);
                  buf.writeFloat((float)m.z);
                  buf.writeFloat((float)m.y);
               }

               SHNetworkManager.wrapper.sendTo(new MessageSFX(SFXType.GRENADE_EXPLODE, buf.array()), (ServerPlayer)player);
            }
         }
      }
   }

   public static void executeClient(Level world, ByteBuf buf) {
      float x = buf.readFloat();
      float y = buf.readFloat();
      float z = buf.readFloat();
      if (buf.readBoolean()) {
         world.spawnParticle("hugeexplosion", x, y, z, 1.0, 0.0, 0.0);
      } else {
         world.spawnParticle("largeexplode", x, y, z, 1.0, 0.0, 0.0);
      }

      if (buf.isReadable()) {
         Player player = FiskHeroes.proxy.getPlayer();
         player.motionX = player.getDeltaMovement().x + buf.readFloat();
         player.motionZ = player.getDeltaMovement().z + buf.readFloat();
         if ((player.motionY = player.getDeltaMovement().y + buf.readFloat()) >= -0.5) {
            player.fallDistance = 0.0F;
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
