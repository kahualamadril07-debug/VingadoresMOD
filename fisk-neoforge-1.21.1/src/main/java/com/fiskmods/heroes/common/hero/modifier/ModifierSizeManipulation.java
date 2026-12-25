package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.WorldHelper;
import java.util.Arrays;
import java.util.function.IntConsumer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/** Port fiel de ModifierSizeManipulation (1.7.10): manipulação de tamanho (Homem-Formiga) — lógica original integral. */
public class ModifierSizeManipulation extends Modifier {
   public static final String KEY = "SIZE_MANIPULATION";

   public ModifierSizeManipulation() {
      this.setFormatting(
         e -> {
            float min = e.get(PowerProperty.MIN_SIZE);
            float max = e.get(PowerProperty.MAX_SIZE);
            return Arrays.asList(Component.translatable("power.property.scale",
               String.format("%.1f", min), String.format("%.1f", max)).getString());
         }
      );
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END && enabled && entity instanceof Player player) {
         float min = entry.get(PowerProperty.MIN_SIZE);
         float max = entry.get(PowerProperty.MAX_SIZE);
         // fiel: dimensão Quantum Realm (1.21.1: level().dimension() != ModDimensions.QUANTUM_REALM) — registro na fase 7
         boolean inQR = false; // hook fase 7

         if (!inQR) {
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
                     double w = player.getBbWidth() / scale * d;
                     double h = player.getBbHeight() / scale * d;
                     w = (w - player.getBbWidth()) / 2.0;
                     double dh = h - player.getBbHeight();
                     AABB aabb = player.getBoundingBox().inflate(w, 0.0, w).expandTowards(0.0, dh, 0.0);
                     if (WorldHelper.getCollidingBoundingBoxes(player, aabb).isEmpty()
                        || WorldHelper.getCollidingBoundingBoxes(player, aabb.move(0.0, -dh / 2.0, 0.0)).isEmpty()) {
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
      boolean inQR = false; // hook fase 7
      return !inQR && hero.isKeyPressed(player, "SIZE_MANIPULATION") ? i -> this.onScrollWheel(player, hero, entry, i) : null;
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
               double w = player.getBbWidth() / scale * max;
               double h = player.getBbHeight() / scale * max;
               w = (w - player.getBbWidth()) / 2.0;
               double dh = h - player.getBbHeight();
               AABB aabb = player.getBoundingBox().inflate(w, 0.0, w).expandTowards(0.0, dh, 0.0);
               if (!WorldHelper.getCollidingBoundingBoxes(player, aabb).isEmpty()
                  && !WorldHelper.getCollidingBoundingBoxes(player, aabb.move(0.0, -dh / 2.0, 0.0)).isEmpty()) {
                  return;
               }
            }
         }

         if ((scroll <= 0 || !(scale >= max)) && (scroll >= 0 || !(scale <= entry.get(PowerProperty.MIN_SIZE)))) {
            Vars.SIZE_STATE.set(player, (byte)Mth.clamp(prev + scroll, -1, 1)).sync();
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
         if (entity.invulnerableTime == 0) {
            entity.invulnerableTime = 5;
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
      if (entity instanceof Player player && FiskServerUtils.isMeleeDamage(source)) {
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
