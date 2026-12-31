package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.ModelHelper;
import com.fiskmods.heroes.client.particle.EntitySHChainFX;
import com.fiskmods.heroes.client.particle.EntitySHTelekinesisFX;
import com.fiskmods.heroes.client.particle.SHParticlesClient;
import com.fiskmods.heroes.client.pack.json.cloud.JsonCloud;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.property.PropAccess;
import com.fiskmods.heroes.client.render.hero.property.RenderPropParticles;
import com.fiskmods.heroes.client.render.hero.property.RenderPropTelekinesis;
import com.fiskmods.heroes.client.render.hero.property.RenderPropTelekinesisChain;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.prop.Grabbables;
import com.fiskmods.heroes.common.hero.power.prop.Telekinesis;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.SHReflection;
import com.fiskmods.heroes.util.Vectors;
import java.util.List;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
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

/** Port fiel de ModifierTelekinesis (1.7.10): telecinese (Magneto) integral — segurar/tiltar o
 * agarrado (casos especiais throwables/creepers/chickens/melons/inanimates), mira por raytrace
 * blocks + AABBs com regra de montaria (GRAB_DISTANCE/GRABBED_BY como no original), tecla
 * TELEKINESIS via hero.isKeyPressed e doParticles (aura + corrente via props de render). */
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
                        grabbed.hurt(ModDamageSources.SUFFOCATE, 1.0F);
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
                     grabbed.hurt(ModDamageSources.SUFFOCATE, 1.0F);
                  }
               }

               grabbed.fallDistance = 0.0F;
               if (entity.level().isClientSide()) {
                  this.doParticles(entity, grabbed);
               }
            } else if (!entity.level().isClientSide()) {
               float border = 0.2F;
               int id = -1;
               Vec3 look = entity.getViewVector(1.0F);
               Vec3 src = Vectors.getPosition(entity, 1.0F).add(0.0, Vectors.getOffset(entity), 0.0);
               Vec3 dest = Vectors.add(src, Vectors.multiply(look, range));
               Grabbables canGrab = entry.get(PowerProperty.CAN_GRAB);
               HitResult rt = entity.level().clip(new net.minecraft.world.level.ClipContext(src, dest,
                  net.minecraft.world.level.ClipContext.Block.OUTLINE, net.minecraft.world.level.ClipContext.Fluid.NONE, entity));
               Entity pointedEntity = null;
               Vec3 hitVec = null;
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
                           hitVec = mopOpt.isPresent() ? mopOpt.get() : src;
                           newLength = 0.0;
                        }
                     } else if (mopOpt.isPresent()) {
                        double distance = src.distanceTo(mopOpt.get());
                        if (distance < newLength || newLength == 0.0) {
                           if (target != entity.getVehicle() || target.canRiderInteract()) {
                              pointedEntity = target;
                              hitVec = mopOpt.get();
                              newLength = distance;
                           } else if (newLength == 0.0) {
                              pointedEntity = target;
                              hitVec = mopOpt.get();
                           }
                        }
                     }
                  }
               }

               if (pointedEntity != null && (newLength < length || rt == null)) {
                  rt = new net.minecraft.world.phys.EntityHitResult(pointedEntity, hitVec);
               }

               if (rt instanceof net.minecraft.world.phys.EntityHitResult entityRt) {
                  Entity hitEntity = entityRt.getEntity();
                  id = hitEntity.getId();
                  Vars.GRAB_DISTANCE.set(entity, Math.max(entity.distanceTo(hitEntity) - 2.0F, 0.0F) / range).sync();
                  Vars.GRABBED_BY.set(hitEntity, entity.getId());
               }

               Vars.GRAB_ID.set(entity, id).sync();
            }
         }

         if (entity.level().isClientSide() && FiskHeroes.proxy.isClientPlayer(entity)) {
            Vars.TELEKINESIS.set(entity, hero.isKeyPressed(entity, KEY_TELEKINESIS)).sync();
         }
      }
   }
   // fiel: doParticles original (partículas de aura + corrente da telecinese)
   // NOTA (1.21.1): sem o primeAndApply do anchor (campo refeito como AnchorHolder no port; o
   // orient captura o membro sem o priming — ajuste fino no lote de props); os FX tomam
   // ClientLevel (o metodo so roda no cliente, como o @SideOnly original); o yaw do orient e
   // entity.yBodyRot (renderYawOffset 1.7) e o retorno do setup ajusta pos (molde interno do
   // RenderPropParticles do port).
   @net.neoforged.api.distmarker.OnlyIn(net.neoforged.api.distmarker.Dist.CLIENT)
   private void doParticles(LivingEntity entity, Entity grabbed) {
      HeroIteration iter = HeroTracker.iter(entity);
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, entity);
         List<RenderPropTelekinesis> aura = renderer.getProps(RenderPropTelekinesis.class, entity);
         List<RenderPropTelekinesisChain> chain = renderer.getProps(RenderPropTelekinesisChain.class, entity);
         if (!aura.isEmpty()) {
            int i = Mth.floor(1.0 + Math.sqrt(grabbed.getBbWidth() * grabbed.getBbHeight()) * 10.0);
            int index = 0;

            for (RenderPropTelekinesis prop : aura) {
               JsonCloud cloud = PropAccess.getCloud(prop);
               if (cloud != null) {
                  index++;
                  java.util.Random rand = new java.util.Random(253151369061L + grabbed.tickCount / 6 * index * 7694536L);

                  for (int j = 0; j < i; j++) {
                     Vec3 vec3 = new Vec3(rand.nextDouble() * 2.0 - 1.0, rand.nextDouble() * 2.0 - 1.0, rand.nextDouble() * 2.0 - 1.0).normalize();
                     Vec3 vec31 = new Vec3(rand.nextDouble() * 2.0 - 1.0, rand.nextDouble() * 2.0 - 1.0, rand.nextDouble() * 2.0 - 1.0).normalize();
                     SHParticlesClient.spawnParticleClient(new EntitySHTelekinesisFX((ClientLevel)grabbed.level(), grabbed, cloud.color, vec3, vec31));
                  }
               }
            }
         }

         if (!chain.isEmpty()) {
            Vec3 pos = entity.getPosition(1.0F).add(0.0, Vectors.getOffset(entity), 0.0);
            Vec3 dest = Vectors.centerOf(grabbed);
            float length = (float)pos.distanceTo(dest);
            boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(entity);
            boolean isFirstPerson = isClientPlayer && Minecraft.getInstance().options.getCameraType().isFirstPerson();
            ModelBipedMultiLayer biped = null;
            Matrix m = null;
            if (!isClientPlayer) {
               pos = new Vec3(pos.x, pos.y - 1.62F, pos.z);
            }

            float scale = Vars.SCALE.get(entity);
            if (!isFirstPerson) {
               biped = ModelHelper.getModel(entity);
               pos = RenderPropParticles.setup(entity, m = new Matrix(), pos, scale);
            }

            for (RenderPropTelekinesisChain prop : chain) {
               JsonCloud cloud = PropAccess.getCloud(prop);
               if (cloud != null) {
                  float[] offset = PropAccess.getOffset(prop, isFirstPerson);
                  Vec3 offsets = Vectors.multiply(new Vec3(-offset[0], offset[1], offset[2]), scale / 16.0F);
                  Vec3 v;
                  if (isFirstPerson) {
                     Player player = (Player)entity;
                     float pitch = entity.getXRot();
                     float yaw = entity.getYRot();
                     pitch -= (pitch - player.xRotO) * 0.1F;
                     yaw -= (yaw - player.yRotO) * 0.1F;
                     v = Vectors.multiply(offsets, -1.0);
                     v = v.xRot(-((float)Math.toRadians(pitch)));
                     v = v.yRot(-((float)Math.toRadians(yaw)));
                  } else {
                     v = RenderPropParticles.orient(entity, biped, prop.anchor, offsets, m, false, entity.yBodyRot, scale, isClientPlayer);
                  }

                  v = Vectors.add(pos, v);

                  for (float f = 0.0F; f <= length; f += 0.15F) {
                     SHParticlesClient.spawnParticleClient(new EntitySHChainFX((ClientLevel)grabbed.level(), entity, grabbed, v, f / length, cloud.color));
                  }
               }
            }
         }
      }
   }

}
