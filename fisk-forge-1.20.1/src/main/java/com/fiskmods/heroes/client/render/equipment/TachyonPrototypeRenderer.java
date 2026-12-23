package com.fiskmods.heroes.client.render.equipment;

import com.fiskmods.heroes.client.render.item.RenderItemTachyonPrototype;
import com.fiskmods.heroes.common.entity.player.EntityDisplayHologramClient;
import com.fiskmods.heroes.common.entity.player.EntityDisplayStandBaseClient;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStand;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStandBase;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.client.compat.ModelBiped;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

public enum TachyonPrototypeRenderer implements EquipmentRenderer {
   INSTANCE;

   public static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/tachyon_device_glow.png");

   TachyonPrototypeRenderer() {
   }

   public boolean test(Player player, HeroIteration iter) {
      if (player instanceof EntityDisplayStandBaseClient) {
         TileEntityDisplayStandBase tile = ((EntityDisplayStandBaseClient)player).displayStand;
         if (tile instanceof TileEntityDisplayStand) {
            ItemStack stack = tile.getStackInSlot(4);
            return stack != null && stack.getItem() == ModItems.tachyonPrototype;
         }
      } else if (player instanceof EntityDisplayHologramClient) {
         ItemStack stack = ((EntityDisplayHologramClient)player).getBackItem();
         return stack != null && stack.getItem() == ModItems.tachyonPrototype;
      }

      return false;
   }

   @Override
   public float[] getOffset(Player player, HeroIteration iter, HumanoidModel model, float partialTicks) {
      return new float[]{0.0F, 0.225F, -0.175F - (HeroTracker.getHeroFromArmor(player, 2) != null ? 0.025F : (player.getCurrentArmor(2) != null ? 0.05F : 0.0F))};
   }

   @Override
   public void render(Player player, HeroIteration iter, HumanoidModel model, RenderEquipmentEvent event, float partialTicks) {
      model.bipedBody.postRender(0.0625F);
      GL11.glTranslatef(event.xOffset, event.yOffset, event.zOffset);
      RenderItemTachyonPrototype.render();
      Tessellator tessellator = Tessellator.instance;
      float size = 0.1F;
      GL11.glDepthMask(false);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 32772);
      GL11.glAlphaFunc(516, 0.003921569F);
      GL11.glDisable(2896);
      SHRenderHelper.setLighting(15728880);
      GL11.glColor4f(1.0F, 0.8F, 0.2F, 1.0F);
      MC.getTextureManager().bindTexture(TEXTURE);
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(-size, size, 0.0, 0.0, 1.0);
      tessellator.addVertexWithUV(size, size, 0.0, 1.0, 1.0);
      tessellator.addVertexWithUV(size, -size, 0.0, 1.0, 0.0);
      tessellator.addVertexWithUV(-size, -size, 0.0, 0.0, 0.0);
      tessellator.draw();
      SHRenderHelper.resetLighting();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glBlendFunc(770, 771);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glEnable(2896);
      GL11.glDisable(3042);
      GL11.glDepthMask(true);
   }
}
