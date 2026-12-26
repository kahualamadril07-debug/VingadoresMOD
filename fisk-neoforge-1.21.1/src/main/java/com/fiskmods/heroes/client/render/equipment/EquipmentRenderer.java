// Port fiel do original 1.7.10 (Fase 6o) - registro e despachante de renderers de equipamento.
// NOTA (1.21.1): GL PushMatrix vira PoseStack; render() ganha PoseStack e
// MultiBufferSource (o hook de render do jogador entra no lote de camada do
// player); o ModelBiped 1.7 vira ModelBipedMultiLayer.
package com.fiskmods.heroes.client.render.equipment;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiPredicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;

public interface EquipmentRenderer extends BiPredicate<Player, HeroIteration> {
   Map<String, EquipmentRenderer> REGISTRY = new HashMap<>();
   Minecraft MC = Minecraft.getInstance();

   static void register() {
      REGISTRY.put("CONQUEST_BADGE", ConquestBadgeRenderer.INSTANCE);
      REGISTRY.put("QUIVER", QuiverRenderer.INSTANCE);
      REGISTRY.put("REWARD_GEM", RewardGemRenderer.INSTANCE);
      REGISTRY.put("TACHYON_DEVICE", TachyonDeviceRenderer.INSTANCE);
      REGISTRY.put("TACHYON_PROTOTYPE", TachyonPrototypeRenderer.INSTANCE);
      REGISTRY.put("EQUIPPED_ITEM", EquippedItemRenderer.INSTANCE);
      REGISTRY.put("AMMO_BAG", AmmoBagRenderer.INSTANCE);
   }

   static void render(Player player, HeroIteration iter, ModelBipedMultiLayer model, float partialTicks, PoseStack pose, MultiBufferSource buffers) {
      REGISTRY.values().forEach(t -> render(t, player, iter, model, partialTicks, pose, buffers));
   }

   static void render(EquipmentRenderer renderer, Player player, HeroIteration iter, ModelBipedMultiLayer model, float partialTicks, PoseStack pose, MultiBufferSource buffers) {
      if (renderer.test(player, iter)) {
         float[] offset = renderer.getOffset(player, iter, model, partialTicks);
         RenderEquipmentEvent event = new RenderEquipmentEvent(player, iter, renderer, offset);
         NeoForge.EVENT_BUS.post(event);
         if (!event.isCanceled()) {
            pose.pushPose();
            renderer.render(player, iter, model, event, partialTicks, pose, buffers);
            pose.popPose();
         }
      }
   }

   float[] getOffset(Player player, HeroIteration iter, ModelBipedMultiLayer model, float partialTicks);

   void render(Player player, HeroIteration iter, ModelBipedMultiLayer model, RenderEquipmentEvent event, float partialTicks, PoseStack pose, MultiBufferSource buffers);
}
