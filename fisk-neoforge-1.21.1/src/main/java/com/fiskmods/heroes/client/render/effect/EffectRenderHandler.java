package com.fiskmods.heroes.client.render.effect;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.hero.speedster.TrailHandler;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map.Entry;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.entity.EntityJoinWorldEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

/**
 * Port fiel de EffectRenderHandler (1.7.10): fila de efeitos por âncora,
 * tickada no fim do tick do cliente e desenhada no mundo.
 * NOTA (1.21.1): RenderWorldLastEvent vira RenderLevelStageEvent AFTER_ENTITIES;
 * o isInRangeToRender3d (func_145770_h) vira shouldRender do dispatcher; o
 * EntityRemovedEvent custom vira EntityLeaveLevelEvent; o brilho via
 * OpenGlHelper (UV do lightmap) não se aplica aos desenhos POSITION_COLOR.
 */
public enum EffectRenderHandler {
   INSTANCE;

   private static final Minecraft MC = Minecraft.getInstance();
   private final WeakHashMap<LivingEntity, List<Effect.Entry>> entries = new WeakHashMap<>();

   EffectRenderHandler() {
   }

   public static List<Effect.Entry> get(LivingEntity anchor) {
      return INSTANCE.entries.getOrDefault(anchor, Collections.emptyList());
   }

   public static void add(LivingEntity anchor, Effect effect, int ticks) {
      INSTANCE.entries.computeIfAbsent(anchor, k -> new ArrayList<>()).add(new Effect.Entry(ticks, effect));
   }

   public static void addPersistent(LivingEntity anchor, Effect effect) {
      if (get(anchor).stream().noneMatch(e -> e.effect == effect)) {
         add(anchor, effect, -1);
      }
   }

   public static void kill(Entity anchor, Predicate<Effect.Entry> pred) {
      if (INSTANCE.entries.containsKey(anchor)) {
         INSTANCE.entries.get(anchor).removeIf(pred);
      }
   }

   public static void kill(Entity anchor, Effect.Entry entry) {
      kill(anchor, entry::equals);
   }

   @SubscribeEvent
   public void onClientTick(ClientTickEvent.Post event) {
      if (MC.level != null && !MC.isPaused()) {
         Maps.newHashMap(this.entries).keySet().forEach(entity -> kill(entity, t -> t.tick(entity)));
      }
   }

   @SubscribeEvent
   public void onEntityRemoved(EntityLeaveLevelEvent event) {
      kill(event.getEntity(), t -> true);
   }

   private void clearEffects(Entity entity) {
      this.entries.entrySet().removeIf(t -> t.getKey().getUUID().equals(entity.getUUID()));
   }

   @SubscribeEvent
   public void onWorldLoad(LevelEvent.Load event) {
      this.entries.clear();
      TrailHandler.trailData.clear();
      TrailHandler.lightningData.clear();
      TrailHandler.traveledBlocks.clear();
      TrailHandler.lastPos.clear();
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent event) {
      if (event.getEntity() instanceof net.minecraft.world.entity.player.Player) {
         this.clearEffects(event.getEntity());
      }
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderLevelStageEvent event) {
      if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
         return;
      }

      Entity cameraEntity = MC.getCameraEntity();
      if (cameraEntity == null) {
         cameraEntity = MC.player;
      }
      if (cameraEntity == null) {
         return;
      }

      float partialTicks = event.getPartialTick().getGameTimeDeltaPartialTick(false);
      double d0 = Mth.lerp(partialTicks, cameraEntity.xo, cameraEntity.getX());
      double d1 = Mth.lerp(partialTicks, cameraEntity.yo, cameraEntity.getY());
      double d2 = Mth.lerp(partialTicks, cameraEntity.zo, cameraEntity.getZ());
      var poseStack = event.getPoseStack();

      for (Entry<LivingEntity, List<Effect.Entry>> e : Maps.newHashMap(this.entries).entrySet()) {
         LivingEntity anchor = e.getKey();
         if (MC.getEntityRenderDispatcher().shouldRender(anchor, event.getFrustum(), d0, d1, d2)) {
            boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(anchor);
            boolean isFirstPerson = isClientPlayer && MC.options.getCameraType().isFirstPerson();
            if (anchor.tickCount == 0) {
               anchor.xo = anchor.getX();
               anchor.yo = anchor.getY();
               anchor.zo = anchor.getZ();
            }

            double d3 = Mth.lerp(partialTicks, anchor.xo, anchor.getX());
            double d4 = Mth.lerp(partialTicks, anchor.yo, anchor.getY());
            double d5 = Mth.lerp(partialTicks, anchor.zo, anchor.getZ());
            poseStack.pushPose();
            poseStack.translate(d3 - d0, d4 - d1, d5 - d2);
            e.getValue().forEach(entry -> entry.effect.doRender(entry, anchor, isClientPlayer, isFirstPerson, partialTicks, poseStack));
            poseStack.popPose();
         }
      }
   }
}
