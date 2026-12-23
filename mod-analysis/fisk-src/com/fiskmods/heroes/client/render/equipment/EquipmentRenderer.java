package com.fiskmods.heroes.client.render.equipment;

import com.fiskmods.heroes.common.hero.HeroIteration;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiPredicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.opengl.GL11;

public interface EquipmentRenderer extends BiPredicate<EntityPlayer, HeroIteration> {
   Map<String, EquipmentRenderer> REGISTRY = new HashMap<>();
   Minecraft MC = Minecraft.func_71410_x();

   static void register() {
      REGISTRY.put("CONQUEST_BADGE", ConquestBadgeRenderer.INSTANCE);
      REGISTRY.put("QUIVER", QuiverRenderer.INSTANCE);
      REGISTRY.put("REWARD_GEM", RewardGemRenderer.INSTANCE);
      REGISTRY.put("TACHYON_DEVICE", TachyonDeviceRenderer.INSTANCE);
      REGISTRY.put("TACHYON_PROTOTYPE", TachyonPrototypeRenderer.INSTANCE);
      REGISTRY.put("EQUIPPED_ITEM", EquippedItemRenderer.INSTANCE);
      REGISTRY.put("AMMO_BAG", AmmoBagRenderer.INSTANCE);
   }

   static void render(EntityPlayer player, HeroIteration iter, ModelBiped model, float partialTicks) {
      REGISTRY.values().forEach(t -> render(t, player, iter, model, partialTicks));
   }

   static void render(EquipmentRenderer renderer, EntityPlayer player, HeroIteration iter, ModelBiped model, float partialTicks) {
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

   float[] getOffset(EntityPlayer var1, HeroIteration var2, ModelBiped var3, float var4);

   void render(EntityPlayer var1, HeroIteration var2, ModelBiped var3, RenderEquipmentEvent var4, float var5);
}
