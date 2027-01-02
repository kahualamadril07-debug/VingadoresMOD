package com.fiskmods.fisktag.common.world;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.world.sfx.SFXType;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Port fiel de FiskTagExplosion (fisktag 1.7.10): explosão fisktag (servidor -> cliente via MessageSFX FISKTAG_EXPLODE).
 *  F9h: execute() (servidor) religado fiel (amostragem de visibilidade, dano FT/perfil,
 *  empurrão e SFX FISKTAG_EXPLODE). NOTA (1.21.1): a densidade de explosão (func_72842_a) e a
 *  redução de blast protection (EnchantmentProtection) do 1.7 nao tem equivalente direto — usa-se
 *  a razao da amostragem e o impulso sem redução; o som FiskTagSounds.EXPLODE ainda nao existe no
 *  port (lote de sons fisktag) e usa GENERIC_EXPLODE. Lado cliente do SFX fiel (movimento do jogador
 *  local; partícula "largeexplode" vira EXPLOSION_EMITTER moderno e a onda do FTExplosionRenderer
 *  foi restaurada no lote F9f). */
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
            double dx = entity.getX() - x;
            double dy = entity.getY() + entity.getEyeHeight() - y;
            double dz = entity.getZ() - z;
            double d = Mth.sqrt((float)(dx * dx + dy * dy + dz * dz));
            if (d != 0.0) {
               int samples = Mth.clamp(Math.round(entity.getBbWidth() * entity.getBbWidth() * entity.getBbHeight() * 100.0F), 1, 200);
               int result = 0;
               float f = Math.min(samples / 400.0F, 0.25F);

               for (int i = 0; i < samples; i++) {
                  Vec3 src = vec3;
                  Vec3 dst = new Vec3(
                     entity.getBoundingBox().minX + entity.getBbWidth() * world.getRandom().nextFloat(),
                     entity.getBoundingBox().minY + entity.getBbHeight() * world.getRandom().nextFloat(),
                     entity.getBoundingBox().minZ + entity.getBbWidth() * world.getRandom().nextFloat()
                  );
                  if (samples > 10) {
                     src = src.add(
                        (world.getRandom().nextFloat() * 2.0F - 1.0F) * f,
                        (world.getRandom().nextFloat() * 2.0F - 1.0F) * f,
                        (world.getRandom().nextFloat() * 2.0F - 1.0F) * f
                     );
                  }

                  if (world.clip(new ClipContext(src, dst, Block.OUTLINE, Fluid.NONE, null)).getType() == HitResult.Type.MISS) {
                     result++;
                  }
               }

               if (result != 0) {
                  if (!(entity instanceof HangingEntity)) {
                     if (damage > 0) {
                        FTHelper.damageEntity(entity, exploder, damageType, weapon, damage, ModDamageSources.EXPLOSION);
                     } else if (profile != null) {
                        profile.apply(entity, exploder, ModDamageSources.EXPLOSION.apply(exploder), false);
                     }
                  }

                  double density = (double)result / samples;
                  double d1 = (1.0 - dist) * density;
                  double d2 = d1;
                  entity.setDeltaMovement(entity.getDeltaMovement().add(dx * d2, dy * d2, dz * d2));
                  if (entity instanceof ServerPlayer) {
                     map.put(entity, new Vec3(dx * d1, dy * d1, dz * d1));
                  }
               }
            }
         }
      }

      world.playSound(
         null, x, y, z, SoundEvents.GENERIC_EXPLODE, SoundSource.MASTER, 4.0F,
         (1.0F + (world.getRandom().nextFloat() - world.getRandom().nextFloat()) * 0.2F) * 0.7F
      );
      float range = 256.0F;

      for (Player player : world.players()) {
         if (player.distanceToSqr(x, y, z) < range * range && player instanceof ServerPlayer serverPlayer) {
            Vec3 m = map.get(player);
            SFXType.FISKTAG_EXPLODE.execute(serverPlayer, buf -> {
               buf.writeInt(exploder != null ? exploder.getId() : -1);
               buf.writeFloat((float)x);
               buf.writeFloat((float)y);
               buf.writeFloat((float)z);
               buf.writeFloat(size);
               if (m != null) {
                  buf.writeFloat((float)m.x);
                  buf.writeFloat((float)m.z);
                  buf.writeFloat((float)m.y);
               }
            });
         }
      }
   }

   public static void executeClient(Level world, ByteBuf buf) {
      int id = buf.readInt();
      float x = buf.readFloat();
      float y = buf.readFloat();
      float z = buf.readFloat();
      float radius = buf.readFloat();
      world.addParticle(ParticleTypes.EXPLOSION_EMITTER, x, y, z, 0.0, 0.0, 0.0);
      // fiel: onda visual da explosao (FTExplosionRenderer restaurado no lote F9f)
      com.fiskmods.fisktag.client.render.world.FTExplosionRenderer.addExplosion(x, y, z, radius, world.getEntity(id));
      if (buf.isReadable()) {
         applyClientMotion(buf);
      }
   }

   @OnlyIn(Dist.CLIENT)
   private static void applyClientMotion(ByteBuf buf) {
      Player player = Minecraft.getInstance().player;
      if (player != null) {
         // fiel: ordem do buffer no servidor = (dx, dz, dy)
         double dx = buf.readFloat();
         double dz = buf.readFloat();
         double dy = buf.readFloat();
         player.setDeltaMovement(player.getDeltaMovement().add(dx, dy, dz));
         if (player.getDeltaMovement().y >= -0.5) {
            player.resetFallDistance();
         }
      }
   }
}
