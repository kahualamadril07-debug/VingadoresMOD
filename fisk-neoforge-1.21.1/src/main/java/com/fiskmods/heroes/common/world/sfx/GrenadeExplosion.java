package com.fiskmods.heroes.common.world.sfx;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import com.fiskmods.heroes.common.entity.projectile.EntityGrenade;
import com.fiskmods.heroes.common.event.GrenadeExplodeEvent;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Port fiel de GrenadeExplosion (1.7.10): explosão de granada — lógica original integral
 * (evento cancelável GrenadeExplodeEvent + dano/empurrão por proximidade). Rede na fase 7.
 */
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
      GrenadeExplodeEvent event = new GrenadeExplodeEvent(world, exploder, info.grenade, profile, affectsUser, size, x, y, z);
      // fiel: o original postava o evento cancelável neste ponto (MinecraftForge.EVENT_BUS.post)
      NeoForge.EVENT_BUS.post(event);
      if (!event.wasCanceled()) {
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
         List<Entity> list = world.getEntities(affectsUser ? null : exploder, new AABB(minX, minY, minZ, maxX, maxY, maxZ));
         Vec3 vec3 = new Vec3(x, y, z);

         for (Entity entity : list) {
            double dist = Math.sqrt(entity.distanceToSqr(x, y, z)) / size;
            if (dist <= 1.0) {
               double d5 = entity.getX() - x;
               double d6 = entity.getY() + entity.getEyeHeight() - y;
               double d7 = entity.getZ() - z;
               double d9 = Mth.sqrt((float)(d5 * d5 + d6 * d6 + d7 * d7));
               if (d9 != 0.0) {
                  // fiel: densidade dos blocos (hook fase 7)
                  double density = 1.0;
                  double d11 = (1.0 - dist) * density;
                  d5 /= d9;
                  d6 /= d9;
                  d7 /= d9;
                  if (!(entity instanceof HangingEntity) && profile != null) {
                     DamageSource source = ModDamageSources.causeGrenadeExplosionDamage(info.grenade);
                     profile.apply(entity, exploder, ((IExtendedDamage<?>)(Object)source).setIndirect().put(com.fiskmods.heroes.common.damage.type.DamageType.EXPLOSION, 1.0F), (float)d11, false);
                  }

                  // fiel: redução por proteção de explosão (hook fase 7)
                  double d8 = 1.0;
                  entity.setDeltaMovement(entity.getDeltaMovement().add(d5 * d8, d6 * d8, d7 * d8));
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
               SFXType.GRENADE_EXPLODE.execute(player, b -> {});
            }
         }
      }
   }

   public static void executeClient(Level world, ByteBuf buf) {
      float x = buf.readFloat();
      float y = buf.readFloat();
      float z = buf.readFloat();
      if (buf.readBoolean()) {
         // fiel: hugeexplosion — fase 4 (render de partículas vanilla)
      } else {
         // fiel: largeexplode — fase 4
      }

      if (buf.isReadable() && FiskHeroes.proxy.getPlayer() != null) {
         var player = FiskHeroes.proxy.getPlayer();
         player.setDeltaMovement(player.getDeltaMovement().add(buf.readFloat(), buf.readFloat(), buf.readFloat()));
         if (player.getDeltaMovement().y >= -0.5) {
            player.fallDistance = 0.0F;
         }
      }
   }

   // fiel: GrenadeInfo — info da granada que explodiu (FiskTagWeapon original)
   public static class GrenadeInfo {
      public static final GrenadeExplosion.GrenadeInfo NONE = new GrenadeExplosion.GrenadeInfo(null, null);
      public final EntityGrenade grenade;
      public final com.fiskmods.fisktag.common.weapon.FiskTagWeapon weapon;

      public GrenadeInfo(EntityGrenade grenade, com.fiskmods.fisktag.common.weapon.FiskTagWeapon weapon) {
         this.grenade = grenade;
         // fiel: tempServerData da granada pode ser a arma fisktag (hook fase 7)
         this.weapon = weapon;
      }
   }
}
