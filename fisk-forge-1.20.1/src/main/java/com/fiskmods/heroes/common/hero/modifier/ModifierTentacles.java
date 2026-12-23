package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.render.effect.EffectRenderHandler;
import com.fiskmods.heroes.client.render.effect.EffectTentacles;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.EntityTentacle;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.prop.Climbing;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.util.WorldHelper;
import net.minecraftforge.event.TickEvent.Phase;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.item.EntityItem;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class ModifierTentacles extends Modifier {
   private boolean prevJumping;
   private int liftToggleTimer;

   public ModifierTentacles() {
   }

   @Override
   public IntConsumer onScrollWheel(Player player, Hero hero, ModifierEntry entry) {
      return Vars.GRAB_ID.get(player) != -1 ? i -> this.onScrollWheel(player, hero, entry, i) : null;
   }

   public void onScrollWheel(Player player, Hero hero, ModifierEntry entry, int scroll) {
      float f = entry.get(PowerProperty.RANGE);
      Vars.GRAB_DISTANCE.set(player, Mth.clamp_float(Vars.GRAB_DISTANCE.get(player) + scroll / f * 2.0F, 0.0F, 1.0F)).sync();
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         Climbing c = entry.get(PowerProperty.CLIMBING);
         List<Integer> list = Vars.TENTACLES.get(entity);
         float climbRange = c.getRange();
         boolean lift = Vars.TENTACLE_LIFT.get(entity);
         boolean climbing = climbRange > 0.0F
            && Vars.TENTACLE_EXTEND_TIMER.get(entity) >= 1.0F
            && count(entity, list, EntityTentacle::isAnchored) >= c.minAnchors;
         if (entity instanceof Player) {
            climbing = !((Player)entity).capabilities.isFlying && climbing;
         }

         if (lift && climbing) {
            if (entity.isInWater()) {
               entity.motionY += 0.02;
            } else {
               entity.motionY += 0.078;
            }

            entity.motionY = entity.motionY - WorldHelper.getExtraGravity(entity);
            double d = 0.9;
            entity.motionX *= d;
            entity.motionY *= d;
            entity.motionZ *= d;
            entity.fallDistance = 0.0F;
         }

         if (entity.worldObj.isRemote) {
            EffectRenderHandler.addPersistent(entity, EffectTentacles.INSTANCE);
            if (climbRange > 0.0F && FiskHeroes.proxy.isClientPlayer(entity) && entity instanceof Player) {
               Player player = (Player)entity;
               float f = c.getSpeed();
               if (player.isInWater()) {
                  f *= 0.7F;
               }

               if (this.liftToggleTimer > 0) {
                  this.liftToggleTimer--;
               }

               if (list != null && !list.isEmpty() && FiskHeroes.proxy.getMovementInput().jump() && !this.prevJumping) {
                  if (this.liftToggleTimer > 0) {
                     Vars.TENTACLE_LIFT.set(player, !lift).sync();
                     if (!lift && player.capabilities.isFlying) {
                        player.capabilities.isFlying = false;
                        player.sendPlayerAbilities();
                     }
                  }

                  if (this.liftToggleTimer == 0) {
                     this.liftToggleTimer = 7;
                  }
               }

               this.prevJumping = FiskHeroes.proxy.getMovementInput().jump();
               if (lift && climbing) {
                  if (this.prevJumping) {
                     player.motionY += f;
                  }

                  if (FiskHeroes.proxy.getMovementInput().sneak()) {
                     player.motionY -= f;
                  }

                  if (player.isSprinting()) {
                     f *= 1.2F;
                  }

                  player.moveFlying(player.moveStrafing, player.moveForward, f);
               }
            }
         }

         Entity grabbed = entity.worldObj.getEntityByID(Vars.GRAB_ID.get(entity));
         if (grabbed != null && grabbed.isEntityAlive()) {
            float scale = Vars.SCALE.get(entity);
            float range = entry.get(PowerProperty.RANGE);
            double d = (grabbed instanceof ItemEntity ? 1.0F : FiskMath.lerp(2.0F, range, Vars.GRAB_DISTANCE.get(entity))) * scale;
            Vec3 v = Vectors.getOffsetCoords(entity, 0.0, 0.0, d).subtract(Vectors.centerOf(grabbed));
            grabbed.motionX = grabbed.motionX * 0.2 - v.xCoord * 0.2;
            grabbed.motionY = grabbed.motionY * 0.2 - v.yCoord * 0.2;
            grabbed.motionZ = grabbed.motionZ * 0.2 - v.zCoord * 0.2;
            grabbed.fallDistance = 0.0F;
         } else if (Vars.GRAB_ID.get(entity) > -1) {
            forEach(entity, list, t -> t.hook(null));
         }

         SHHelper.incr(Vars.TENTACLE_EXTEND_TIMER, entity, 10.0F, !Vars.TENTACLES_RETRACTING.get(entity));
      }
   }

   @Override
   public void onRemoved(LivingEntity entity, Hero hero, ModifierEntry entry) {
      Vars.TENTACLES.set(entity, null).sync();
   }

   public static <T> T stream(Entity entity, List<Integer> list, Function<Stream<Entity>, T> func, T defVal) {
      return list != null && !list.isEmpty() ? func.apply(list.stream().map(entity.worldObj::getEntityByID)) : defVal;
   }

   public static int count(Entity entity, List<Integer> list, Predicate<EntityTentacle> p) {
      return stream(entity, list, s -> s.mapToInt(t -> t instanceof EntityTentacle && p.test(t) ? 1 : 0).sum(), 0);
   }

   public static boolean anyMatch(Entity entity, List<Integer> list, Predicate<EntityTentacle> p) {
      return stream(entity, list, s -> s.anyMatch(t -> t instanceof EntityTentacle && p.test((EntityTentacle)t)), false);
   }

   public static List<EntityTentacle> getTentacles(Entity entity, List<Integer> list, Predicate<EntityTentacle> p) {
      return stream(
         entity, list, s -> s.filter(t -> t instanceof EntityTentacle && p.test((EntityTentacle)t)).collect(Collectors.toList()), Collections.EMPTY_LIST
      );
   }

   public static void forEach(Entity entity, List<Integer> list, Predicate<EntityTentacle> p, Consumer<EntityTentacle> c) {
      if (list != null) {
         for (Integer id : list) {
            Entity e = entity.worldObj.getEntityByID(id);
            if (e instanceof EntityTentacle && p.test((EntityTentacle)e)) {
               c.accept((EntityTentacle)e);
            }
         }
      }
   }

   public static void forEach(Entity entity, List<Integer> list, Consumer<EntityTentacle> c) {
      forEach(entity, list, t -> true, c);
   }
}
