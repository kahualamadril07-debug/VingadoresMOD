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
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class ModifierTentacles extends Modifier {
   private boolean prevJumping;
   private int liftToggleTimer;

   public ModifierTentacles() {
   }

   @Override
   public IntConsumer onScrollWheel(EntityPlayer player, Hero hero, ModifierEntry entry) {
      return Vars.GRAB_ID.get(player) != -1 ? i -> this.onScrollWheel(player, hero, entry, i) : null;
   }

   public void onScrollWheel(EntityPlayer player, Hero hero, ModifierEntry entry, int scroll) {
      float f = entry.get(PowerProperty.RANGE);
      Vars.GRAB_DISTANCE.set(player, MathHelper.func_76131_a(Vars.GRAB_DISTANCE.get(player) + scroll / f * 2.0F, 0.0F, 1.0F)).sync();
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         Climbing c = entry.get(PowerProperty.CLIMBING);
         List<Integer> list = Vars.TENTACLES.get(entity);
         float climbRange = c.getRange();
         boolean lift = Vars.TENTACLE_LIFT.get(entity);
         boolean climbing = climbRange > 0.0F
            && Vars.TENTACLE_EXTEND_TIMER.get(entity) >= 1.0F
            && count(entity, list, EntityTentacle::isAnchored) >= c.minAnchors;
         if (entity instanceof EntityPlayer) {
            climbing = !((EntityPlayer)entity).field_71075_bZ.field_75100_b && climbing;
         }

         if (lift && climbing) {
            if (entity.func_70090_H()) {
               entity.field_70181_x += 0.02;
            } else {
               entity.field_70181_x += 0.078;
            }

            entity.field_70181_x = entity.field_70181_x - WorldHelper.getExtraGravity(entity);
            double d = 0.9;
            entity.field_70159_w *= d;
            entity.field_70181_x *= d;
            entity.field_70179_y *= d;
            entity.field_70143_R = 0.0F;
         }

         if (entity.field_70170_p.field_72995_K) {
            EffectRenderHandler.addPersistent(entity, EffectTentacles.INSTANCE);
            if (climbRange > 0.0F && FiskHeroes.proxy.isClientPlayer(entity) && entity instanceof EntityPlayer) {
               EntityPlayer player = (EntityPlayer)entity;
               float f = c.getSpeed();
               if (player.func_70090_H()) {
                  f *= 0.7F;
               }

               if (this.liftToggleTimer > 0) {
                  this.liftToggleTimer--;
               }

               if (list != null && !list.isEmpty() && FiskHeroes.proxy.getMovementInput().jump() && !this.prevJumping) {
                  if (this.liftToggleTimer > 0) {
                     Vars.TENTACLE_LIFT.set(player, !lift).sync();
                     if (!lift && player.field_71075_bZ.field_75100_b) {
                        player.field_71075_bZ.field_75100_b = false;
                        player.func_71016_p();
                     }
                  }

                  if (this.liftToggleTimer == 0) {
                     this.liftToggleTimer = 7;
                  }
               }

               this.prevJumping = FiskHeroes.proxy.getMovementInput().jump();
               if (lift && climbing) {
                  if (this.prevJumping) {
                     player.field_70181_x += f;
                  }

                  if (FiskHeroes.proxy.getMovementInput().sneak()) {
                     player.field_70181_x -= f;
                  }

                  if (player.func_70051_ag()) {
                     f *= 1.2F;
                  }

                  player.func_70060_a(player.field_70702_br, player.field_70701_bs, f);
               }
            }
         }

         Entity grabbed = entity.field_70170_p.func_73045_a(Vars.GRAB_ID.get(entity));
         if (grabbed != null && grabbed.func_70089_S()) {
            float scale = Vars.SCALE.get(entity);
            float range = entry.get(PowerProperty.RANGE);
            double d = (grabbed instanceof EntityItem ? 1.0F : FiskMath.lerp(2.0F, range, Vars.GRAB_DISTANCE.get(entity))) * scale;
            Vec3 v = Vectors.getOffsetCoords(entity, 0.0, 0.0, d).func_72444_a(Vectors.centerOf(grabbed));
            grabbed.field_70159_w = grabbed.field_70159_w * 0.2 - v.field_72450_a * 0.2;
            grabbed.field_70181_x = grabbed.field_70181_x * 0.2 - v.field_72448_b * 0.2;
            grabbed.field_70179_y = grabbed.field_70179_y * 0.2 - v.field_72449_c * 0.2;
            grabbed.field_70143_R = 0.0F;
         } else if (Vars.GRAB_ID.get(entity) > -1) {
            forEach(entity, list, t -> t.hook(null));
         }

         SHHelper.incr(Vars.TENTACLE_EXTEND_TIMER, entity, 10.0F, !Vars.TENTACLES_RETRACTING.get(entity));
      }
   }

   @Override
   public void onRemoved(EntityLivingBase entity, Hero hero, ModifierEntry entry) {
      Vars.TENTACLES.set(entity, null).sync();
   }

   public static <T> T stream(Entity entity, List<Integer> list, Function<Stream<Entity>, T> func, T defVal) {
      return list != null && !list.isEmpty() ? func.apply(list.stream().map(entity.field_70170_p::func_73045_a)) : defVal;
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
            Entity e = entity.field_70170_p.func_73045_a(id);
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
