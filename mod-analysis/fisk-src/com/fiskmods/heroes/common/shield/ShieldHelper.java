package com.fiskmods.heroes.common.shield;

import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.Vectors;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class ShieldHelper {
   public ShieldHelper() {
   }

   public static boolean isShieldItem(ItemStack stack) {
      return stack != null && stack.func_77973_b() instanceof ShieldInfoProvider;
   }

   public static boolean hasShieldOut(EntityLivingBase entity) {
      return isShieldItem(entity.func_70694_bm()) || Vars.SHIELD.get(entity);
   }

   @Nullable
   public static ShieldInfo getShieldInfo(EntityLivingBase entity) {
      return Vars.SHIELD_BLOCKING.get(entity) ? ShieldInfo.from(entity, HeroTracker.get(entity)) : ShieldInfo.from(entity.func_70694_bm());
   }

   public static boolean canShieldBlock(EntityLivingBase entity, ShieldHelper.DamageSourceInfo source, ShieldInfo info) {
      if (info != null
         && Vars.SHIELD_COOLDOWN.get(entity) <= 0
         && (info.getShieldType() != ShieldInfo.ShieldType.ITEM || entity instanceof EntityPlayer && ((EntityPlayer)entity).func_71039_bw())) {
         if (info.getShieldType() != ShieldInfo.ShieldType.ITEM || (!source.isFallDamage() || !(entity.field_70125_A > 60.0F)) && !source.isFlightDamage()) {
            Entity src = source.getSourceOfDamage();
            if (src != null && source.canBeBlocked()) {
               Coverage coverage = info.getCoverage();
               Vec3 d = Vec3.func_72443_a(
                  src.field_70165_t - entity.field_70165_t,
                  src.field_70121_D.field_72338_b + src.field_70131_O / 2.0F - (entity.field_70163_u + Vectors.getOffset(entity)),
                  src.field_70161_v - entity.field_70161_v
               );
               double diff = Math.sqrt(d.field_72450_a * d.field_72450_a + d.field_72449_c * d.field_72449_c);
               float yaw = (float)(Math.atan2(d.field_72449_c, d.field_72450_a) * 180.0 / Math.PI) - 90.0F;
               float pitch = -((float)(Math.atan2(d.field_72448_b, diff) * 180.0 / Math.PI));
               float dyaw = Math.abs(MathHelper.func_76142_g(yaw - entity.field_70177_z + coverage.offset[0]));
               float dpitch = Math.abs(MathHelper.func_76142_g(pitch - entity.field_70125_A + coverage.offset[1]));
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

   public static boolean canShieldBlock(EntityLivingBase entity, DamageSource source, ShieldInfo info) {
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
               return source.func_76364_f();
            }

            @Override
            public boolean canBeBlocked() {
               return !source.func_76363_c();
            }

            @Override
            public boolean isFallDamage() {
               return source == DamageSource.field_76379_h;
            }

            @Override
            public boolean isFlightDamage() {
               return source == ModDamageSources.FLY_INTO_WALL;
            }
         };
      }
   }
}
