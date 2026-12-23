package com.fiskmods.heroes.client.render.equipment;

import com.fiskmods.heroes.common.hero.HeroIteration;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiPredicate;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.ModelBiped;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import com.fiskmods.heroes.client.compat.GL11;

public interface EquipmentRenderer extends BiPredicate<Player, HeroIteration> {
   Map<String, EquipmentRenderer> REGISTRY = new HashMap<>();
   Minecraft MC = Minecraft.getMinecraft();

   static void register() {
      REGISTRY.put("CONQUEST_BADGE", ConquestBadgeRenderer.INSTANCE);
      REGISTRY.put("QUIVER", QuiverRenderer.INSTANCE);
      REGISTRY.put("REWARD_GEM", RewardGemRenderer.INSTANCE);
      REGISTRY.put("TACHYON_DEVICE", TachyonDeviceRenderer.INSTANCE);
      REGISTRY.put("TACHYON_PROTOTYPE", TachyonPrototypeRenderer.INSTANCE);
      REGISTRY.put("EQUIPPED_ITEM", EquippedItemRenderer.INSTANCE);
      REGISTRY.put("AMMO_BAG", AmmoBagRenderer.INSTANCE);
   }

   static void render(Player player, HeroIteration iter, HumanoidModel model, float partialTicks) {
      REGISTRY.values().forEach(t -> render(t, player, iter, model, partialTicks));
   }

   static void render(EquipmentRenderer renderer, Player player, HeroIteration iter, HumanoidModel model, float partialTicks) {
      if (renderer.test(player, iter)) {
         float[] offset = renderer.getOffset(player, iter, model, partialTicks);
         RenderEquipmentEvent event = new RenderEquipmentEvent(player, iter, renderer, offset);
         if (!MinecraftForge.EVENT_BUS.post(event)) {
            GL11.glPushMatrix();
            renderer.render(player, iter, model, event, partialTicks);
            GL11.glPopMatrix();
         }
      }
   }

   float[] getOffset(Player var1, HeroIteration var2, HumanoidModel var3, float var4);

   void render(Player var1, HeroIteration var2, HumanoidModel var3, RenderEquipmentEvent var4, float var5);
}
