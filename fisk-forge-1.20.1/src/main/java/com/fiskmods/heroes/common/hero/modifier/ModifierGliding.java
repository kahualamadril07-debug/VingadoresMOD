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
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class ModifierGliding extends Modifier {
   private boolean prevJumping;
   private int flyToggleTimer;

   public ModifierGliding() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         boolean controlled = entry.get(PowerProperty.IS_CONTROLLED);
         boolean gliding = Vars.GLIDING.get(entity);
         if (enabled) {
            if (controlled) {
               if (Vars.JETPACKING.get(entity)) {
                  if (entity.motionY < 0.0) {
                     entity.motionY += 0.16F;
                  } else {
                     entity.motionY += 0.1F;
                  }

                  entity.fallDistance = 0.0F;
               } else if (gliding && !Vars.GLIDE_FLYING.get(entity)) {
                  float scale = Vars.SCALE.get(entity);
                  float f = Math.max(scale, 1.0F);
                  if (entity.motionY < -0.11F * f) {
                     entity.motionY += 0.11F * f;
                  } else if (entity.motionY > 0.001F * f) {
                     entity.motionY -= 0.001F * f;
                  } else {
                     if (scale < 1.0F) {
                        scale = (1.0F - scale) / 2.0F;
                     }

                     entity.motionY = Mth.sin(entity.ticksExisted / 10.0F) * 0.025F * scale;
                  }

                  entity.fallDistance = 0.0F;
               }
            }

            if (entity.worldObj.isRemote && FiskHeroes.proxy.isClientPlayer(entity)) {
               boolean flag = this.shouldDisable(entity, entry.get(PowerProperty.IS_POWERED));
               if (this.flyToggleTimer > 0) {
                  this.flyToggleTimer--;
               }

               if (flag) {
                  Vars.GLIDING.set(entity, false).sync();
               } else if (FiskHeroes.proxy.getMovementInput().jump() && !this.prevJumping) {
                  if (this.flyToggleTimer > 0
                     || !gliding && (entity.motionY < 0.0 || entity.isInWater()) && entry.get(PowerProperty.CAN_JUMP_ACTIVATE)) {
                     Vars.GLIDING.set(entity, !gliding).sync();
                  }

                  if (this.flyToggleTimer == 0) {
                     this.flyToggleTimer = 7;
                  }
               }

               this.prevJumping = FiskHeroes.proxy.getMovementInput().jump();
               if (controlled) {
                  boolean var11;
                  Vars.GLIDE_FLYING.set(entity, var11 = !flag && gliding && entity.moveForward > 0.0F).sync();
                  Vars.JETPACKING.set(entity, gliding && !var11 && this.prevJumping).sync();
               }

               if (controlled && gliding && !Minecraft.getMinecraft().gameSettings.keyBindSprint.getIsKeyPressed()) {
                  entity.setSprinting(false);
               } else if (gliding && entry.get(PowerProperty.IS_POWERED)) {
                  entity.setSprinting(entity.moveForward > 0.0F);
               }
            }
         }

         boolean flag = !controlled || Vars.GLIDE_FLYING.get(entity);
         SHHelper.incr(Vars.JETPACKING_TIMER, entity, 2.0F, gliding && (!flag || entity.isSprinting()));
         SHHelper.incr(Vars.WING_ANIMATION_TIMER, entity, 6.0F, gliding);
         SHHelper.incr(Vars.GLIDING_TIMER, entity, 10.0F, 6.0F, controlled ? flag : gliding);
      }
   }

   public boolean shouldDisable(LivingEntity entity, boolean powered) {
      if (entity instanceof Player) {
         Player player = (Player)entity;
         if (player.capabilities.isFlying) {
            return true;
         }
      }

      return entity.onGround
         || entity.worldObj.provider.dimensionId == ModDimensions.QUANTUM_REALM_ID
         || entity.isSneaking()
         || entity.isRiding()
         || !powered && entity.isInWater();
   }

   public static boolean moveEntityWithHeading(LivingEntity entity, float strafe, float forward) {
      if (!entity.handleLavaMovement() && entity.worldObj.provider.dimensionId != ModDimensions.QUANTUM_REALM_ID && Vars.GLIDING.get(entity)) {
         HeroIteration iter = HeroTracker.iter(entity);
         boolean flight = SHPredicates.GLIDING_FLIGHT2.test(entity, iter);
         if (flight && !Vars.GLIDE_FLYING.get(entity)) {
            return false;
         }

         ModifierEntry e = iter != null ? iter.hero.getEnabledModifier(entity, Modifier.GLIDING) : null;
         boolean powered = e != null && e.get(PowerProperty.IS_POWERED);
         flight |= powered;
         double prevMY = entity.motionY;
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

         Vec3 look = entity.getLookVec();
         float pitch = entity.rotationPitch * 0.01745329F;
         float cosPitch = Mth.cos(pitch);
         if (powered && entity.isSprinting()) {
            double d = 0.98;
            double d1 = e.get(PowerProperty.BOOST_SPEED).floatValue();
            if (pitch < 0.0F) {
               d1 += (1.0F - cosPitch) * 0.1;
            }

            entity.motionX = entity.motionX * d + look.xCoord * d1;
            entity.motionY = entity.motionY * d + look.yCoord * d1;
            entity.motionZ = entity.motionZ * d + look.zCoord * d1;
         }

         double vel = Math.sqrt(entity.motionX * entity.motionX + entity.motionZ * entity.motionZ);
         if (stall > 0.0F) {
            double v0 = Math.min(vel / 2.0, 1.0);
            lift = (float)(lift * (1.0 - (1.0 - v0) * stall));
            gravity = (float)(gravity * (stall * (1.0 - v0) + 1.0));
         }

         if (prevMY > -0.5 * gravity) {
            entity.fallDistance = 0.0F;
         }

         entity.motionY -= 0.08 - cosPitch * cosPitch * (0.08 - 0.02 * gravity);
         if (cosPitch > 0.0F) {
            if (entity.motionY < 0.0) {
               double d = entity.motionY * -0.1 * cosPitch;
               entity.motionY += d * cosPitch;
               entity.motionX = entity.motionX + look.xCoord * d;
               entity.motionZ = entity.motionZ + look.zCoord * d;
            }

            if (pitch < 0.0F) {
               double d = vel * Mth.sin(pitch) * 0.04 * lift;
               entity.motionY -= d * 3.2;
               entity.motionX = entity.motionX + look.xCoord * d / cosPitch * speed;
               entity.motionZ = entity.motionZ + look.zCoord * d / cosPitch * speed;
            }

            entity.motionX = entity.motionX + (look.xCoord / cosPitch * vel - entity.motionX) * 0.1 * speed;
            entity.motionZ = entity.motionZ + (look.zCoord / cosPitch * vel - entity.motionZ) * 0.1 * speed;
         }

         entity.motionX *= 0.99;
         entity.motionY *= 0.98;
         entity.motionZ *= 0.99;
         entity.moveEntity(entity.motionX, entity.motionY, entity.motionZ);
         if (iter != null) {
            SHHelper.doFlightCollision(entity, iter.hero, e, Vars.GLIDING, vel);
         }

         entity.prevLimbSwingAmount = entity.limbSwingAmount;
         double dx = entity.posX - entity.prevPosX;
         double dz = entity.posZ - entity.prevPosZ;
         float f = Mth.sqrt_double(dx * dx + dz * dz) * 4.0F;
         if (f > 1.0F) {
            f = 1.0F;
         }

         entity.limbSwingAmount = entity.limbSwingAmount + (f - entity.limbSwingAmount) * 0.4F;
         entity.limbSwing = entity.limbSwing + entity.limbSwingAmount;
         return true;
      } else {
         return false;
      }
   }
}
