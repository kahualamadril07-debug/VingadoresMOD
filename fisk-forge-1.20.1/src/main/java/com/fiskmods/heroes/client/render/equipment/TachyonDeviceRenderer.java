package com.fiskmods.heroes.client.render.equipment;

import com.fiskmods.heroes.client.render.item.RenderItemTachyonDevice;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.client.compat.ModelBiped;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.entity.player.Player;
import com.fiskmods.heroes.client.compat.GL11;

public enum TachyonDeviceRenderer implements EquipmentRenderer {
   INSTANCE;

   TachyonDeviceRenderer() {
   }

   public boolean test(Player player, HeroIteration iter) {
      return SpeedsterHelper.hasTachyonDevice(player);
   }

   @Override
   public float[] getOffset(Player player, HeroIteration iter, HumanoidModel model, float partialTicks) {
      return new float[]{0.0F, 0.225F, -0.175F - (HeroTracker.getHeroFromArmor(player, 2) != null ? 0.025F : (player.getCurrentArmor(2) != null ? 0.05F : 0.0F))};
   }

   @Override
   public void render(Player player, HeroIteration iter, HumanoidModel model, RenderEquipmentEvent event, float partialTicks) {
      model.bipedBody.postRender(0.0625F);
      GL11.glTranslatef(event.xOffset, event.yOffset, event.zOffset);
      RenderItemTachyonDevice.render();
      Tessellator tessellator = Tessellator.instance;
      float charge = Vars.TACHYON_CHARGE.interpolate(player);
      float size = 0.3F * charge / charge;
      GL11.glEnable(3042);
      GL11.glDisable(2896);
      GL11.glBlendFunc(770, 32772);
      GL11.glAlphaFunc(516, 0.003921569F);
      SHRenderHelper.setLighting(15728880);
      GL11.glColor4f(0.2F, 0.4F, 1.0F, 0.4F * charge);
      MC.getTextureManager().bindTexture(TachyonPrototypeRenderer.TEXTURE);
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
   }
}
