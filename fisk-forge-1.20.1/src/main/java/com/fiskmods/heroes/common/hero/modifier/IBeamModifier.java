package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.particles.JsonParticles;
import com.fiskmods.heroes.client.pack.json.particles.ParticleEmitter;
import com.fiskmods.heroes.client.render.effect.EffectBeam;
import com.fiskmods.heroes.client.render.hero.property.AbstractRenderPropBeam;
import com.fiskmods.heroes.client.render.hero.property.BeamRenderData;
import com.fiskmods.heroes.client.render.hero.property.RenderPropParticles;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import com.fiskmods.heroes.pack.accessor.entity.JSEntityLiving;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;

public interface IBeamModifier {
   void onShoot(LivingEntity var1, Hero var2, ModifierEntry var3, MovingObjectPosition var4, List<Entity> var5, float var6, double var7, float var9);

   @SideOnly(Side.CLIENT)
   Class<? extends AbstractRenderPropBeam> getRenderProp();

   default void shoot(LivingEntity entity, Hero hero, ModifierEntry entry, float progress) {
      float scale = Vars.SCALE.get(entity);
      float radius = entry.get(PowerProperty.RADIUS) * scale;
      float range = entry.get(PowerProperty.RANGE) * scale * progress;
      List<Entity> targets = new ArrayList<>();
      MovingObjectPosition mop = Raytrace.rayTrace(entity, targets, radius, range);
      this.onShoot(entity, hero, entry, mop, targets, radius, range, progress);
      Vars.HEAT_VISION_LENGTH.set(entity, mop != null && mop.hitInfo instanceof Double ? (Double)mop.hitInfo : range);
      if (entity.worldObj.isRemote) {
         this.doParticles(entity, mop, scale);
      }
   }

   @SideOnly(Side.CLIENT)
   default void doParticles(LivingEntity entity, MovingObjectPosition mop, float scale) {
      if (mop != null) {
         List<BeamRenderData> list = AbstractRenderPropBeam.getAll(HeroTracker.iter(entity), entity, this.getRenderProp(), EffectBeam.DEFAULT_DATA);
         if (!list.isEmpty()) {
            JSEntity e = JSEntityLiving.wrap(entity);
            Vec3 look = Vectors.multiply(entity.getLookVec(), -1.0);

            for (BeamRenderData data : list) {
               try {
                  JsonParticles particles = data.getParticles();
                  if (particles != null) {
                     float yaw = (float)Math.toRadians(entity.rotationYaw);
                     float pitch = (float)Math.toRadians(entity.rotationPitch);

                     for (ParticleEmitter emitter : particles.emitters) {
                        if (emitter.condition.get(e, false)) {
                           int amount = emitter.amount.get(false);
                           float[] off = emitter.offset.get(false);
                           float[] mot = emitter.motion.get(false);
                           float[] randOff = emitter.randOffset.get(false);
                           float[] randMot = emitter.randMotion.get(false);
                           Vec3 offset = Vec3.createVectorHelper(off[0], off[1], off[2]);
                           Vec3 motion = Vec3.createVectorHelper(mot[0], mot[1], mot[2]);

                           for (int i = 0; i < amount; i++) {
                              Vec3 p = offset.addVector(
                                 (Math.random() * 2.0 - 1.0) * randOff[0], (Math.random() * 2.0 - 1.0) * randOff[1], (Math.random() * 2.0 - 1.0) * randOff[2]
                              );
                              Vec3 m = motion;
                              p.rotateAroundX(pitch);
                              p.rotateAroundY(-yaw);
                              p.xCoord = p.xCoord * scale + mop.hitVec.xCoord;
                              p.yCoord = p.yCoord * scale + mop.hitVec.yCoord;
                              p.zCoord = p.zCoord * scale + mop.hitVec.zCoord;
                              if (!emitter.isRGB) {
                                 m = motion.addVector(
                                    (Math.random() * 2.0 - 1.0) * randMot[0],
                                    (Math.random() * 2.0 - 1.0) * randMot[1],
                                    (Math.random() * 2.0 - 1.0) * randMot[2]
                                 );
                                 m.rotateAroundX(pitch);
                                 m.rotateAroundY(-yaw);
                                 m.xCoord *= scale;
                                 m.yCoord *= scale;
                                 m.zCoord *= scale;
                              }

                              RenderPropParticles.scale(
                                 emitter.constructor
                                    .instantiate(
                                       entity.worldObj,
                                       p.xCoord,
                                       p.yCoord,
                                       p.zCoord,
                                       m.xCoord,
                                       m.yCoord,
                                       m.zCoord
                                    ),
                                 scale
                              );
                           }
                        }
                     }
                  }
               } catch (Exception e1) {
                  e1.printStackTrace();
               }
            }
         }
      }
   }
}
