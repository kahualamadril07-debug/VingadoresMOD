package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.client.model.ModelHelper;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.json.cloud.JsonCloud;
import com.fiskmods.heroes.client.particle.EntitySHChainFX;
import com.fiskmods.heroes.client.particle.EntitySHTelekinesisFX;
import com.fiskmods.heroes.client.particle.SHParticlesClient;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.property.PropAccess;
import com.fiskmods.heroes.client.render.hero.property.RenderPropParticles;
import com.fiskmods.heroes.client.render.hero.property.RenderPropTelekinesis;
import com.fiskmods.heroes.client.render.hero.property.RenderPropTelekinesisChain;
import com.fiskmods.heroes.common.Matrix;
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
import com.fiskmods.heroes.util.Vectors;
import net.minecraftforge.event.TickEvent.Phase;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.List;
import java.util.Random;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.EntityPlayerSP;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.item.EntityItem;
import net.minecraft.world.level.entity.monster.EntityCreeper;
import net.minecraft.world.level.entity.animal.EntityChicken;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.entity.projectile.EntityThrowable;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;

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
      Vars.GRAB_DISTANCE.set(player, Mth.clamp_float(Vars.GRAB_DISTANCE.get(player) + scroll / f * 2.0F, 0.0F, 1.0F)).sync();
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         if (Vars.TELEKINESIS.get(entity)) {
            Entity grabbed = entity.worldObj.getEntityByID(Vars.GRAB_ID.get(entity));
            float scale = Vars.SCALE.get(entity);
            float range = entry.get(PowerProperty.RANGE) * scale;
            if (grabbed != null) {
               double d = FiskMath.lerp(2.0F * scale, range, Vars.GRAB_DISTANCE.get(entity) * scale);
               Vec3 v = Vectors.getOffsetCoords(entity, 0.0, 0.0, d).subtract(Vectors.centerOf(grabbed));
               grabbed.motionX = grabbed.motionX * 0.2 - v.xCoord * 0.2;
               grabbed.motionY = grabbed.motionY * 0.2 - v.yCoord * 0.2;
               grabbed.motionZ = grabbed.motionZ * 0.2 - v.zCoord * 0.2;
               if (entity.isSneaking()) {
                  Telekinesis perms = entry.get(PowerProperty.TELEKINESIS);
                  if (perms.throwables && grabbed instanceof ThrowableProjectile) {
                     SHReflection.onImpact((ThrowableProjectile)grabbed, new MovingObjectPosition(grabbed, Vectors.centerOf(grabbed)));
                  } else if (perms.creepers && grabbed instanceof Creeper) {
                     grabbed.motionX = grabbed.motionX + (Math.random() - 0.5) * 0.7;
                     grabbed.motionY = grabbed.motionY + (Math.random() - 0.5) * 0.7;
                     grabbed.motionZ = grabbed.motionZ + (Math.random() - 0.5) * 0.7;
                     if (Math.random() < 0.1) {
                        SHReflection.creeperExplode((Creeper)grabbed);
                     }
                  } else if (perms.chickens && grabbed instanceof EntityChicken) {
                     grabbed.motionX = grabbed.motionX + (Math.random() - 0.5) * 0.2;
                     grabbed.motionY = grabbed.motionY + (Math.random() - 0.5) * 0.2;
                     grabbed.motionZ = grabbed.motionZ + (Math.random() - 0.5) * 0.2;
                     if ((((EntityChicken)grabbed).timeUntilNextEgg -= 400) <= 0) {
                        grabbed.attackEntityFrom(ModDamageSources.SUFFOCATE, 1.0F);
                     }
                  } else if (perms.melons && grabbed instanceof ItemEntity) {
                     ItemStack stack = ((ItemEntity)grabbed).getEntityItem();
                     if (stack != null && stack.getItem() == Item.getItemFromBlock(Blocks.melon_block) && !entity.worldObj.isRemote) {
                        for (int i = 0; i < stack.stackSize; i++) {
                           ItemStack stack1 = new ItemStack(Items.melon, 9);
                           float f = RAND.nextFloat() * 1.6F - 0.8F;
                           float f1 = RAND.nextFloat() * 1.6F - 0.8F;
                           float f2 = RAND.nextFloat() * 0.8F + 0.1F;

                           while (stack1.stackSize > 0) {
                              int j1 = RAND.nextInt(21) + 10;
                              if (j1 > stack1.stackSize) {
                                 j1 = stack1.stackSize;
                              }

                              stack1.stackSize -= j1;
                              ItemEntity entityitem = new ItemEntity(
                                 entity.worldObj,
                                 (float)grabbed.posX + f,
                                 (float)grabbed.posY + f1,
                                 (float)grabbed.posZ + f2,
                                 new ItemStack(stack1.getItem(), j1, stack1.getMetadata())
                              );
                              float f3 = 0.05F;
                              entityitem.motionX = (float)RAND.nextGaussian() * f3;
                              entityitem.motionY = (float)RAND.nextGaussian() * f3 + 0.2F;
                              entityitem.motionZ = (float)RAND.nextGaussian() * f3;
                              if (stack1.hasTagCompound()) {
                                 entityitem.getEntityItem().setTagCompound((CompoundTag)stack1.getTagCompound().copy());
                              }

                              entity.worldObj.spawnEntityInWorld(entityitem);
                           }
                        }

                        grabbed.setDead();
                     }
                  } else if (perms.inanimates && !(grabbed instanceof LivingEntity) && !(grabbed instanceof ItemEntity)) {
                     grabbed.attackEntityFrom(ModDamageSources.SUFFOCATE, 1.0F);
                  }
               }

               grabbed.fallDistance = 0.0F;
               if (entity.worldObj.isRemote) {
                  this.doParticles(entity, grabbed);
               }
            } else if (!entity.worldObj.isRemote) {
               float border = 0.2F;
               int id = -1;
               Vec3 look = entity.getLook(1.0F);
               Vec3 src = Vectors.getPosition(entity, 1.0F).addVector(0.0, Vectors.getOffset(entity), 0.0);
               Vec3 dest = Vectors.add(src, Vectors.multiply(look, range));
               Grabbables canGrab = entry.get(PowerProperty.CAN_GRAB);
               MovingObjectPosition rt = entity.worldObj.rayTraceBlocks(Vectors.copy(src), Vectors.copy(dest), false, true, true);
               Entity pointedEntity = null;
               Vec3 hitVec = null;
               double length = rt != null ? rt.hitVec.distanceTo(src) : range;
               double newLength = length;

               for (Entity target : entity.worldObj
                  .getEntitiesWithinAABBExcludingEntity(
                     entity,
                     entity.boundingBox
                        .addCoord(look.xCoord * range, look.yCoord * range, look.zCoord * range)
                        .expand(1.0, 1.0, 1.0)
                  )) {
                  if (canGrab.canGrab(target)) {
                     AABB aabb = target.boundingBox.expand(border, border, border);
                     MovingObjectPosition mop = aabb.calculateIntercept(src, dest);
                     if (aabb.isVecInside(src)) {
                        if (newLength >= 0.0) {
                           pointedEntity = target;
                           hitVec = mop == null ? src : mop.hitVec;
                           newLength = 0.0;
                        }
                     } else if (mop != null) {
                        double distance = src.distanceTo(mop.hitVec);
                        if (distance < newLength || newLength == 0.0) {
                           if (target != entity.ridingEntity || target.canRiderInteract()) {
                              pointedEntity = target;
                              hitVec = mop.hitVec;
                              newLength = distance;
                           } else if (newLength == 0.0) {
                              pointedEntity = target;
                              hitVec = mop.hitVec;
                           }
                        }
                     }
                  }
               }

               if (pointedEntity != null && (newLength < length || rt == null)) {
                  rt = new MovingObjectPosition(pointedEntity, hitVec);
               }

               if (rt != null && rt.entityHit != null) {
                  id = rt.entityHit.getEntityId();
                  Vars.GRAB_DISTANCE.set(entity, Math.max(entity.getDistanceToEntity(rt.entityHit) - 2.0F, 0.0F) / range).sync();
                  Vars.GRABBED_BY.set(rt.entityHit, entity.getEntityId());
               }

               Vars.GRAB_ID.set(entity, id).sync();
            }
         }

         if (entity.worldObj.isRemote && FiskHeroes.proxy.isClientPlayer(entity)) {
            Vars.TELEKINESIS.set(entity, hero.isKeyPressed(entity, "TELEKINESIS")).sync();
         }
      }
   }

   @SideOnly(Side.CLIENT)
   private void doParticles(LivingEntity entity, Entity grabbed) {
      HeroIteration iter = HeroTracker.iter(entity);
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, entity);
         List<RenderPropTelekinesis> aura = renderer.getProps(RenderPropTelekinesis.class, entity);
         List<RenderPropTelekinesisChain> chain = renderer.getProps(RenderPropTelekinesisChain.class, entity);
         if (!aura.isEmpty()) {
            int i = Mth.floor_double(1.0 + Math.sqrt(grabbed.width * grabbed.height) * 10.0);
            int index = 0;

            for (RenderPropTelekinesis prop : aura) {
               JsonCloud cloud = PropAccess.getCloud(prop);
               if (cloud != null) {
                  index++;
                  Random rand = new Random(253151369061L + grabbed.ticksExisted / 6 * index * 7694536L);

                  for (int j = 0; j < i; j++) {
                     Vec3 vec3 = Vec3.createVectorHelper(rand.nextDouble() * 2.0 - 1.0, rand.nextDouble() * 2.0 - 1.0, rand.nextDouble() * 2.0 - 1.0).normalize();
                     Vec3 vec31 = Vec3.createVectorHelper(rand.nextDouble() * 2.0 - 1.0, rand.nextDouble() * 2.0 - 1.0, rand.nextDouble() * 2.0 - 1.0).normalize();
                     SHParticlesClient.spawnParticleClient(new EntitySHTelekinesisFX(grabbed.worldObj, grabbed, cloud.color, vec3, vec31));
                  }
               }
            }
         }

         if (!chain.isEmpty()) {
            Vec3 pos = entity.getPosition(1.0F).addVector(0.0, Vectors.getOffset(entity), 0.0);
            Vec3 dest = Vectors.centerOf(grabbed);
            float length = (float)pos.distanceTo(dest);
            boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(entity);
            boolean isFirstPerson = isClientPlayer && Minecraft.getMinecraft().gameSettings.thirdPersonView == 0;
            ModelBiped biped = null;
            Matrix m = null;
            if (!isClientPlayer) {
               pos.yCoord -= 1.62F;
            }

            float scale = Vars.SCALE.get(entity);
            if (!isFirstPerson) {
               biped = ModelHelper.getModel(entity);
               RenderPropParticles.setup(entity, m = new Matrix(), pos, scale);
            }

            for (RenderPropTelekinesisChain prop : chain) {
               JsonCloud cloud = PropAccess.getCloud(prop);
               if (cloud != null) {
                  float[] offset = PropAccess.getOffset(prop, isFirstPerson);
                  Vec3 offsets = Vectors.multiply(Vec3.createVectorHelper(-offset[0], offset[1], offset[2]), scale / 16.0F);
                  Vec3 v = null;
                  if (isFirstPerson) {
                     EntityPlayerSP player = (EntityPlayerSP)entity;
                     float pitch = entity.rotationPitch;
                     float yaw = entity.rotationYaw;
                     pitch -= (pitch - player.renderArmPitch) * 0.1F;
                     yaw -= (yaw - player.renderArmYaw) * 0.1F;
                     v = Vectors.multiply(offsets, -1.0);
                     v.rotateAroundX(-((float)Math.toRadians(pitch)));
                     v.rotateAroundY(-((float)Math.toRadians(yaw)));
                  } else {
                     HolderAccess.primeAndApply(prop.anchor, entity);
                     v = RenderPropParticles.orient(entity, biped, prop.anchor, offsets, m, false, entity.renderYawOffset, scale, isClientPlayer);
                  }

                  v = Vectors.add(pos, v);

                  for (float f = 0.0F; f <= length; f += 0.15F) {
                     SHParticlesClient.spawnParticleClient(new EntitySHChainFX(grabbed.worldObj, entity, grabbed, v, f / length, cloud.color));
                  }
               }
            }
         }
      }
   }
}
