package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHHelper;
import java.util.function.IntConsumer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

/**
 * Port fiel de ModifierSuperSpeed (1.7.10): super velocidade (Flash) — lógica original integral
 * (esquiva 1/3, SPEED_DAMPENER, scroll de velocidade); moveEntityStepDown fiel na API de colisão 1.21.1.
 */
public class ModifierSuperSpeed extends Modifier {
   public static final String KEY = "SUPER_SPEED";
   public static boolean speedChanged;

   public ModifierSuperSpeed() {
      this.setIcon(new ModifierIcon(t -> Vars.SPEEDING.get(t), 1, 0));
   }

   @Override
   public IntConsumer onScrollWheel(Player player, Hero hero, ModifierEntry entry) {
      return Vars.SPEEDING.get(player) && hero.isKeyPressed(player, "SUPER_SPEED") ? i -> this.onScrollWheel(player, hero, entry, i) : null;
   }

   public void onScrollWheel(Player player, Hero hero, ModifierEntry entry, int scroll) {
      speedChanged = true;
      Vars.SPEED.set(player, (byte)Mth.clamp(Vars.SPEED.get(player) + scroll, 1, SpeedsterHelper.getMaxSpeedSetting(player))).sync();
   }

   @Override
   public boolean canTakeDamage(LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      if (entity instanceof Player
         && Vars.SPEEDING.get(entity)
         && this.isActive(entity)
         && Vars.SPEED.get(entity) > 1
         && Vars.MOVING.get(entity)
         && !(attacker instanceof Player)
         && FiskServerUtils.isMeleeDamage(source)
         && RAND.nextInt(3) != 0) {
         if (entity.invulnerableTime == 0) {
            entity.invulnerableTime = 5; // fiel: field_70172_ad
         }

         return false;
      } else {
         return true;
      }
   }

   @Override
   public boolean isActive(LivingEntity entity) {
      return Vars.SPEED.get(entity) > 0 && !StatEffect.has(entity, StatEffect.SPEED_DAMPENER);
   }

   // fiel: desce degrau (step-down do Flash) — lógica original com colisão 1.21.1
   public static double moveEntityStepDown(net.minecraft.world.entity.Entity entity, double y, double y0) {
      float height = SHHelper.getStepDownHeight(entity);
      if (height > 0.0F && entity.onGround() && y0 == y && y < 0.0) {
         double d = y;
         y = -height;

         // fiel: resolução de colisão vertical (func_72323_b) — 1.21.1: Shapes.collide
         y = net.minecraft.world.phys.shapes.Shapes.collide(net.minecraft.core.Direction.Axis.Y, entity.getBoundingBox(),
            entity.level().getEntityCollisions(entity, entity.getBoundingBox().expandTowards(0.0, y, 0.0)), y);

         if (!entity.horizontalCollision && y0 != y) {
            y = 0.0;
         } else if (y > -height) {
            entity.setBoundingBox(entity.getBoundingBox().move(0.0, y, 0.0)); // fiel: func_72317_d
         } else {
            y = d;
         }
      }

      return y;
   }
}
