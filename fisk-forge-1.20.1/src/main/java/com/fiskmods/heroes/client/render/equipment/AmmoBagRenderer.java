package com.fiskmods.heroes.client.render.equipment;

import com.fiskmods.heroes.client.model.item.ModelAmmoBag;
import com.fiskmods.heroes.client.render.TexturePair;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.item.weapon.LiveryRenderer;
import com.fiskmods.heroes.common.container.InventoryAmmoBag;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.player.EntityDisplayStandBaseClient;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.client.compat.ModelBiped;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

public enum AmmoBagRenderer implements EquipmentRenderer {
   INSTANCE;

   public static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/ammo_bag.png");

   AmmoBagRenderer() {
   }

   public boolean test(Player player, HeroIteration iter) {
      ItemStack stack;
      return InventoryAmmoBag.hasEquipped(player)
         && ((stack = player.getHeldItem()) == null || stack.getItem() != ModItems.ammoBag || player instanceof EntityDisplayStandBaseClient);
   }

   @Override
   public float[] getOffset(Player player, HeroIteration iter, HumanoidModel model, float partialTicks) {
      return new float[3];
   }

   @Override
   public void render(Player player, HeroIteration iter, HumanoidModel model, RenderEquipmentEvent event, float partialTicks) {
      TexturePair texture = TexturePair.of(TEXTURE);
      boolean flag = false;
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, player);
         if (!renderer.shouldRenderDefaultModel(player, iter, true)) {
            model.bipedBody.offsetY -= 256.0F;
            flag = true;
         }

         texture = LiveryRenderer.getLivery(player, renderer, "AMMO_BAG").orElse(texture);
      }

      GL11.glDisable(32826);
      model.bipedBody.postRender(0.0625F);
      texture.render(ModelAmmoBag.INSTANCE::render, (Vars.EQUIPPED_AMMO_BAG.get(player) & 128) == 128);
      if (flag) {
         model.bipedBody.offsetY += 256.0F;
      }
   }
}
