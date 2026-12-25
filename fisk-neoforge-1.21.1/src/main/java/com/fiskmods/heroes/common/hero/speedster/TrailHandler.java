package com.fiskmods.heroes.common.hero.speedster;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.client.render.LightningData;
import com.fiskmods.heroes.client.render.effect.EffectRenderHandler;
import com.fiskmods.heroes.client.render.effect.EffectTrail;
import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.entity.effect.EntitySpeedBlur;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.Vectors;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel de TrailHandler (1.7.10): rastro do velocista (afterimages/raios) — lógica original integral;
 * efeitos visuais (EntitySpeedBlur spawn/aura/EffectTrail) são de cliente (fase 4).
 */
public class TrailHandler {
   public static Map<LivingEntity, LinkedList<EntitySpeedBlur>> trailData = new HashMap<>();
   public static Map<LivingEntity, List<LightningData>> lightningData = new HashMap<>();
   public static Map<LivingEntity, Float> traveledBlocks = new HashMap<>();
   public static Map<LivingEntity, Vec3> lastPos = new HashMap<>();

   public TrailHandler() {
   }

   public static void tick(LivingEntity entity, JsonTrail type, TickPhase phase, boolean variables) {
      if (phase == TickPhase.START) {
         if (variables) {
            Vec3 pos = Vectors.getPosition(entity, 1.0F); // fiel: func_70666_h(1.0F)
            Vec3 prev = lastPos.get(entity);
            if (prev != null && !Vectors.equal(pos, prev)) {
               float dist = traveledBlocks.getOrDefault(entity, 0.0F) + (float)entity.distanceToSqr(prev.x, prev.y, prev.z); // fiel: func_70011_f
               if (dist >= entity.getBbWidth() + entity.getBbWidth() / 10.0F) {
                  LinkedList<EntitySpeedBlur> list = getTrail(entity);
                  EntitySpeedBlur blur = new EntitySpeedBlur(entity.level(), entity);
                  int fade = blur.trail.fade;
                  if (blur.trail.particles != null) {
                     fade = Math.max(fade, blur.trail.particles.getFade());
                  }

                  while (list.size() >= fade) {
                     list.remove(0);
                  }

                  list.add(blur);
                  dist = 0.0F;
                  trailData.put(entity, list);
                  entity.level().addFreshEntity(blur); // fiel: func_72838_d
               }

               traveledBlocks.put(entity, dist);
            }

            lastPos.put(entity, pos);
         }

         if (type != null
            && type.flicker != null
            && (variables || !type.flicker.get().isConfined() && HeroTracker.has(entity))
            && Math.random() < type.flicker.get().getFrequency().floatValue()) {
            SHRenderHooks.doLightningAura(entity, type);
         }
      } else if (!getTrail(entity).isEmpty() || !getLightningData(entity).isEmpty()) {
         EffectRenderHandler.addPersistent(entity, EffectTrail.INSTANCE);
      }
   }

   public static void tickLightning(LivingEntity entity) {
      getLightningData(entity).removeIf(t -> t.tick(entity));
   }

   public static LinkedList<EntitySpeedBlur> getTrail(LivingEntity entity) {
      return trailData.computeIfAbsent(entity, k -> new LinkedList<>());
   }

   public static List<LightningData> getLightningData(LivingEntity entity) {
      return lightningData.computeIfAbsent(entity, k -> new ArrayList<>());
   }
}
