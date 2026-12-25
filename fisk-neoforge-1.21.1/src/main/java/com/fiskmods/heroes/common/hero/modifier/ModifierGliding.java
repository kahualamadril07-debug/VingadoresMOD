package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.prop.Gliding;
import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel de ModifierGliding (1.7.10): planar (Asa/Noturno) — lógica de física original integral;
 * input de cliente/teclas = hooks (fase 4).
 */
public class ModifierGliding extends Modifier {
   private boolean prevJumping;
   private int flyToggleTimer;

   public ModifierGliding() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END) {
         boolean controlled = entry.get(PowerProperty.IS_CONTROLLED);
         boolean gliding = Vars.GLIDING.get(entity);
         if (enabled && controlled) {
            if (Vars.JETPACKING.get(entity)) {
               Vec3 dm = entity.getDeltaMovement();
               entity.setDeltaMovement(dm.x, dm.y + (dm.y < 0.0 ? 0.16F : 0.1F), dm.z);
               entity.fallDistance = 0.0F;
            } else if (gliding && !Vars.GLIDE_FLYING.get(entity)) {
               float scale = Vars.SCALE.get(entity);
               float f = Math.max(scale, 1.0F);
               Vec3 dm = entity.getDeltaMovement();
               double my = dm.y;
               if (my < -0.11F * f) {
                  my += 0.11F * f;
               } else if (my > 0.001F * f) {
                  my -= 0.001F * f;
               } else {
                  if (scale < 1.0F) {
                     scale = (1.0F - scale) / 2.0F;
                  }

                  my = Mth.sin(entity.tickCount / 10.0F) * 0.025F * scale;
               }

               entity.setDeltaMovement(dm.x, my, dm.z);
               entity.fallDistance = 0.0F;
            }
         }

         if (enabled && entity.level().isClientSide()) {
            // fiel: toggle de planar por pulo/jetpack + sprint — cliente na fase 4
         }

         boolean flag = !controlled || Vars.GLIDE_FLYING.get(entity);
         SHHelper.incr(Vars.JETPACKING_TIMER, entity, 2.0F, gliding && (!flag || entity.isSprinting()));
         SHHelper.incr(Vars.WING_ANIMATION_TIMER, entity, 6.0F, gliding);
         SHHelper.incr(Vars.GLIDING_TIMER, entity, 10.0F, 6.0F, controlled ? flag : gliding);
      }
   }

   public boolean shouldDisable(LivingEntity entity, boolean powered) {
      if (entity instanceof Player player) {
         if (player.getAbilities().flying) {
            return true;
         }
      }

      return entity.onGround()
         || entity.level().dimension().hashCode() == ModDimensions.QUANTUM_REALM_ID
         || entity.isCrouching()
         || entity.isPassenger()
         || !powered && entity.isInWater();
   }

   public static boolean moveEntityWithHeading(LivingEntity entity, float strafe, float forward) {
      if (!entity.isInLava() && entity.level().dimension().hashCode() != ModDimensions.QUANTUM_REALM_ID && Vars.GLIDING.get(entity)) {
         HeroIteration iter = HeroTracker.iter(entity);
         boolean flight = SHPredicates.GLIDING_FLIGHT2.test(entity, iter);
         if (flight && !Vars.GLIDE_FLYING.get(entity)) {
            return false;
         }

         ModifierEntry e = iter != null ? iter.hero.getEnabledModifier(entity, Modifier.GLIDING) : null;
         boolean powered = e != null && e.get(PowerProperty.IS_POWERED);
         flight |= powered;
         Vec3 dm0 = entity.getDeltaMovement();
         double prevMY = dm0.y;
         float speed = 1.0F;
         float lift = 1.0F;
         float gravity = 1.0F;
         float stall = 0.0F;
         if (e != null) {
            Gliding g = e.get(PowerProperty.GLIDING);
            speed = g.getSpeed();
            lift = g.getLift();
            gravity = g.getGravity();
            stall = g.getStall();
         }

         Vec3 look = entity.getLookAngle();
         float pitch = entity.getXRot() * 0.01745329F;
         float cosPitch = Mth.cos(pitch);
         double mx = dm0.x, my = dm0.y, mz = dm0.z;
         if (powered && entity.isSprinting()) {
            double d = 0.98;
            double d1 = e.get(PowerProperty.BOOST_SPEED).floatValue();
            if (pitch < 0.0F) {
               d1 += (1.0F - cosPitch) * 0.1;
            }

            mx = mx * d + look.x * d1;
            my = my * d + look.y * d1;
            mz = mz * d + look.z * d1;
         }

         double vel = Math.sqrt(mx * mx + mz * mz);
         if (stall > 0.0F) {
            double v0 = Math.min(vel / 2.0, 1.0);
            lift = (float)(lift * (1.0 - (1.0 - v0) * stall));
            gravity = (float)(gravity * (stall * (1.0 - v0) + 1.0));
         }

         if (prevMY > -0.5 * gravity) {
            entity.fallDistance = 0.0F;
         }

         my -= 0.08 - cosPitch * cosPitch * (0.08 - 0.02 * gravity);
         if (cosPitch > 0.0F) {
            if (my < 0.0) {
               double d = my * -0.1 * cosPitch;
               my += d * cosPitch;
               mx = mx + look.x * d;
               mz = mz + look.z * d;
            }

            if (pitch < 0.0F) {
               double d = vel * Mth.sin(pitch) * 0.04 * lift;
               my -= d * 3.2;
               mx = mx + look.x * d / cosPitch * speed;
               mz = mz + look.z * d / cosPitch * speed;
            }

            mx = mx + (look.x / cosPitch * vel - mx) * 0.1 * speed;
            mz = mz + (look.z / cosPitch * vel - mz) * 0.1 * speed;
         }

         mx *= 0.99;
         my *= 0.98;
         mz *= 0.99;
         entity.setDeltaMovement(mx, my, mz);
         if (iter != null) {
            SHHelper.doFlightCollision(entity, iter.hero, e, Vars.GLIDING, vel);
         }

         return true;
      } else {
         return false;
      }
   }
}
