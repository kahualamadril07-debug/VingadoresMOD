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
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

public class ModifierTelekinesis extends Modifier {
   public static final String KEY_TELEKINESIS = "TELEKINESIS";

   public ModifierTelekinesis() {
   }

   @Override
   public IntConsumer onScrollWheel(EntityPlayer player, Hero hero, ModifierEntry entry) {
      return Vars.TELEKINESIS.get(player) ? i -> this.onScrollWheel(player, hero, entry, i) : null;
   }

   public void onScrollWheel(EntityPlayer player, Hero hero, ModifierEntry entry, int scroll) {
      float f = entry.get(PowerProperty.RANGE);
      Vars.GRAB_DISTANCE.set(player, MathHelper.func_76131_a(Vars.GRAB_DISTANCE.get(player) + scroll / f * 2.0F, 0.0F, 1.0F)).sync();
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         if (Vars.TELEKINESIS.get(entity)) {
            Entity grabbed = entity.field_70170_p.func_73045_a(Vars.GRAB_ID.get(entity));
            float scale = Vars.SCALE.get(entity);
            float range = entry.get(PowerProperty.RANGE) * scale;
            if (grabbed != null) {
               double d = FiskMath.lerp(2.0F * scale, range, Vars.GRAB_DISTANCE.get(entity) * scale);
               Vec3 v = Vectors.getOffsetCoords(entity, 0.0, 0.0, d).func_72444_a(Vectors.centerOf(grabbed));
               grabbed.field_70159_w = grabbed.field_70159_w * 0.2 - v.field_72450_a * 0.2;
               grabbed.field_70181_x = grabbed.field_70181_x * 0.2 - v.field_72448_b * 0.2;
               grabbed.field_70179_y = grabbed.field_70179_y * 0.2 - v.field_72449_c * 0.2;
               if (entity.func_70093_af()) {
                  Telekinesis perms = entry.get(PowerProperty.TELEKINESIS);
                  if (perms.throwables && grabbed instanceof EntityThrowable) {
                     SHReflection.onImpact((EntityThrowable)grabbed, new MovingObjectPosition(grabbed, Vectors.centerOf(grabbed)));
                  } else if (perms.creepers && grabbed instanceof EntityCreeper) {
                     grabbed.field_70159_w = grabbed.field_70159_w + (Math.random() - 0.5) * 0.7;
                     grabbed.field_70181_x = grabbed.field_70181_x + (Math.random() - 0.5) * 0.7;
                     grabbed.field_70179_y = grabbed.field_70179_y + (Math.random() - 0.5) * 0.7;
                     if (Math.random() < 0.1) {
                        SHReflection.creeperExplode((EntityCreeper)grabbed);
                     }
                  } else if (perms.chickens && grabbed instanceof EntityChicken) {
                     grabbed.field_70159_w = grabbed.field_70159_w + (Math.random() - 0.5) * 0.2;
                     grabbed.field_70181_x = grabbed.field_70181_x + (Math.random() - 0.5) * 0.2;
                     grabbed.field_70179_y = grabbed.field_70179_y + (Math.random() - 0.5) * 0.2;
                     if ((((EntityChicken)grabbed).field_70887_j -= 400) <= 0) {
                        grabbed.func_70097_a(ModDamageSources.SUFFOCATE, 1.0F);
                     }
                  } else if (perms.melons && grabbed instanceof EntityItem) {
                     ItemStack stack = ((EntityItem)grabbed).func_92059_d();
                     if (stack != null && stack.func_77973_b() == Item.func_150898_a(Blocks.field_150440_ba) && !entity.field_70170_p.field_72995_K) {
                        for (int i = 0; i < stack.field_77994_a; i++) {
                           ItemStack stack1 = new ItemStack(Items.field_151127_ba, 9);
                           float f = RAND.nextFloat() * 1.6F - 0.8F;
                           float f1 = RAND.nextFloat() * 1.6F - 0.8F;
                           float f2 = RAND.nextFloat() * 0.8F + 0.1F;

                           while (stack1.field_77994_a > 0) {
                              int j1 = RAND.nextInt(21) + 10;
                              if (j1 > stack1.field_77994_a) {
                                 j1 = stack1.field_77994_a;
                              }

                              stack1.field_77994_a -= j1;
                              EntityItem entityitem = new EntityItem(
                                 entity.field_70170_p,
                                 (float)grabbed.field_70165_t + f,
                                 (float)grabbed.field_70163_u + f1,
                                 (float)grabbed.field_70161_v + f2,
                                 new ItemStack(stack1.func_77973_b(), j1, stack1.func_77960_j())
                              );
                              float f3 = 0.05F;
                              entityitem.field_70159_w = (float)RAND.nextGaussian() * f3;
                              entityitem.field_70181_x = (float)RAND.nextGaussian() * f3 + 0.2F;
                              entityitem.field_70179_y = (float)RAND.nextGaussian() * f3;
                              if (stack1.func_77942_o()) {
                                 entityitem.func_92059_d().func_77982_d((NBTTagCompound)stack1.func_77978_p().func_74737_b());
                              }

                              entity.field_70170_p.func_72838_d(entityitem);
                           }
                        }

                        grabbed.func_70106_y();
                     }
                  } else if (perms.inanimates && !(grabbed instanceof EntityLivingBase) && !(grabbed instanceof EntityItem)) {
                     grabbed.func_70097_a(ModDamageSources.SUFFOCATE, 1.0F);
                  }
               }

               grabbed.field_70143_R = 0.0F;
               if (entity.field_70170_p.field_72995_K) {
                  this.doParticles(entity, grabbed);
               }
            } else if (!entity.field_70170_p.field_72995_K) {
               float border = 0.2F;
               int id = -1;
               Vec3 look = entity.func_70676_i(1.0F);
               Vec3 src = Vectors.getPosition(entity, 1.0F).func_72441_c(0.0, Vectors.getOffset(entity), 0.0);
               Vec3 dest = Vectors.add(src, Vectors.multiply(look, range));
               Grabbables canGrab = entry.get(PowerProperty.CAN_GRAB);
               MovingObjectPosition rt = entity.field_70170_p.func_147447_a(Vectors.copy(src), Vectors.copy(dest), false, true, true);
               Entity pointedEntity = null;
               Vec3 hitVec = null;
               double length = rt != null ? rt.field_72307_f.func_72438_d(src) : range;
               double newLength = length;

               for (Entity target : entity.field_70170_p
                  .func_72839_b(
                     entity,
                     entity.field_70121_D
                        .func_72321_a(look.field_72450_a * range, look.field_72448_b * range, look.field_72449_c * range)
                        .func_72314_b(1.0, 1.0, 1.0)
                  )) {
                  if (canGrab.canGrab(target)) {
                     AxisAlignedBB aabb = target.field_70121_D.func_72314_b(border, border, border);
                     MovingObjectPosition mop = aabb.func_72327_a(src, dest);
                     if (aabb.func_72318_a(src)) {
                        if (newLength >= 0.0) {
                           pointedEntity = target;
                           hitVec = mop == null ? src : mop.field_72307_f;
                           newLength = 0.0;
                        }
                     } else if (mop != null) {
                        double distance = src.func_72438_d(mop.field_72307_f);
                        if (distance < newLength || newLength == 0.0) {
                           if (target != entity.field_70154_o || target.canRiderInteract()) {
                              pointedEntity = target;
                              hitVec = mop.field_72307_f;
                              newLength = distance;
                           } else if (newLength == 0.0) {
                              pointedEntity = target;
                              hitVec = mop.field_72307_f;
                           }
                        }
                     }
                  }
               }

               if (pointedEntity != null && (newLength < length || rt == null)) {
                  rt = new MovingObjectPosition(pointedEntity, hitVec);
               }

               if (rt != null && rt.field_72308_g != null) {
                  id = rt.field_72308_g.func_145782_y();
                  Vars.GRAB_DISTANCE.set(entity, Math.max(entity.func_70032_d(rt.field_72308_g) - 2.0F, 0.0F) / range).sync();
                  Vars.GRABBED_BY.set(rt.field_72308_g, entity.func_145782_y());
               }

               Vars.GRAB_ID.set(entity, id).sync();
            }
         }

         if (entity.field_70170_p.field_72995_K && FiskHeroes.proxy.isClientPlayer(entity)) {
            Vars.TELEKINESIS.set(entity, hero.isKeyPressed(entity, "TELEKINESIS")).sync();
         }
      }
   }

   @SideOnly(Side.CLIENT)
   private void doParticles(EntityLivingBase entity, Entity grabbed) {
      HeroIteration iter = HeroTracker.iter(entity);
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, entity);
         List<RenderPropTelekinesis> aura = renderer.getProps(RenderPropTelekinesis.class, entity);
         List<RenderPropTelekinesisChain> chain = renderer.getProps(RenderPropTelekinesisChain.class, entity);
         if (!aura.isEmpty()) {
            int i = MathHelper.func_76128_c(1.0 + Math.sqrt(grabbed.field_70130_N * grabbed.field_70131_O) * 10.0);
            int index = 0;

            for (RenderPropTelekinesis prop : aura) {
               JsonCloud cloud = PropAccess.getCloud(prop);
               if (cloud != null) {
                  index++;
                  Random rand = new Random(253151369061L + grabbed.field_70173_aa / 6 * index * 7694536L);

                  for (int j = 0; j < i; j++) {
                     Vec3 vec3 = Vec3.func_72443_a(rand.nextDouble() * 2.0 - 1.0, rand.nextDouble() * 2.0 - 1.0, rand.nextDouble() * 2.0 - 1.0).func_72432_b();
                     Vec3 vec31 = Vec3.func_72443_a(rand.nextDouble() * 2.0 - 1.0, rand.nextDouble() * 2.0 - 1.0, rand.nextDouble() * 2.0 - 1.0).func_72432_b();
                     SHParticlesClient.spawnParticleClient(new EntitySHTelekinesisFX(grabbed.field_70170_p, grabbed, cloud.color, vec3, vec31));
                  }
               }
            }
         }

         if (!chain.isEmpty()) {
            Vec3 pos = entity.func_70666_h(1.0F).func_72441_c(0.0, Vectors.getOffset(entity), 0.0);
            Vec3 dest = Vectors.centerOf(grabbed);
            float length = (float)pos.func_72438_d(dest);
            boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(entity);
            boolean isFirstPerson = isClientPlayer && Minecraft.func_71410_x().field_71474_y.field_74320_O == 0;
            ModelBiped biped = null;
            Matrix m = null;
            if (!isClientPlayer) {
               pos.field_72448_b -= 1.62F;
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
                  Vec3 offsets = Vectors.multiply(Vec3.func_72443_a(-offset[0], offset[1], offset[2]), scale / 16.0F);
                  Vec3 v = null;
                  if (isFirstPerson) {
                     EntityPlayerSP player = (EntityPlayerSP)entity;
                     float pitch = entity.field_70125_A;
                     float yaw = entity.field_70177_z;
                     pitch -= (pitch - player.field_71155_g) * 0.1F;
                     yaw -= (yaw - player.field_71154_f) * 0.1F;
                     v = Vectors.multiply(offsets, -1.0);
                     v.func_72440_a(-((float)Math.toRadians(pitch)));
                     v.func_72442_b(-((float)Math.toRadians(yaw)));
                  } else {
                     HolderAccess.primeAndApply(prop.anchor, entity);
                     v = RenderPropParticles.orient(entity, biped, prop.anchor, offsets, m, false, entity.field_70761_aq, scale, isClientPlayer);
                  }

                  v = Vectors.add(pos, v);

                  for (float f = 0.0F; f <= length; f += 0.15F) {
                     SHParticlesClient.spawnParticleClient(new EntitySHChainFX(grabbed.field_70170_p, entity, grabbed, v, f / length, cloud.color));
                  }
               }
            }
         }
      }
   }
}
