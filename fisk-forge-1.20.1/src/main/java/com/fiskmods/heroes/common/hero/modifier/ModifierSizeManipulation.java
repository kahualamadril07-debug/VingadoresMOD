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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import net.minecraft.client.resources.language.I18n;

public class ModifierSizeManipulation extends Modifier {
   public static final String KEY = "SIZE_MANIPULATION";

   public ModifierSizeManipulation() {
      this.setFormatting(
         e -> {
            float min = e.get(PowerProperty.MIN_SIZE);
            float max = e.get(PowerProperty.MAX_SIZE);
            return Arrays.asList(
               Language.translateToLocalFormatted("power.property.scale", new Object[]{ItemStack.field_111284_a.format(min), ItemStack.field_111284_a.format(max)})
            );
         }
      );
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled && entity instanceof Player) {
         Player player = (Player)entity;
         float min = entry.get(PowerProperty.MIN_SIZE);
         float max = entry.get(PowerProperty.MAX_SIZE);
         if (player.dimension != ModDimensions.QUANTUM_REALM_ID) {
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
                     double w = player.width / scale * d;
                     double h = player.height / scale * d;
                     w = (w - player.width) / 2.0;
                     double dh = h - player.height;
                     AABB aabb = player.boundingBox.expand(w, 0.0, w).addCoord(0.0, dh, 0.0);
                     if (WorldHelper.getCollidingBoundingBoxes(player, aabb).isEmpty()
                        || WorldHelper.getCollidingBoundingBoxes(player, aabb.offset(0.0, -dh / 2.0, 0.0)).isEmpty()) {
                        flag = true;
                     }
                  }

                  if (flag) {
                     double healthScalePrev = this.getHealthScale(scale);
                     double healthScale = this.getHealthScale(scale + increment);
                     player.setHealth((float)(player.getHealth() * (healthScale / healthScalePrev)));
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
                  player.setHealth((float)(player.getHealth() * (healthScale / healthScalePrev)));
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
   public IntConsumer onScrollWheel(Player player, Hero hero, ModifierEntry entry) {
      return player.dimension != ModDimensions.QUANTUM_REALM_ID && hero.isKeyPressed(player, "SIZE_MANIPULATION")
         ? i -> this.onScrollWheel(player, hero, entry, i)
         : null;
   }

   public void onScrollWheel(Player player, Hero hero, ModifierEntry entry, int scroll) {
      byte prev = Vars.SIZE_STATE.get(player);
      if (prev != scroll) {
         float scale = Vars.SCALE.get(player);
         float max = entry.get(PowerProperty.MAX_SIZE);
         if (entry.get(PowerProperty.IS_INSTANT)) {
            if (prev != 0) {
               return;
            }

            if (scroll > 0) {
               double w = player.width / scale * max;
               double h = player.height / scale * max;
               w = (w - player.width) / 2.0;
               double dh = h - player.height;
               AABB aabb = player.boundingBox.expand(w, 0.0, w).addCoord(0.0, dh, 0.0);
               if (!WorldHelper.getCollidingBoundingBoxes(player, aabb).isEmpty()
                  && !WorldHelper.getCollidingBoundingBoxes(player, aabb.offset(0.0, -dh / 2.0, 0.0)).isEmpty()) {
                  return;
               }
            }
         }

         if ((scroll <= 0 || !(scale >= max)) && (scroll >= 0 || !(scale <= entry.get(PowerProperty.MIN_SIZE)))) {
            Vars.SIZE_STATE.set(player, (byte)Mth.clamp_int(prev + scroll, -1, 1)).sync();
         }
      }
   }

   @Override
   public boolean canTakeDamage(LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      float scale;
      if (entity instanceof Player
         && (scale = Vars.SCALE.get(entity)) < 0.25F
         && scale < entry.get(PowerProperty.MAX_SIZE)
         && !(attacker instanceof Player)
         && FiskServerUtils.isMeleeDamage(source)
         && RAND.nextInt(3) != 0) {
         if (entity.hurtResistantTime == 0) {
            entity.hurtResistantTime = 5;
         }

         return false;
      } else {
         return true;
      }
   }

   @Override
   public float damageDealt(
      LivingEntity entity, LivingEntity target, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      if (entity instanceof Player && FiskServerUtils.isMeleeDamage(source)) {
         Player player = (Player)entity;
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
