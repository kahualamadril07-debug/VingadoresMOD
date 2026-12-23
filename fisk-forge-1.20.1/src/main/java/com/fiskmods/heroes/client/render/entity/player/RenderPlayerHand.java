package com.fiskmods.heroes.client.render.entity.player;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.ModelHelper;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectPipeline;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import com.fiskmods.heroes.client.compat.RenderPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

public class RenderPlayerHand {
   public static final List<Runnable>[] RENDER_QUEUE = new ArrayList[2];
   public static final List<RenderPlayerHand.RenderEntry> RENDER_LIST = new ArrayList<>();

   public RenderPlayerHand() {
   }

   public static boolean renderFirstPersonArmPre(Player player, RenderPlayer render) {
      HeroEffectPipeline.State state = HeroEffectPipeline.push();
      boolean renderDefaultArm = true;
      boolean renderSuitArm = false;
      RENDER_LIST.clear();
      RENDER_QUEUE[0].clear();
      RENDER_QUEUE[1].clear();
      ModelHelper.disableFirstPerson = true;

      for (int slot = 0; slot < 4; slot++) {
         ItemStack stack = player.getEquipmentInSlot(4 - slot);
         HeroIteration iter = HeroTracker.getHeroIterFromArmor(stack);
         if (iter != null) {
            HeroRenderer renderer = HeroRenderer.get(iter, player);
            state.initialize(player, renderer, slot, true);
            RENDER_LIST.add(new RenderPlayerHand.RenderEntry(iter, renderer, stack, slot));
            if (renderer.showModel(BodyPart.RIGHT_ARM, slot)) {
               renderDefaultArm &= renderer.shouldRenderDefaultModel(player, iter, false);
               if (!renderSuitArm) {
                  renderSuitArm = true;
                  renderer.applyFirstPerson(
                     player,
                     SHClientUtils.getMotion(player),
                     player.getLook(ClientRenderHandler.renderTick),
                     Vars.PLAYER_ANIMATION.get(player),
                     stack,
                     player.ticksExisted + ClientRenderHandler.renderTick
                  );
               }
            }
         }
      }

      if (renderDefaultArm) {
         float recoil = 1.0F - Math.min((1.0F - Vars.RECOIL.interpolate(player)) * 4.0F, 1.0F);
         if (recoil > 0.0F) {
            GL11.glTranslatef(0.0F, -recoil * 0.1F, 0.0F);
         }

         return true;
      } else {
         render.modelBipedMain.swingProgress = 0.0F;
         render.modelBipedMain.setRotationAngles(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, player);
         return false;
      }
   }

   public static void renderFirstPersonArmPost(Player player, RenderPlayer render) {
      ModelRenderer arm = render.modelBipedMain.bipedRightArm;

      for (RenderPlayerHand.RenderEntry e : RENDER_LIST) {
         e.renderer.model.armorSlot = e.slot;
         ResourceLocation texture = e.renderer.getTexture(e.stack, player, e.slot);
         if (texture != null) {
            bindTexture(texture);
         }

         ModelBipedMultiLayer.sync(arm, e.renderer.model.bipedRightArm);
         e.renderer.setupRenderLayers(e.renderer.model, e.slot);
         ModelBipedMultiLayer.sync(e.renderer.model.bipedRightArm, e.renderer.model.bipedRightArmL2);
         e.renderer.model.swingProgress = 0.0F;
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glDisable(2884);
         SHRenderHelper.setupRenderHero(false);
         if (e.renderer.preRenderArm(player, e.stack, e.iter, e.slot, 0)) {
            e.renderer.model.renderArm(player, 0, 0.0625F);
            e.renderer.postRenderArm(player, e.stack, e.iter, e.slot, 0, RENDER_QUEUE);
         }

         SHRenderHelper.setLighting(15728880);
         GL11.glDisable(2896);
         if (e.renderer.preRenderArm(player, e.stack, e.iter, e.slot, 1)) {
            ResourceLocation lights = e.renderer.getLightsTexture(player, e.slot);
            if (lights != null) {
               bindTexture(lights);
               e.renderer.model.renderArm(player, 1, 0.0625F);
            }

            e.renderer.postRenderArm(player, e.stack, e.iter, e.slot, 1, RENDER_QUEUE);
         }

         SHRenderHelper.finishRenderHero(true);
         GL11.glEnable(2884);
         if (e.stack != null && e.stack.isItemEnchanted() && e.renderer.preRenderArm(player, e.stack, e.iter, e.slot, 2)) {
            SHRenderHooks.renderEnchanted(() -> {
               e.renderer.model.renderArm(player, 2, 0.0625F);
               e.renderer.postRenderArm(player, e.stack, e.iter, e.slot, 2, null);
            });
         }
      }

      renderFromQueue();
      HeroEffectPipeline.pop();
      ModelHelper.disableFirstPerson = false;
   }

   public static void renderFromQueue() {
      if (!RENDER_QUEUE[0].isEmpty() || !RENDER_QUEUE[1].isEmpty()) {
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, 0.0F, -0.5F);
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glDisable(2884);
         SHRenderHelper.setupRenderHero(false);
         RENDER_QUEUE[0].forEach(Runnable::run);
         if (!RENDER_QUEUE[1].isEmpty()) {
            SHRenderHelper.setLighting(15728880);
            GL11.glDisable(2896);
            RENDER_QUEUE[1].forEach(Runnable::run);
            GL11.glEnable(2896);
            SHRenderHelper.resetLighting();
         }

         SHRenderHelper.finishRenderHero(false);
         GL11.glEnable(2884);
         GL11.glPopMatrix();
         GL11.glPushMatrix();
      }
   }

   private static void bindTexture(ResourceLocation location) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(location);
   }

   static {
      RENDER_QUEUE[0] = new ArrayList<>();
      RENDER_QUEUE[1] = new ArrayList<>();
   }

   private static class RenderEntry {
      private final HeroIteration iter;
      private final HeroRenderer renderer;
      private final ItemStack stack;
      private final int slot;

      public RenderEntry(HeroIteration iter, HeroRenderer renderer, ItemStack stack, int slot) {
         this.iter = iter;
         this.renderer = renderer;
         this.stack = stack;
         this.slot = slot;
      }
   }
}
