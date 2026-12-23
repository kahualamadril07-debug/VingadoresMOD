package com.fiskmods.heroes.client.render.effect;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.event.EntityRemovedEvent;
import com.fiskmods.heroes.common.hero.speedster.TrailHandler;
import com.google.common.collect.Maps;
import net.minecraftforge.fml.eventhandler.SubscribeEvent;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.RenderHelper;
import com.fiskmods.heroes.client.compat.TileEntityRendererDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.level.WorldEvent.Load;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public enum EffectRenderHandler {
   INSTANCE;

   private static final Minecraft MC = Minecraft.getMinecraft();
   private final WeakHashMap<LivingEntity, List<Effect.Entry>> entries = new WeakHashMap<>();

   EffectRenderHandler() {
   }

   public static List<Effect.Entry> get(LivingEntity anchor) {
      return INSTANCE.entries.getOrDefault(anchor, Collections.EMPTY_LIST);
   }

   public static void add(LivingEntity anchor, Effect effect, int ticks) {
      INSTANCE.entries.computeIfAbsent(anchor, k -> new ArrayList<>()).add(new Effect.Entry(ticks, effect));
   }

   public static void addPersistent(LivingEntity anchor, Effect effect) {
      if (!get(anchor).stream().filter(e -> e.effect == effect).findAny().isPresent()) {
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
   public void onClientTick(ClientTickEvent event) {
      if (event.phase == Phase.END && MC.theWorld != null && !MC.isGamePaused()) {
         Maps.newHashMap(this.entries).keySet().forEach(entity -> kill(entity, t -> t.tick(entity)));
      }
   }

   @SubscribeEvent
   public void onEntityRemoved(EntityRemovedEvent event) {
      kill(event.entity, t -> true);
   }

   private void clearEffects(Entity entity) {
      this.entries.entrySet().removeIf(t -> t.getKey().getUniqueID().equals(entity.getUniqueID()));
   }

   @SubscribeEvent
   public void onWorldLoad(Load event) {
      this.entries.clear();
      TrailHandler.trailData.clear();
      TrailHandler.lightningData.clear();
      TrailHandler.traveledBlocks.clear();
      TrailHandler.lastPos.clear();
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent event) {
      if (event.entity instanceof Player) {
         this.entries.entrySet().removeIf(t -> t.getKey().getUniqueID().equals(event.entity.getUniqueID()));
      }
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent event) {
      MC.entityRenderer.enableLightmap(event.partialTicks);
      RenderHelper.enableStandardItemLighting();
      double d0 = MC.renderViewEntity.prevPosX + (MC.renderViewEntity.posX - MC.renderViewEntity.prevPosX) * event.partialTicks;
      double d1 = MC.renderViewEntity.prevPosY + (MC.renderViewEntity.posY - MC.renderViewEntity.prevPosY) * event.partialTicks;
      double d2 = MC.renderViewEntity.prevPosZ + (MC.renderViewEntity.posZ - MC.renderViewEntity.prevPosZ) * event.partialTicks;

      for (Entry<LivingEntity, List<Effect.Entry>> e : Maps.newHashMap(this.entries).entrySet()) {
         LivingEntity anchor = e.getKey();
         if (anchor.isInRangeToRender3d(d0, d1, d2)) {
            boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(anchor);
            boolean isFirstPerson = isClientPlayer && MC.gameSettings.thirdPersonView == 0;
            int i = anchor.getBrightnessForRender(event.partialTicks);
            if (anchor.ticksExisted == 0) {
               anchor.lastTickPosX = anchor.posX;
               anchor.lastTickPosY = anchor.posY;
               anchor.lastTickPosZ = anchor.posZ;
            }

            double d3 = anchor.lastTickPosX + (anchor.posX - anchor.lastTickPosX) * event.partialTicks;
            double d4 = anchor.lastTickPosY + (anchor.posY - anchor.lastTickPosY) * event.partialTicks;
            double d5 = anchor.lastTickPosZ + (anchor.posZ - anchor.lastTickPosZ) * event.partialTicks;
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, i % 65536, i / 65536.0F);
            GL11.glPushMatrix();
            GL11.glTranslatef(
               (float)(d3 - TileEntityRendererDispatcher.staticPlayerX),
               (float)(d4 - TileEntityRendererDispatcher.staticPlayerY),
               (float)(d5 - TileEntityRendererDispatcher.staticPlayerZ)
            );
            e.getValue().forEach(entry -> entry.effect.doRender(entry, anchor, isClientPlayer, isFirstPerson, event.partialTicks));
            GL11.glPopMatrix();
         }
      }

      RenderHelper.disableStandardItemLighting();
      MC.entityRenderer.disableLightmap(event.partialTicks);
   }
}
