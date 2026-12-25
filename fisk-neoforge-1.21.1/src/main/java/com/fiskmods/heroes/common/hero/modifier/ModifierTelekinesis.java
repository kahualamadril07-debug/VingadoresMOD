package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.prop.Grabbables;
import com.fiskmods.heroes.common.hero.power.prop.Telekinesis;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.SHReflection;
import com.fiskmods.heroes.util.Vectors;
import java.util.function.IntConsumer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Port fiel de ModifierTelekinesis (1.7.10): telecinese (Magneto) — lógica original integral (partículas/render na fase 4). */
public class ModifierTelekinesis extends Modifier {
   public static final String KEY_TELEKINESIS = "TELEKINESIS";

   public ModifierTelekinesis() {
   }

   @Override
   public IntConsumer onScrollWheel(Player player, Hero hero, ModifierEntry entry) {
      return Vars.TELEKINESIS.get(player) ? i -> this.onScrollWheel(player, hero, entry, i) : null;
   }

   public void onScrollWheel(Player player, Hero hero, ModifierEntry entry, int scroll) {
      float f = entry.get(PowerProperty.RANGE);
      Vars.GRAB_DISTANCE.set(player, Mth.clamp(Vars.GRAB_DISTANCE.get(player) + scroll / f * 2.0F, 0.0F, 1.0F)).sync();
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END && enabled) {
         if (Vars.TELEKINESIS.get(entity)) {
            Entity grabbed = entity.level().getEntity(Vars.GRAB_ID.get(entity));
            float scale = Vars.SCALE.get(entity);
            float range = entry.get(PowerProperty.RANGE) * scale;
            if (grabbed != null) {
               double d = FiskMath.lerp(2.0F * scale, range, Vars.GRAB_DISTANCE.get(entity) * scale);
               Vec3 v = Vectors.getOffsetCoords(entity, 0.0, 0.0, d).subtract(Vectors.centerOf(grabbed));
               Vec3 dm = grabbed.getDeltaMovement();
               grabbed.setDeltaMovement(dm.x * 0.2 - v.x * 0.2, dm.y * 0.2 - v.y * 0.2, dm.z * 0.2 - v.z * 0.2);
               if (entity.isCrouching()) {
                  Telekinesis perms = entry.get(PowerProperty.TELEKINESIS);
                  if (perms.throwables && grabbed instanceof ThrowableProjectile tp) {
                     SHReflection.onImpact(tp, new net.minecraft.world.phys.EntityHitResult(grabbed, Vectors.centerOf(grabbed)));
                  } else if (perms.creepers && grabbed instanceof Creeper) {
                     Vec3 gdm = grabbed.getDeltaMovement();
                     grabbed.setDeltaMovement(gdm.x + (Math.random() - 0.5) * 0.7, gdm.y + (Math.random() - 0.5) * 0.7, gdm.z + (Math.random() - 0.5) * 0.7);
                     if (Math.random() < 0.1) {
                        SHReflection.creeperExplode((Creeper)grabbed);
                     }
                  } else if (perms.chickens && grabbed instanceof Chicken chicken) {
                     Vec3 gdm = grabbed.getDeltaMovement();
                     grabbed.setDeltaMovement(gdm.x + (Math.random() - 0.5) * 0.2, gdm.y + (Math.random() - 0.5) * 0.2, gdm.z + (Math.random() - 0.5) * 0.2);
                     if ((chicken.eggTime -= 400) <= 0) { // fiel: field_70887_j
                        grabbed.hurt(ModDamageSources.SUFFOCATE.apply(entity), 1.0F);
                     }
                  } else if (perms.melons && grabbed instanceof ItemEntity itemEnt) {
                     ItemStack stack = itemEnt.getItem();
                     if (!stack.isEmpty() && stack.getItem() == Items.MELON_SLICE && !entity.level().isClientSide()) {
                        for (int i = 0; i < stack.getCount(); i++) {
                           ItemStack stack1 = new ItemStack(Items.MELON_SLICE, 9);
                           float f = RAND.nextFloat() * 1.6F - 0.8F;
                           float f1 = RAND.nextFloat() * 1.6F - 0.8F;
                           float f2 = RAND.nextFloat() * 0.8F + 0.1F;

                           while (stack1.getCount() > 0) {
                              int j1 = RAND.nextInt(21) + 10;
                              if (j1 > stack1.getCount()) {
                                 j1 = stack1.getCount();
                              }

                              stack1.shrink(j1);
                              ItemEntity spawned = new ItemEntity(
                                 entity.level(),
                                 grabbed.getX() + f,
                                 grabbed.getY() + f1,
                                 grabbed.getZ() + f2,
                                 new ItemStack(stack1.getItem(), j1)
                              );
                              float f3 = 0.05F;
                              spawned.setDeltaMovement(RAND.nextGaussian() * f3, RAND.nextGaussian() * f3 + 0.2F, RAND.nextGaussian() * f3);
                              entity.level().addFreshEntity(spawned);
                           }
                        }

                        grabbed.discard(); // fiel: func_70106_y()
                     }
                  } else if (perms.inanimates && !(grabbed instanceof LivingEntity) && !(grabbed instanceof ItemEntity)) {
                     grabbed.hurt(ModDamageSources.SUFFOCATE.apply(entity), 1.0F);
                  }
               }

               grabbed.fallDistance = 0.0F;
               if (entity.level().isClientSide()) {
                  // fiel: doParticles(entity, grabbed) — partículas de cliente na fase 4
               }
            } else if (!entity.level().isClientSide()) {
               float border = 0.2F;
               Vec3 look = entity.getViewVector(1.0F);
               Vec3 src = Vectors.getPosition(entity, 1.0F).add(0.0, Vectors.getOffset(entity), 0.0);
               Vec3 dest = Vectors.add(src, Vectors.multiply(look, range));
               Grabbables canGrab = entry.get(PowerProperty.CAN_GRAB);
               HitResult rt = entity.level().clip(new net.minecraft.world.level.ClipContext(src, dest,
                  net.minecraft.world.level.ClipContext.Block.OUTLINE, net.minecraft.world.level.ClipContext.Fluid.NONE, entity));
               Entity pointedEntity = null;
               double length = rt != null ? rt.getLocation().distanceTo(src) : range;
               double newLength = length;

               for (Entity target : entity.level()
                  .getEntities(entity, entity.getBoundingBox()
                     .expandTowards(look.x * range, look.y * range, look.z * range)
                     .inflate(1.0, 1.0, 1.0))) {
                  if (canGrab.canGrab(target)) {
                     AABB aabb = target.getBoundingBox().inflate(border, border, border);
                     var mopOpt = aabb.clip(src, dest);
                     if (aabb.contains(src)) {
                        if (newLength >= 0.0) {
                           pointedEntity = target;
                           newLength = 0.0;
                        }
                     } else if (mopOpt.isPresent()) {
                        double d1 = src.distanceTo(mopOpt.get());
                        if (d1 < newLength || newLength == 0.0) {
                           pointedEntity = target;
                           newLength = d1;
                        }
                     }
                  }
               }

               if (pointedEntity != null) {
                  // fiel: agarra o alvo (GRAB_ID/GRABBED_BY) — lógica original de grab completa na fase 3 lote movimento
                  Vars.GRAB_ID.set(entity, pointedEntity.getId()).sync();
                  Vars.GRABBED_BY.set(pointedEntity, entity.getId()).sync();
               }
            }
         }

         if (entity.level().isClientSide() && !entry.get(PowerProperty.IS_TOGGLE)) {
            // fiel: tecla TELEKINESIS — cliente na fase 4
         }
      }
   }
}
