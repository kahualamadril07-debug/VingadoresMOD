package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.client.animation.Animation;
import com.fiskmods.heroes.client.animation.AnimationState;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.data.world.SHMapData;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.prop.BarrelRoll;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.WorldHelper;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class ModifierControlledFlight extends Modifier {
   private final ToggleInputJump toggle = new ToggleInputJump();
   private final ToggleInput toggleRollR = new ToggleInput(t -> t.strafe() < 0.0F);
   private final ToggleInput toggleRollL = new ToggleInput(t -> t.strafe() > 0.0F);

   public ModifierControlledFlight() {
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         boolean flying = Vars.FLYING.get(entity);
         boolean canBoost = entry.get(PowerProperty.CAN_BOOST);
         BarrelRoll roll = BarrelRoll.get(entry);
         if (flying && (!canBoost || !entity.func_70051_ag()) || entity.field_70181_x >= 0.0) {
            entity.field_70143_R = 0.0F;
         }

         if (entity.field_70170_p.field_72995_K && FiskHeroes.proxy.isClientPlayer(entity) && entity instanceof EntityPlayer) {
            this.toggle
               .tick(
                  (EntityPlayer)entity,
                  this.shouldDisable(entity),
                  true,
                  result -> {
                     if (Vars.FLYING.set(entity, result = result & !flying).sync().success()
                        && entry.get(PowerProperty.DIVE_SPEED_RETENTION) > 0.0F
                        && !result
                        && canBoost
                        && entity.func_70051_ag()
                        && Vars.FLIGHT_DIVING.set(entity, true).sync().success()) {
                        AnimationState state = Vars.PLAYER_ANIMATION.get(entity);
                        state.add(Animation.FLIGHT_DIVE, 8);
                        state.add(Animation.FLIGHT_DIVE_ROLL, 18);
                        Vars.PLAYER_ANIMATION.sync(entity);
                        entry.broadcastSoundAtEntity(entity, SoundTrigger.DIVE);
                     }
                  }
               );
            if (flying && canBoost && !Minecraft.func_71410_x().field_71474_y.field_151444_V.func_151470_d()) {
               entity.func_70031_b(false);
            }

            float rollTimer = Vars.BARREL_ROLL_TIMER.get(entity);
            boolean enable = rollTimer == 0.0F && flying && canBoost && entity.func_70051_ag() && roll.duration != 0;
            this.toggleRollR.tick(enable, () -> this.roll(entity, rollTimer, -1.0F));
            this.toggleRollL.tick(enable, () -> this.roll(entity, rollTimer, 1.0F));
         }

         if (Vars.FLIGHT_DIVING.get(entity)) {
            float f = 1.0F + 0.0989F * entry.get(PowerProperty.DIVE_SPEED_RETENTION);
            entity.field_70159_w *= f;
            entity.field_70179_y *= f;
            double vel = Math.sqrt(entity.field_70159_w * entity.field_70159_w + entity.field_70179_y * entity.field_70179_y);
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
         SHHelper.incr(Vars.FLIGHT_BOOST_TIMER, entity, 8.0F, flying && canBoost && entity.func_70051_ag());
      }
   }

   public void roll(EntityLivingBase entity, float roll, float amount) {
      float var4;
      Vars.BARREL_ROLL_TIMER.set(entity, var4 = roll + amount).sync();
      Vars.BARREL_ROLL_TIMER.getPrevData().set(entity, var4).sync();
   }

   public boolean shouldDisable(EntityLivingBase entity) {
      if (entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)entity;
         if (player.field_71075_bZ.field_75100_b) {
            return true;
         }
      }

      return entity.field_70122_E || entity.func_70093_af() || entity.func_70115_ae();
   }

   public static boolean moveEntityWithHeading(EntityLivingBase entity, float strafe, float forward) {
      if (Vars.FLYING.get(entity)) {
         Hero hero = HeroTracker.get(entity);
         ModifierEntry e = hero != null ? hero.getEnabledModifier(entity, Modifier.CONTROLLED_FLIGHT) : null;
         if (entity.func_70051_ag() && PowerProperty.CAN_BOOST.getOr(e, true)) {
            handleBoost(entity, hero, e, strafe, forward);
         } else {
            handleHovering(entity, e, strafe, forward);
         }

         entity.field_70722_aY = entity.field_70721_aZ;
         double dx = entity.field_70165_t - entity.field_70169_q;
         double dz = entity.field_70161_v - entity.field_70166_s;
         float f = MathHelper.func_76133_a(dx * dx + dz * dz) * 4.0F;
         if (f > 1.0F) {
            f = 1.0F;
         }

         entity.field_70721_aZ = entity.field_70721_aZ + (f - entity.field_70721_aZ) * 0.4F;
         entity.field_70754_ba = entity.field_70754_ba + entity.field_70721_aZ;
         return true;
      } else {
         return false;
      }
   }

   public static void handleHovering(EntityLivingBase entity, ModifierEntry e, float strafe, float forward) {
      float g = WorldHelper.getGravityFactor(entity) * SHMapData.get(entity.field_70170_p).getGravity(entity);
      float f = PowerProperty.SPEED.getOr(e, 0.1F);
      float scale = Vars.SCALE.get(entity);
      if (entity.func_70051_ag() && !PowerProperty.CAN_BOOST.getOr(e, true)) {
         f = PowerProperty.BOOST_SPEED.getOr(e, f);
      }

      if (entity.func_70090_H() || entity.func_70058_J()) {
         f *= 0.7F;
      }

      f = (float)(f * Math.pow(scale, 0.25));
      if (forward != 0.0F) {
         float pitch = MathHelper.func_76126_a(-((float)Math.toRadians(entity.field_70125_A)));
         entity.field_70181_x = entity.field_70181_x + (Math.abs(pitch) * pitch * forward * f + 0.08 * Math.min(g, 1.0F));
         entity.field_70181_x *= 0.95;
         forward *= 1.0F - Math.abs(pitch * pitch);
      } else {
         float f1 = Math.max(scale, 1.0F);
         if (entity.field_70181_x < -0.11F * f1) {
            entity.field_70181_x += 0.15F * f1;
         } else if (entity.field_70181_x > 0.001F * f1) {
            entity.field_70181_x -= 0.001F * f1;
         } else {
            if (scale < 1.0F) {
               scale = (1.0F - scale) / 2.0F;
            }

            entity.field_70181_x = MathHelper.func_76126_a(entity.field_70173_aa / 10.0F) * 0.025F * scale;
         }
      }

      entity.func_70060_a(strafe, forward, f);
      entity.func_70091_d(entity.field_70159_w, entity.field_70181_x, entity.field_70179_y);
      entity.field_70181_x -= 0.08 * g;
      entity.field_70159_w *= 0.91;
      entity.field_70179_y *= 0.91;
      entity.field_70181_x *= 0.98;
   }

   public static void handleBoost(EntityLivingBase entity, Hero hero, ModifierEntry e, float strafe, float forward) {
      Vec3 look = entity.func_70040_Z();
      double speed = PowerProperty.BOOST_SPEED.getOr(e, 0.2F).floatValue();
      double drag = 0.96;
      if (entity.func_70090_H() || entity.func_70058_J()) {
         drag = 0.9;
      }

      speed *= Math.pow(Vars.SCALE.get(entity).floatValue(), 0.25);
      if (entity.field_70181_x > -5.0 * speed) {
         entity.field_70143_R = 0.0F;
      }

      entity.field_70159_w = entity.field_70159_w * drag + look.field_72450_a * speed;
      entity.field_70181_x = entity.field_70181_x * drag + look.field_72448_b * speed;
      entity.field_70179_y = entity.field_70179_y * drag + look.field_72449_c * speed;
      double vel = Math.sqrt(entity.field_70159_w * entity.field_70159_w + entity.field_70179_y * entity.field_70179_y);
      float pitch = entity.field_70125_A * 0.01745329F;
      float cosPitch = MathHelper.func_76134_b(pitch);
      float sinPitch = MathHelper.func_76126_a(pitch);
      if (cosPitch > 0.0F) {
         entity.field_70159_w = entity.field_70159_w + (look.field_72450_a / cosPitch * vel - entity.field_70159_w) * 0.1;
         entity.field_70179_y = entity.field_70179_y + (look.field_72449_c / cosPitch * vel - entity.field_70179_y) * 0.1;
      }

      if (sinPitch > 0.0F) {
         entity.field_70181_x = entity.field_70181_x + (look.field_72448_b / sinPitch * Math.abs(entity.field_70181_x) - entity.field_70181_x) * 0.1;
      }

      float rollTimer = Vars.BARREL_ROLL_TIMER.get(entity);
      if (rollTimer != 0.0F) {
         BarrelRoll roll = e != null ? BarrelRoll.get(e) : BarrelRoll.NULL;
         rollTimer = MathHelper.func_76126_a(rollTimer * (float) Math.PI);
         float f6 = 1.0F - roll.drag * Math.abs(rollTimer);
         entity.field_70159_w *= f6;
         entity.field_70181_x *= f6;
         entity.field_70179_y *= f6;
         float amt = roll.speed * rollTimer * (float)vel;
         float yaw = (float)(Math.atan2(entity.field_70179_y, entity.field_70159_w) * 180.0 / Math.PI) - 90.0F;
         entity.field_70159_w = entity.field_70159_w + amt * MathHelper.func_76134_b(yaw * (float) Math.PI / 180.0F);
         entity.field_70179_y = entity.field_70179_y + amt * MathHelper.func_76126_a(yaw * (float) Math.PI / 180.0F);
      }

      entity.func_70091_d(entity.field_70159_w, entity.field_70181_x, entity.field_70179_y);
      entity.field_70181_x = entity.field_70181_x + ASMHooks.getEntityAcceleration(0.0, entity);
      entity.field_70159_w *= 0.99;
      entity.field_70181_x *= 0.98;
      entity.field_70179_y *= 0.99;
      SHHelper.doFlightCollision(entity, hero, e, Vars.FLYING, vel);
   }
}
