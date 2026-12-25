package com.fiskmods.heroes.common.shield;

import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.Vectors;
import javax.annotation.Nullable;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Port fiel integral de ShieldHelper (1.7.10): bloqueio com escudo (cobertura yaw/pitch). */
public class ShieldHelper {
   public ShieldHelper() {
   }

   public static boolean isShieldItem(ItemStack stack) {
      return stack != null && stack.getItem() instanceof ShieldInfoProvider;
   }

   public static boolean hasShieldOut(LivingEntity entity) {
      return entity instanceof Player player && isShieldItem(player.getMainHandItem()) || Vars.SHIELD.get(entity);
   }

   @Nullable
   public static ShieldInfo getShieldInfo(LivingEntity entity) {
      return Vars.SHIELD_BLOCKING.get(entity)
         ? ShieldInfo.from(entity, HeroTracker.get(entity))
         : ShieldInfo.from(entity instanceof Player player ? player.getMainHandItem() : ItemStack.EMPTY);
   }

   public static boolean canShieldBlock(LivingEntity entity, ShieldHelper.DamageSourceInfo source, ShieldInfo info) {
      if (info != null
         && Vars.SHIELD_COOLDOWN.get(entity) <= 0
         && (info.getShieldType() != ShieldInfo.ShieldType.ITEM || entity instanceof Player player && player.isUsingItem())) {
         if (info.getShieldType() != ShieldInfo.ShieldType.ITEM || (!source.isFallDamage() || !(entity.getXRot() > 60.0F)) && !source.isFlightDamage()) {
            Entity src = source.getSourceOfDamage();
            if (src != null && source.canBeBlocked()) {
               Coverage coverage = info.getCoverage();
               Vec3 d = new Vec3(
                  src.getX() - entity.getX(),
                  src.getBoundingBox().minY + src.getBbHeight() / 2.0F - (entity.getY() + Vectors.getOffset(entity)),
                  src.getZ() - entity.getZ()
               );
               double diff = Math.sqrt(d.x * d.x + d.z * d.z);
               float yaw = (float)(Math.atan2(d.z, d.x) * 180.0 / Math.PI) - 90.0F;
               float pitch = -((float)(Math.atan2(d.y, diff) * 180.0 / Math.PI));
               float dyaw = Math.abs(Mth.wrapDegrees(yaw - entity.getYRot() + coverage.offset[0]));
               float dpitch = Math.abs(Mth.wrapDegrees(pitch - entity.getXRot() + coverage.offset[1]));
               return dyaw < coverage.radius[0] && dpitch < coverage.radius[1];
            } else {
               return false;
            }
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   public static boolean canShieldBlock(LivingEntity entity, DamageSource source, ShieldInfo info) {
      return canShieldBlock(entity, ShieldHelper.DamageSourceInfo.of(source), info);
   }

   public interface DamageSourceInfo {
      Entity getSourceOfDamage();

      boolean canBeBlocked();

      boolean isFallDamage();

      boolean isFlightDamage();

      static ShieldHelper.DamageSourceInfo from(final Entity attacker) {
         return new ShieldHelper.DamageSourceInfo() {
            @Override
            public Entity getSourceOfDamage() {
               return attacker;
            }

            @Override
            public boolean canBeBlocked() {
               return true;
            }

            @Override
            public boolean isFallDamage() {
               return false;
            }

            @Override
            public boolean isFlightDamage() {
               return false;
            }
         };
      }

      static ShieldHelper.DamageSourceInfo of(final DamageSource source) {
         return new ShieldHelper.DamageSourceInfo() {
            @Override
            public Entity getSourceOfDamage() {
               return source.getEntity();
            }

            @Override
            public boolean canBeBlocked() {
               return !source.is(DamageTypeTags.BYPASSES_SHIELD);
            }

            @Override
            public boolean isFallDamage() {
               return source.is(DamageTypes.FALL);
            }

            @Override
            public boolean isFlightDamage() {
               return source == ModDamageSources.FLY_INTO_WALL;
            }
         };
      }
   }
}
