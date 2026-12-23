package com.fiskmods.heroes.client.render.effect;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.event.EntityRemovedEvent;
import com.fiskmods.heroes.common.hero.speedster.TrailHandler;
import com.google.common.collect.Maps;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.world.WorldEvent.Load;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public enum EffectRenderHandler {
   INSTANCE;

   private static final Minecraft MC = Minecraft.func_71410_x();
   private final WeakHashMap<EntityLivingBase, List<Effect.Entry>> entries = new WeakHashMap<>();

   EffectRenderHandler() {
   }

   public static List<Effect.Entry> get(EntityLivingBase anchor) {
      return INSTANCE.entries.getOrDefault(anchor, Collections.EMPTY_LIST);
   }

   public static void add(EntityLivingBase anchor, Effect effect, int ticks) {
      INSTANCE.entries.computeIfAbsent(anchor, k -> new ArrayList<>()).add(new Effect.Entry(ticks, effect));
   }

   public static void addPersistent(EntityLivingBase anchor, Effect effect) {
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
      if (event.phase == Phase.END && MC.field_71441_e != null && !MC.func_147113_T()) {
         Maps.newHashMap(this.entries).keySet().forEach(entity -> kill(entity, t -> t.tick(entity)));
      }
   }

   @SubscribeEvent
   public void onEntityRemoved(EntityRemovedEvent event) {
      kill(event.entity, t -> true);
   }

   private void clearEffects(Entity entity) {
      this.entries.entrySet().removeIf(t -> t.getKey().func_110124_au().equals(entity.func_110124_au()));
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
      if (event.entity instanceof EntityPlayer) {
         this.entries.entrySet().removeIf(t -> t.getKey().func_110124_au().equals(event.entity.func_110124_au()));
      }
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent event) {
      MC.field_71460_t.func_78463_b(event.partialTicks);
      RenderHelper.func_74519_b();
      double d0 = MC.field_71451_h.field_70169_q + (MC.field_71451_h.field_70165_t - MC.field_71451_h.field_70169_q) * event.partialTicks;
      double d1 = MC.field_71451_h.field_70167_r + (MC.field_71451_h.field_70163_u - MC.field_71451_h.field_70167_r) * event.partialTicks;
      double d2 = MC.field_71451_h.field_70166_s + (MC.field_71451_h.field_70161_v - MC.field_71451_h.field_70166_s) * event.partialTicks;

      for (Entry<EntityLivingBase, List<Effect.Entry>> e : Maps.newHashMap(this.entries).entrySet()) {
         EntityLivingBase anchor = e.getKey();
         if (anchor.func_145770_h(d0, d1, d2)) {
            boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(anchor);
            boolean isFirstPerson = isClientPlayer && MC.field_71474_y.field_74320_O == 0;
            int i = anchor.func_70070_b(event.partialTicks);
            if (anchor.field_70173_aa == 0) {
               anchor.field_70142_S = anchor.field_70165_t;
               anchor.field_70137_T = anchor.field_70163_u;
               anchor.field_70136_U = anchor.field_70161_v;
            }

            double d3 = anchor.field_70142_S + (anchor.field_70165_t - anchor.field_70142_S) * event.partialTicks;
            double d4 = anchor.field_70137_T + (anchor.field_70163_u - anchor.field_70137_T) * event.partialTicks;
            double d5 = anchor.field_70136_U + (anchor.field_70161_v - anchor.field_70136_U) * event.partialTicks;
            OpenGlHelper.func_77475_a(OpenGlHelper.field_77476_b, i % 65536, i / 65536.0F);
            GL11.glPushMatrix();
            GL11.glTranslatef(
               (float)(d3 - TileEntityRendererDispatcher.field_147554_b),
               (float)(d4 - TileEntityRendererDispatcher.field_147555_c),
               (float)(d5 - TileEntityRendererDispatcher.field_147552_d)
            );
            e.getValue().forEach(entry -> entry.effect.doRender(entry, anchor, isClientPlayer, isFirstPerson, event.partialTicks));
            GL11.glPopMatrix();
         }
      }

      RenderHelper.func_74518_a();
      MC.field_71460_t.func_78483_a(event.partialTicks);
   }
}
