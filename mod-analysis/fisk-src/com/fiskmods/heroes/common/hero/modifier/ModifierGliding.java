package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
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
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class ModifierGliding extends Modifier {
   private boolean prevJumping;
   private int flyToggleTimer;

   public ModifierGliding() {
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         boolean controlled = entry.get(PowerProperty.IS_CONTROLLED);
         boolean gliding = Vars.GLIDING.get(entity);
         if (enabled) {
            if (controlled) {
               if (Vars.JETPACKING.get(entity)) {
                  if (entity.field_70181_x < 0.0) {
                     entity.field_70181_x += 0.16F;
                  } else {
                     entity.field_70181_x += 0.1F;
                  }

                  entity.field_70143_R = 0.0F;
               } else if (gliding && !Vars.GLIDE_FLYING.get(entity)) {
                  float scale = Vars.SCALE.get(entity);
                  float f = Math.max(scale, 1.0F);
                  if (entity.field_70181_x < -0.11F * f) {
                     entity.field_70181_x += 0.11F * f;
                  } else if (entity.field_70181_x > 0.001F * f) {
                     entity.field_70181_x -= 0.001F * f;
                  } else {
                     if (scale < 1.0F) {
                        scale = (1.0F - scale) / 2.0F;
                     }

                     entity.field_70181_x = MathHelper.func_76126_a(entity.field_70173_aa / 10.0F) * 0.025F * scale;
                  }

                  entity.field_70143_R = 0.0F;
               }
            }

            if (entity.field_70170_p.field_72995_K && FiskHeroes.proxy.isClientPlayer(entity)) {
               boolean flag = this.shouldDisable(entity, entry.get(PowerProperty.IS_POWERED));
               if (this.flyToggleTimer > 0) {
                  this.flyToggleTimer--;
               }

               if (flag) {
                  Vars.GLIDING.set(entity, false).sync();
               } else if (FiskHeroes.proxy.getMovementInput().jump() && !this.prevJumping) {
                  if (this.flyToggleTimer > 0
                     || !gliding && (entity.field_70181_x < 0.0 || entity.func_70090_H()) && entry.get(PowerProperty.CAN_JUMP_ACTIVATE)) {
                     Vars.GLIDING.set(entity, !gliding).sync();
                  }

                  if (this.flyToggleTimer == 0) {
                     this.flyToggleTimer = 7;
                  }
               }

               this.prevJumping = FiskHeroes.proxy.getMovementInput().jump();
               if (controlled) {
                  boolean var11;
                  Vars.GLIDE_FLYING.set(entity, var11 = !flag && gliding && entity.field_70701_bs > 0.0F).sync();
                  Vars.JETPACKING.set(entity, gliding && !var11 && this.prevJumping).sync();
               }

               if (controlled && gliding && !Minecraft.func_71410_x().field_71474_y.field_151444_V.func_151470_d()) {
                  entity.func_70031_b(false);
               } else if (gliding && entry.get(PowerProperty.IS_POWERED)) {
                  entity.func_70031_b(entity.field_70701_bs > 0.0F);
               }
            }
         }

         boolean flag = !controlled || Vars.GLIDE_FLYING.get(entity);
         SHHelper.incr(Vars.JETPACKING_TIMER, entity, 2.0F, gliding && (!flag || entity.func_70051_ag()));
         SHHelper.incr(Vars.WING_ANIMATION_TIMER, entity, 6.0F, gliding);
         SHHelper.incr(Vars.GLIDING_TIMER, entity, 10.0F, 6.0F, controlled ? flag : gliding);
      }
   }

   public boolean shouldDisable(EntityLivingBase entity, boolean powered) {
      if (entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)entity;
         if (player.field_71075_bZ.field_75100_b) {
            return true;
         }
      }

      return entity.field_70122_E
         || entity.field_70170_p.field_73011_w.field_76574_g == ModDimensions.QUANTUM_REALM_ID
         || entity.func_70093_af()
         || entity.func_70115_ae()
         || !powered && entity.func_70090_H();
   }

   public static boolean moveEntityWithHeading(EntityLivingBase entity, float strafe, float forward) {
      if (!entity.func_70058_J() && entity.field_70170_p.field_73011_w.field_76574_g != ModDimensions.QUANTUM_REALM_ID && Vars.GLIDING.get(entity)) {
         HeroIteration iter = HeroTracker.iter(entity);
         boolean flight = SHPredicates.GLIDING_FLIGHT2.test(entity, iter);
         if (flight && !Vars.GLIDE_FLYING.get(entity)) {
            return false;
         }

         ModifierEntry e = iter != null ? iter.hero.getEnabledModifier(entity, Modifier.GLIDING) : null;
         boolean powered = e != null && e.get(PowerProperty.IS_POWERED);
         flight |= powered;
         double prevMY = entity.field_70181_x;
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

         Vec3 look = entity.func_70040_Z();
         float pitch = entity.field_70125_A * 0.01745329F;
         float cosPitch = MathHelper.func_76134_b(pitch);
         if (powered && entity.func_70051_ag()) {
            double d = 0.98;
            double d1 = e.get(PowerProperty.BOOST_SPEED).floatValue();
            if (pitch < 0.0F) {
               d1 += (1.0F - cosPitch) * 0.1;
            }

            entity.field_70159_w = entity.field_70159_w * d + look.field_72450_a * d1;
            entity.field_70181_x = entity.field_70181_x * d + look.field_72448_b * d1;
            entity.field_70179_y = entity.field_70179_y * d + look.field_72449_c * d1;
         }

         double vel = Math.sqrt(entity.field_70159_w * entity.field_70159_w + entity.field_70179_y * entity.field_70179_y);
         if (stall > 0.0F) {
            double v0 = Math.min(vel / 2.0, 1.0);
            lift = (float)(lift * (1.0 - (1.0 - v0) * stall));
            gravity = (float)(gravity * (stall * (1.0 - v0) + 1.0));
         }

         if (prevMY > -0.5 * gravity) {
            entity.field_70143_R = 0.0F;
         }

         entity.field_70181_x -= 0.08 - cosPitch * cosPitch * (0.08 - 0.02 * gravity);
         if (cosPitch > 0.0F) {
            if (entity.field_70181_x < 0.0) {
               double d = entity.field_70181_x * -0.1 * cosPitch;
               entity.field_70181_x += d * cosPitch;
               entity.field_70159_w = entity.field_70159_w + look.field_72450_a * d;
               entity.field_70179_y = entity.field_70179_y + look.field_72449_c * d;
            }

            if (pitch < 0.0F) {
               double d = vel * MathHelper.func_76126_a(pitch) * 0.04 * lift;
               entity.field_70181_x -= d * 3.2;
               entity.field_70159_w = entity.field_70159_w + look.field_72450_a * d / cosPitch * speed;
               entity.field_70179_y = entity.field_70179_y + look.field_72449_c * d / cosPitch * speed;
            }

            entity.field_70159_w = entity.field_70159_w + (look.field_72450_a / cosPitch * vel - entity.field_70159_w) * 0.1 * speed;
            entity.field_70179_y = entity.field_70179_y + (look.field_72449_c / cosPitch * vel - entity.field_70179_y) * 0.1 * speed;
         }

         entity.field_70159_w *= 0.99;
         entity.field_70181_x *= 0.98;
         entity.field_70179_y *= 0.99;
         entity.func_70091_d(entity.field_70159_w, entity.field_70181_x, entity.field_70179_y);
         if (iter != null) {
            SHHelper.doFlightCollision(entity, iter.hero, e, Vars.GLIDING, vel);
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
}
