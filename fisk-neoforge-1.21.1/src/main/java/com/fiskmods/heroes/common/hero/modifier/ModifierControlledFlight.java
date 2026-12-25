package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.prop.BarrelRoll;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.WorldHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel de ModifierControlledFlight (1.7.10): voo controlado (Homem de Ferro).
 * Lógica de física original integral (handleHovering/handleBoost/moveEntityWithHeading);
 * input de cliente/ASM = hooks (fase 4/5).
 */
public class ModifierControlledFlight extends Modifier {
   private final ToggleInputJump toggle = new ToggleInputJump();
   private final ToggleInput toggleRollR = new ToggleInput(() -> false); // fiel: t.strafe() < 0 — cliente fase 4
   private final ToggleInput toggleRollL = new ToggleInput(() -> false); // fiel: t.strafe() > 0 — cliente fase 4

   public ModifierControlledFlight() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END && enabled) {
         boolean flying = Vars.FLYING.get(entity);
         boolean canBoost = entry.get(PowerProperty.CAN_BOOST);
         BarrelRoll roll = BarrelRoll.get(entry);
         if (flying && (!canBoost || !entity.isSprinting()) || entity.getDeltaMovement().y >= 0.0) {
            entity.fallDistance = 0.0F; // fiel: field_70143_R
         }

         if (entity.level().isClientSide() && entity instanceof Player) {
            // fiel: toggle de voo/dive/roll com animações — cliente na fase 4
         }

         if (Vars.FLIGHT_DIVING.get(entity)) {
            float f = 1.0F + 0.0989F * entry.get(PowerProperty.DIVE_SPEED_RETENTION);
            Vec3 dm = entity.getDeltaMovement();
            entity.setDeltaMovement(dm.x * f, dm.y, dm.z * f);
            double vel = Math.sqrt(dm.x * dm.x + dm.z * dm.z);
            SHHelper.doFlightCollision(entity, hero, entry, Vars.FLIGHT_DIVING, vel);
         }

         if (roll.duration != 0) {
            float f = Vars.BARREL_ROLL_TIMER.get(entity);
            float step = 1.0F / roll.duration;
            if (f > 0.0F) {
               f = f < step ? 0.0F : f - step;
            } else if (f < 0.0F) {
               f = -f < step ? 0.0F : f + step;
            }

            Vars.BARREL_ROLL_TIMER.set(entity, f);
         } else {
            Vars.BARREL_ROLL_TIMER.set(entity, 0.0F);
         }

         SHHelper.incr(Vars.FLIGHT_TIMER, entity, 10.0F, flying);
         SHHelper.incr(Vars.FLIGHT_BOOST_TIMER, entity, 8.0F, flying && canBoost && entity.isSprinting());
      }
   }

   public void roll(LivingEntity entity, float roll, float amount) {
      float var4;
      Vars.BARREL_ROLL_TIMER.set(entity, var4 = roll + amount).sync();
      Vars.BARREL_ROLL_TIMER.getPrevData().set(entity, var4).sync();
   }

   public boolean shouldDisable(LivingEntity entity) {
      if (entity instanceof Player player) {
         if (player.getAbilities().flying) {
            return true;
         }
      }

      return entity.onGround() || entity.isCrouching() || entity.isPassenger();
   }

   public static boolean moveEntityWithHeading(LivingEntity entity, float strafe, float forward) {
      if (Vars.FLYING.get(entity)) {
         Hero hero = HeroTracker.get(entity);
         ModifierEntry e = hero != null ? hero.getEnabledModifier(entity, Modifier.CONTROLLED_FLIGHT) : null;
         if (entity.isSprinting() && PowerProperty.CAN_BOOST.getOr(e, true)) {
            handleBoost(entity, hero, e, strafe, forward);
         } else {
            handleHovering(entity, e, strafe, forward);
         }

         return true;
      } else {
         return false;
      }
   }

   // fiel: física de pairar (original integral; gravidade via WorldHelper/SHMapData — fase 3 lote world)
   public static void handleHovering(LivingEntity entity, ModifierEntry e, float strafe, float forward) {
      float g = WorldHelper.getGravityFactor(entity);
      float f = PowerProperty.SPEED.getOr(e, 0.1F);
      float scale = Vars.SCALE.get(entity);
      if (entity.isSprinting() && !PowerProperty.CAN_BOOST.getOr(e, true)) {
         f = PowerProperty.BOOST_SPEED.getOr(e, f);
      }

      if (entity.isInWater() || entity.isInLava()) {
         f *= 0.7F;
      }

      f = (float)(f * Math.pow(scale, 0.25));
      Vec3 dm = entity.getDeltaMovement();
      double mx = dm.x, my = dm.y, mz = dm.z;
      if (forward != 0.0F) {
         float pitch = Mth.sin(-((float)Math.toRadians(entity.getXRot())));
         my = my + (Math.abs(pitch) * pitch * forward * f + 0.08 * Math.min(g, 1.0F));
         my *= 0.95;
         forward *= 1.0F - Math.abs(pitch * pitch);
      } else {
         float f1 = Math.max(scale, 1.0F);
         if (my < -0.11F * f1) {
            my += 0.15F * f1;
         } else if (my > 0.001F * f1) {
            my -= 0.001F * f1;
         } else {
            if (scale < 1.0F) {
               scale = (1.0F - scale) / 2.0F;
            }

            my = Mth.sin(entity.tickCount / 10.0F) * 0.025F * scale;
         }
      }

      // fiel: moveRelative(strafe, forward, f) + move(MoverType.SELF, dm)
      entity.setDeltaMovement(mx, my, mz);
      entity.travel(new Vec3(strafe, 0.0, forward)); // fiel: func_70060_a (movimento relativo)
      Vec3 d2 = entity.getDeltaMovement();
      entity.setDeltaMovement(d2.x * 0.91, (d2.y - 0.08 * g) * 0.98, d2.z * 0.91);
   }

   // fiel: física de turbo (original integral; aceleração ASM = hook fase 5)
   public static void handleBoost(LivingEntity entity, Hero hero, ModifierEntry e, float strafe, float forward) {
      Vec3 look = entity.getLookAngle();
      double speed = PowerProperty.BOOST_SPEED.getOr(e, 0.2F).floatValue();
      double drag = 0.96;
      if (entity.isInWater() || entity.isInLava()) {
         drag = 0.9;
      }

      speed *= Math.pow(Vars.SCALE.get(entity).floatValue(), 0.25);
      Vec3 dm = entity.getDeltaMovement();
      double mx = dm.x, my = dm.y, mz = dm.z;
      if (my > -5.0 * speed) {
         entity.fallDistance = 0.0F;
      }

      mx = mx * drag + look.x * speed;
      my = my * drag + look.y * speed;
      mz = mz * drag + look.z * speed;
      double vel = Math.sqrt(mx * mx + mz * mz);
      float pitch = entity.getXRot() * 0.01745329F;
      float cosPitch = Mth.cos(pitch);
      float sinPitch = Mth.sin(pitch);
      if (cosPitch > 0.0F) {
         mx = mx + (look.x / cosPitch * vel - mx) * 0.1;
         mz = mz + (look.z / cosPitch * vel - mz) * 0.1;
      }

      if (sinPitch > 0.0F) {
         my = my + (look.y / sinPitch * Math.abs(my) - my) * 0.1;
      }

      float rollTimer = Vars.BARREL_ROLL_TIMER.get(entity);
      if (rollTimer != 0.0F) {
         BarrelRoll roll = e != null ? BarrelRoll.get(e) : BarrelRoll.NULL;
         rollTimer = Mth.sin(rollTimer * (float)Math.PI);
         float f6 = 1.0F - roll.drag * Math.abs(rollTimer);
         mx *= f6;
         my *= f6;
         mz *= f6;
         float amt = roll.speed * rollTimer * (float)vel;
         float yaw = (float)(Math.atan2(mz, mx) * 180.0 / Math.PI) - 90.0F;
         mx = mx + amt * Mth.cos(yaw * (float)Math.PI / 180.0F);
         mz = mz + amt * Mth.sin(yaw * (float)Math.PI / 180.0F);
      }

      entity.setDeltaMovement(mx, my, mz);
      Vec3 d2 = entity.getDeltaMovement();
      entity.setDeltaMovement(d2.x * 0.99, d2.y * 0.98, d2.z * 0.99);
      SHHelper.doFlightCollision(entity, hero, e, Vars.FLYING, vel);
   }
}
