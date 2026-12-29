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
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

// fiel: IBeamModifier original (1.7.10) integral — shoot (raytrace + onShoot + HEAT_VISION_LENGTH) e
// doParticles de cliente (emissores dos render-props do feixe, partículas no ponto do hit)
// NOTA (1.21.1): o hitInfo (Double) do MOP original não existe no HitResult — é recomputado como a distância
// da origem do raio (getPosition+getOffset, mesma do Raytrace) ao ponto do hit. Os retornos dos
// rotateAroundX/Y do original eram descartados (rotação não aplicada) — mantido fiel. A variável look era
// morta no original — mantida. Cast do getRenderProp (assinatura Class<?> dos implementadores no port).
public interface IBeamModifier {
   void onShoot(LivingEntity entity, Hero hero, ModifierEntry entry, HitResult mop, List<Entity> targets, float radius, double range, float progress);

   Class<?> getRenderProp(); // fiel: Class<? extends AbstractRenderPropBeam> no original

   // fiel: shoot original integral
   default void shoot(LivingEntity entity, Hero hero, ModifierEntry entry, float progress) {
      float scale = Vars.SCALE.get(entity);
      float radius = entry.get(PowerProperty.RADIUS) * scale;
      float range = entry.get(PowerProperty.RANGE) * scale * progress;
      List<Entity> targets = new ArrayList<>();
      HitResult mop = Raytrace.rayTrace(entity, targets, radius, range);
      this.onShoot(entity, hero, entry, mop, targets, radius, range, progress);
      Vec3 src = Vectors.getPosition(entity, 1.0F).add(0.0, Vectors.getOffset(entity), 0.0);
      Vars.HEAT_VISION_LENGTH.set(entity, mop != null ? src.distanceTo(mop.getLocation()) : (double)range);
      if (entity.level().isClientSide()) {
         this.doParticles(entity, mop, scale);
      }
   }

   // fiel: doParticles original (@SideOnly CLIENT) — emite as partículas dos BeamRenderData no ponto do hit
   @OnlyIn(Dist.CLIENT)
   @SuppressWarnings("unchecked")
   default void doParticles(LivingEntity entity, HitResult mop, float scale) {
      if (mop != null) {
         List<BeamRenderData> list = AbstractRenderPropBeam.getAll(HeroTracker.iter(entity), entity, (Class<? extends AbstractRenderPropBeam>)this.getRenderProp(), EffectBeam.DEFAULT_DATA);
         if (!list.isEmpty()) {
            JSEntity e = JSEntityLiving.wrap(entity);
            Vec3 look = Vectors.multiply(entity.getViewVector(1.0F), -1.0);
            Vec3 hitPos = mop.getLocation();

            for (BeamRenderData data : list) {
               try {
                  JsonParticles particles = data.getParticles();
                  if (particles != null) {
                     float yaw = (float)Math.toRadians(entity.getYRot());
                     float pitch = (float)Math.toRadians(entity.getXRot());

                     for (ParticleEmitter emitter : particles.emitters) {
                        if (emitter.condition.get(e, false)) {
                           int amount = emitter.amount.get(false);
                           float[] off = emitter.offset.get(false);
                           float[] mot = emitter.motion.get(false);
                           float[] randOff = emitter.randOffset.get(false);
                           float[] randMot = emitter.randMotion.get(false);
                           Vec3 offset = new Vec3(off[0], off[1], off[2]);
                           Vec3 motion = new Vec3(mot[0], mot[1], mot[2]);

                           for (int i = 0; i < amount; i++) {
                              Vec3 p = offset.add(
                                 (Math.random() * 2.0 - 1.0) * randOff[0], (Math.random() * 2.0 - 1.0) * randOff[1], (Math.random() * 2.0 - 1.0) * randOff[2]
                              );
                              Vec3 m = motion;
                              p.xRot(pitch);
                              p.yRot(-yaw);
                              p = new Vec3(p.x * scale + hitPos.x, p.y * scale + hitPos.y, p.z * scale + hitPos.z);
                              if (!emitter.isRGB) {
                                 m = motion.add(
                                    (Math.random() * 2.0 - 1.0) * randMot[0], (Math.random() * 2.0 - 1.0) * randMot[1], (Math.random() * 2.0 - 1.0) * randMot[2]
                                 );
                                 m.xRot(pitch);
                                 m.yRot(-yaw);
                                 m = m.scale(scale);
                              }

                              RenderPropParticles.scale(
                                 emitter.constructor.instantiate(
                                    (ClientLevel)entity.level(),
                                    p.x, p.y, p.z, m.x, m.y, m.z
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
