package com.fiskmods.heroes.client.render.equipment;

import com.fiskmods.heroes.client.render.item.RenderItemTachyonDevice;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.opengl.GL11;

public enum TachyonDeviceRenderer implements EquipmentRenderer {
   INSTANCE;

   TachyonDeviceRenderer() {
   }

   public boolean test(EntityPlayer player, HeroIteration iter) {
      return SpeedsterHelper.hasTachyonDevice(player);
   }

   @Override
   public float[] getOffset(EntityPlayer player, HeroIteration iter, ModelBiped model, float partialTicks) {
      return new float[]{0.0F, 0.225F, -0.175F - (HeroTracker.getHeroFromArmor(player, 2) != null ? 0.025F : (player.func_82169_q(2) != null ? 0.05F : 0.0F))};
   }

   @Override
   public void render(EntityPlayer player, HeroIteration iter, ModelBiped model, RenderEquipmentEvent event, float partialTicks) {
      model.field_78115_e.func_78794_c(0.0625F);
      GL11.glTranslatef(event.xOffset, event.yOffset, event.zOffset);
      RenderItemTachyonDevice.render();
      Tessellator tessellator = Tessellator.field_78398_a;
      float charge = Vars.TACHYON_CHARGE.interpolate(player);
      float size = 0.3F * charge / charge;
      GL11.glEnable(3042);
      GL11.glDisable(2896);
      GL11.glBlendFunc(770, 32772);
      GL11.glAlphaFunc(516, 0.003921569F);
      SHRenderHelper.setLighting(15728880);
      GL11.glColor4f(0.2F, 0.4F, 1.0F, 0.4F * charge);
      MC.func_110434_K().func_110577_a(TachyonPrototypeRenderer.TEXTURE);
      tessellator.func_78382_b();
      tessellator.func_78374_a(-size, size, 0.0, 0.0, 1.0);
      tessellator.func_78374_a(size, size, 0.0, 1.0, 1.0);
      tessellator.func_78374_a(size, -size, 0.0, 1.0, 0.0);
      tessellator.func_78374_a(-size, -size, 0.0, 0.0, 0.0);
      tessellator.func_78381_a();
      SHRenderHelper.resetLighting();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glBlendFunc(770, 771);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glEnable(2896);
      GL11.glDisable(3042);
   }
}
