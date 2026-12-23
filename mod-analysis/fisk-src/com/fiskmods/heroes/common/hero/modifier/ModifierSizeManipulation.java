package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.WorldHelper;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import java.util.Arrays;
import java.util.function.IntConsumer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;

public class ModifierSizeManipulation extends Modifier {
   public static final String KEY = "SIZE_MANIPULATION";

   public ModifierSizeManipulation() {
      this.setFormatting(
         e -> {
            float min = e.get(PowerProperty.MIN_SIZE);
            float max = e.get(PowerProperty.MAX_SIZE);
            return Arrays.asList(
               StatCollector.func_74837_a("power.property.scale", new Object[]{ItemStack.field_111284_a.format(min), ItemStack.field_111284_a.format(max)})
            );
         }
      );
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled && entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)entity;
         float min = entry.get(PowerProperty.MIN_SIZE);
         float max = entry.get(PowerProperty.MAX_SIZE);
         if (player.field_71093_bK != ModDimensions.QUANTUM_REALM_ID) {
            boolean instant = entry.get(PowerProperty.IS_INSTANT);
            float increment = instant ? (max - min) / 7.0F : (max - min) / 60.0F;
            float scale = Vars.SCALE.get(player);
            byte b = Vars.SIZE_STATE.get(player);
            if (!instant && b <= 0) {
               increment *= 2.0F;
            }

            if (b > 0) {
               if (!(scale < max)) {
                  Vars.SIZE_STATE.set(player, (byte)0);
               } else {
                  boolean flag = !Rule.ALLOW_QR.get(player, hero) && Vars.QR_TIMER.get(player) >= 0.9F;
                  if (!flag) {
                     double d = scale + increment;
                     double w = player.field_70130_N / scale * d;
                     double h = player.field_70131_O / scale * d;
                     w = (w - player.field_70130_N) / 2.0;
                     double dh = h - player.field_70131_O;
                     AxisAlignedBB aabb = player.field_70121_D.func_72314_b(w, 0.0, w).func_72321_a(0.0, dh, 0.0);
                     if (WorldHelper.getCollidingBoundingBoxes(player, aabb).isEmpty()
                        || WorldHelper.getCollidingBoundingBoxes(player, aabb.func_72317_d(0.0, -dh / 2.0, 0.0)).isEmpty()) {
                        flag = true;
                     }
                  }

                  if (flag) {
                     double healthScalePrev = this.getHealthScale(scale);
                     double healthScale = this.getHealthScale(scale + increment);
                     player.func_70606_j((float)(player.func_110143_aJ() * (healthScale / healthScalePrev)));
                     if (Math.abs(max - (scale = scale + increment)) < 1.0E-4F) {
                        scale = max;
                     }

                     Vars.SCALE.set(player, scale);
                  }
               }
            } else if (b < 0) {
               if (scale > min) {
                  double healthScalePrev = this.getHealthScale(scale);
                  double healthScale = this.getHealthScale(scale - increment);
                  player.func_70606_j((float)(player.func_110143_aJ() * (healthScale / healthScalePrev)));
                  if (Math.abs(min - (scale = scale - increment)) < 1.0E-4F) {
                     scale = min;
                  }

                  Vars.SCALE.set(player, scale);
               } else {
                  Vars.SIZE_STATE.set(player, (byte)0);
               }
            }
         }

         Vars.SCALE.clamp(player, min, max);
      }
   }

   private double getHealthScale(float scale) {
      return Math.pow(Math.max(scale, 1.0F), 0.3333333333333333);
   }

   @Override
   public IntConsumer onScrollWheel(EntityPlayer player, Hero hero, ModifierEntry entry) {
      return player.field_71093_bK != ModDimensions.QUANTUM_REALM_ID && hero.isKeyPressed(player, "SIZE_MANIPULATION")
         ? i -> this.onScrollWheel(player, hero, entry, i)
         : null;
   }

   public void onScrollWheel(EntityPlayer player, Hero hero, ModifierEntry entry, int scroll) {
      byte prev = Vars.SIZE_STATE.get(player);
      if (prev != scroll) {
         float scale = Vars.SCALE.get(player);
         float max = entry.get(PowerProperty.MAX_SIZE);
         if (entry.get(PowerProperty.IS_INSTANT)) {
            if (prev != 0) {
               return;
            }

            if (scroll > 0) {
               double w = player.field_70130_N / scale * max;
               double h = player.field_70131_O / scale * max;
               w = (w - player.field_70130_N) / 2.0;
               double dh = h - player.field_70131_O;
               AxisAlignedBB aabb = player.field_70121_D.func_72314_b(w, 0.0, w).func_72321_a(0.0, dh, 0.0);
               if (!WorldHelper.getCollidingBoundingBoxes(player, aabb).isEmpty()
                  && !WorldHelper.getCollidingBoundingBoxes(player, aabb.func_72317_d(0.0, -dh / 2.0, 0.0)).isEmpty()) {
                  return;
               }
            }
         }

         if ((scroll <= 0 || !(scale >= max)) && (scroll >= 0 || !(scale <= entry.get(PowerProperty.MIN_SIZE)))) {
            Vars.SIZE_STATE.set(player, (byte)MathHelper.func_76125_a(prev + scroll, -1, 1)).sync();
         }
      }
   }

   @Override
   public boolean canTakeDamage(EntityLivingBase entity, EntityLivingBase attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      float scale;
      if (entity instanceof EntityPlayer
         && (scale = Vars.SCALE.get(entity)) < 0.25F
         && scale < entry.get(PowerProperty.MAX_SIZE)
         && !(attacker instanceof EntityPlayer)
         && FiskServerUtils.isMeleeDamage(source)
         && RAND.nextInt(3) != 0) {
         if (entity.field_70172_ad == 0) {
            entity.field_70172_ad = 5;
         }

         return false;
      } else {
         return true;
      }
   }

   @Override
   public float damageDealt(
      EntityLivingBase entity, EntityLivingBase target, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      if (entity instanceof EntityPlayer && FiskServerUtils.isMeleeDamage(source)) {
         EntityPlayer player = (EntityPlayer)entity;
         float scale = Vars.SCALE.get(entity);
         if (scale < 1.0F) {
            float f = entry.get(PowerProperty.MIN_SIZE) / scale;
            amount *= 1.0F + f * 0.25F;
         } else {
            amount *= ASMHooks.getStrengthScale(player);
         }
      }

      return amount;
   }
}
