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
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public enum AmmoBagRenderer implements EquipmentRenderer {
   INSTANCE;

   public static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/ammo_bag.png");

   AmmoBagRenderer() {
   }

   public boolean test(EntityPlayer player, HeroIteration iter) {
      ItemStack stack;
      return InventoryAmmoBag.hasEquipped(player)
         && ((stack = player.func_70694_bm()) == null || stack.func_77973_b() != ModItems.ammoBag || player instanceof EntityDisplayStandBaseClient);
   }

   @Override
   public float[] getOffset(EntityPlayer player, HeroIteration iter, ModelBiped model, float partialTicks) {
      return new float[3];
   }

   @Override
   public void render(EntityPlayer player, HeroIteration iter, ModelBiped model, RenderEquipmentEvent event, float partialTicks) {
      TexturePair texture = TexturePair.of(TEXTURE);
      boolean flag = false;
      if (iter != null) {
         HeroRenderer renderer = HeroRenderer.get(iter, player);
         if (!renderer.shouldRenderDefaultModel(player, iter, true)) {
            model.field_78115_e.field_82908_p -= 256.0F;
            flag = true;
         }

         texture = LiveryRenderer.getLivery(player, renderer, "AMMO_BAG").orElse(texture);
      }

      GL11.glDisable(32826);
      model.field_78115_e.func_78794_c(0.0625F);
      texture.render(ModelAmmoBag.INSTANCE::render, (Vars.EQUIPPED_AMMO_BAG.get(player) & 128) == 128);
      if (flag) {
         model.field_78115_e.field_82908_p += 256.0F;
      }
   }
}
