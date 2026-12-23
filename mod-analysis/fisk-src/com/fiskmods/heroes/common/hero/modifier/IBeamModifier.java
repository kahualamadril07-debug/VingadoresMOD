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
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

public interface IBeamModifier {
   void onShoot(EntityLivingBase var1, Hero var2, ModifierEntry var3, MovingObjectPosition var4, List<Entity> var5, float var6, double var7, float var9);

   @SideOnly(Side.CLIENT)
   Class<? extends AbstractRenderPropBeam> getRenderProp();

   default void shoot(EntityLivingBase entity, Hero hero, ModifierEntry entry, float progress) {
      float scale = Vars.SCALE.get(entity);
      float radius = entry.get(PowerProperty.RADIUS) * scale;
      float range = entry.get(PowerProperty.RANGE) * scale * progress;
      List<Entity> targets = new ArrayList<>();
      MovingObjectPosition mop = Raytrace.rayTrace(entity, targets, radius, range);
      this.onShoot(entity, hero, entry, mop, targets, radius, range, progress);
      Vars.HEAT_VISION_LENGTH.set(entity, mop != null && mop.hitInfo instanceof Double ? (Double)mop.hitInfo : range);
      if (entity.field_70170_p.field_72995_K) {
         this.doParticles(entity, mop, scale);
      }
   }

   @SideOnly(Side.CLIENT)
   default void doParticles(EntityLivingBase entity, MovingObjectPosition mop, float scale) {
      if (mop != null) {
         List<BeamRenderData> list = AbstractRenderPropBeam.getAll(HeroTracker.iter(entity), entity, this.getRenderProp(), EffectBeam.DEFAULT_DATA);
         if (!list.isEmpty()) {
            JSEntity e = JSEntityLiving.wrap(entity);
            Vec3 look = Vectors.multiply(entity.func_70040_Z(), -1.0);

            for (BeamRenderData data : list) {
               try {
                  JsonParticles particles = data.getParticles();
                  if (particles != null) {
                     float yaw = (float)Math.toRadians(entity.field_70177_z);
                     float pitch = (float)Math.toRadians(entity.field_70125_A);

                     for (ParticleEmitter emitter : particles.emitters) {
                        if (emitter.condition.get(e, false)) {
                           int amount = emitter.amount.get(false);
                           float[] off = emitter.offset.get(false);
                           float[] mot = emitter.motion.get(false);
                           float[] randOff = emitter.randOffset.get(false);
                           float[] randMot = emitter.randMotion.get(false);
                           Vec3 offset = Vec3.func_72443_a(off[0], off[1], off[2]);
                           Vec3 motion = Vec3.func_72443_a(mot[0], mot[1], mot[2]);

                           for (int i = 0; i < amount; i++) {
                              Vec3 p = offset.func_72441_c(
                                 (Math.random() * 2.0 - 1.0) * randOff[0], (Math.random() * 2.0 - 1.0) * randOff[1], (Math.random() * 2.0 - 1.0) * randOff[2]
                              );
                              Vec3 m = motion;
                              p.func_72440_a(pitch);
                              p.func_72442_b(-yaw);
                              p.field_72450_a = p.field_72450_a * scale + mop.field_72307_f.field_72450_a;
                              p.field_72448_b = p.field_72448_b * scale + mop.field_72307_f.field_72448_b;
                              p.field_72449_c = p.field_72449_c * scale + mop.field_72307_f.field_72449_c;
                              if (!emitter.isRGB) {
                                 m = motion.func_72441_c(
                                    (Math.random() * 2.0 - 1.0) * randMot[0],
                                    (Math.random() * 2.0 - 1.0) * randMot[1],
                                    (Math.random() * 2.0 - 1.0) * randMot[2]
                                 );
                                 m.func_72440_a(pitch);
                                 m.func_72442_b(-yaw);
                                 m.field_72450_a *= scale;
                                 m.field_72448_b *= scale;
                                 m.field_72449_c *= scale;
                              }

                              RenderPropParticles.scale(
                                 emitter.constructor
                                    .instantiate(
                                       entity.field_70170_p,
                                       p.field_72450_a,
                                       p.field_72448_b,
                                       p.field_72449_c,
                                       m.field_72450_a,
                                       m.field_72448_b,
                                       m.field_72449_c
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
